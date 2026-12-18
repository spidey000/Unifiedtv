package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import static com.gathin.tvhome.AmbientPalette.alpha;

/** A stationary backdrop and one light behind the focused control, outside scrolling clips. */
final class AmbientScreen extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {
    private final AmbientPalette palette;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Shader ambient, secondary;
    private final Path ribbon = new Path();
    private final Halo halo;
    private Shader ribbonLight;

    static AmbientScreen wrap(View content) {
        AmbientScreen screen = new AmbientScreen(content.getContext());
        screen.addView(content, new LayoutParams(-1, -1));
        return screen;
    }

    private AmbientScreen(Context context) {
        super(context);
        palette = StreamUi.palette(context);
        ambient = glow(palette.ambient);
        secondary = glow(palette.secondary);
        setWillNotDraw(false);
        halo = new Halo(context, glow(palette.glow), secondary);
        addView(halo, new LayoutParams(-1, -1));
    }

    private static Shader glow(int color) {
        return new RadialGradient(0, 0, 1,
                new int[]{color, alpha(color, 108), alpha(color, 0)},
                new float[]{0f, .43f, 1f}, Shader.TileMode.CLAMP);
    }

    private static void light(Canvas canvas, Paint paint, Shader shader, int opacity,
                              float x, float y, float rx, float ry) {
        int saved = canvas.save();
        canvas.translate(x, y);
        canvas.scale(rx, ry);
        paint.setShader(shader);
        paint.setAlpha(opacity);
        canvas.drawCircle(0, 0, 1, paint);
        canvas.restoreToCount(saved);
    }

    @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
        ribbon.reset();
        ribbon.moveTo(.16f * w, .86f * h);
        ribbon.cubicTo(.50f * w, .84f * h, .40f * w, .82f * h, .62f * w, .68f * h);
        ribbon.cubicTo(.76f * w, .59f * h, .82f * w, .50f * h, .94f * w, .30f * h);
        ribbon.cubicTo(.74f * w, .61f * h, .60f * w, .57f * h, .48f * w, .72f * h);
        ribbon.cubicTo(.40f * w, .79f * h, .24f * w, .83f * h, .16f * w, .86f * h);
        ribbon.close();
        ribbonLight = new LinearGradient(.2f * w, 0, .88f * w, 0,
                new int[]{alpha(palette.ambient, 0), alpha(palette.ambient, 17),
                        alpha(palette.secondary, 11), alpha(palette.secondary, 0)},
                null, Shader.TileMode.CLAMP);
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        canvas.drawColor(palette.backdrop);
        light(canvas, paint, ambient, 33, w * .68f, h * .33f, w * .59f, h * .65f);
        light(canvas, paint, secondary, 26, w * .86f, h * .23f, w * .26f, h * .33f);
        light(canvas, paint, secondary, 18, w * .25f, h * .96f, w * .6f, h * .48f);
        int saved = canvas.save();
        canvas.rotate(-18, .55f * w, .73f * h);
        light(canvas, paint, ambient, 76, .44f * w, .735f * h, w * .22f, h * .10f);
        light(canvas, paint, secondary, 62, .68f * w, .705f * h, w * .24f, h * .13f);
        canvas.restoreToCount(saved);
        paint.setShader(ribbonLight);
        paint.setAlpha(255);
        canvas.drawPath(ribbon, paint);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this);
        halo.clear();
        super.onDetachedFromWindow();
    }

    /** Read actual positions after layout, including DPAD scroll, focus zoom and rail expansion. */
    @Override public boolean onPreDraw() {
        halo.follow(findFocus());
        return true;
    }

    private static final class Halo extends View {
        private final Shader core, edge;
        private final Paint paint = new Paint(Paint.DITHER_FLAG);
        private final int[] location = new int[2];
        private final Rect bounds = new Rect();
        private final ValueAnimator fade = ValueAnimator.ofFloat(.55f, 1f);
        private View target;
        private float intensity = 1f;

        Halo(Context context, Shader core, Shader edge) {
            super(context);
            this.core = core;
            this.edge = edge;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            fade.setDuration(StreamUi.FOCUS_ANIM_MS);
            fade.addUpdateListener(animation -> {
                intensity = (float) animation.getAnimatedValue();
                invalidate();
            });
        }

        void clear() {
            fade.cancel();
            target = null;
            bounds.setEmpty();
            invalidate();
        }

        void follow(View view) {
            if (view == null || !view.isShown() || view.getWidth() == 0) {
                if (target != null) clear();
                return;
            }
            view.getLocationInWindow(location);
            int x = location[0], y = location[1];
            getLocationInWindow(location);
            x -= location[0];
            y -= location[1];
            int w = Math.round(view.getWidth() * view.getScaleX());
            int h = Math.round(view.getHeight() * view.getScaleY());
            if (view.getParent() instanceof NavigationRail) {
                NavigationRail rail = (NavigationRail) view.getParent();
                w = Math.min(w, rail.visibleWidth() - view.getLeft());
            }
            if (view != target) {
                target = view;
                fade.cancel();
                intensity = 1f;
                if (StreamUi.motionEnabled()) fade.start();
            } else if (bounds.left == x && bounds.top == y && bounds.width() == w
                    && bounds.height() == h) return;
            bounds.set(x, y, x + w, y + h);
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            if (bounds.isEmpty()) return;
            float x = bounds.exactCenterX(), y = bounds.exactCenterY();
            float w = bounds.width(), h = bounds.height();
            float gain = target instanceof FrameLayout ? intensity : .29f * intensity;
            float spread = Math.min(w * .5f, h);
            light(canvas, paint, edge, (int) (152 * gain), x, y,
                    w * .5f + spread * 1.6f, h * .5f + spread * 1.85f);
            light(canvas, paint, core, (int) (212 * gain), x - .07f * w, bounds.top,
                    w * .63f, spread * .49f);
            light(canvas, paint, core, (int) (198 * gain), x, bounds.bottom,
                    w * .62f, spread * .5f);
        }
    }
}
