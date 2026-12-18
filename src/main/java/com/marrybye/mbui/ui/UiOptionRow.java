package com.marrybye.mbui.ui;

import net.minecraft.client.gui.Gui;

public final class UiOptionRow extends UiComponent {

    private final UiText label;
    private UiComponent control;
    private int controlWidth = 120;
    private String tooltip = "";

    public UiOptionRow(String label) {
        this.label = new UiText(label).setShadow(true);
        this.height = UiTheme.ROW_HEIGHT;
    }

    public UiOptionRow setLabel(String label) {
        this.label.setText(label);
        return this;
    }

    public UiOptionRow setControl(UiComponent control) {
        this.control = control;
        return this;
    }

    public UiOptionRow setControlWidth(int controlWidth) {
        this.controlWidth = controlWidth;
        return this;
    }

    public UiOptionRow setTooltip(String tooltip) {
        this.tooltip = tooltip == null ? "" : tooltip;
        return this;
    }

    public String getTooltip() {
        return tooltip;
    }

    public UiComponent getControl() {
        return control;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return inside(mouseX, mouseY, x, y, width, height);
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = isHovered(mouseX, mouseY);
        if (hovered) {
            Gui.drawRect(x, y + 1, x + width, y + height - 1, UiTheme.ROW_HOVER);
        }
        Gui.drawRect(x, y + height - 1, x + width, y + height, UiTheme.ROW_DIVIDER);

        int padding = 6;
        int labelWidth = Math.max(0, width - controlWidth - padding * 2);
        label.x = x + padding;
        label.y = y + (height - 8) / 2;
        label.width = labelWidth;
        label.height = 10;
        label.setTrimWidth(labelWidth);
        label.render(mouseX, mouseY);

        if (control != null) {
            control.x = x + width - controlWidth - padding;
            control.y = y + (height - control.height) / 2;
            control.width = controlWidth;
            control.render(mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        return control != null && control.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (control != null) {
            control.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (control != null) {
            control.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        }
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (control != null) {
            control.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    public void tick() {
        if (control != null) {
            control.tick();
        }
    }
}
