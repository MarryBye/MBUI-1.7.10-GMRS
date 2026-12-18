package com.marrybye.mbui;

import cpw.mods.fml.common.Mod;

@Mod(
    modid = MbUi.MODID,
    name = MbUi.NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib@[0.12.17,)",
    acceptableRemoteVersions = "*")
public class MbUi {

    public static final String MODID = "mbui";
    public static final String NAME = "MBUI";
}
