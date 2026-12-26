"""Build the rebranded 影音视界 TV APKs for 32-bit and 64-bit Android TV devices."""
from pathlib import Path
import json
import os
import re
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / 'android-tv-yysj'
DIST = ROOT / 'dist'


def load_brand():
    return json.loads((MODULE / 'brand.json').read_text(encoding='utf-8'))


def sync_version(brand):
    """Keep the staged manifest and edition metadata aligned with brand.json."""
    version, code = brand['version_name'], int(brand['version_code'])
    editions = {'android-tv': {'versionName': version, 'versionCode': code}}
    (MODULE / 'edition-versions.json').write_text(
        json.dumps(editions, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    manifest = MODULE / 'src/main/AndroidManifest.xml'
    xml = manifest.read_text(encoding='utf-8')
    xml = re.sub(r'android:versionCode="[^"]+"', f'android:versionCode="{code}"', xml)
    xml = re.sub(r'android:versionName="[^"]+"', f'android:versionName="{version}"', xml)
    manifest.write_text(xml, encoding='utf-8')


def release_notes_section(version):
    """Read the matching '## <version>' section from android-tv-yysj/release-notes.md."""
    source = MODULE / 'release-notes.md'
    if not source.is_file():
        return None
    text = source.read_text(encoding='utf-8').replace('\r\n', '\n')
    match = re.search(
        r'(?m)^##\s+' + re.escape(version) + r'\s*$[\r\n]*(.*?)(?=^##\s+|\Z)',
        text,
        re.DOTALL,
    )
    if not match:
        return None
    content = match.group(1).strip()
    return content or None


def write_release_notes(brand, results, output_dir):
    """Write '影音视界TV版<版本>更新说明.md' next to the generated APKs."""
    version = brand['version_name']
    code = int(brand['version_code'])
    notes = release_notes_section(version) or (
        '（本版本更新内容待补充，请在 android-tv-yysj/release-notes.md 中新增 "## '
        + version
        + '" 小节后重新构建。）'
    )
    lines = [
        f"# {brand['output_prefix']}{version} 更新说明",
        '',
        f"- 版本：{version}（versionCode {code}）",
        f"- 应用名 / 包名：{brand['app_name']} / {brand['application_id']}",
        f"- 源码基线：{ROOT.name}",
        f"- 输出目录：{output_dir}",
        '',
        '## 更新内容',
        '',
        notes,
        '',
        '## 安装包',
        '',
        '| 版本 | ABI | 文件名 | 大小（字节） | SHA-256 |',
        '| --- | --- | --- | ---: | --- |',
    ]
    for item in results:
        lines.append(
            f"| {item['label']} | {item['abi']} | {Path(item['file']).name} "
            f"| {item['bytes']} | {item['sha256']} |"
        )
    lines += [
        '',
        '> 两个安装包使用同一签名证书，可在旧版基础上直接覆盖安装；各自仅包含对应 ABI 的原生库。',
        '',
    ]
    target = output_dir / (brand['output_prefix'] + version + '更新说明.md')
    target.write_text('\n'.join(lines), encoding='utf-8')
    return target


def main():
    brand = load_brand()
    sync_version(brand)
    version = brand['version_name']
    # 每次构建输出到"影音视界TV版+版本"独立文件夹，历史版本保留不覆盖。
    output_dir = Path(brand['output_root']) / (brand['output_prefix'] + version)
    output_dir.mkdir(parents=True, exist_ok=True)
    results = []
    for label, abi in brand['abis'].items():
        # aapt.exe on Windows cannot open paths containing non-ASCII characters,
        # so build under an ASCII name and rename only when delivering.
        build_name = f"yysjtv-tv-{abi}-{version}.apk"
        filename = f"{brand['output_prefix']}{label}{version}.apk"
        env = dict(os.environ)
        env.update({
            'MARCOMOVIE_TV_MODULE': str(MODULE),
            'MARCOMOVIE_TV_ABIS': abi,
            'MARCOMOVIE_TV_APK_NAME': build_name,
        })
        subprocess.run([sys.executable, '-X', 'utf8', str(ROOT / 'scripts/build_android_tv.py')],
                       cwd=ROOT, env=env, check=True)
        source = DIST / build_name
        target = output_dir / filename
        shutil.copyfile(source, target)
        digest = hashlib_sha256(target)
        results.append({'label': label, 'abi': abi, 'file': str(target),
                        'bytes': target.stat().st_size, 'sha256': digest})
    notes_file = write_release_notes(brand, results, output_dir)
    print(json.dumps(results, ensure_ascii=False, indent=2))
    print('更新说明：' + str(notes_file))


def hashlib_sha256(path):
    import hashlib
    return hashlib.sha256(path.read_bytes()).hexdigest()


if __name__ == '__main__':
    main()
