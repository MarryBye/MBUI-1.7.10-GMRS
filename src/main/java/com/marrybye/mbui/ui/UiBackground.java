package com.marrybye.mbui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

/**
 * The standard Minecraft dirt background, tiled and tinted exactly like the
 * vanilla options screen.
 */
public final class UiBackground extends UiComponent {

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible || width <= 0 || height <= 0) {
            return;
        }
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(Gui.optionsBackground);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        float unit = 32.0F;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorOpaque_I(0x404040);
        tessellator.addVertexWithUV(x, y + height, 0.0D, x / unit, (y + height) / unit);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, (x + width) / unit, (y + height) / unit);
        tessellator.addVertexWithUV(x + width, y, 0.0D, (x + width) / unit, y / unit);
        tessellator.addVertexWithUV(x, y, 0.0D, x / unit, y / unit);
        tessellator.draw();

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
