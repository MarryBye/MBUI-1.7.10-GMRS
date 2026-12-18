package com.marrybye.mbui.ui;

/**
 * Dumb visual component. Components keep only their own visual state (hover,
 * focus, drag, scroll) and emit signals through callbacks. They never read or
 * write mod configuration.
 */
public abstract class UiComponent {

    public int x;
    public int y;
    public int width;
    public int height;
    public boolean visible = true;
    public boolean enabled = true;

    public abstract void render(int mouseX, int mouseY);

    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        return false;
    }

    public void mouseReleased(int mouseX, int mouseY, int button) {}

    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {}

    public void mouseScrolled(int delta) {}

    public void keyTyped(char typedChar, int keyCode) {}

    public void tick() {}

    public boolean contains(int mouseX, int mouseY) {
        return inside(mouseX, mouseY, x, y, width, height);
    }

    /** Natural width used by layout containers when no explicit width is set. */
    public int preferredWidth() {
        return width;
    }

    /** Natural height used by layout containers when no explicit height is set. */
    public int preferredHeight() {
        return height;
    }

    protected static boolean inside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
