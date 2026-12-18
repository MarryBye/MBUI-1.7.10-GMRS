package com.marrybye.mbui.ui;

/**
 * Ready-made two-column layout. Each column is a {@link UiVerticalLayout};
 * callers add children to the left or right side and the split is computed
 * from the available width and gap.
 */
public class UiTwoColumnLayout extends UiContainer {

    private final UiVerticalLayout left = new UiVerticalLayout().setClip(false);
    private final UiVerticalLayout right = new UiVerticalLayout().setClip(false);
    private int gap = 8;
    private int padding = 0;
    private float leftRatio = 0.5F;

    public UiTwoColumnLayout() {}

    public UiTwoColumnLayout setGap(int gap) {
        this.gap = Math.max(0, gap);
        return this;
    }

    public UiTwoColumnLayout setPadding(int padding) {
        this.padding = Math.max(0, padding);
        return this;
    }

    public UiTwoColumnLayout setLeftRatio(float ratio) {
        this.leftRatio = Math.max(0.05F, Math.min(0.95F, ratio));
        return this;
    }

    public UiVerticalLayout left() {
        return left;
    }

    public UiVerticalLayout right() {
        return right;
    }

    public UiTwoColumnLayout addLeft(UiComponent child) {
        left.add(child);
        return this;
    }

    public UiTwoColumnLayout addRight(UiComponent child) {
        right.add(child);
        return this;
    }

    public UiTwoColumnLayout clearColumns() {
        left.clearChildren();
        right.clearChildren();
        return this;
    }

    @Override
    protected void layoutChildren() {
        int innerWidth = Math.max(0, width - padding * 2 - gap);
        int leftWidth = Math.round(innerWidth * leftRatio);
        int rightWidth = innerWidth - leftWidth;

        left.x = x + padding;
        left.y = y + padding;
        left.width = leftWidth;
        left.height = Math.max(0, height - padding * 2);

        right.x = left.x + leftWidth + gap;
        right.y = left.y;
        right.width = rightWidth;
        right.height = left.height;

        // Render columns as children, but only with their own content. We do
        // not call add() because the public add() is reserved for UiContainer
        // compatibility; instead forward rendering and input explicitly.
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        layoutChildren();
        left.render(mouseX, mouseY);
        right.render(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        return left.mouseClicked(mouseX, mouseY, button) || right.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        left.mouseReleased(mouseX, mouseY, button);
        right.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        left.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        right.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    public void mouseScrolled(int delta) {
        left.mouseScrolled(delta);
        right.mouseScrolled(delta);
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        left.keyTyped(typedChar, keyCode);
        right.keyTyped(typedChar, keyCode);
    }

    @Override
    public void tick() {
        left.tick();
        right.tick();
    }
}
