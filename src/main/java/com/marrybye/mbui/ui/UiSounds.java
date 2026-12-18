package com.marrybye.mbui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

/**
 * Plays the same click as a vanilla GUI button. Components call this when a
 * press is accepted; the screen does not need to know about sounds.
 */
public final class UiSounds {

    private static final ResourceLocation CLICK = new ResourceLocation("gui.button.press");

    private UiSounds() {}

    public static void playClick() {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(CLICK, 1.0F));
    }
}
