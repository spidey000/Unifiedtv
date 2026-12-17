package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Visual primitives for the streaming interface. No framework button insets or focus animations. */
final class StreamUi {
    static final int WHITE = 0xFFF7F7F8;
    static final int DIM = 0xFFC0C6DB;
    static final int DEFAULT_ACCENT = AmbientPalette.DEFAULT_ACCENT;
    static final int RATING = 0xFFF4C66F;
    private static final int HAIRLINE = 0x29FFFFFF;
    static final long FOCUS_ANIM_MS = 180;
    static final int SAFE_HORIZONTAL_DP = 40;
    static final int SAFE_VERTICAL_DP = 27;
    static final int RAIL_DP = 52;
    static final long ART_ANIM_MS = 190;
    private static final String ACCENT_KEY = "accent_color";
    private static final int[] FOCUS = {android.R.attr.state_focused};
    private static final int[] SELECTED = {android.R.attr.state_selected};
    private static final int[] DEFAULT = {};

    // A palette contains only colors. Reuse it across cards without retaining activities.
    private static AmbientPalette current = new AmbientPalette(DEFAULT_ACCENT);

    private StreamUi() {}

    static AmbientPalette palette(Context context) {
        int value = accent(context);
        if (value != current.accent) current = new AmbientPalette(value);
        return current;
    }

    /** Honor the system-wide animator duration scale, including animations disabled. */
    static boolean motionEnabled() { return ValueAnimator.areAnimatorsEnabled(); }

    static int accent(Context context) {
        return UnifiedCatalogPrefs.prefs(context).getInt(ACCENT_KEY, DEFAULT_ACCENT);
    }

    static void saveAccent(Context context, int color) {
        UnifiedCatalogPrefs.prefs(context).edit().putInt(ACCENT_KEY, color).apply();
    }

    static int visibleAccent(Context context) { return palette(context).marker; }

    static int readableAccent(Context context) { return palette(context).text; }

    private static GradientDrawable glass(Context c, int fill, int stroke) {
        GradientDrawable d = shape(c, fill, 10, Color.TRANSPARENT);
        if (stroke != Color.TRANSPARENT) d.setStroke(Math.max(1, dp(c, 1)), stroke);
        return d;
    }

    static GradientDrawable panel(Context c) {
        return glass(c, AmbientPalette.alpha(palette(c).panel, 249), HAIRLINE);
    }

