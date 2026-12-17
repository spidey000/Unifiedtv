package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AmbientPaletteTest {
    @Test public void defaultAppearanceKeepsTheRedMarkAndBlueVioletLighting() {
        AmbientPalette colors = new AmbientPalette(AmbientPalette.DEFAULT_ACCENT);
        assertEquals(0xFFE3293F, colors.marker);
        assertEquals(0xFF060B22, colors.backdrop);
        assertEquals(0xFF31DFFF, colors.glow);
        assertEquals(0xFF933CFF, colors.secondary);
    }

    @Test public void aCustomAccentChangesTheWholePalette() {
        AmbientPalette base = new AmbientPalette(AmbientPalette.DEFAULT_ACCENT);
        AmbientPalette green = new AmbientPalette(0xFF26BC91);
        assertEquals(0xFF26BC91, green.marker);
        assertNotEquals(base.backdrop, green.backdrop);
        assertNotEquals(base.ambient, green.ambient);
        assertNotEquals(base.glow, green.glow);
        assertNotEquals(base.secondary, green.secondary);
        assertNotEquals(base.rail, green.rail);
        assertNotEquals(base.panel, green.panel);
        assertNotEquals(base.selected, green.selected);
        assertNotEquals(base.focused, green.focused);
        assertNotEquals(base.button, green.button);
        assertNotEquals(base.text, green.text);
    }

    @Test public void evenBlackAndWhiteAccentsKeepFocusAndTextLegible() {
        // Sample 4096 RGB triplets including the endpoints and saturated primaries.
        for (int r = 0; r <= 255; r += 17) {
            for (int g = 0; g <= 255; g += 17) {
                for (int b = 0; b <= 255; b += 17) {
                    int accent = 0xFF000000 | (r << 16) | (g << 8) | b;
                    AmbientPalette colors = new AmbientPalette(accent);
                    assertEquals(accent, colors.accent);
                    assertTrue(contrast(colors.text, colors.selected) >= 4.5);
                    assertTrue(contrast(colors.text, colors.panel) >= 4.5);
                    assertTrue(contrast(0xFFF7F7F8, colors.focused) >= 4.5);
                    assertTrue(contrast(colors.marker, colors.rail) >= 3);
                    assertTrue(contrast(colors.marker, colors.onMarker) >= 3);
                }
            }
        }
    }

    @Test public void customColorPreviewAndSaveAcceptOnlySixHexDigits() {
        assertEquals(Integer.valueOf(0xFF00AF19), AmbientPalette.parseHex(" 00Af19 "));
        for (int color : new int[]{0xFF000000, 0xFFFFFFFF, 0xFFB70028}) {
            assertEquals(Integer.valueOf(color), AmbientPalette.parseHex(AmbientPalette.hex(color)));
        }
        for (String invalid : new String[]{"", "#", "#000", "12345", "#12 456", "GGFFFF", "##123456", "00000000"}) {
            assertNull(AmbientPalette.parseHex(invalid));
        }
    }

    @Test public void cssColorsAreOpaqueAndZeroPadded() {
        assertEquals("#000005", AmbientPalette.hex(0xFF000005));
        assertEquals("#ABCDEF", AmbientPalette.hex(0x0FABCDEF));
        assertEquals(0x7F12AB34, AmbientPalette.alpha(0xFF12AB34, 127));
    }

    private static double contrast(int a, int b) {
        double x = AmbientPalette.luminance(a), y = AmbientPalette.luminance(b);
        return (Math.max(x, y) + .05) / (Math.min(x, y) + .05);
    }
}
