package com.marrybye.mbui.ui;

/**
 * Ready-made monochrome white icon pack for buttons and category menus. Every
 * icon is a 16x16 silhouette derived from Google's Material Icons (Apache
 * License 2.0); resource packs can override every file under
 * {@code assets/mbui/textures/gui/icons/}.
 */
public final class UiIcons {

    private UiIcons() {}

    // Navigation and actions.
    public static final UiIcon CHECK = UiIcon.pack("check");
    public static final UiIcon CROSS = UiIcon.pack("close");
    public static final UiIcon ARROW_LEFT = UiIcon.pack("arrow_back");
    public static final UiIcon ARROW_RIGHT = UiIcon.pack("arrow_forward");
    public static final UiIcon EXPAND_MORE = UiIcon.pack("expand_more");
    public static final UiIcon CHEVRON_RIGHT = UiIcon.pack("chevron_right");
    public static final UiIcon REFRESH = UiIcon.pack("refresh");
    public static final UiIcon MENU = UiIcon.pack("menu");
    public static final UiIcon MORE = UiIcon.pack("more_vert");
    public static final UiIcon FULLSCREEN = UiIcon.pack("fullscreen");
    public static final UiIcon SETTINGS = UiIcon.pack("settings");
    public static final UiIcon SEARCH = UiIcon.pack("search");
    public static final UiIcon INFO = UiIcon.pack("info");
    public static final UiIcon WARNING = UiIcon.pack("warning");
    public static final UiIcon ERROR = UiIcon.pack("error");
    public static final UiIcon SAVE = UiIcon.pack("save");
    public static final UiIcon ADD = UiIcon.pack("add");
    public static final UiIcon REMOVE = UiIcon.pack("remove");
    public static final UiIcon DELETE = UiIcon.pack("delete");
    public static final UiIcon EDIT = UiIcon.pack("edit");
    public static final UiIcon TUNE = UiIcon.pack("tune");
    public static final UiIcon LIST = UiIcon.pack("list");
    public static final UiIcon VISIBILITY = UiIcon.pack("visibility");
    public static final UiIcon STAR = UiIcon.pack("star");
    public static final UiIcon SHARE = UiIcon.pack("share");

    // World, weather and mapping.
    public static final UiIcon MAP = UiIcon.pack("map");
    public static final UiIcon TERRAIN = UiIcon.pack("terrain");
    public static final UiIcon LAYERS = UiIcon.pack("layers");
    public static final UiIcon PLACE = UiIcon.pack("place");
    public static final UiIcon PUBLIC = UiIcon.pack("public");
    public static final UiIcon LANGUAGE = UiIcon.pack("language");
    public static final UiIcon FOLDER = UiIcon.pack("folder");
    public static final UiIcon CLOUD = UiIcon.pack("cloud");
    public static final UiIcon THERMOSTAT = UiIcon.pack("thermostat");
    public static final UiIcon WATER_DROP = UiIcon.pack("water_drop");
    public static final UiIcon AC_UNIT = UiIcon.pack("ac_unit");
    public static final UiIcon ECO = UiIcon.pack("eco");
    public static final UiIcon HOME = UiIcon.pack("home");
    public static final UiIcon DESCRIPTION = UiIcon.pack("description");
    public static final UiIcon BUILD = UiIcon.pack("build");
    public static final UiIcon EXPLORE = UiIcon.pack("explore");
    public static final UiIcon RESTAURANT = UiIcon.pack("restaurant");
    public static final UiIcon OPACITY = UiIcon.pack("opacity");

    // Backward-friendly semantic aliases used by existing configuration providers.
    // They resolve to the same uniform white pack instead of colorful vanilla items.
    public static final UiIcon COPY = DESCRIPTION;
    public static final UiIcon TELEPORT = PLACE;
    public static final UiIcon BOOK = DESCRIPTION;
    public static final UiIcon BOOK_ENCHANTED = DESCRIPTION;
    public static final UiIcon COMPASS = EXPLORE;
    public static final UiIcon FEATHER = ECO;
    public static final UiIcon BUCKET_WATER = WATER_DROP;
    public static final UiIcon PAPER = DESCRIPTION;
    public static final UiIcon HOPPER = LIST;
    public static final UiIcon DIAMOND_SWORD = STAR;
    public static final UiIcon PORKCHOP = RESTAURANT;
    public static final UiIcon EMERALD = STAR;
    public static final UiIcon NETHER_WART = ECO;
    public static final UiIcon DIAMOND_ORE = STAR;
    public static final UiIcon CRAFTING_TABLE = BUILD;
    public static final UiIcon LEAVES = ECO;
    public static final UiIcon NOTEBLOCK = TUNE;
    public static final UiIcon GRASS = ECO;
    public static final UiIcon SAPLING = ECO;
    public static final UiIcon REDSTONE_TORCH = STAR;
}
