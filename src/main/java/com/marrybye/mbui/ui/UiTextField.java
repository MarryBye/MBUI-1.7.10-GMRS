package com.marrybye.mbui.ui;

import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;

public final class UiTextField extends UiComponent {

    private final GuiTextField field;
    private Consumer<String> onChange;
    private Predicate<String> inputFilter = new Predicate<String>() {

        @Override
        public boolean test(String value) {
            return true;
        }
    };

    public UiTextField() {
        this.field = new GuiTextField(Minecraft.getMinecraft().fontRenderer, 0, 0, 100, 12);
        this.field.setEnableBackgroundDrawing(false);
        this.field.setTextColor(UiTheme.TEXT);
        this.field.setDisabledTextColour(UiTheme.TEXT_MUTED);
        this.field.setMaxStringLength(256);
        this.height = UiTheme.TEXT_FIELD_HEIGHT;
    }

    public UiTextField setText(String text) {
        this.field.setText(text == null ? "" : text);
        return this;
    }

    public String getText() {
        return field.getText();
    }

    public boolean isFocused() {
        return field.isFocused();
    }

    public void setFocused(boolean focused) {
        field.setFocused(focused);
    }

    public UiTextField setOnChange(Consumer<String> onChange) {
        this.onChange = onChange;
        return this;
    }

    /** Sets the maximum number of characters accepted by the field. */
    public UiTextField setMaxLength(int maxLength) {
        field.setMaxStringLength(Math.max(1, maxLength));
        return this;
    }

    /** Constrains input: a candidate value is accepted only when the filter returns true. */
    public UiTextField setInputFilter(Predicate<String> inputFilter) {
        this.inputFilter = inputFilter == null ? new Predicate<String>() {

            @Override
            public boolean test(String value) {
                return true;
            }
        } : inputFilter;
        return this;
    }

    /** Convenience filter that allows only characters from the supplied regex. */
    public UiTextField setAllowedCharacters(final String regex) {
        return setInputFilter(new Predicate<String>() {

            @Override
            public boolean test(String value) {
                return value.matches(regex);
            }
        });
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
        field.setFocused(false);
        return false;
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (!field.isFocused()) {
            return;
        }
        String before = field.getText();
        if (!field.textboxKeyTyped(typedChar, keyCode)) {
            return;
        }
        String candidate = field.getText();
        if (!inputFilter.test(candidate)) {
            field.setText(before);
            field.setCursorPosition(before.length());
            return;
        }
        if (onChange != null) {
            onChange.accept(candidate);
        }
    }

    @Override
    public void tick() {
        field.updateCursorCounter();
    }
}
