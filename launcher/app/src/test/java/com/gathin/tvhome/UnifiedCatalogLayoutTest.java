package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UnifiedCatalogLayoutTest {
    @Test public void blocksAppendWholeRowsAndKeepTheFinalPartialRowReachable() {
        assertEquals(24, UnifiedCatalogLayout.gridBlockEnd(0, 60));
        assertEquals(48, UnifiedCatalogLayout.gridBlockEnd(24, 60));
        assertEquals(60, UnifiedCatalogLayout.gridBlockEnd(48, 60));
        assertEquals(5, UnifiedCatalogLayout.gridBlockEnd(0, 5));
        assertEquals(24, UnifiedCatalogLayout.gridBlockEnd(24, 24));
        assertEquals(29, UnifiedCatalogLayout.below(23, 31));
        assertEquals(30, UnifiedCatalogLayout.below(29, 31));
        assertEquals(-1, UnifiedCatalogLayout.below(30, 31));
    }

    @Test public void sixPostersFitButSeventhDoesNotEnterViewport() {
        int usable = 960 - 52 - 21 - 12;
        int width = UnifiedCatalogLayout.posterWidthDp(960, 52, 21, 12, 7);
        assertTrue(6 * width + 5 * 7 <= usable);
        assertTrue(6 * width + 6 * 7 > usable);
        assertEquals(Math.round(width * 1.5f), UnifiedCatalogLayout.posterHeightDp(width));
    }

    @Test public void focusPosterHasSafeInsetsAndStillKeepsTwoToThreeRatio() {
        for (int screen : new int[]{320, 720, 960, 1280, 1920}) {
            int slotWidth = UnifiedCatalogLayout.posterWidthDp(screen, 52, 21, 12, 7);
            int slotHeight = UnifiedCatalogLayout.posterHeightDp(slotWidth);
            int posterWidth = UnifiedCatalogLayout.cardWidthDp(slotWidth);
            int posterHeight = UnifiedCatalogLayout.cardHeightDp(slotWidth);
            assertEquals(Math.round(posterWidth * 1.5f), posterHeight);
            assertTrue(posterWidth < slotWidth);
            assertTrue(posterHeight < slotHeight);
            assertTrue(UnifiedCatalogLayout.FOCUS_INSET_TOP_DP > posterHeight * .025f / 2);
            assertTrue(UnifiedCatalogLayout.focusBottomInsetDp(slotWidth)
                    > posterHeight * .025f / 2);
            assertEquals(slotHeight, UnifiedCatalogLayout.FOCUS_INSET_TOP_DP
                    + posterHeight + UnifiedCatalogLayout.focusBottomInsetDp(slotWidth));
        }
    }

    @Test public void sixColumnsWrapOnlyAfterSixItems() {
        assertEquals(0, UnifiedCatalogLayout.row(0));
        assertEquals(0, UnifiedCatalogLayout.row(5));
        assertEquals(1, UnifiedCatalogLayout.row(6));
        assertEquals(5, UnifiedCatalogLayout.column(5));
        assertEquals(0, UnifiedCatalogLayout.column(6));
        assertEquals(9, UnifiedCatalogLayout.row(59));
        assertEquals(5, UnifiedCatalogLayout.column(59));
    }

    @Test public void sixSixteenByNineAppBannersFitWithoutHorizontalScroll() {
        for (int screen : new int[]{320, 720, 960, 1280, 1920}) {
            int usable = screen - 52 - 21 - 12;
            int width = UnifiedCatalogLayout.appBannerWidthDp(screen, 52, 21, 12);
            int height = UnifiedCatalogLayout.appBannerHeightDp(width);
            int cellWidth = width + 2 * UnifiedCatalogLayout.APP_FOCUS_INSET_X_DP;
            assertTrue(6 * cellWidth <= usable);
            assertTrue(7 * cellWidth > usable);
            assertEquals(Math.round(width * 9f / 16f), height);
            float scale = UnifiedCatalogLayout.appFocusScale(width);
            assertTrue(scale > 1f && scale <= 1.045f);
            assertTrue((scale - 1f) * width / 2 < UnifiedCatalogLayout.APP_FOCUS_INSET_X_DP);
            assertTrue((scale - 1f) * height / 2 < UnifiedCatalogLayout.APP_FOCUS_INSET_TOP_DP);
            assertEquals(height
                    + UnifiedCatalogLayout.APP_FOCUS_INSET_TOP_DP
                    + UnifiedCatalogLayout.APP_FOCUS_INSET_BOTTOM_DP,
                    UnifiedCatalogLayout.appRowStrideDp(width));
        }
    }

    @Test public void compactHeroLeavesRoomForAnEntireShelfAtTvDensities() {
        // 720p @ tvdpi, 1080p @ xhdpi, 4K @ xxxhdpi share a 960x540dp viewport.
        for (int safeHeight : new int[]{486, 512, 692, 1052}) {
            int hero = UnifiedCatalogLayout.heroHeightDp(safeHeight, 1f);
            assertTrue(hero >= 224);
            assertTrue(hero < safeHeight / 2);
        }
        int width = UnifiedCatalogLayout.posterWidthDp(864, 52, 21, 12, 7);
        int hero = UnifiedCatalogLayout.heroHeightDp(486, 1f);
        assertTrue(hero + UnifiedCatalogLayout.posterHeightDp(width) + 64 <= 486);
        assertTrue(UnifiedCatalogLayout.heroHeightDp(512, 1.3f) > hero);
    }

    @Test public void backdropLeavesSpaceForCopyAndPreservesAtLeastThreeQuartersOfTheScene() {
        for (int width : new int[]{580, 816, 1060, 1660}) {
            int height = 224;
            int art = UnifiedCatalogLayout.heroArtWidthDp(width, height);
            assertTrue(art <= Math.round(.64f * width));
            assertTrue(height / (art * 9f / 16f) >= .75f);
        }
    }

    @Test public void incompleteLastGridRowIsReachableFromEveryColumn() {
        for (int count = 7; count < 36; count++) {
            for (int index = 0; index < count; index++) {
                int next = UnifiedCatalogLayout.below(index, count);
                if (UnifiedCatalogLayout.row(index) < UnifiedCatalogLayout.row(count - 1)) {
                    assertTrue(next > index);
                    assertTrue(next < count);
                    assertEquals(UnifiedCatalogLayout.row(index) + 1, UnifiedCatalogLayout.row(next));
                } else assertEquals(-1, next);
            }
        }
    }

    @Test public void threeDoubleColumnCategoriesFitIncludingAllMargins() {
        for (int usable : new int[]{540, 640, 760, 800, 1000, 1600}) {
            int group = UnifiedCatalogLayout.categoryWidthDp(usable, 7);
            int slot = UnifiedCatalogLayout.categorySlotWidthDp(group, 7);
            int cell = UnifiedCatalogLayout.cardWidthDp(slot)
                    + 2 * UnifiedCatalogLayout.FOCUS_INSET_X_DP + 7;
            assertTrue(2 * cell + 10 <= group);
            assertTrue(3 * group + 2 * 7 + 6 <= usable);
            for (float density : new float[]{1f, 1.33125f, 1.5f, 2f, 3f, 4f}) {
                int actualPixels = 3 * Math.round(group * density) + 2 * Math.round(7 * density);
                assertTrue(actualPixels <= Math.floor(usable * density));
            }
            assertTrue(UnifiedCatalogLayout.cardHeightDp(slot)
                    > UnifiedCatalogLayout.cardWidthDp(slot));
        }
    }

    @Test public void geometryRemainsPositiveOnNarrowScreens() {
        int poster = UnifiedCatalogLayout.posterWidthDp(320, 52, 21, 12, 7);
        assertTrue(poster > 0);
        assertTrue(UnifiedCatalogLayout.posterHeightDp(poster) > poster);
    }
}
