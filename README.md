# 影音视界 TV · yingshitv

<p align="center">
  <img src="docs/images/brand-horizontal-dark.png" width="420" alt="影音视界品牌横幅" />
</p>

<p align="center"><b>为大屏与遥控器而生的极致观影体验 —— 4K 原画 · 极速选片 · 无感多端同步</b></p>

<p align="center">
  <img alt="Version" src="https://img.shields.io/badge/Version-1.2.2%20(code%20122)-7C3AED?style=flat-square" />
  <img alt="Package" src="https://img.shields.io/badge/Package-yysjtv.ooook.cn-0EA5E9?style=flat-square" />
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android%20TV-22C55E?style=flat-square" />
  <img alt="Base" src="https://img.shields.io/badge/Base-MarcoMovie%200.7.34-111827?style=flat-square" />
  <img alt="License" src="https://img.shields.io/badge/License-GPL--3.0--only-555555?style=flat-square" />
</p>

> **影音视界 TV**（定制模块 `android-tv-yysj`）基于开源项目 **MarcoMovie（Marco Movie）Android TV 0.7.34** 深度定制重打包。源码采用多端 monorepo 组织，同时包含 `android-tv/`、`android-mobile/`、`android-tv-yysj/`、`lite/`、`shared/`、`gateway/`、`flutter/`、`tvos/`、`scripts/` 与 `docs/`。应用包名 `yysjtv.ooook.cn`，应用名称「影音视界」，版本 `1.2.2`。

---


## 界面预览

<p align="center"><img src="screenshots/yingshitv-preview.webp" alt="影音视界 · TV 版界面预览" width="92%" /></p>


## 为什么大屏观影选它

### 专为客厅 10 英尺视距与遥控器重构的交互
- **10 英尺大屏焦点体系**：自研 `YysjFocusDrawable` 电视焦点绘制与高对比选中反馈，远距离也一眼看清当前位置。
- **5–8 列海报墙 + 继续观看横卡**：海报信息密度与留白经过大屏调校，结合 `YysjChannelDialog` 频道弹窗与品牌启动页/横幅图（`tv_start_brand_yysj.png`、`yysj_channel_banner.png`）打造统一视觉。
- **遥控拼音键盘**：支持中文、全拼、首拼组合输入，告别遥控器逐字翻页打字。
- **长按加速预览**：长按快进即可快速预览正片片段，定位名场面不用反复进退。

### 播放内核与视听规格
- **Media3 + FFmpeg 软解扩展（AV1 / VP9）+ 可选 MPV 内核**，兼顾硬解效率与冷门编码兼容性。
- **4K / HDR10+ / DV·ATMOS 规格徽章**：纯文字质感标识，干净展示片源规格，不靠花哨贴纸遮挡海报。
- **专业级跳过与定时**：支持 3 秒片头片尾跳过与定时关闭，追剧更省心。
- **字幕与弹幕双系统**：支持 SRT / VTT / ASS / TTML 字幕，内置可自配弹幕引擎。
  - 当前 1.2.2 版本特性：**弹幕默认开启**、**字幕默认自动开启**、后台「弹幕显示」总开关与远程配置实时同步到正在播放的画面。
- **M3U / TXT 直播列表**：支持直播源导入，并提供频道品牌二维码图（`yysj_channel_qr.png`）方便电视端展示入口。

### 网盘原画与弱网直连优化
- 支持夸克 / UC / 百度 / 阿里云盘的**本人账号扫码授权**，不经过第三方中转账号。
- 本机 `127.0.0.1` **6 路并发分片回环代理解析** 4K 原画，配合内置爬虫 `src/main/assets/csp/yysj-spider.jar` 与独立源检测进程 `:source_check`（`TvNativeCheckService`），大幅提升选源速度与播放流畅度。

