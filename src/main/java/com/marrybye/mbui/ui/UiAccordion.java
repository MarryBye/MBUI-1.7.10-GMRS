package com.marrybye.mbui.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.opengl.GL11;

/**
 * Expandable category tree: clicking a parent text button expands or collapses
 * its children indented underneath it. This is the shared replacement for
 * dropdown and select controls in MBUI menus.
 */
public final class UiAccordion extends UiComponent {

    public static final class Item {

        private final String id;
        private String label;
        private UiIcon icon;
        private boolean expanded;
        private boolean selected;
        private Runnable onPress;
        private final List<Item> children = new ArrayList<Item>();

        private Item(String id, String label, UiIcon icon) {
            this.id = id == null ? "" : id;
            this.label = label == null ? "" : label;
            this.icon = icon;
        }

        public String id() {
            return id;
        }

        public String label() {
            return label;
        }

        public Item setLabel(String label) {
            this.label = label == null ? "" : label;
            return this;
        }

        public Item setIcon(UiIcon icon) {
            this.icon = icon;
            return this;
        }

        public boolean isExpanded() {
            return expanded;
        }

        public Item setExpanded(boolean expanded) {
            this.expanded = expanded;
            return this;
        }

        public boolean isSelected() {
            return selected;
        }

        public Item setSelected(boolean selected) {
            this.selected = selected;
            return this;
        }

        public boolean hasChildren() {
            return !children.isEmpty();
        }

        public List<Item> children() {
            return Collections.unmodifiableList(children);
        }

        public Item setOnPress(Runnable onPress) {
            this.onPress = onPress;
            return this;
        }

        public Item addChild(Item child) {
            if (child != null) {
                children.add(child);
            }
            return this;
        }
    }

    private static final class Row {

        private final Item item;
        private final int depth;
        private int rowY;

        private Row(Item item, int depth) {
            this.item = item;
            this.depth = depth;
        }
    }

    private final List<Item> roots = new ArrayList<Item>();
    private final List<Row> rows = new ArrayList<Row>();
    private int indent = 10;
    private int rowHeight = UiTheme.CATEGORY_HEIGHT;
    private int gap = UiTheme.CATEGORY_GAP;
    private int padding = 0;
    private int scroll;
    private String selectedId = "";

    public UiAccordion setIndent(int indent) {
        this.indent = Math.max(0, indent);
        return this;
    }

    public UiAccordion setRowHeight(int rowHeight) {
        this.rowHeight = Math.max(10, rowHeight);
        return this;
    }

    public UiAccordion setGap(int gap) {
        this.gap = Math.max(0, gap);
        return this;
    }

    public UiAccordion setPadding(int padding) {
        this.padding = Math.max(0, padding);
        return this;
    }

    public UiAccordion clearItems() {
        roots.clear();
        rows.clear();
        selectedId = "";
        scroll = 0;
        return this;
    }

    public Item addItem(String id, String label, UiIcon icon) {
        Item item = new Item(id, label, icon);
        roots.add(item);
        return item;
    }

    public Item addChild(Item parent, String id, String label, UiIcon icon) {
        Item item = new Item(id, label, icon);
        if (parent != null) {
            parent.addChild(item);
        } else {
            roots.add(item);
        }
        return item;
    }

    public List<Item> roots() {
        return Collections.unmodifiableList(roots);
    }

