package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.StateSet;
import android.widget.ImageView;

import static com.gathin.tvhome.AmbientPalette.alpha;
import static com.gathin.tvhome.AmbientPalette.mix;

/** The glass and the colored fold sit behind the app's original, aspect-fitted artwork. */
final class AppBannerView extends ImageView {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Path fold = new Path();
    private final AmbientPalette palette;
    private int tint;
    private boolean focused;
    private Shader glass, reflection, highlight, rim;

    static AppBannerView create(Context context, String packageName, int wordmark) {
        AppBannerView view = new AppBannerView(context);
        view.tint = view.appTint(packageName, wordmark);
        return view;
    }

    private AppBannerView(Context context) {
        super(context);
        palette = StreamUi.palette(context);
        setScaleType(ScaleType.FIT_CENTER);
        setDuplicateParentStateEnabled(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private int appTint(String name, int wordmark) {
        if (wordmark == R.drawable.uic_provider_netflix
                || wordmark == R.drawable.uic_provider_youtube) return 0xFFFF363C;
        if (wordmark == R.drawable.uic_provider_prime) return 0xFF0099FF;
        if (wordmark == R.drawable.uic_provider_disney) return 0xFF08CAE7;
        if (wordmark == R.drawable.uic_provider_hulu) return 0xFF00D990;
        if (wordmark == R.drawable.uic_provider_crunchyroll) return 0xFFFF7021;
        if (wordmark == R.drawable.uic_provider_movistar) return 0xFF00CDDB;
        if (wordmark == R.drawable.uic_provider_hbomax) return 0xFFA53CFF;
        switch (name) {
            case "com.spotify.tv.android": case "com.spotify.music": return 0xFF00D990;
            case "org.xbmc.kodi": return 0xFF008FFF;
            case "com.android.vending": return 0xFF00CDDB;
            case "org.videolan.vlc": return 0xFFFF5F21;
            case "com.stremio.one": case "com.stremio.two":
            case "tv.twitch.android.app": case "tv.twitch.android.viewer":
            case "com.plexapp.android": case "tv.plex": return 0xFFA53CFF;
            case "com.android.tv.settings": case "com.android.settings": return 0xFF8293C2;
            default:
                // Keep unknown apps visually distinct without assigning them another brand.
                float weight = Math.floorMod(name.hashCode(), 17) / 16f;
                return mix(palette.glow, palette.secondary, weight);
        }
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        float w = width, h = height;
        glass = new LinearGradient(0, 0, w * .32f, h,
                new int[]{mix(palette.button, 0xFFFFFFFF, .13f), palette.button, palette.backdrop},
                null, Shader.TileMode.CLAMP);
        reflection = new RadialGradient(w, h, w * .72f, alpha(tint, 112), alpha(tint, 0),
                Shader.TileMode.CLAMP);
        highlight = new LinearGradient(w * .3f, h, w, h * .45f,
                alpha(tint, 0), alpha(tint, 75), Shader.TileMode.CLAMP);
        rim = new LinearGradient(0, 0, 0, h, new int[]{
                alpha(palette.glow, 80), alpha(palette.glow, 0),
                alpha(palette.glow, 0), alpha(palette.glow, 47)
        }, new float[]{0f, .29f, .79f, 1f}, Shader.TileMode.CLAMP);
        fold.reset();
        fold.moveTo(.28f * w, h);
        fold.cubicTo(.59f * w, .97f * h, .86f * w, .70f * h, w, .47f * h);
        fold.lineTo(w, h);
        fold.close();
    }

    @Override protected void drawableStateChanged() {
        super.drawableStateChanged();
        boolean active = StateSet.stateSetMatches(FOCUSED_STATE_SET, getDrawableState());
        if (active != focused) {
            focused = active;
            invalidate();
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        paint.setShader(glass);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setShader(reflection);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setShader(highlight);
        canvas.drawPath(fold, paint);
        if (focused) {
            paint.setShader(rim);
            canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        }
        super.onDraw(canvas);
    }
}
