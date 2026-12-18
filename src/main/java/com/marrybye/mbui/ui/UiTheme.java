package com.marrybye.mbui.ui;

/**
 * Single source of truth for the shared screen style. Components read these
 * values and never hard-code their own palette.
 */
public final class UiTheme {

    private UiTheme() {}

    public static final int TEXT = 0xFFE0E0E0;
    public static final int TEXT_MUTED = 0xFFA0A0A0;
    public static final int TEXT_DISABLED = 0xFF707070;
    public static final int TEXT_HOVER = 0xFFFFFFE0;
    public static final int TEXT_SELECTED = 0xFFFFFF55;
    public static final int TEXT_ON = 0xFF55FF55;

    public static final int PANEL_BG = 0x66000000;
    public static final int PANEL_BORDER = 0x40FFFFFF;
    public static final int DIALOG_BG = 0xF0101010;

    public static final int ROW_HOVER = 0x22FFFFFF;
    public static final int ROW_DIVIDER = 0x18FFFFFF;

    public static final int CONTEXT_MENU_BG = 0xF0101010;
    public static final int CONTEXT_MENU_BORDER = 0xFF000000;
    public static final int CONTEXT_MENU_HOVER = 0x504070FF;
    public static final int CONTEXT_MENU_ITEM_HEIGHT = 18;
    public static final int CONTEXT_MENU_PADDING = 3;
    public static final int CONTEXT_MENU_ICON_GAP = 4;

    public static final int FIELD_BG = 0xFF000000;
    public static final int FIELD_BORDER = 0xFFA0A0A0;
    public static final int FIELD_BORDER_FOCUSED = 0xFFFFFFFF;

    public static final int TRACK_BG = 0xFF1E1E1E;
    public static final int TRACK_BORDER = 0xFF555555;
    public static final int KNOB_BG = 0xFF8B8B8B;
    public static final int KNOB_LIGHT = 0xFFC6C6C6;
    public static final int KNOB_DARK = 0xFF555555;

    public static final int OVERLAY = 0xB0000000;

    public static final int MAP_BACKGROUND = 0xFF202020;
    public static final int MAP_GRID = 0x30FFFFFF;
    public static final int MAP_CHUNK_GRID = 0x30FFFFFF;
    public static final int MAP_REGION_GRID = 0x66FFFFFF;
    public static final int MAP_MARKER_BORDER = 0xFF101010;
    public static final int MAP_HOVER = 0xFFFFFFFF;
    public static final int MAP_SELECTION = 0xFFFFFF00;
    public static final int MAP_SELECTION_BORDER = 0xFF101010;

    public static final int METRIC_INFO = 0xFF70D0FF;
    public static final int METRIC_OK = 0xFF55CC88;
    public static final int METRIC_WARN = 0xFFE0A030;
    public static final int METRIC_CRIT = 0xFFE05555;

    public static final int TOP_BAR = 36;
    public static final int BOTTOM_BAR = 36;
    public static final int MARGIN = 10;
    public static final int PANEL_GAP = 8;
    public static final int LEFT_PANEL_WIDTH = 132;
    public static final int PANEL_PADDING = 6;
    public static final int BREADCRUMB_Y = 12;
    public static final int CATEGORY_HEIGHT = 20;
    public static final int CATEGORY_GAP = 2;
    public static final int ROW_HEIGHT = 26;
    public static final int BUTTON_HEIGHT = 20;
    public static final int TEXT_FIELD_HEIGHT = 20;
    public static final int TOGGLE_WIDTH = 46;
    public static final int TOGGLE_HEIGHT = 20;
    public static final int SLIDER_KNOB = 8;
    public static final int NUMBER_FIELD_WIDTH = 76;
    public static final int ICON_SIZE = 16;
}
