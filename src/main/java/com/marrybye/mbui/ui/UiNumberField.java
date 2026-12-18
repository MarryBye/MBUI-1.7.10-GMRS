package com.marrybye.mbui.ui;

import java.util.Locale;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;

import org.lwjgl.input.Keyboard;

/**
 * Text input for a single number inside a fixed range. It accepts digits, an
 * optional leading minus, and, when decimals are allowed, one dot or comma as
 * the decimal separator. Values are clamped to the range and can be committed
 * with Enter or by leaving the field.
 */
public class UiNumberField extends UiComponent {

    private final GuiTextField field;
    private boolean allowDecimals;
    private double min;
    private double max;
    private double value;
    private Consumer<Double> onChange;

    public UiNumberField() {
        this.field = new GuiTextField(Minecraft.getMinecraft().fontRenderer, 0, 0, 100, 12);
        this.field.setEnableBackgroundDrawing(false);
        this.field.setTextColor(UiTheme.TEXT);
        this.field.setDisabledTextColour(UiTheme.TEXT_MUTED);
        this.field.setMaxStringLength(24);
        this.height = UiTheme.TEXT_FIELD_HEIGHT;
    }

    public UiNumberField setRange(double min, double max) {
        this.min = Math.min(min, max);
        this.max = Math.max(min, max);
        return this;
    }

    public UiNumberField setAllowDecimals(boolean allowDecimals) {
        this.allowDecimals = allowDecimals;
        return this;
    }

    public UiNumberField setValue(double value) {
        this.value = clamp(value);
        field.setText(format(this.value));
        return this;
    }

    public double getValue() {
        return value;
    }

    public boolean isFocused() {
        return field.isFocused();
    }

    public void setFocused(boolean focused) {
        if (focused) {
            field.setFocused(true);
            return;
        }
        if (!field.isFocused()) {
            return;
        }
        field.setFocused(false);
        commit();
    }

    public UiNumberField setOnChange(Consumer<Double> onChange) {
        this.onChange = onChange;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        int border = !enabled ? UiTheme.TEXT_DISABLED
            : field.isFocused() ? UiTheme.FIELD_BORDER_FOCUSED : UiTheme.FIELD_BORDER;
        UiSprites.drawFieldBox(x, y, width, height, border);

        field.xPosition = x + 4;
        field.yPosition = y + (height - 8) / 2;
        field.width = Math.max(1, width - 8);
        UiSprites.enableBlend();
        field.drawTextBox();
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0) {
            return false;
        }
        if (inside(mouseX, mouseY, x, y, width, height)) {
            field.mouseClicked(mouseX, mouseY, button);
            field.setFocused(true);
            return true;
        }
        setFocused(false);
        return false;
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (!field.isFocused()) {
            return;
        }
        if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
            setFocused(false);
            return;
        }
        if (field.textboxKeyTyped(typedChar, keyCode)) {
            sanitize();
            stage();
        }
    }

    @Override
    public void tick() {
        field.updateCursorCounter();
    }

    private void sanitize() {
        String text = field.getText();
        String clean = filter(text);
        if (clean.equals(text)) {
            return;
        }
        int cursor = field.getCursorPosition();
        field.setText(clean);
        field.setCursorPosition(Math.min(cursor, clean.length()));
    }

    private String filter(String text) {
        StringBuilder out = new StringBuilder();
        boolean separator = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') {
                out.append(c);
            } else if (c == '-' && out.length() == 0) {
                out.append(c);
            } else if (allowDecimals && !separator && (c == '.' || c == ',')) {
                out.append('.');
                separator = true;
            }
        }
        return out.toString();
    }

    /** Stages every parseable value while typing, so nothing is lost on blur. */
    private void stage() {
        Double parsed = parse(field.getText());
        if (parsed == null) {
            return;
        }
        double next = clamp(parsed);
        if (Double.compare(next, value) == 0) {
            return;
        }
        value = next;
        if (onChange != null) {
            onChange.accept(value);
        }
    }

    /** Reverts invalid text and rewrites the field with the normalized value. */
    private void commit() {
        Double parsed = parse(field.getText());
        double next = clamp(parsed == null ? value : parsed);
        if (allowDecimals) {
            next = Math.round(next * 100.0D) / 100.0D;
        } else {
            next = Math.round(next);
        }
        next = clamp(next);
        value = next;
        field.setText(format(value));
        if (onChange != null) {
            onChange.accept(value);
        }
    }

    private static Double parse(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty() || "-".equals(trimmed) || ".".equals(trimmed) || "-.".equals(trimmed)) {
            return null;
        }
        try {
            return Double.valueOf(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String format(double number) {
        if (!allowDecimals) {
            return String.valueOf((long) number);
        }
        String text = String.format(Locale.ROOT, "%.2f", number);
        while (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
        }
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    private double clamp(double number) {
        return Math.max(min, Math.min(max, number));
    }
}
