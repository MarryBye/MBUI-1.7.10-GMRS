package com.marrybye.mbui.ui;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

/**
 * Vanilla-style slider: a recessed groove with the standard slider handle and
 * the current value drawn in the middle. The track uses the same dark disabled
 * button skin as the vanilla FOV slider, so it does not turn grey on hover.
 */
public final class UiSlider extends UiComponent {

    private float value;
    private String valueLabel = "";
    private Consumer<Float> onChange;
    private boolean dragging;

    public UiSlider(float value) {
        this.value = clamp(value);
        this.height = UiTheme.BUTTON_HEIGHT;
    }

    public UiSlider setValue(float value) {
        this.value = clamp(value);
        return this;
    }

    public float getValue() {
        return value;
    }

    public UiSlider setValueLabel(String valueLabel) {
        this.valueLabel = valueLabel == null ? "" : valueLabel;
        return this;
    }

    public UiSlider setOnChange(Consumer<Float> onChange) {
        this.onChange = onChange;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        UiSprites.drawSliderTrack(x, y, width, height);

        int knobX = x + Math.round((width - UiTheme.SLIDER_KNOB) * value);
        UiSprites.drawSliderKnob(knobX, y);

        if (!valueLabel.isEmpty()) {
            FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            UiSprites.enableBlend();
            int color = !enabled ? UiTheme.TEXT_DISABLED : hovered ? UiTheme.TEXT_HOVER : UiTheme.TEXT;
            int textX = x + (width - font.getStringWidth(valueLabel)) / 2;
            font.drawStringWithShadow(valueLabel, textX, y + (height - 8) / 2, color);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        dragging = true;
        UiSounds.playClick();
        update(mouseX);
        return true;
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (dragging && button == 0) {
            update(mouseX);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
    }

    private void update(int mouseX) {
        float next = (mouseX - x - UiTheme.SLIDER_KNOB / 2.0F) / (float) Math.max(1, width - UiTheme.SLIDER_KNOB);
        value = clamp(next);
        if (onChange != null) {
            onChange.accept(value);
        }
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
