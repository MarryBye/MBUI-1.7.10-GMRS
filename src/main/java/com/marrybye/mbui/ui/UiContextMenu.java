package com.marrybye.mbui.ui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Reusable right-click context menu. Actions are supplied by the screen that owns
 * the element; the component only positions, draws, highlights and dispatches the
 * selected item. Clicking outside the menu or pressing the left button on an
 * enabled item closes it.
 */
public final class UiContextMenu extends UiComponent {

    public static final class Item {

        private final String label;
        private final UiIcon icon;
        private final Runnable onSelect;
        private boolean enabled = true;

        public Item(String label, UiIcon icon, Runnable onSelect) {
            this.label = label == null ? "" : label;
            this.icon = icon;
            this.onSelect = onSelect;
        }

        public Item setEnabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public String getLabel() {
            return label;
        }

        public UiIcon getIcon() {
            return icon;
        }
    }

    private final List<Item> items = new ArrayList<Item>();
    private boolean open;
    private int hoveredIndex = -1;

    public UiContextMenu() {
        visible = false;
    }

    public UiContextMenu clearItems() {
        items.clear();
        hoveredIndex = -1;
        return this;
    }

    public UiContextMenu setItems(List<Item> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        hoveredIndex = -1;
        return this;
    }

    public Item addItem(String label, UiIcon icon, Runnable onSelect) {
        Item item = new Item(label, icon, onSelect);
        items.add(item);
        return item;
    }

    public boolean isOpen() {
        return open;
    }

    public void close() {
        open = false;
        visible = false;
        hoveredIndex = -1;
    }

    public void open(int mouseX, int mouseY) {
        if (items.isEmpty()) {
            close();
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        int contentWidth = 0;
        for (Item item : items) {
            int width = UiTheme.CONTEXT_MENU_ICON_GAP + UiTheme.ICON_SIZE + 4 + font.getStringWidth(item.label);
            contentWidth = Math.max(contentWidth, width);
        }
        width = Math.max(88, contentWidth + UiTheme.CONTEXT_MENU_PADDING * 2);
        height = items.size() * UiTheme.CONTEXT_MENU_ITEM_HEIGHT + UiTheme.CONTEXT_MENU_PADDING * 2;
        ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int maxX = Math.max(2, resolution.getScaledWidth() - width - 2);
        int maxY = Math.max(2, resolution.getScaledHeight() - height - 2);
        x = Math.max(2, Math.min(maxX, mouseX));
        y = Math.max(2, Math.min(maxY, mouseY));
        hoveredIndex = -1;
        open = true;
        visible = true;
    }

    private int itemIndexAt(int mouseX, int mouseY) {
        if (!inside(mouseX, mouseY, x, y, width, height)) {
            return -1;
        }
        int relativeY = mouseY - y - UiTheme.CONTEXT_MENU_PADDING;
        if (relativeY < 0) {
            return -1;
        }
        int index = relativeY / UiTheme.CONTEXT_MENU_ITEM_HEIGHT;
        return index >= 0 && index < items.size() ? index : -1;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!open || !visible) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        hoveredIndex = itemIndexAt(mouseX, mouseY);

        Gui.drawRect(x - 1, y - 1, x + width + 1, y + height + 1, UiTheme.CONTEXT_MENU_BORDER);
        Gui.drawRect(x, y, x + width, y + height, UiTheme.CONTEXT_MENU_BG);

        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            int rowY = y + UiTheme.CONTEXT_MENU_PADDING + i * UiTheme.CONTEXT_MENU_ITEM_HEIGHT;
            boolean hovered = i == hoveredIndex && item.enabled;
            if (hovered) {
                Gui.drawRect(
                    x + 1,
                    rowY,
                    x + width - 1,
                    rowY + UiTheme.CONTEXT_MENU_ITEM_HEIGHT,
                    UiTheme.CONTEXT_MENU_HOVER);
            }
            int color = !item.enabled ? UiTheme.TEXT_DISABLED : hovered ? UiTheme.TEXT_HOVER : UiTheme.TEXT;
            int iconX = x + UiTheme.CONTEXT_MENU_PADDING + 3;
            int iconY = rowY + (UiTheme.CONTEXT_MENU_ITEM_HEIGHT - UiTheme.ICON_SIZE) / 2;
            if (item.icon != null) {
                item.icon.render(iconX, iconY, UiTheme.ICON_SIZE, UiTheme.ICON_SIZE);
                UiSprites.enableBlend();
            }
            int textX = iconX + UiTheme.ICON_SIZE + UiTheme.CONTEXT_MENU_ICON_GAP;
            int textY = rowY + (UiTheme.CONTEXT_MENU_ITEM_HEIGHT - 8) / 2;
            font.drawStringWithShadow(item.label, textX, textY, color);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!open || !visible) {
            return false;
        }
        if (!inside(mouseX, mouseY, x, y, width, height)) {
            close();
            return true;
        }
        int index = itemIndexAt(mouseX, mouseY);
        if (index >= 0 && button == 0) {
            Item item = items.get(index);
            if (item.enabled) {
                close();
                UiSounds.playClick();
                if (item.onSelect != null) {
                    item.onSelect.run();
                }
            }
        }
        return true;
    }
}
