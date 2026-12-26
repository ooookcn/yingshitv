package yysjtv.ooook.cn.hud;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * Persistent bottom slim progress indicator shown when main playback controls are hidden
 * (player-hud-spec.md §4.2: 2.5dp mobile/tablet, 3.0dp TV, zero per-frame allocations).
 */
public final class SlimProgressBar extends View {
    public static final long FADE_OUT_MS = 150L;
    public static final long REDUCED_FADE_MS = 120L;

    // 影音视界定制 1.1.7：未播放段全透明、已播放段蓝色、整体宽度缩小为原来的 2/3。
    private static final float WIDTH_SCALE = 2f / 3f;

    private final Paint trackPaint = new Paint();
    private final Paint progressPaint = new Paint();
    private float fraction = 0f;
    private boolean reducedMotion;
    private boolean shouldShow;

    public SlimProgressBar(Context context, boolean tv) {
        super(context);
        setTag("player-slim-progress");
        setFocusable(false);
        setClickable(false);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        trackPaint.setColor(Color.TRANSPARENT);
        trackPaint.setStyle(Paint.Style.FILL);
        progressPaint.setColor(0xff2e9dff);
        progressPaint.setStyle(Paint.Style.FILL);
        setVisibility(View.GONE);
        setAlpha(0f);
    }

    public static int preferredHeightPx(Context context, boolean tv) {
        float d =
                context != null && context.getResources() != null
                        ? context.getResources().getDisplayMetrics().density
                        : 1f;
        return Math.max(2, Math.round((tv ? 3.0f : 2.5f) * d));
    }

    public void setReducedMotion(boolean reducedMotion) {
        this.reducedMotion = reducedMotion;
    }

    public void setProgress(int positionMs, int durationMs) {
        if (durationMs <= 0) return;
        float next = Math.max(0f, Math.min(1f, positionMs / (float) durationMs));
        if (Math.abs(next - fraction) >= 0.0015f) {
            fraction = next;
            invalidate();
        }
    }

    public void setActiveVisible(boolean visible) {
        if (shouldShow == visible) return;
        shouldShow = visible;
        animate().cancel();
        long dur = reducedMotion ? REDUCED_FADE_MS : FADE_OUT_MS;
        if (visible) {
            setVisibility(View.VISIBLE);
            animate()
                    .alpha(1f)
                    .setDuration(dur)
                    .setInterpolator(new LinearInterpolator())
                    .withEndAction(null)
                    .start();
        } else {
            animate()
                    .alpha(0f)
                    .setDuration(dur)
                    .setInterpolator(new LinearInterpolator())
                    .withEndAction(
                            () -> {
                                if (!shouldShow) setVisibility(View.GONE);
                            })
                    .start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        animate().withEndAction(null).cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        // 宽度缩小到原来的 2/3，保持左对齐贴屏幕边缘。
        int barW = Math.round(w * WIDTH_SCALE);
        canvas.drawRect(0f, 0f, barW, h, trackPaint);
        float fillW = barW * fraction;
        if (fillW > 0f) {
            canvas.drawRect(0f, 0f, fillW, h, progressPaint);
        }
    }
}
