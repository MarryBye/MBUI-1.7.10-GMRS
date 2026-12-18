package com.marrybye.mbui.ui;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.StatCollector;

/**
 * Minecraft-style switch. The track is a recessed slot and the raised knob
 * slides between two positions; the free half shows On or Off.
 */
public final class UiToggle extends UiComponent {

    private boolean value;
    private Consumer<Boolean> onChange;

    public UiToggle(boolean value) {
        this.value = value;
        this.width = UiTheme.TOGGLE_WIDTH;
        this.height = UiTheme.TOGGLE_HEIGHT;
    }

    public UiToggle setValue(boolean value) {
        this.value = value;
        return this;
    }

    public boolean getValue() {
        return value;
    }

    public UiToggle setOnChange(Consumer<Boolean> onChange) {
        this.onChange = onChange;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        Gui.drawRect(x, y, x + width, y + height, 0xFF000000);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, UiTheme.TRACK_BG);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + 2, 0xFF000000);
        Gui.drawRect(x + 1, y + 1, x + 2, y + height - 1, 0xFF000000);

        int knobWidth = 20;
        int knobHeight = height - 4;
        int knobX = value ? x + width - knobWidth - 2 : x + 2;
        int knobY = y + 2;
        Gui.drawRect(knobX, knobY, knobX + knobWidth, knobY + knobHeight, UiTheme.KNOB_BG);
        Gui.drawRect(knobX, knobY, knobX + knobWidth, knobY + 1, hovered ? 0xFFE6E6E6 : UiTheme.KNOB_LIGHT);
        Gui.drawRect(knobX, knobY, knobX + 1, knobY + knobHeight, hovered ? 0xFFE6E6E6 : UiTheme.KNOB_LIGHT);
        Gui.drawRect(knobX, knobY + knobHeight - 1, knobX + knobWidth, knobY + knobHeight, UiTheme.KNOB_DARK);
        Gui.drawRect(knobX + knobWidth - 1, knobY, knobX + knobWidth, knobY + knobHeight, UiTheme.KNOB_DARK);

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        UiSprites.enableBlend();
        String label = StatCollector.translateToLocal(value ? "mbui.gui.on" : "mbui.gui.off");
        int labelWidth = font.getStringWidth(label);
        int labelX = value ? x + 4 + (width - knobWidth - 8 - labelWidth) / 2
            : x + knobWidth + 4 + (width - knobWidth - 8 - labelWidth) / 2;
        int labelColor = value ? UiTheme.TEXT_ON : UiTheme.TEXT_MUTED;
        font.drawStringWithShadow(label, labelX, y + (height - 8) / 2, labelColor);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        value = !value;
        UiSounds.playClick();
        if (onChange != null) {
            onChange.accept(value);
        }
        return true;
    }
}
