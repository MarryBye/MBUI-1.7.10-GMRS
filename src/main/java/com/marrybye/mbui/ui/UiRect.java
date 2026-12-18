package com.marrybye.mbui.ui;

import net.minecraft.client.gui.Gui;

public final class UiRect extends UiComponent {

    private int fill;
    private int border = -1;

    public UiRect(int fill) {
        this.fill = fill;
    }

    public UiRect setFill(int fill) {
        this.fill = fill;
        return this;
    }

    public UiRect setBorder(int border) {
        this.border = border;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        Gui.drawRect(x, y, x + width, y + height, fill);
        if (border != -1) {
            Gui.drawRect(x, y, x + width, y + 1, border);
            Gui.drawRect(x, y + height - 1, x + width, y + height, border);
            Gui.drawRect(x, y, x + 1, y + height, border);
            Gui.drawRect(x + width - 1, y, x + width, y + height, border);
        }
    }
}