    static GradientDrawable rail(Context c) {
        AmbientPalette colors = palette(c);
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{AmbientPalette.alpha(colors.rail, 249),
                        AmbientPalette.mix(colors.rail, colors.secondary, .064f)});
        d.setCornerRadius(dp(c, 6));
        d.setStroke(1, 0x15FFFFFF);
        return d;
    }

    static int dp(Context context, int value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    static LinearLayout column(Context c) {
        LinearLayout column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    static TextView text(Context c, String text, int size, int color, boolean bold) {
        TextView view = new TextView(c);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    static TextView heading(Context c, String title) {
        TextView heading = text(c, title, 35, WHITE, true);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setLetterSpacing(-.025f);
        return heading;
    }

    static GradientDrawable shape(Context c, int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radius));
        if (stroke != Color.TRANSPARENT) d.setStroke(dp(c, 2), stroke);
        return d;
    }

    static StateListDrawable cardFrame(Context c) {
        StateListDrawable frame = new StateListDrawable();
        frame.addState(FOCUS, shape(c, Color.TRANSPARENT, 10, Color.WHITE));
        frame.addState(DEFAULT, glass(c, Color.TRANSPARENT, HAIRLINE));
        return frame;
    }

    static StateListDrawable buttonBackground(Context c, boolean primary, boolean bare) {
        AmbientPalette colors = palette(c);
        StateListDrawable drawable = new StateListDrawable();
        drawable.addState(new int[]{-android.R.attr.state_enabled},
                glass(c, AmbientPalette.alpha(colors.panel, 140), Color.TRANSPARENT));
        drawable.addState(FOCUS, glass(c, colors.focused, WHITE));
        drawable.addState(new int[]{android.R.attr.state_activated},
                glass(c, colors.selected, colors.text));
        drawable.addState(SELECTED, glass(c, colors.selected, colors.text));
        drawable.addState(DEFAULT, primary ? glass(c, colors.selected, HAIRLINE)
                : bare ? glass(c, Color.TRANSPARENT, Color.TRANSPARENT)
                : glass(c, AmbientPalette.alpha(colors.button, 232), HAIRLINE));
        return drawable;
    }

    /** The selected section keeps the accent while a white outline identifies DPAD focus. */
    static void navigation(TextView control) {
        Context c = control.getContext();
        AmbientPalette palette = palette(c);
        StateListDrawable surfaces = new StateListDrawable();
        surfaces.addState(FOCUS, glass(c, palette.focused, WHITE));
        surfaces.addState(SELECTED, shape(c, palette.selected, 9, Color.TRANSPARENT));
        surfaces.addState(DEFAULT, shape(c, Color.TRANSPARENT, 9, Color.TRANSPARENT));
        int left = control.getPaddingLeft(), top = control.getPaddingTop();
        int right = control.getPaddingRight(), bottom = control.getPaddingBottom();
        control.setBackground(surfaces);
        control.setPadding(left, top, right, bottom);
        ColorStateList colors = new ColorStateList(
                new int[][]{FOCUS, SELECTED, DEFAULT},
                new int[]{WHITE, palette.text, DIM});
        control.setTextColor(colors);
        control.setCompoundDrawableTintList(colors);
    }

    static void heroPrimary(TextView control) {
        heroAction(control, true);
    }

    /** White identifies the action that will receive OK. */
    static void heroAction(TextView control, boolean primary) {
        Context c = control.getContext();
        StateListDrawable surface = new StateListDrawable();
        AmbientPalette palette = palette(c);
        surface.addState(FOCUS, glass(c, Color.WHITE, palette.glow));
        surface.addState(DEFAULT, glass(c, primary ? palette.selected
                : AmbientPalette.alpha(palette.button, 227), HAIRLINE));
        control.setBackground(surface);
        ColorStateList colors = new ColorStateList(new int[][]{FOCUS, DEFAULT},
                new int[]{0xFF151519, WHITE});
        control.setTextColor(colors);
        control.setCompoundDrawableTintList(colors);
        control.setOnFocusChangeListener((view, focused) -> zoom(view, focused, 1.035f, 0));
    }

    static void zoom(View view, boolean focused, float scale, int elevation) {
        view.animate().cancel();
        float z = focused ? elevation : 0;
        if (motionEnabled()) {
            float target = focused ? scale : 1f;
            view.animate().scaleX(target).scaleY(target).translationZ(z)
                    .setDuration(FOCUS_ANIM_MS).start();
        } else {
            view.setScaleX(1f);
            view.setScaleY(1f);
            view.setTranslationZ(z);
        }
    }

    static void background(View view, boolean primary, boolean bare) {
        int left = view.getPaddingLeft(), top = view.getPaddingTop();
        int right = view.getPaddingRight(), bottom = view.getPaddingBottom();
        view.setBackground(buttonBackground(view.getContext(), primary, bare));
        view.setPadding(left, top, right, bottom);
    }

    static void icon(TextView view, int resource) {
        if (resource == 0) return;
        Context c = view.getContext();
        Drawable icon = c.getDrawable(resource).mutate();
        icon.setTint(WHITE);
        int size = dp(c, 19);
        icon.setBounds(0, 0, size, size);
        view.setCompoundDrawablesRelative(icon, null, null, null);
        view.setCompoundDrawablePadding(dp(c, 8));
    }

    static TextView control(Context c, String title, boolean primary, View.OnClickListener click) {
        return control(c, title, 0, primary, click);
    }

    static TextView control(Context c, String title, int resource, boolean primary, View.OnClickListener click) {
        TextView button = new TextView(c) {
            @Override public CharSequence getAccessibilityClassName() { return "android.widget.Button"; }
        };
        button.setId(View.generateViewId());
        button.setText(title);
        button.setTextSize(15);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled}, DEFAULT}, new int[]{DIM, WHITE}));
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setMinHeight(dp(c, 44));
        button.setPadding(dp(c, 14), dp(c, 4), dp(c, 14), dp(c, 4));
        background(button, primary, false);
        icon(button, resource);
        button.setFocusable(true);
        button.setOnClickListener(click);
        return button;
    }

    /**
     * Native TV switch with a 44dp pill and end-aligned thumb. Keep the OS switch
     * semantics so OK/DPAD, TalkBack and checked-state persistence still work.
     */
    static Switch toggle(Context c, String title, boolean value) {
        Switch control = new Switch(c);
        control.setText(title);
        control.setTextSize(15);
        control.setTextColor(WHITE);
        control.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        control.setShowText(false);
        control.setSwitchMinWidth(dp(c, 45));
        control.setSwitchPadding(dp(c, 12));
        control.setSplitTrack(false);
        // The framework track is translucent on older TVs, even with an opaque tint.
        GradientDrawable track = shape(c, WHITE, 12, Color.TRANSPARENT);
        track.setSize(dp(c, 45), dp(c, 24));
        control.setTrackDrawable(track);
        GradientDrawable thumb = shape(c, WHITE, 12, Color.TRANSPARENT);
        thumb.setSize(dp(c, 24), dp(c, 24));
        // A transparent stroke insets the fill without changing Switch optical bounds.
        thumb.setStroke(dp(c, 6), Color.TRANSPARENT);
        control.setThumbDrawable(thumb);
        AmbientPalette colors = palette(c);
        control.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, DEFAULT}, new int[]{colors.onMarker, WHITE}));
        control.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, DEFAULT},
                new int[]{colors.marker, 0xFF525C7A}));
        control.setChecked(value);
        control.setMinHeight(dp(c, 48));
        control.setGravity(Gravity.CENTER_VERTICAL);
        control.setPadding(dp(c, 14), dp(c, 6), dp(c, 14), dp(c, 6));
        background(control, false, true);
        control.setFocusable(true);
        return control;
    }

    static void field(EditText input) {
        Context c = input.getContext();
        input.setTextColor(WHITE);
        input.setHintTextColor(DIM);
        AmbientPalette colors = palette(c);
        input.setHighlightColor(AmbientPalette.alpha(colors.marker, 100));
        if (android.os.Build.VERSION.SDK_INT >= 29 && input.getTextCursorDrawable() != null) {
            Drawable cursor = input.getTextCursorDrawable().mutate();
            cursor.setTint(colors.text);
            input.setTextCursorDrawable(cursor);
        }
        StateListDrawable surfaces = new StateListDrawable();
        surfaces.addState(FOCUS, glass(c, colors.focused, WHITE));
        surfaces.addState(DEFAULT, glass(c, colors.button, HAIRLINE));
        input.setBackground(surfaces);
        input.setPadding(dp(c, 15), dp(c, 10), dp(c, 15), dp(c, 10));
    }

    static AlertDialog.Builder dialog(Context c) {
        return new AlertDialog.Builder(c, R.style.Theme_UnifiedDialog) {
            @Override public AlertDialog create() {
                AlertDialog dialog = super.create();
                dialog.setOnShowListener(ignored -> {
                    dialog.getWindow().setBackgroundDrawable(panel(c));
                    if (dialog.getListView() != null) {
                        AmbientPalette colors = palette(c);
                        dialog.getListView().setSelector(glass(c, colors.focused, WHITE));
                        dialog.getListView().setDrawSelectorOnTop(false);
                    }
                    for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE,
                            AlertDialog.BUTTON_NEUTRAL}) {
                        Button button = dialog.getButton(which);
                        if (button == null) continue;
                        if (which == AlertDialog.BUTTON_POSITIVE) {
                            heroPrimary(button);
                        } else {
                            background(button, false, true);
                            button.setTextColor(WHITE);
                        }
                        button.setMinHeight(dp(c, 40));
                        button.setAllCaps(false);
                    }
                });
                return dialog;
            }
        };
    }
}
