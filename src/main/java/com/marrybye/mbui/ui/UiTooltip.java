package com.marrybye.mbui.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Ready-to-use stylized tooltip. Lines are wrapped automatically and the box is
 * clamped to the current screen bounds so it never runs off the top, bottom,
 * left or right edge.
 */
public final class UiTooltip {

    private List<String> lines = Collections.emptyList();
    private int maxWidth = 220;

    public UiTooltip setLines(List<String> lines) {
        this.lines = lines == null ? Collections.<String>emptyList() : new ArrayList<String>(lines);
        return this;
    }

    public UiTooltip setText(String text) {
        List<String> result = new ArrayList<String>();
        if (text != null) {
            for (String line : text.split("\n")) {
                if (!line.isEmpty()) {
                    result.add(line);
                }
            }
        }
        this.lines = result;
        return this;
    }

    public UiTooltip setMaxWidth(int maxWidth) {
        this.maxWidth = Math.max(40, maxWidth);
        return this;
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public void render(int mouseX, int mouseY) {
        draw(lines, mouseX, mouseY, maxWidth);
    }

    public static void draw(List<String> rawLines, int mouseX, int mouseY) {
        draw(rawLines, mouseX, mouseY, 220);
    }

    public static void draw(List<String> rawLines, int mouseX, int mouseY, int maxWidth) {
        if (rawLines == null || rawLines.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int screenWidth = resolution.getScaledWidth();
        int screenHeight = resolution.getScaledHeight();

        List<String> wrapped = new ArrayList<String>();
        for (String raw : rawLines) {
            if (raw == null) {
                continue;
            }
            if (raw.isEmpty()) {
                wrapped.add("");
            } else {
                wrapped.addAll(font.listFormattedStringToWidth(raw, maxWidth));
            }
        }
        if (wrapped.isEmpty()) {
            return;
        }

        int textWidth = 0;
        for (String line : wrapped) {
            textWidth = Math.max(textWidth, font.getStringWidth(line));
        }
        int boxWidth = textWidth + 10;
        int boxHeight = wrapped.size() * 10 + 8;

        int boxX = mouseX + 12;
        int boxY = mouseY - 12;
        if (boxX + boxWidth > screenWidth - 4) {
            boxX = mouseX - boxWidth - 12;
        }
        if (boxX < 4) {
            boxX = 4;
        }
        if (boxY + boxHeight > screenHeight - 4) {
            boxY = mouseY - boxHeight - 12;
        }
        if (boxY < 4) {
            boxY = Math.max(4, Math.min(screenHeight - boxHeight - 4, mouseY + 12));
        }

        Gui.drawRect(boxX - 1, boxY - 1, boxX + boxWidth + 1, boxY + boxHeight + 1, 0xFF28007F);
        Gui.drawRect(boxX, boxY, boxX + boxWidth, boxY + boxHeight, 0xF0100010);
        Gui.drawRect(boxX, boxY, boxX + boxWidth, boxY + 1, 0x505000FF);
        Gui.drawRect(boxX, boxY + boxHeight - 1, boxX + boxWidth, boxY + boxHeight, 0x5028007F);
        Gui.drawRect(boxX, boxY, boxX + 1, boxY + boxHeight, 0x505000FF);
        Gui.drawRect(boxX + boxWidth - 1, boxY, boxX + boxWidth, boxY + boxHeight, 0x5028007F);

        UiSprites.enableBlend();
        for (int i = 0; i < wrapped.size(); i++) {
            String line = wrapped.get(i);
            font.drawStringWithShadow(line, boxX + 5, boxY + 4 + i * 10, UiTheme.TEXT);
        }
    }
}
