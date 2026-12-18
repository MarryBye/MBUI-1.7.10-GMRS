package com.marrybye.mbui.ui;

/**
 * Horizontal child layout with a configurable gap, padding and optional
 * vertical stretching.
 */
public class UiHorizontalLayout extends UiContainer {

    private int gap = 4;
    private int padding = 0;
    private boolean stretchHeight = true;

    @Override
    public UiHorizontalLayout add(UiComponent child) {
        super.add(child);
        return this;
    }

    @Override
    public UiHorizontalLayout clearChildren() {
        super.clearChildren();
        return this;
    }

    @Override
    public UiHorizontalLayout setClip(boolean clip) {
        super.setClip(clip);
        return this;
    }

    public UiHorizontalLayout setGap(int gap) {
        this.gap = Math.max(0, gap);
        return this;
    }

    public UiHorizontalLayout setPadding(int padding) {
        this.padding = Math.max(0, padding);
        return this;
    }

    public UiHorizontalLayout setStretchHeight(boolean stretchHeight) {
        this.stretchHeight = stretchHeight;
        return this;
    }

    @Override
    public int preferredWidth() {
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
            cursor += child.width > 0 ? child.width : child.preferredWidth();
        }
        return cursor;
    }

    @Override
    public int preferredHeight() {
        int tallest = 0;
        for (UiComponent child : children) {
            if (child.visible) {
                tallest = Math.max(tallest, child.height > 0 ? child.height : child.preferredHeight());
            }
        }
        return tallest + padding * 2;
    }

    @Override
    protected void layoutChildren() {
        int contentHeight = Math.max(0, height - padding * 2);
        int cursor = x + padding;
        for (UiComponent child : children) {
            if (!child.visible) {
                continue;
            }
            child.x = cursor;
            child.y = y + padding;
            if (child.width <= 0) {
                child.width = child.preferredWidth();
            }
            if (stretchHeight) {
                child.height = contentHeight;
            } else if (child.height <= 0) {
                child.height = child.preferredHeight();
            }
            cursor += child.width + gap;
        }
        if (width <= 0) {
            width = Math.max(0, cursor - x - (children.isEmpty() ? gap : 0));
        }
        if (height <= 0) {
            height = preferredHeight();
        }
    }
}
