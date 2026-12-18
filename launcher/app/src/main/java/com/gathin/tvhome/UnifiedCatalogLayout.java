package com.gathin.tvhome;

/** Geometry shared by horizontally scrolling shelves and the full Watch Next grid. */
final class UnifiedCatalogLayout {
    static final int COLUMNS = 6;
    static final int GRID_ROW_GAP_DP = 12;
    private static final int GRID_BLOCK_ROWS = 4;

    static int gridBlockEnd(int loaded, int count) {
        return loaded + Math.min(GRID_BLOCK_ROWS * COLUMNS, count - loaded);
    }

    /** Separate landscape app banners from 2:3 content posters. */
    static final int APP_FOCUS_INSET_X_DP = 5;
    static final int APP_FOCUS_INSET_TOP_DP = 7;
    static final int APP_FOCUS_INSET_BOTTOM_DP = 9;

    /** Exactly six 16:9 app banners per row, reserving a focus-safe margin. */
    static int appBannerWidthDp(int screenDp, int railDp, int startDp, int endDp) {
        int usable = Math.max(1, screenDp - railDp - startDp - endDp);
        int spacing = COLUMNS * 2 * APP_FOCUS_INSET_X_DP;
        return Math.max(1, (usable - spacing) / COLUMNS);
    }

    static int appBannerHeightDp(int widthDp) {
        return Math.max(1, Math.round(widthDp * 9f / 16f));
    }

    static float appFocusScale(int widthDp) {
        // Keep a pixel-rounding reserve even on TVs configured for an unusually large viewport.
        return Math.min(1.045f, 1f + 2f * (APP_FOCUS_INSET_X_DP - 1) / Math.max(1, widthDp));
    }

    static int appRowStrideDp(int widthDp) {
        return appBannerHeightDp(widthDp) + APP_FOCUS_INSET_TOP_DP
                + APP_FOCUS_INSET_BOTTOM_DP;
    }

    /** Width of a 2:3 poster; a seventh tile must not enter the visible shelf. */
    static int posterWidthDp(int screenDp, int railDp, int startDp, int endDp, int gapDp) {
        int usable = Math.max(1, screenDp - railDp - startDp - endDp);
        return Math.max(1, (usable - (COLUMNS - 1) * gapDp) / COLUMNS);
    }

    static int posterHeightDp(int posterWidthDp) {
        return Math.max(1, Math.round(posterWidthDp * 1.5f));
    }

    /** Reserve this fraction of the cell for the focus outline and 2.5% zoom. */
    static final int FOCUS_INSET_X_DP = 6;
    static final int FOCUS_INSET_TOP_DP = 9;

    /** Each carousel/grid cell remains fixed; its actual 2:3 poster sits inside it. */
    static int cardWidthDp(int slotWidthDp) {
        return Math.max(1, slotWidthDp - 2 * FOCUS_INSET_X_DP);
    }

    static int cardHeightDp(int slotWidthDp) {
        return posterHeightDp(cardWidthDp(slotWidthDp));
    }

    /** Bottom breathing space is derived to keep the overall cell height constant. */
    static int focusBottomInsetDp(int slotWidthDp) {
        return Math.max(0, posterHeightDp(slotWidthDp)
                - cardHeightDp(slotWidthDp) - FOCUS_INSET_TOP_DP);
    }

    /** Three double-column groups include outer gaps and a density-rounding reserve. */
    static int categoryWidthDp(int usableDp, int gapDp) {
        return Math.max(1, (usableDp - 2 * gapDp - 6) / 3);
    }

    static int categorySlotWidthDp(int groupWidthDp, int gapDp) {
        return Math.max(1, (groupWidthDp - 10) / 2 - gapDp);
    }

    static int row(int index) { return index / COLUMNS; }
    static int column(int index) { return index % COLUMNS; }

    /** 44% of the safe viewport, with enough room for two title lines and actions. */
    static int heroHeightDp(int safeHeightDp, float fontScale) {
        int copyHeight = Math.round(200 * Math.max(1f, fontScale)) + 24;
        return Math.max(copyHeight, Math.round(safeHeightDp * .44f));
    }

    /** Reserve the copy column and limit vertical cropping of wide cinematic backdrops. */
    static int heroArtWidthDp(int panelWidth, int height) {
        return Math.max(1, Math.round(Math.min(panelWidth * .64f, height * 2.35f)));
    }

    /** Last incomplete grid row remains reachable from every column above it. */
    static int below(int index, int count) {
        int nextRow = (row(index) + 1) * COLUMNS;
        return nextRow < count ? Math.min(index + COLUMNS, count - 1) : -1;
    }

    private UnifiedCatalogLayout() {}
}
