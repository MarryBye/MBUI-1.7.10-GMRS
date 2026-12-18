package com.marrybye.mbui.ui;

import java.util.List;

import net.minecraft.client.gui.Gui;

/**
 * A grid of small square cells representing chunks (or any regular map cells).
 * Cells are colored by a provider, the hovered cell is highlighted, and an
 * optional tooltip provider supplies the lines shown for the hovered cell.
 */
public final class UiChunkMap extends UiComponent {

    public interface ColorProvider {

        int colorAt(int chunkX, int chunkZ);
    }

    public interface TooltipProvider {

        List<String> linesAt(int chunkX, int chunkZ);
    }

    public interface CellListener {

        void onCell(int chunkX, int chunkZ, int button);
    }

    private int columns = 16;
    private int rows = 16;
    private int cellSize = 8;
    private int gap = 0;
    private int originChunkX;
    private int originChunkZ;
    private ColorProvider colorProvider;
    private TooltipProvider tooltipProvider;
    private CellListener clickListener;
    private CellListener hoverListener;
    private boolean drawTooltip = true;
    private int hoveredChunkX = Integer.MIN_VALUE;
    private int hoveredChunkZ = Integer.MIN_VALUE;
    private boolean hovering;

    public UiChunkMap setGridSize(int columns, int rows) {
        this.columns = Math.max(1, columns);
        this.rows = Math.max(1, rows);
        return this;
    }

    public UiChunkMap setCellSize(int cellSize) {
        this.cellSize = Math.max(1, cellSize);
        return this;
    }

    public UiChunkMap setGap(int gap) {
        this.gap = Math.max(0, gap);
        return this;
    }

    public UiChunkMap setOrigin(int chunkX, int chunkZ) {
        this.originChunkX = chunkX;
        this.originChunkZ = chunkZ;
        return this;
    }

    public int getOriginChunkX() {
        return originChunkX;
    }

    public int getOriginChunkZ() {
        return originChunkZ;
    }

    public UiChunkMap setColorProvider(ColorProvider colorProvider) {
        this.colorProvider = colorProvider;
        return this;
    }

    public UiChunkMap setTooltipProvider(TooltipProvider tooltipProvider) {
        this.tooltipProvider = tooltipProvider;
        return this;
    }

    public UiChunkMap setClickListener(CellListener clickListener) {
        this.clickListener = clickListener;
        return this;
    }

    public UiChunkMap setHoverListener(CellListener hoverListener) {
        this.hoverListener = hoverListener;
        return this;
    }

    public UiChunkMap setDrawTooltip(boolean drawTooltip) {
        this.drawTooltip = drawTooltip;
        return this;
    }

    public int getHoveredChunkX() {
        return hoveredChunkX;
    }

    public int getHoveredChunkZ() {
        return hoveredChunkZ;
    }

    public boolean isHovering() {
        return hovering;
    }

    public int gridPixelWidth() {
        return columns * cellSize + Math.max(0, columns - 1) * gap;
    }

    public int gridPixelHeight() {
        return rows * cellSize + Math.max(0, rows - 1) * gap;
    }

    private int cellAt(int mouseX, int mouseY, int[] result) {
        int step = cellSize + gap;
        int localX = mouseX - x;
        int localY = mouseY - y;
        if (localX < 0 || localY < 0) {
            return -1;
        }
        int column = localX / step;
        int row = localY / step;
        if (column >= columns || row >= rows) {
            return -1;
        }
        if (localX - column * step >= cellSize || localY - row * step >= cellSize) {
            return -1;
        }
        result[0] = originChunkX + column;
        result[1] = originChunkZ + row;
        return 0;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        int[] cell = new int[2];
        boolean inside = enabled && inside(mouseX, mouseY, x, y, width, height);
        int newHoverX = Integer.MIN_VALUE;
        int newHoverZ = Integer.MIN_VALUE;
        if (inside && cellAt(mouseX, mouseY, cell) == 0) {
            newHoverX = cell[0];
            newHoverZ = cell[1];
        }
        hovering = newHoverX != Integer.MIN_VALUE;
        if (hovering && (newHoverX != hoveredChunkX || newHoverZ != hoveredChunkZ)) {
            hoveredChunkX = newHoverX;
            hoveredChunkZ = newHoverZ;
            if (hoverListener != null) {
                hoverListener.onCell(hoveredChunkX, hoveredChunkZ, -1);
            }
        } else if (!hovering) {
            hoveredChunkX = Integer.MIN_VALUE;
            hoveredChunkZ = Integer.MIN_VALUE;
        }

        int step = cellSize + gap;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                int chunkX = originChunkX + col;
                int chunkZ = originChunkZ + row;
                int color = colorProvider == null ? 0xFF202020 : colorProvider.colorAt(chunkX, chunkZ);
                int px = x + col * step;
                int py = y + row * step;
                Gui.drawRect(px, py, px + cellSize, py + cellSize, color);
            }
        }
        if (hovering) {
            int col = hoveredChunkX - originChunkX;
            int row = hoveredChunkZ - originChunkZ;
            int px = x + col * step;
            int py = y + row * step;
            Gui.drawRect(px, py, px + cellSize, py + 1, 0xFFFFFFFF);
            Gui.drawRect(px, py + cellSize - 1, px + cellSize, py + cellSize, 0xFFFFFFFF);
            Gui.drawRect(px, py, px + 1, py + cellSize, 0xFFFFFFFF);
            Gui.drawRect(px + cellSize - 1, py, px + cellSize, py + cellSize, 0xFFFFFFFF);
            if (drawTooltip && tooltipProvider != null) {
                List<String> lines = tooltipProvider.linesAt(hoveredChunkX, hoveredChunkZ);
                if (lines != null && !lines.isEmpty()) {
                    UiTooltip.draw(lines, mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        int[] cell = new int[2];
        if (cellAt(mouseX, mouseY, cell) == 0) {
            if (clickListener != null) {
                clickListener.onCell(cell[0], cell[1], button);
            }
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {}
}
