package com.marrybye.mbui.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.opengl.GL11;

/**
 * Generic dumb container. It lays out, clips and forwards input to children;
 * subclasses only decide how children are positioned.
 */
public class UiContainer extends UiComponent {

    protected final List<UiComponent> children = new ArrayList<UiComponent>();
    private boolean clip = true;

    public UiContainer add(UiComponent child) {
        if (child != null) {
            children.add(child);
        }
        return this;
    }

    public UiContainer clearChildren() {
        children.clear();
        return this;
    }

    public List<UiComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public UiContainer setClip(boolean clip) {
        this.clip = clip;
        return this;
    }

    protected void layoutChildren() {}

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        layoutChildren();
        if (clip) {
            Minecraft mc = Minecraft.getMinecraft();
            ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
            int scale = resolution.getScaleFactor();
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(
                x * scale,
                mc.displayHeight - (y + height) * scale,
                Math.max(0, width) * scale,
                Math.max(0, height) * scale);
        }
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            if (child.visible) {
                child.render(mouseX, mouseY);
            }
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
        layoutChildren();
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
