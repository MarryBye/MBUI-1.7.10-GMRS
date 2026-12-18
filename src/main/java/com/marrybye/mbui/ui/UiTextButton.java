package com.marrybye.mbui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

/**
 * Text-only button used for category navigation. It has no background: the text
 * turns yellow on hover and stays yellow while selected. Supports an optional
 * leading icon, a trailing icon, or no text at all.
 */
public final class UiTextButton extends UiComponent {

    private String label;
    private UiIcon icon;
    private UiIcon trailingIcon;
    private boolean selected;
    private boolean pressed;
    private Runnable onPress;

    public UiTextButton(String label) {
        this.label = label == null ? "" : label;
        this.height = UiTheme.CATEGORY_HEIGHT;
    }

    public UiTextButton setLabel(String label) {
        this.label = label == null ? "" : label;
        return this;
    }

    public UiTextButton setIcon(UiIcon icon) {
        this.icon = icon;
        return this;
    }

    public UiTextButton setTrailingIcon(UiIcon trailingIcon) {
        this.trailingIcon = trailingIcon;
        return this;
    }

    public UiTextButton setSelected(boolean selected) {
        this.selected = selected;
        return this;
    }

    public boolean isSelected() {
        return selected;
    }

    public UiTextButton setOnPress(Runnable onPress) {
        this.onPress = onPress;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;

        if (selected) {
            Gui.drawRect(x, y + 2, x + 2, y + height - 2, UiTheme.TEXT_SELECTED);
        }
        int lead = 8;
        if (icon != null) {
            int iconX = label.isEmpty() ? x + (width - (trailingIcon == null ? 0 : 14) - UiTheme.ICON_SIZE) / 2
                : x + lead;
            icon.render(iconX, y + (height - UiTheme.ICON_SIZE) / 2, UiTheme.ICON_SIZE, UiTheme.ICON_SIZE);
            lead = iconX - x + UiTheme.ICON_SIZE + 4;
        }
        int trail = trailingIcon == null ? 6 : 16;
        int maxTextWidth = Math.max(0, width - lead - trail);

        if (!label.isEmpty()) {
            String display = font.trimStringToWidth(label, maxTextWidth);
            if (!display.equals(label) && maxTextWidth > 9) {
                display = font.trimStringToWidth(label, maxTextWidth - 6) + "...";
            }
            int color = !enabled ? UiTheme.TEXT_DISABLED : selected || hovered ? UiTheme.TEXT_SELECTED : UiTheme.TEXT;
            UiSprites.enableBlend();
            font.drawStringWithShadow(display, x + lead, y + (height - 8) / 2, color);
        }
        if (trailingIcon != null) {
            trailingIcon.render(x + width - 14, y + (height - 12) / 2, 10, 12);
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
