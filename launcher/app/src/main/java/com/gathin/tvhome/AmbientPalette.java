package com.gathin.tvhome;

/** Colors shared by the TV surfaces and the local pairing page. All inputs are opaque RGB. */
final class AmbientPalette {
    static final int DEFAULT_ACCENT = 0xFFE3293F;

    final int accent;
    final int marker;
    final int text;
    final int onMarker;
    final int glow;
    final int secondary;
    final int ambient;
    final int backdrop;
    final int panel;
    final int rail;
    final int selected;
    final int focused;
    final int button;

    AmbientPalette(int accent) {
        this.accent = accent;
        // The default combines the red UnifiedTV mark with cyan and violet lighting.
        // A custom color drives the lighting too, including for very dark swatches.
        boolean original = accent == DEFAULT_ACCENT;
        double lightness = luminance(accent);
        marker = lightness < .15 ? mix(accent, 0xFFFFFFFF, .48f) : accent;
        text = mix(accent, 0xFFFFFFFF, lightness < .15 ? .68f : .60f);
        onMarker = luminance(marker) > .27 ? 0xFF060B22 : 0xFFFFFFFF;
        glow = original ? 0xFF31DFFF : mix(marker, 0xFFFFFFFF, .21f);
        secondary = original ? 0xFF933CFF : mix(marker, 0xFF7555FC, .42f);
        ambient = original ? 0xFF0968FF : mix(glow, secondary, .25f);
        backdrop = original ? 0xFF060B22 : mix(0xFF05091A, accent, .048f);
        panel = mix(0xFF121831, secondary, .045f);
        rail = mix(0xFF0C132E, secondary, .042f);
        selected = mix(0xFF202047, original ? 0xFFBD5DAD : marker, .18f);
        focused = mix(0xFF293356, glow, .16f);
        button = mix(0xFF181F3A, secondary, .055f);
    }

    // Relative luminance in linear sRGB, evaluated once per theme change.
    private static double channel(int value) {
        double c = (value & 255) / 255.0;
        return c <= .04045 ? c / 12.92 : Math.pow((c + .055) / 1.055, 2.4);
    }

    static double luminance(int color) {
        return .2126 * channel(color >> 16) + .7152 * channel(color >> 8) + .0722 * channel(color);
    }

    static String hex(int color) {
        return String.format(java.util.Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    static Integer parseHex(String input) {
        String value = input.trim();
        if (!value.matches("#?[0-9a-fA-F]{6}")) return null;
        return 0xFF000000 | Integer.parseInt(value.substring(value.length() - 6), 16);
    }

    static int mix(int from, int to, float weight) {
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (from >> shift) & 255;
            int b = (to >> shift) & 255;
            result |= Math.round(a + (b - a) * weight) << shift;
        }
        return result;
    }

    static int alpha(int color, int alpha) {
        return (alpha << 24) | (color & 0xFFFFFF);
    }
}
