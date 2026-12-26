package yysjtv.ooook.cn;

import android.content.DialogInterface;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Collections;
import java.util.List;

/** 影音视界 TV：影视界频道二维码与内置接口源切换。 */
final class YysjChannelDialog {
    static final String CHANNEL_NAME = "影视界频道";
    static final String CHANNEL_ID = "ying89999";
    static final String SOURCE_URL =
            "https://www.gitlink.org.cn/attachments/entries/get_file?download_url="
                    + "https://www.gitlink.org.cn/api/cykj/cy/raw/api.json?ref=master";
    /** 影视界频道社区接口源（用户常用，标准 TVBox JSON 配置）。 */
    static final String COMMUNITY_SOURCE_URL = "http://150.158.52.248/tgyg/bbm.json";

    private YysjChannelDialog() {}

    /** 点击频道：展示横幅与二维码。 */
    static AppDialog show(MainActivity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return null;

        LinearLayout content = new LinearLayout(a);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(a.dp(18), a.dp(10), a.dp(18), a.dp(10));

        // 影音视界定制：二维码优先且完整显示；横幅移至二维码下方并缩小。
        ImageView qr = new ImageView(a);
        qr.setTag("yysj-channel-qr");
        qr.setContentDescription(CHANNEL_NAME + "二维码");
        qr.setImageResource(R.drawable.yysj_channel_qr);
        qr.setScaleType(ImageView.ScaleType.FIT_CENTER);
        qr.setAdjustViewBounds(true);
        LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(a.dp(220), a.dp(220));
        qrLp.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(qr, qrLp);

        TextView title = a.text(CHANNEL_NAME + " · " + CHANNEL_ID, 18f, MainActivity.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, a.dp(8), 0, 0);
        content.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = a.text("使用手机扫码关注影视界频道，或在遥控器上长按本条目切换接口源。", 13f, 0xb8cbd5e1);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, a.dp(4), 0, 0);
        content.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        ImageView banner = new ImageView(a);
        banner.setTag("yysj-channel-banner");
        banner.setContentDescription(CHANNEL_NAME);
        banner.setImageResource(R.drawable.yysj_channel_banner);
        banner.setScaleType(ImageView.ScaleType.FIT_CENTER);
        banner.setAdjustViewBounds(true);
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(a.dp(200), a.dp(44));
        bannerLp.gravity = Gravity.CENTER_HORIZONTAL;
        bannerLp.topMargin = a.dp(8);
        content.addView(banner, bannerLp);

        AppDialog dialog =
                new AppDialog.Builder(a)
                        .setTitle(CHANNEL_NAME)
                        .setWide(true)
                        .setView(content)
                        .setNeutralButton("选择接口源", (d, w) -> showSourcePicker(a))
                        .setPositiveButton("关闭", null)
                        .setDefaultFocusButton(DialogInterface.BUTTON_POSITIVE)
                        .create();
        dialog.show();
        return dialog;
    }

    /** 长按频道：选择内置接口源或粘贴自定义接口源地址。 */
    static AppDialog showSourcePicker(MainActivity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return null;
        final String[] labels = {
            "影视界频道官方接口源（推荐）",
            "影视界频道社区接口源（bbm）",
            "自定义接口源地址（粘贴任意 TVBox JSON 地址）"
        };
        return new AppDialog.Builder(a)
                .setTitle(CHANNEL_NAME + " · 接口源选择")
                .setMessage("选择后会自动导入并启用该订阅源，原有配置与观看记录会保留。")
                .setItems(
                        labels,
                        (d, which) -> {
                            d.dismiss();
                            if (which == 0) importSource(a, SOURCE_URL);
                            else if (which == 1) importSource(a, COMMUNITY_SOURCE_URL);
                            else a.addressImportDialog();
                        })
                .setNegativeButton("取消", null)
                .show();
    }

    private static void importSource(final MainActivity a, final String url) {
        final List<SubscriptionManager.ImportSpec> specs =
                Collections.singletonList(new SubscriptionManager.ImportSpec(CHANNEL_NAME, url));
        a.toast("正在导入影视界频道接口源…");
        a.worker.execute(
                () -> {
                    try {
                        final SubscriptionManager.MergedResult merged =
                                SourceController.fetchAndMergeImportSpecs(a, specs, false);
                        a.ui.post(
                                () -> {
                                    if (a.isFinishing()) return;
                                    try {
                                        SourceController.saveConfig(a, merged.config, merged.origin);
                                        a.toast(
                                                "已导入影视界频道接口源（"
                                                        + merged.sourceCount
                                                        + " 个来源）");
                                        a.refresh();
                                    } catch (Exception e) {
                                        a.notice("接口源保存失败：" + e.getMessage());
                                    }
                                });
                    } catch (Exception e) {
                        a.ui.post(
                                () -> a.notice("接口源导入失败：" + e.getMessage()));
                    }
                });
    }
}
