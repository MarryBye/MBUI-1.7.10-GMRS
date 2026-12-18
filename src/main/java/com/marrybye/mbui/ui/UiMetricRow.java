package com.marrybye.mbui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

/**
 * Dumb one-line metric display with an optional horizontal bar. The label is
 * left aligned, the value right aligned, and the bar uses {@link UiTheme}
 * severity colors. The component holds no data model and never formats values.
 */
public final class UiMetricRow extends UiComponent {

    private String label;
    private String value;
    private double fraction;
    private boolean showBar = true;
    private boolean highIsBad = true;
    private int labelColor = UiTheme.TEXT_MUTED;

    public UiMetricRow(String label) {
        this.label = label == null ? "" : label;
        this.height = 18;
    }

    public UiMetricRow setLabel(String label) {
        this.label = label == null ? "" : label;
        return this;
    }

    public UiMetricRow setValue(String value) {
        this.value = value == null ? "" : value;
        return this;
    }

    public UiMetricRow setFraction(double fraction) {
        this.fraction = Math.max(0.0D, Math.min(1.0D, fraction));
        return this;
    }

    public UiMetricRow setShowBar(boolean showBar) {
        this.showBar = showBar;
        return this;
    }

    /** When true, high fractions use warning/critical colors; when false they stay informational. */
    public UiMetricRow setHighIsBad(boolean highIsBad) {
        this.highIsBad = highIsBad;
        return this;
    }

    public UiMetricRow setLabelColor(int labelColor) {
        this.labelColor = labelColor;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible || width <= 0 || height <= 0) {
            return;
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int labelLimit = label.isEmpty() ? 0 : Math.min(font.getStringWidth(label), width * 2 / 3);
        int maxValueWidth = Math.max(16, width - labelLimit - (label.isEmpty() ? 0 : 6));
        String displayValue = value;
        if (font.getStringWidth(displayValue) > maxValueWidth && maxValueWidth > 9) {
            displayValue = font.trimStringToWidth(displayValue, maxValueWidth - 6) + "...";
        }
        int valueWidth = font.getStringWidth(displayValue);
        int labelWidth = Math.max(0, width - valueWidth - 6);
        String display = font.trimStringToWidth(label, labelWidth);
        UiSprites.enableBlend();
        int textY = y + (showBar ? 0 : (height - 8) / 2);
        font.drawStringWithShadow(display, x, textY, labelColor);
        if (!displayValue.isEmpty()) {
            font.drawStringWithShadow(displayValue, x + width - valueWidth, textY, UiTheme.TEXT);
        }
        if (showBar && height >= 4) {
            int barY = y + height - 3;
            Gui.drawRect(x, barY, x + width, barY + 2, UiTheme.TRACK_BG);
            int fillWidth = (int) Math.round(width * fraction);
            if (fillWidth > 0) {
                Gui.drawRect(x, barY, x + Math.min(width, fillWidth), barY + 2, colorForFraction(fraction));
            }
        }
    }

    private int colorForFraction(double value) {
        if (!highIsBad) {
            return UiTheme.METRIC_INFO;
        }
        if (value >= 0.85D) {
            return UiTheme.METRIC_CRIT;
        }
        if (value >= 0.5D) {
            return UiTheme.METRIC_WARN;
        }
        return UiTheme.METRIC_OK;
    }
}