### 多端无感同步：局域网优先，云端可选
- **同一局域网手机扫码配置**：支持手机扫码向电视推送配置、手动填写或导入 JSON，也支持备份与还原。
- **局域网 P2P 双向同步（`marco-movie-sync` v2）**：免云端、点对点合并观看历史与收藏记录，隐私凭据隔离不共享。
- **WebDAV 自动同步**：兼容坚果云、NAS、Alist、Nextcloud 等标准 WebDAV 服务。
- **应用内自更新**：内置 `UpdateApkProvider`（authorities `yysjtv.ooook.cn.updates`）与应用更新通道，版本迭代更顺畅。

---

## 一键定制构建脚本

项目提供专用构建脚本 `scripts/build_yysj_tv.py`：自动读取 `android-tv-yysj/brand.json` 的版本配置与 `release-notes.md` 中对应 `## 版本号` 的更新说明，同步 Manifest 与 `edition-versions.json`，一次同时产出 **32 位 `armeabi-v7a` 和 64 位 `arm64-v8a` 两种 TV APK**，并自动生成《影音视界TV版\<版本\>更新说明.md》。

### 构建环境

| 依赖 | 要求 |
| --- | --- |
| Python | Python 3（用于构建与定制脚本） |
| JDK | JDK 17 |
| Android SDK | 最低 Android 6.0（minSdk 23），targetSdk 28 |

```bash
# 执行定制双包构建（输出目录与文件名前缀由 brand.json 控制）
python scripts/build_yysj_tv.py
```

> 注：本仓库仅上传源码与必要资源，已排除 `dist/`、`tools/`、`private/`、`build/` 等构建产物与本地私有证书目录。

---

## 仓库结构速览

```text
android-tv-yysj/     「影音视界 TV」品牌定制模块（本仓库核心定制层）
android-tv/          上游 TV 通用功能模块
android-mobile/      移动端通用源码（供 monorepo 协同引用）
shared/              跨端共享逻辑与解析核心
lite/                精简版模块
gateway/             网关与中转相关组件
scripts/             构建、打包与质量检查脚本（含 build_yysj_tv.py）
docs/                项目文档与品牌视觉资源
```

---

## 开源声明、上游鸣谢与免责声明

- 上游项目：Marco Movie（作者 Pilipala，仓库 `https://github.com/Pilipala9919/MarcoMovie`，作者官网 `https://marco.pilipala9919.com/movie/`）。感谢上游作者与贡献者的持续开源。
- 本仓库代码遵循 **GNU GPL-3.0-only**（详见根目录 `LICENSE`）开源，修改再分发须遵守 GPL v3 相同条款并保留版权与许可证声明。
- 本项目仅提供播放器与开源代码，不预置、不提供、不担保任何影视资源版权；用户自行添加的接口、订阅与网盘内容请遵守当地法律法规及服务商条款。


---

## 联系我们

<table>
  <tr>
    <td align="center" width="34%"><b>影视界频道</b><br><sub>资源发布 · 接口源更新 · 用户交流</sub></td>
    <td align="center" width="33%"><b>影视界官网（主力站点）</b><br><sub>最新版本下载与发布公告</sub></td>
    <td align="center" width="33%"><b>备用站点</b><br><sub>主站访问异常时使用</sub></td>
  </tr>
  <tr>
    <td align="center"><a href="https://pd.qq.com/s/1sgooqme8"><b>点击加入频道 ↗</b></a><br><code>https://pd.qq.com/s/1sgooqme8</code></td>
    <td align="center"><a href="https://ooook.cn/"><b>https://ooook.cn/</b></a><br><sub>主力站点 · 点击直达</sub></td>
    <td align="center"><a href="https://okfm.cn/"><b>https://okfm.cn/</b></a><br><sub>备用站点 · 点击跳转</sub></td>
  </tr>
</table>

<p align="center">
  <sub>如果本项目对你有帮助，欢迎点亮右上角 ⭐ Star 支持影视界持续迭代。</sub>
</p>
