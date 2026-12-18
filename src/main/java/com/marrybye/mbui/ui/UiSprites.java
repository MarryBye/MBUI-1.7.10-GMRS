package com.marrybye.mbui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/**
 * Low level texture drawing shared by the components. Component chrome uses
 * vanilla Minecraft textures; explicit icon pack assets live under MBUI's own
 * namespace.
 */
public final class UiSprites {

    public static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");

    private UiSprites() {}

    /** Puts OpenGL into the blend state used by Minecraft GUI text and sprites. */
    public static void enableBlend() {
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    public static void drawTexture(ResourceLocation texture, int x, int y, int width, int height, int u, int v,
        int uWidth, int vHeight, int textureWidth, int textureHeight) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        enableBlend();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float u0 = (float) u / (float) textureWidth;
        float u1 = (float) (u + uWidth) / (float) textureWidth;
        float v0 = (float) v / (float) textureHeight;
        float v1 = (float) (v + vHeight) / (float) textureHeight;

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0.0D, u0, v1);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, u1, v1);
        tessellator.addVertexWithUV(x + width, y, 0.0D, u1, v0);
        tessellator.addVertexWithUV(x, y, 0.0D, u0, v0);
        tessellator.draw();
    }

    /** Draws the vanilla GuiButton background, stretched to the requested size. */
    public static void drawButton(int x, int y, int width, int height, boolean hovered, boolean enabled) {
        drawButtonSkin(x, y, width, height, !enabled ? 0 : hovered ? 2 : 1);
    }

    /**
     * Draws the recessed groove that vanilla sliders use as their track. Vanilla
     * always renders the slider background with the disabled button skin,
     * regardless of hover or drag state.
     */
    public static void drawSliderTrack(int x, int y, int width, int height) {
        drawButtonSkin(x, y, width, height, 0);
    }

    private static void drawButtonSkin(int x, int y, int width, int height, int state) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int v = 46 + state * 20;
        int cap = Math.min(4, Math.min(width / 2, height / 2));
        int middleWidth = width - cap * 2;
        int middleHeight = height - cap * 2;

        drawTexture(WIDGETS, x, y, cap, cap, 0, v, cap, cap, 256, 256);
        drawTexture(WIDGETS, x + cap, y, middleWidth, cap, cap, v, 200 - cap * 2, cap, 256, 256);
        drawTexture(WIDGETS, x + width - cap, y, cap, cap, 200 - cap, v, cap, cap, 256, 256);

        drawTexture(WIDGETS, x, y + cap, cap, middleHeight, 0, v + cap, cap, 20 - cap * 2, 256, 256);
        drawTexture(
            WIDGETS,
            x + cap,
            y + cap,
            middleWidth,
            middleHeight,
            cap,
            v + cap,
            200 - cap * 2,
            20 - cap * 2,
            256,
            256);
        drawTexture(
            WIDGETS,
            x + width - cap,
            y + cap,
            cap,
            middleHeight,
            200 - cap,
            v + cap,
            cap,
            20 - cap * 2,
            256,
            256);

        drawTexture(WIDGETS, x, y + height - cap, cap, cap, 0, v + 20 - cap, cap, cap, 256, 256);
        drawTexture(
            WIDGETS,
            x + cap,
            y + height - cap,
            middleWidth,
            cap,
            cap,
            v + 20 - cap,
            200 - cap * 2,
            cap,
            256,
            256);
        drawTexture(WIDGETS, x + width - cap, y + height - cap, cap, cap, 200 - cap, v + 20 - cap, cap, cap, 256, 256);
    }

    /** Draws the flat bordered box shared by text and number inputs. */
    public static void drawFieldBox(int x, int y, int width, int height, int borderColor) {
        Gui.drawRect(x, y, x + width, y + height, UiTheme.FIELD_BG);
        Gui.drawRect(x, y, x + width, y + 1, borderColor);
        Gui.drawRect(x, y + height - 1, x + width, y + height, borderColor);
        Gui.drawRect(x, y, x + 1, y + height, borderColor);
        Gui.drawRect(x + width - 1, y, x + width, y + height, borderColor);
    }

    /** Draws the vanilla slider handle, used by {@link UiSlider}. */
    public static void drawSliderKnob(int x, int y) {
        drawTexture(WIDGETS, x, y, 4, 20, 0, 66, 4, 20, 256, 256);
        drawTexture(WIDGETS, x + 4, y, 4, 20, 196, 66, 4, 20, 256, 256);
    }
}
