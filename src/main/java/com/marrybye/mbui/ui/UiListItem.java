package com.marrybye.mbui.ui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

/**
 * Ready-made selectable list row: optional icon, label, optional description,
 * hover/selected styling, click callback and tooltip support. Use it inside
 * {@link UiScrollList}.
 */
public final class UiListItem extends UiComponent {

    private String label;
    private String description = "";
    private String tooltip = "";
    private UiIcon icon;
    private boolean selected;
    private boolean pressed;
    private Runnable onPress;

    public UiListItem(String label) {
        this.label = label == null ? "" : label;
        this.height = UiTheme.CATEGORY_HEIGHT;
    }

    public UiListItem setLabel(String label) {
        this.label = label == null ? "" : label;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public UiListItem setDescription(String description) {
        this.description = description == null ? "" : description;
        return this;
    }

    public UiListItem setTooltip(String tooltip) {
        this.tooltip = tooltip == null ? "" : tooltip;
        return this;
    }

    public UiListItem setIcon(UiIcon icon) {
        this.icon = icon;
        return this;
    }

    public UiListItem setSelected(boolean selected) {
        this.selected = selected;
        return this;
    }

    public boolean isSelected() {
        return selected;
    }

    public UiListItem setOnPress(Runnable onPress) {
        this.onPress = onPress;
        return this;
    }

    @Override
    public int preferredWidth() {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int content = 10 + (icon == null ? 0 : UiTheme.ICON_SIZE + 4) + font.getStringWidth(label);
        if (!description.isEmpty()) {
            content += 8 + font.getStringWidth(description);
        }
        return content;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        if (hovered) {
            Gui.drawRect(x, y + 1, x + width, y + height - 1, UiTheme.ROW_HOVER);
        }
        if (selected) {
            Gui.drawRect(x, y + 2, x + 2, y + height - 2, UiTheme.TEXT_SELECTED);
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int color = !enabled ? UiTheme.TEXT_DISABLED : selected || hovered ? UiTheme.TEXT_SELECTED : UiTheme.TEXT;
        int cursor = x + 6;
        if (icon != null) {
            icon.render(cursor, y + (height - UiTheme.ICON_SIZE) / 2, UiTheme.ICON_SIZE, UiTheme.ICON_SIZE);
            cursor += UiTheme.ICON_SIZE + 4;
        }
        int descWidth = description.isEmpty() ? 0 : font.getStringWidth(description);
        int maxLabel = Math.max(0, width - (cursor - x) - descWidth - 12);
        String display = font.trimStringToWidth(label, maxLabel);
        UiSprites.enableBlend();
        font.drawStringWithShadow(display, cursor, y + (height - 8) / 2, color);
        if (!description.isEmpty()) {
            font.drawStringWithShadow(description, x + width - descWidth - 6, y + (height - 8) / 2, UiTheme.TEXT_MUTED);
        }
        if (hovered && !tooltip.isEmpty()) {
            List<String> lines = java.util.Arrays.asList(tooltip.split("\n"));
            UiTooltip.draw(lines, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        pressed = true;
        return true;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (!pressed || button == -1) {
            return;
        }
        pressed = false;
        if (button == 0 && enabled && inside(mouseX, mouseY, x, y, width, height) && onPress != null) {
            UiSounds.playClick();
            onPress.run();
        }
    }
}
