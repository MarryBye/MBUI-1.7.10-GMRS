package com.marrybye.mbui.ui;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

/**
 * Compact check box row with a leading box, a check mark and a label. The whole
 * row is clickable; the component only tracks its checked state and emits the
 * new value through a callback.
 */
public final class UiCheckbox extends UiComponent {

    private String label;
    private boolean checked;
    private Consumer<Boolean> onChange;

    public UiCheckbox(String label) {
        this.label = label == null ? "" : label;
        this.height = 13;
    }

    public UiCheckbox setLabel(String label) {
        this.label = label == null ? "" : label;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public UiCheckbox setChecked(boolean checked) {
        this.checked = checked;
        return this;
    }

    public boolean isChecked() {
        return checked;
    }

    public UiCheckbox setOnChange(Consumer<Boolean> onChange) {
        this.onChange = onChange;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        if (hovered) {
            Gui.drawRect(x, y, x + width, y + height, UiTheme.ROW_HOVER);
        }
        int boxSize = 9;
        int boxX = x + 1;
        int boxY = y + (height - boxSize) / 2;
        Gui.drawRect(boxX - 1, boxY - 1, boxX + boxSize + 1, boxY + boxSize + 1, 0xFF000000);
        Gui.drawRect(boxX, boxY, boxX + boxSize, boxY + boxSize, UiTheme.TRACK_BG);
        Gui.drawRect(boxX, boxY, boxX + boxSize, boxY + 1, UiTheme.TRACK_BORDER);
        Gui.drawRect(boxX, boxY, boxX + 1, boxY + boxSize, UiTheme.TRACK_BORDER);
        Gui.drawRect(boxX, boxY + boxSize - 1, boxX + boxSize, boxY + boxSize, UiTheme.TRACK_BORDER);
        Gui.drawRect(boxX + boxSize - 1, boxY, boxX + boxSize, boxY + boxSize, UiTheme.TRACK_BORDER);
        if (checked) {
            UiIcons.CHECK.render(boxX + 1, boxY + 1, boxSize - 2, boxSize - 2);
        }

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int color = !enabled ? UiTheme.TEXT_DISABLED
            : hovered ? UiTheme.TEXT_HOVER : checked ? UiTheme.TEXT : UiTheme.TEXT_MUTED;
        String display = font.trimStringToWidth(label, Math.max(0, width - 14));
        UiSprites.enableBlend();
        font.drawStringWithShadow(display, x + 13, y + (height - 8) / 2, color);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        checked = !checked;
        UiSounds.playClick();
        if (onChange != null) {
            onChange.accept(checked);
        }
        return true;
    }
}
