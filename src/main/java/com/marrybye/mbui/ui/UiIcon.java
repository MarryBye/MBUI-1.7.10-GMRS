package com.marrybye.mbui.ui;

import net.minecraft.util.ResourceLocation;

/**
 * A texture region that can be drawn as an icon. Icons can point at vanilla
 * textures or at the monochrome white silhouette pack shipped by MBUI.
 */
public final class UiIcon {

    private final ResourceLocation texture;
    private final int u;
    private final int v;
    private final int width;
    private final int height;
    private final int textureWidth;
    private final int textureHeight;

    public UiIcon(ResourceLocation texture, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.width = width;
        this.height = height;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public static UiIcon item(String name) {
        return new UiIcon(new ResourceLocation("textures/items/" + name + ".png"), 0, 0, 16, 16, 16, 16);
    }

    public static UiIcon block(String name) {
        return new UiIcon(new ResourceLocation("textures/blocks/" + name + ".png"), 0, 0, 16, 16, 16, 16);
    }

    public static UiIcon gui(String path, int u, int v, int width, int height) {
        return new UiIcon(new ResourceLocation(path), u, v, width, height, 256, 256);
    }

    /** Loads one 16x16 icon from the bundled MBUI white icon pack. */
    public static UiIcon pack(String name) {
        return new UiIcon(new ResourceLocation("mbui", "textures/gui/icons/" + name + ".png"), 0, 0, 16, 16, 16, 16);
    }

    public static UiIcon resource(String domain, String path, int width, int height) {
        return new UiIcon(new ResourceLocation(domain, path), 0, 0, width, height, width, height);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** Draws the icon inside a box, keeping the original aspect ratio. */
    public void render(int x, int y, int boxWidth, int boxHeight) {
        int drawWidth = width;
        int drawHeight = height;
        if (drawWidth > boxWidth || drawHeight > boxHeight) {
            float scale = Math.min(boxWidth / (float) width, boxHeight / (float) height);
            drawWidth = Math.max(1, Math.round(width * scale));
            drawHeight = Math.max(1, Math.round(height * scale));
        }
        int drawX = x + (boxWidth - drawWidth) / 2;
        int drawY = y + (boxHeight - drawHeight) / 2;
        UiSprites.drawTexture(
            texture,
            drawX,
            drawY,
            drawWidth,
            drawHeight,
            u,
            v,
            width,
            height,
            textureWidth,
            textureHeight);
    }
}