    public Item find(String id) {
        for (Item root : roots) {
            Item found = find(root, id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private Item find(Item item, String id) {
        if (item.id.equals(id)) {
            return item;
        }
        for (Item child : item.children) {
            Item found = find(child, id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    public UiAccordion setSelected(String id) {
        selectedId = id == null ? "" : id;
        Item item = find(selectedId);
        for (Item root : roots) {
            clearSelection(root);
        }
        if (item != null) {
            item.selected = true;
        }
        return this;
    }

    private void clearSelection(Item item) {
        item.selected = false;
        for (Item child : item.children) {
            clearSelection(child);
        }
    }

    public String getSelectedId() {
        return selectedId;
    }

    public void setExpanded(String id, boolean expanded) {
        Item item = find(id);
        if (item != null) {
            item.expanded = expanded;
        }
    }

    private void rebuildRows() {
        rows.clear();
        for (Item root : roots) {
            addRows(root, 0);
        }
    }

    private void addRows(Item item, int depth) {
        rows.add(new Row(item, depth));
        if (item.expanded) {
            for (Item child : item.children) {
                addRows(child, depth + 1);
            }
        }
    }

    private int contentHeight() {
        if (rows.isEmpty()) {
            return padding * 2;
        }
        return padding * 2 + rows.size() * rowHeight + (rows.size() - 1) * gap;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - Math.max(0, height));
    }

    @Override
    public int preferredHeight() {
        rebuildRows();
        return contentHeight();
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        rebuildRows();
        if (height <= 0) {
            height = contentHeight();
        }
        scroll = Math.max(0, Math.min(scroll, maxScroll()));

        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int scale = resolution.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(
            x * scale,
            mc.displayHeight - (y + height) * scale,
            Math.max(0, width) * scale,
            Math.max(0, height) * scale);

        FontRenderer font = mc.fontRenderer;
        int innerWidth = Math.max(0, width - padding * 2);
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int rowY = y + padding + i * (rowHeight + gap) - scroll;
            row.rowY = rowY;
            if (rowY + rowHeight < y || rowY > y + height) {
                continue;
            }
            int rowX = x + padding + row.depth * indent;
            int rowWidth = Math.max(0, innerWidth - row.depth * indent);
            boolean hovered = enabled && mouseX >= rowX
                && mouseX < rowX + rowWidth
                && mouseY >= rowY
                && mouseY < rowY + rowHeight;
            if (hovered) {
                Gui.drawRect(rowX, rowY + 1, rowX + rowWidth, rowY + rowHeight - 1, UiTheme.ROW_HOVER);
            }
            if (row.item.selected) {
                Gui.drawRect(rowX, rowY + 2, rowX + 2, rowY + rowHeight - 2, UiTheme.TEXT_SELECTED);
            }
            int cursor = rowX + 6;
            if (row.item.icon != null) {
                row.item.icon
                    .render(cursor, rowY + (rowHeight - UiTheme.ICON_SIZE) / 2, UiTheme.ICON_SIZE, UiTheme.ICON_SIZE);
                cursor += UiTheme.ICON_SIZE + 4;
            }
            int trailingWidth = row.item.hasChildren() ? 14 : 4;
            int maxTextWidth = Math.max(0, rowX + rowWidth - cursor - trailingWidth - 4);
            String display = font.trimStringToWidth(row.item.label, maxTextWidth);
            if (!display.equals(row.item.label) && maxTextWidth > 9) {
                display = font.trimStringToWidth(row.item.label, maxTextWidth - 6) + "...";
            }
            int color = !enabled ? UiTheme.TEXT_DISABLED
                : row.item.selected || hovered ? UiTheme.TEXT_SELECTED : UiTheme.TEXT;
            UiSprites.enableBlend();
            font.drawStringWithShadow(display, cursor, rowY + (rowHeight - 8) / 2, color);
            if (row.item.hasChildren()) {
                UiIcon arrow = row.item.expanded ? UiIcons.EXPAND_MORE : UiIcons.CHEVRON_RIGHT;
                arrow.render(rowX + rowWidth - 14, rowY + (rowHeight - 12) / 2, 10, 12);
            }
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private Row rowAt(int mouseX, int mouseY) {
        rebuildRows();
        if (!inside(mouseX, mouseY, x, y, width, height)) {
            return null;
        }
        int innerWidth = Math.max(0, width - padding * 2);
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int rowY = y + padding + i * (rowHeight + gap) - scroll;
            if (rowY + rowHeight < y || rowY > y + height) {
                continue;
            }
            int rowX = x + padding + row.depth * indent;
            int rowWidth = Math.max(0, innerWidth - row.depth * indent);
            if (mouseX >= rowX && mouseX < rowX + rowWidth && mouseY >= rowY && mouseY < rowY + rowHeight) {
                return row;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0) {
            return false;
        }
        Row row = rowAt(mouseX, mouseY);
        if (row == null) {
            return false;
        }
        if (row.item.hasChildren()) {
            row.item.expanded = !row.item.expanded;
            rebuildRows();
        }
        if (row.item.onPress != null) {
            UiSounds.playClick();
            row.item.onPress.run();
        } else if (row.item.hasChildren()) {
            UiSounds.playClick();
        }
        return true;
    }

    @Override
    public void mouseScrolled(int delta) {
        if (!visible || delta == 0 || maxScroll() == 0) {
            return;
        }
        scroll -= Integer.signum(delta) * (rowHeight + gap);
        scroll = Math.max(0, Math.min(maxScroll(), scroll));
    }
}
