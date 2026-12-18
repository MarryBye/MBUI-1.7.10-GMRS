package com.marrybye.mbui.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

/**
 * Breadcrumb navigation. Each segment carries an optional action; the last
 * segment is the current location and is not clickable.
 */
public final class UiBreadcrumb extends UiComponent {

    public static final class Segment {

        private final String label;
        private final Runnable action;

        public Segment(String label, Runnable action) {
            this.label = label == null ? "" : label;
            this.action = action;
        }
    }

    private static final class Hitbox {

        private final int from;
        private final int to;
        private final Segment segment;

        private Hitbox(int from, int to, Segment segment) {
            this.from = from;
            this.to = to;
            this.segment = segment;
        }
    }

    private List<Segment> segments = Collections.emptyList();
    private final List<Hitbox> hitboxes = new ArrayList<Hitbox>();

    public UiBreadcrumb setSegments(List<Segment> segments) {
        this.segments = segments == null ? Collections.<Segment>emptyList() : segments;
        this.height = 12;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        hitboxes.clear();
        if (!visible || segments.isEmpty()) {
            return;
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        UiSprites.enableBlend();
        List<Segment> display = segments;
        String separator = " > ";
        int separatorWidth = font.getStringWidth(separator);
        int total = 0;
        for (Segment segment : display) {
            total += font.getStringWidth(segment.label);
        }
        total += separatorWidth * Math.max(0, display.size() - 1);

        if (total > width && display.size() > 2) {
            List<Segment> trimmed = new ArrayList<Segment>();
            trimmed.add(display.get(0));
            trimmed.add(new Segment("...", null));
            trimmed.add(display.get(display.size() - 1));
            display = trimmed;
        }

        int cursor = x;
        for (int i = 0; i < display.size(); i++) {
            Segment segment = display.get(i);
            int textWidth = font.getStringWidth(segment.label);
            if (i > 0) {
                font.drawStringWithShadow(separator, cursor, y + 2, UiTheme.TEXT_DISABLED);
                cursor += separatorWidth;
            }
            boolean current = i == display.size() - 1;
            boolean clickable = segment.action != null && !current;
            boolean hovered = clickable && mouseX >= cursor
                && mouseX < cursor + textWidth
                && mouseY >= y
                && mouseY < y + height;
            int color = current ? UiTheme.TEXT_SELECTED : hovered ? UiTheme.TEXT_SELECTED : UiTheme.TEXT_MUTED;
            font.drawStringWithShadow(segment.label, cursor, y + 2, color);
            if (clickable) {
                hitboxes.add(new Hitbox(cursor, cursor + textWidth, segment));
            }
            cursor += textWidth;
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || button != 0) {
            return false;
        }
        for (Hitbox hitbox : hitboxes) {
            if (mouseX >= hitbox.from && mouseX < hitbox.to && mouseY >= y && mouseY < y + height) {
                if (hitbox.segment.action != null) {
                    UiSounds.playClick();
                    hitbox.segment.action.run();
                    return true;
                }
            }
        }
        return false;
    }
}
