package com.marrybye.mbui.ui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.opengl.GL11;

public final class UiScrollList extends UiComponent {

    private final List<UiComponent> children = new ArrayList<UiComponent>();
    private int scroll;
    private int rowHeight = UiTheme.ROW_HEIGHT;

    public UiScrollList setRowHeight(int rowHeight) {
        this.rowHeight = Math.max(1, rowHeight);
        return this;
    }

    public UiScrollList setChildren(List<UiComponent> children) {
        this.children.clear();
        if (children != null) {
            this.children.addAll(children);
        }
        this.scroll = Math.max(0, Math.min(scroll, maxScroll()));
        return this;
    }

    public List<UiComponent> getChildren() {
        return children;
    }

    public UiScrollList addChild(UiComponent child) {
        if (child != null) {
            children.add(child);
        }
        return this;
    }

    public UiScrollList clearChildren() {
        children.clear();
        scroll = 0;
        return this;
    }

    public UiScrollList setItems(List<? extends UiComponent> items) {
        children.clear();
        if (items != null) {
            children.addAll(items);
        }
        scroll = 0;
        return this;
    }

    public int getScroll() {
        return scroll;
    }

    public UiScrollList setScroll(int scroll) {
        this.scroll = Math.max(0, Math.min(scroll, maxScroll()));
        return this;
    }

    private int contentHeight() {
        return children.size() * rowHeight;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - height);
    }

    private void layout() {
        for (int i = 0; i < children.size(); i++) {
            UiComponent child = children.get(i);
            child.x = x;
            child.y = y + i * rowHeight - scroll;
            child.width = width;
        }
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible || width <= 0 || height <= 0) {
            return;
        }
        layout();
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int scale = resolution.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scale, mc.displayHeight - (y + height) * scale, width * scale, height * scale);
        for (UiComponent child : new ArrayList<UiComponent>(children)) {
            if (child.y + child.height > y && child.y < y + height) {
                child.render(mouseX, mouseY);
            }
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        if (maxScroll() > 0) {
            int trackX = x + width - 3;
            Gui.drawRect(trackX, y, trackX + 3, y + height, UiTheme.TRACK_BG);
            int thumbHeight = Math.max(12, (int) (height * (height / (float) contentHeight())));
            int thumbY = y + (int) ((height - thumbHeight) * (scroll / (float) maxScroll()));
            Gui.drawRect(trackX, thumbY, trackX + 3, thumbY + thumbHeight, UiTheme.KNOB_BG);
            Gui.drawRect(trackX, thumbY, trackX + 1, thumbY + thumbHeight, UiTheme.KNOB_LIGHT);
            Gui.drawRect(trackX + 2, thumbY, trackX + 3, thumbY + thumbHeight, UiTheme.KNOB_DARK);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        layout();
        for (int i = children.size() - 1; i >= 0; i--) {
            UiComponent child = children.get(i);
            if (child.mouseClicked(mouseX, mouseY, button)) {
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
        if (!visible || delta == 0 || maxScroll() == 0) {
            return;
        }
        scroll -= Integer.signum(delta) * rowHeight;
        scroll = Math.max(0, Math.min(maxScroll(), scroll));
        layout();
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
