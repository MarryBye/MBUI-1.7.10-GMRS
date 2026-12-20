# MBUI

Shared in-game UI library for MarryBye's Minecraft 1.7.10 mods. It provides the standard configuration screen and
reusable UI components, including buttons, text and numeric fields, layouts, lists, toggles, sliders, breadcrumbs,
accordions, chunk maps, tooltips, and a bundled white icon pack.

## Requirements

MBUI runs on Minecraft 1.7.10 with Forge 10.13.4.1614. Every dependency below is mandatory.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft | 1.7.10 | [Minecraft download](https://www.minecraft.net/en-us/download) |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| UniMixins | 0.3.2 | [UniMixins releases](https://github.com/LegacyModdingMC/UniMixins/releases) |

UniMixins is required at runtime and provides the Mixin loader.

## Compatible mods

MBUI is tested with the following mods:

- [Combat Backport](https://github.com/MarryBye/CombatBackport-1.7.10-GMRS)
- [Villager Trades Backport](https://github.com/MarryBye/VillagerTradesBackport-1.7.10-GMRS)
- [Aqua Acrobatics](https://github.com/MarryBye/AquaAcrobatics-1.7.10-GMRS)
- [Fortune Ores Redropped](https://github.com/MarryBye/FortuneOres-1.7.10-GMRS)
- [Passable Leaves](https://github.com/MarryBye/PassableLeaves-1.7.10-GMRS)
- [EasyTweaks](https://github.com/MarryBye/EasyTweaks-1.7.10-GMRS)
- [Hydrogenium](https://github.com/MarryBye/Hydrogenium-1.7.10-GMRS)
- [Neorism](https://github.com/MarryBye/Neorism-1.7.10-GMRS)
- [Realistic World Gen](https://github.com/MarryBye/RealisticWorldGen-1.7.10-GMRS)
- [Snowfall](https://github.com/MarryBye/Snowfall-1.7.10-GMRS)
- [Thaumic Yule](https://github.com/MarryBye/ThaumicYule-1.7.10-GMRS)
- [World Climate Controller](https://github.com/MarryBye/WorldClimateController-1.7.10-GMRS)

## Installation

MBUI is a library, not a standalone mod. It is required by the mods listed above.

### From Releases

1. Download `MBUI-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/MBUI-1.7.10-GMRS/releases). The plain jar is the playable one. The `-dev`
   and `-sources` jars are not playable.
2. Put it in the `mods/` folder of the instance next to the mod that uses it.
3. Add Minecraft Forge 1.7.10 and UniMixins from the table above to the same `mods/` folder.

### From Source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the library:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `MBUI-<version>-1.7.10-GMRS.jar`. UniMixins is resolved from
   JitPack using `dependencies.gradle`; do not place dependency jars in `libs/`.
4. Run `./gradlew runClient` to start a development client with the library and UniMixins on the classpath.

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

## License

MIT. See [LICENSE](LICENSE). Bundled icon provenance is recorded in
[NOTICE.txt](src/main/resources/assets/mbui/textures/gui/icons/NOTICE.txt).
