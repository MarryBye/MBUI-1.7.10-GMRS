# MBUI

Shared in-game UI library for MarryBye's Minecraft 1.7.10 mods.

MBUI provides the standard configuration screen and a set of dumb, reusable components: buttons (text, icon, icon+text, borderless text), constrained numeric and text fields, vertical/horizontal/two-column layouts, scroll lists and list items, ON/OFF toggles, sliders, breadcrumbs, expandable category accordions, chunk maps, screen-clamped tooltips, and a bundled white silhouette icon pack. Each mod registers a configuration provider that describes its options and supplies getters, setters, and a save callback.

## Requirements

MBUI runs on Minecraft 1.7.10 with Forge 10.13.4.1614 and the GT New Horizons runtime stack. Every entry below is
mandatory: the library is not loaded without it.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| lwjgl3ify | 3.1.1 | [Modrinth](https://modrinth.com/mod/lwjgl3ify) |
| UniMixins | 0.3.2-all | [Modrinth](https://modrinth.com/mod/unimixins) |
| GTNHLib | 0.12.17 | [Modrinth](https://modrinth.com/mod/gtnhlib) |
| Hodgepodge | 2.8.23 | [Modrinth](https://modrinth.com/mod/hodgepodge) |
| Angelica | 2.2.52 | [Modrinth](https://modrinth.com/mod/angelica) |

lwjgl3ify provides the Java 25 runtime and UniMixins provides Mixin; neither can be skipped.

## Installation

### From a release

MBUI is a library, not a standalone mod: it is required by Combat Backport, Villager Trades Backport, Aqua Acrobatics,
Fortune Ores Redropped, Passable Leaves, Easy Tweaks, Hydrogenium, Neorism, Realistic World Gen, Snowfall, Thaumic Yule
and World Climate Controller.

1. Download `MBUI-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/MBUI-1.7.10-GMRS/releases). The plain jar is the playable one; the `-dev`
   and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance, next to the mod that uses it.
3. Add every dependency from the table above to the same `mods/` folder.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the library:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `MBUI-<version>-1.7.10-GMRS.jar`. Gradle resolves the
   dependencies from `dependencies.gradle`; do not place dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the library and its dependencies on the classpath. Use a mod
   that registers a provider to open the screen.

Mods that build against the library resolve it from JitPack as
`com.github.MarryBye:MBUI-1.7.10-GMRS:<tag>`.

## Usage

```java
MbUiRegistry.register(new MyConfigProvider());

@Mod(modid = MyMod.MODID, guiFactory = MyGuiFactory.class)
public class MyMod {
}
```

```java
public class MyGuiFactory extends MbUiFactory {
    public MyGuiFactory() {
        super(MyMod.MODID, MyConfigScreen.class);
    }
}

public class MyConfigScreen extends MbConfigScreen {
    public MyConfigScreen(GuiScreen parent) {
        super(parent, MyMod.MODID);
    }
}
```

The provider builds categories and entries:

```java
public class MyConfigProvider implements MbConfigScreenProvider {
    @Override
    public String getModId() {
        return MyMod.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.mymod.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder.category("general", "config.mymod.category.general", UiIcons.SETTINGS);
        builder.bool(general, "config.mymod.enabled", "config.mymod.enabled.tooltip",
            () -> MyConfig.enabled, value -> MyConfig.enabled = value, true);
        builder.onSave(MyConfig::save);
    }
}
```

## Components and icon pack

- `UiTheme` is the single source of truth for colors, spacing, and sizes.
- `UiIcons` is the bundled monochrome white 16x16 silhouette icon pack (Material Icons, Apache License 2.0). Resource
  packs can override every file under `assets/mbui/textures/gui/icons/`.
- `UiButton` and `UiTextButton` cover icon+text, text-only, icon-only, and borderless text buttons.
- `UiTextField`, `UiNumberField`, `UiIntegerField`, and `UiDecimalField` provide constrained text and numeric input.
- `UiVerticalLayout`, `UiHorizontalLayout`, and `UiTwoColumnLayout` are ready-made containers.
- `UiScrollList` + `UiListItem`, `UiToggle`, `UiCheckbox`, `UiSlider`, `UiBreadcrumb`, and `UiAccordion` cover lists,
  switches, check rows, sliders, paths, and expandable categories/subcategories.
- `UiChunkMap` draws a zoomable map backed either by cached cell texels or by a world-anchored `RasterLayer` snapshot
  (used for fixed-quality preview rasters independent of zoom). It supports explicit region/chunk cell modes normally
  driven by the zoom threshold, selection square highlighting, optional hover highlight and hover tooltip flags,
  double-click and context-menu callbacks, and overlay markers anchored in continuous chunk coordinates. Far zoom
  aggregates cells into configurable regions; strong zoom subdivides them into chunk cells and draws the chunk grid.
- `UiMetricRow` is a one-line label/value metric row with an optional severity-colored bar driven by `UiTheme`; it is used
  by performance screens without carrying any mod-specific data model.
- `UiContextMenu` is a screen-clamped right-click action list with icons, disabled items and outside-click dismissal;
  `UiTooltip` wraps lines and clamps the box inside screen bounds.

## License

MIT. See `LICENSE`. Bundled icon provenance is recorded in `assets/mbui/textures/gui/icons/NOTICE.txt`.
