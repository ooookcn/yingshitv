package yysjtv.ooook.cn;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.drawable.GradientDrawable;

/**
 * 影音视界定制聚焦样式：粉红液态玻璃填充 + 循环旋转的流光渐变边框。
 *
 * <p>聚焦态由 {@link FocusMotion} 统一驱动： {@link #setGlow(boolean)} 控制是否绘制流光边框，
 * {@link #setProgress(float)} 传入焦点强调进度用于淡入。光带复用 {@link MotionLoop} 单一 UI 帧时钟，
 * 仅在聚焦且可见且非减少动态时运行；失焦 / 分离 / cancel 时立即注销，零每帧堆分配。
 *
 * <p>继承 {@link GradientDrawable} 以便 FocusMotion 现有的 setColor / setStroke / setCornerRadius
 * 调用保持兼容，仅在 {@link #draw(Canvas)} 末尾叠加流光描边。
 */
final class YysjFocusDrawable extends GradientDrawable {
    /** 粉红液态玻璃聚焦填充：亮度足够低，白色文字始终清晰。 */
    static final int FOCUS_GLASS = 0xE8C2185B;

    /** 流光边框主色（粉红）。 */
    static final int FLOW_RGB = 0xFFFF4081;

    /** 透明磨砂玻璃填充：半透明白，透出背后画面（alpha 低，不会被白底替换逻辑命中）。 */
    static final int FROSTED_GLASS = 0x42F5F5F7;

    /** 磨砂玻璃上的粉色文字，保证清晰。 */
    static final int GLASS_TEXT = 0xFFFF5C9A;

    private static final int[] FLOW_COLORS = {
        0xFFFF2FA0, 0xFFB026FF, 0xFFFF6EC7, 0xFFFF2FA0, 0xFFFF2FA0
    };
    private static final float FLOW_DEG_PER_SEC = 120f;

    private final Paint flowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF flowRect = new RectF();
    private final Matrix flowMatrix = new Matrix();
    private SweepGradient flowGradient;
    private int cachedW = -1, cachedH = -1, cachedR = -1;

    private float progress;
    private float phase;
    private boolean glow;
    private boolean animate = true;
    private boolean running;

    private final MotionLoop.Step step =
            dt -> {
                if (!glow || !animate || getCallback() == null || !isVisible()) {
                    running = false;
                    return false;
                }
                phase = (phase + dt * FLOW_DEG_PER_SEC) % 360f;
                invalidateSelf();
                return true;
            };

    /** 创建一个自驱动的粉红液态玻璃 + 流光边框背景，供不走 FocusMotion 的控件复用。 */
    static YysjFocusDrawable glass(float radiusPx) {
        YysjFocusDrawable d = new YysjFocusDrawable();
        d.setCornerRadius(radiusPx);
        d.setColor(FOCUS_GLASS);
        d.setStroke(0, 0x00ffffff);
        d.setProgress(1f);
        d.glow = true;
        return d;
    }

    /** 创建一个自驱动的透明磨砂玻璃 + 流光边框背景（透出背后画面 + 粉色文字）。 */
    static YysjFocusDrawable frostedGlass(float radiusPx) {
        YysjFocusDrawable d = new YysjFocusDrawable();
        d.setCornerRadius(radiusPx);
        d.setColor(FROSTED_GLASS);
        d.setStroke(Math.max(1, Math.round(radiusPx * 0.08f)), 0x59ffffff);
        d.setProgress(1f);
        d.glow = true;
        return d;
    }

    /** 仅替换「白底」聚焦（近白色且足够不透明），保留各调用点刻意指定的彩色聚焦语义。 */
    static boolean shouldSubstituteFill(int active) {
        if (Color.alpha(active) < 200) return false;
        float light =
                Color.red(active) * .299f + Color.green(active) * .587f + Color.blue(active) * .114f;
        return light > 200f;
    }

    void setProgress(float p) {
        progress = p;
    }

    void setGlow(boolean on) {
        glow = on;
        if (on) {
            if (animate && !running && isVisible()) {
                running = true;
                MotionLoop.add(step);
            } else {
                invalidateSelf();
            }
        } else {
            running = false;
            MotionLoop.remove(step);
            invalidateSelf();
        }
    }

    void setAnimated(boolean on) {
        if (animate == on) return;
        animate = on;
        if (!on) {
            running = false;
            MotionLoop.remove(step);
            invalidateSelf();
        } else if (glow && !running && isVisible()) {
            running = true;
            MotionLoop.add(step);
        }
    }

    @Override
    public void draw(Canvas canvas) {
        if (glow && animate && !running && getCallback() != null && isVisible()) {
            running = true;
            MotionLoop.add(step);
        }
        super.draw(canvas);
        if (!glow || progress <= 0.01f) return;
        Rect b = getBounds();
        int w = b.width(), h = b.height();
        if (w <= 8 || h <= 8) return;
        int r = Math.round(getCornerRadius());
        if (w != cachedW || h != cachedH || r != cachedR || flowGradient == null) {
            cachedW = w;
            cachedH = h;
            cachedR = r;
            flowGradient = new SweepGradient(w / 2f, h / 2f, FLOW_COLORS, null);
            flowPaint.setShader(flowGradient);
        }
        float sw = Math.max(2f, Math.min(w, h) * 0.05f);
        flowPaint.setStyle(Paint.Style.STROKE);
        flowPaint.setStrokeWidth(sw);
        flowPaint.setAlpha(Math.round(255 * Math.min(1f, progress)));
        flowMatrix.setRotate(phase, cachedW / 2f, cachedH / 2f);
        flowGradient.setLocalMatrix(flowMatrix);
        float inset = sw / 2f + 1f;
        flowRect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
        float rr = Math.max(0f, Math.min(r - inset, Math.min(w, h) / 2f - inset));
        canvas.drawRoundRect(flowRect, rr, rr, flowPaint);
    }
}
