package com.marrybye.mbui.ui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.opengl.GL11;

/**
 * A rectangular container with an optional background, border, padding, and
 * clipping. It only forwards input to its children.
 */
public final class UiPanel extends UiComponent {

    private final List<UiComponent> children = new ArrayList<UiComponent>();
    private int fill = UiTheme.PANEL_BG;
    private int border = UiTheme.PANEL_BORDER;
    private int padding = UiTheme.PANEL_PADDING;
    private boolean clip = true;

    public UiPanel setFill(int fill) {
        this.fill = fill;
        return this;
    }

    public UiPanel setBorder(int border) {
        this.border = border;
        return this;
    }

    public UiPanel setPadding(int padding) {
        this.padding = padding;
        return this;
    }

    public UiPanel setClip(boolean clip) {
        this.clip = clip;
        return this;
    }

    public int contentX() {
        return x + padding;
    }

    public int contentY() {
        return y + padding;
    }

    public int contentWidth() {
        return Math.max(0, width - padding * 2);
    }

    public int contentHeight() {
        return Math.max(0, height - padding * 2);
    }

    public UiPanel clearChildren() {
        children.clear();
        return this;
    }

    public UiPanel add(UiComponent child) {
        if (child != null) {
            children.add(child);
        }
        return this;
    }

    public List<UiComponent> getChildren() {
        return children;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        Gui.drawRect(x, y, x + width, y + height, fill);
        Gui.drawRect(x, y, x + width, y + 1, border);
        Gui.drawRect(x, y + height - 1, x + width, y + height, border);
        Gui.drawRect(x, y, x + 1, y + height, border);
        Gui.drawRect(x + width - 1, y, x + width, y + height, border);

        if (clip) {
            Minecraft mc = Minecraft.getMinecraft();
            ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
            int scale = resolution.getScaleFactor();
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(x * scale, mc.displayHeight - (y + height) * scale, width * scale, height * scale);
        }
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            child.render(mouseX, mouseY);
        }
        if (clip) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i)
                .mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return true;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            child.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            child.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        }
    }

    @Override
    public void mouseScrolled(int delta) {
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            child.mouseScrolled(delta);
        }
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            child.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    public void tick() {
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            child.tick();
        }
    }
}
