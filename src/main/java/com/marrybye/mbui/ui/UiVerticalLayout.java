package com.marrybye.mbui.ui;

/**
 * Vertical child layout with a configurable gap and padding. When
 * {@code stretchWidth} is true, children fill the inner width.
 */
public class UiVerticalLayout extends UiContainer {

    private int gap = 4;
    private int padding = 0;
    private boolean stretchWidth = true;

    @Override
    public UiVerticalLayout add(UiComponent child) {
        super.add(child);
        return this;
    }

    @Override
    public UiVerticalLayout clearChildren() {
        super.clearChildren();
        return this;
    }

    @Override
    public UiVerticalLayout setClip(boolean clip) {
        super.setClip(clip);
        return this;
    }

    public UiVerticalLayout setGap(int gap) {
        this.gap = Math.max(0, gap);
        return this;
    }

    public UiVerticalLayout setPadding(int padding) {
        this.padding = Math.max(0, padding);
        return this;
    }

    public UiVerticalLayout setStretchWidth(boolean stretchWidth) {
        this.stretchWidth = stretchWidth;
        return this;
    }

    public int preferredHeight() {
        int cursor = padding * 2;
        boolean first = true;
        for (UiComponent child : children) {
            if (!child.visible) {
                continue;
            }
            if (!first) {
                cursor += gap;
            }
            first = false;
            cursor += child.height > 0 ? child.height : child.preferredHeight();
        }
        return cursor;
    }

    public int preferredWidth() {
        int widest = 0;
        for (UiComponent child : children) {
            if (child.visible) {
                widest = Math.max(widest, child.width > 0 ? child.width : child.preferredWidth());
            }
        }
        return widest + padding * 2;
    }

    @Override
    protected void layoutChildren() {
        int contentWidth = Math.max(0, width - padding * 2);
        int cursor = y + padding;
        for (UiComponent child : children) {
            if (!child.visible) {
                continue;
            }
            child.x = x + padding;
            child.y = cursor;
            if (stretchWidth) {
                child.width = contentWidth;
            } else if (child.width <= 0) {
                child.width = child.preferredWidth();
            }
            if (child.height <= 0) {
                child.height = child.preferredHeight();
            }
            cursor += child.height + gap;
        }
        if (height <= 0) {
            height = Math.max(0, cursor - y - (children.isEmpty() ? gap : 0));
        }
    }
}
