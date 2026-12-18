package com.marrybye.mbui.ui;

/**
 * Dumb geometry for the configuration screen: top and bottom bars, two content
 * panels, and the action row. No state and no drawing.
 */
public final class UiConfigLayout {

    public final int margin;
    public final int contentTop;
    public final int contentBottom;
    public final int leftX;
    public final int leftY;
    public final int leftWidth;
    public final int leftHeight;
    public final int rightX;
    public final int rightY;
    public final int rightWidth;
    public final int rightHeight;
    public final int breadcrumbY;
    public final int buttonY;

    private UiConfigLayout(int width, int height) {
        margin = UiTheme.MARGIN;
        breadcrumbY = UiTheme.BREADCRUMB_Y;
        contentTop = UiTheme.TOP_BAR + 8;
        contentBottom = height - UiTheme.BOTTOM_BAR - 8;

        leftX = margin;
        leftY = contentTop;
        leftWidth = Math.min(UiTheme.LEFT_PANEL_WIDTH, Math.max(110, (width - margin * 2 - UiTheme.PANEL_GAP) / 3));
        leftHeight = Math.max(0, contentBottom - contentTop);

        rightX = leftX + leftWidth + UiTheme.PANEL_GAP;
        rightY = contentTop;
        rightWidth = Math.max(0, width - margin - rightX);
        rightHeight = leftHeight;

        buttonY = height - UiTheme.BOTTOM_BAR + 8;
    }

    public static UiConfigLayout compute(int width, int height) {
        return new UiConfigLayout(width, height);
    }
}
