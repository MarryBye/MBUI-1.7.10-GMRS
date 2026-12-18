package com.marrybye.mbui.ui;

import java.nio.ByteBuffer;
import java.util.List;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Texture-backed map of chunk cells. The whole visible area is rendered as a
 * single texture, so zooming far out does not add one draw call per cell. The
 * component samples the color provider at chunk centers, adapts the texture
 * resolution to the zoom level and keeps the texture cached across frames,
 * rebuilding only the affected strips while panning.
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

    public interface ContextMenuProvider {

        List<UiContextMenu.Item> itemsAt(int chunkX, int chunkZ);
    }

    private static final float DEFAULT_MIN_ZOOM = 0.0625F;
    private static final float DEFAULT_MAX_ZOOM = 64.0F;
    private static final int DEFAULT_MAX_TEXELS = 8192;
    private static final int MAX_TEXTURE_DIMENSION = 4096;
    private static final float GRID_MIN_ZOOM = 4.0F;

    private double centerChunkX = 0.5D;
    private double centerChunkZ = 0.5D;
    private float zoom = 8.0F;
    private float minZoom = DEFAULT_MIN_ZOOM;
    private float maxZoom = DEFAULT_MAX_ZOOM;
    private int maxTexels = DEFAULT_MAX_TEXELS;
    private boolean drawGrid = true;
    private ColorProvider colorProvider;
    private TooltipProvider tooltipProvider;
    private CellListener clickListener;
    private CellListener hoverListener;
    private ContextMenuProvider contextMenuProvider;
    private final UiContextMenu contextMenu = new UiContextMenu();
    private boolean drawTooltip = true;
    private int hoveredChunkX = Integer.MIN_VALUE;
    private int hoveredChunkZ = Integer.MIN_VALUE;
    private boolean hovering;

    private int textureId;
    private int textureWidth;
    private int textureHeight;
    private int texColumns;
    private int texRows;
    private int texStep = 1;
    private int texFirstGroupX;
    private int texFirstGroupZ;
    private int[] texelColors;
    private ByteBuffer uploadBuffer;
    private boolean textureDirty = true;

    private int gridColumns;
    private int gridRows;
    private int gridStep = 1;
    private int gridFirstGroupX;
    private int gridFirstGroupZ;

    /**
     * Centers the map on the given chunk. Integer chunk coordinates are exact
     * chunk centers.
     */
    public UiChunkMap setCenterChunk(int chunkX, int chunkZ) {
        this.centerChunkX = chunkX + 0.5D;
        this.centerChunkZ = chunkZ + 0.5D;
        return this;
    }

    /** Returns the chunk containing the viewport center. */
    public int getCenterChunkX() {
        return (int) Math.floor(centerChunkX);
    }

    /** Returns the chunk containing the viewport center. */
    public int getCenterChunkZ() {
        return (int) Math.floor(centerChunkZ);
    }

    /** Screen pixels per chunk. Values below 1 zoom out and aggregate chunks per texel. */
    public UiChunkMap setZoom(float pixelsPerChunk) {
        float clamped = Math.max(minZoom, Math.min(maxZoom, pixelsPerChunk));
        if (pixelsPerChunk > 0.0F && !Float.isInfinite(pixelsPerChunk)) {
            this.zoom = clamped;
        } else if (Float.isInfinite(pixelsPerChunk)) {
            this.zoom = maxZoom;
        } else {
            this.zoom = minZoom;
        }
        return this;
    }

    public float getZoom() {
        return zoom;
    }

    public UiChunkMap setZoomLimits(float min, float max) {
        float safeMin = Math.max(0.0001F, Math.min(min, max));
        float safeMax = Math.max(safeMin, Math.max(min, max));
        this.minZoom = safeMin;
        this.maxZoom = safeMax;
        if (zoom < minZoom) {
            zoom = minZoom;
        } else if (zoom > maxZoom) {
            zoom = maxZoom;
        }
        return this;
    }

    /** Changes the zoom by power-of-two steps around the component center. */
    public boolean zoomBy(int steps) {
        return zoomBy(steps, x + width / 2, y + height / 2);
    }

    /** Changes the zoom by power-of-two steps while keeping the anchor point fixed. */
    public boolean zoomBy(int steps, int anchorX, int anchorY) {
        if (steps == 0 || width <= 0 || height <= 0) {
            return false;
        }
        double factor = Math.pow(2.0D, steps);
        double target = zoom * factor;
        float newZoom;
        if (target <= 0.0D) {
            newZoom = minZoom;
        } else if (Double.isInfinite(target) || target > maxZoom) {
            newZoom = maxZoom;
        } else if (target < minZoom) {
            newZoom = minZoom;
        } else {
            newZoom = (float) target;
        }
        if (Math.abs(newZoom - zoom) < 1.0E-6F) {
            return false;
        }
        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        double anchorPixelX = anchorX + 0.5D;
        double anchorPixelY = anchorY + 0.5D;
        double anchorChunkX = centerChunkX + (anchorPixelX - screenCenterX) / zoom;
        double anchorChunkZ = centerChunkZ + (anchorPixelY - screenCenterY) / zoom;
        zoom = newZoom;
        centerChunkX = anchorChunkX - (anchorPixelX - screenCenterX) / zoom;
        centerChunkZ = anchorChunkZ - (anchorPixelY - screenCenterY) / zoom;
        return true;
    }

    /** Moves the camera by the given number of chunks. Positive X moves right, positive Z moves down. */
    public void panChunks(double deltaChunkX, double deltaChunkZ) {
        centerChunkX += deltaChunkX;
        centerChunkZ += deltaChunkZ;
    }

    public double getVisibleChunkWidth() {
        return zoom > 0.0F ? width / (double) zoom : 0.0D;
    }

    public double getVisibleChunkHeight() {
        return zoom > 0.0F ? height / (double) zoom : 0.0D;
    }

    public UiChunkMap setMaxTexels(int maxTexels) {
        this.maxTexels = Math.max(256, maxTexels);
        return this;
    }

    public UiChunkMap setDrawGrid(boolean drawGrid) {
        this.drawGrid = drawGrid;
        return this;
    }

    public UiChunkMap setColorProvider(ColorProvider colorProvider) {
        this.colorProvider = colorProvider;
        this.textureDirty = true;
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

    public UiChunkMap setContextMenuProvider(ContextMenuProvider contextMenuProvider) {
        this.contextMenuProvider = contextMenuProvider;
        return this;
    }

    public UiContextMenu getContextMenu() {
        return contextMenu;
    }

    public boolean isContextMenuOpen() {
        return contextMenu.isOpen();
    }

    public boolean closeContextMenu() {
        if (!contextMenu.isOpen()) {
            return false;
        }
        contextMenu.close();
        return true;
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

    /** Marks the cached texture dirty after the color provider's data changes. */
    public void invalidate() {
        this.textureDirty = true;
    }

    /** Releases the OpenGL texture. Call from the GUI's {@code onGuiClosed}. */
    public void dispose() {
        contextMenu.close();
        if (textureId != 0) {
            GL11.glDeleteTextures(textureId);
            textureId = 0;
        }
        textureWidth = 0;
        textureHeight = 0;
        texColumns = 0;
        texRows = 0;
        texelColors = null;
        uploadBuffer = null;
        textureDirty = true;
    }

    private boolean chunkAt(int mouseX, int mouseY, int[] result) {
        if (width <= 0 || height <= 0 || zoom <= 0.0F) {
            return false;
        }
        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        double chunkX = centerChunkX + (mouseX + 0.5D - screenCenterX) / zoom;
        double chunkZ = centerChunkZ + (mouseY + 0.5D - screenCenterY) / zoom;
        result[0] = (int) Math.floor(chunkX);
        result[1] = (int) Math.floor(chunkZ);
        return true;
    }

    private double viewLeft() {
        return centerChunkX - width / (2.0D * zoom);
    }

    private double viewRight() {
        return centerChunkX + width / (2.0D * zoom);
    }

    private double viewTop() {
        return centerChunkZ - height / (2.0D * zoom);
    }

    private double viewBottom() {
        return centerChunkZ + height / (2.0D * zoom);
    }

    private void computeGrid() {
        int firstChunkX = (int) Math.floor(viewLeft());
        int lastChunkX = (int) Math.ceil(viewRight()) - 1;
        int firstChunkZ = (int) Math.floor(viewTop());
        int lastChunkZ = (int) Math.ceil(viewBottom()) - 1;
        int step = 1;
        while (true) {
            int firstGroupX = Math.floorDiv(firstChunkX, step) * step;
            int firstGroupZ = Math.floorDiv(firstChunkZ, step) * step;
            long columns = ((long) lastChunkX - firstGroupX) / step + 1L;
            long rows = ((long) lastChunkZ - firstGroupZ) / step + 1L;
            if (columns < 1L) {
                columns = 1L;
            }
            if (rows < 1L) {
                rows = 1L;
            }
            if (columns * rows <= maxTexels && columns <= MAX_TEXTURE_DIMENSION && rows <= MAX_TEXTURE_DIMENSION) {
                gridColumns = (int) columns;
                gridRows = (int) rows;
                gridStep = step;
                gridFirstGroupX = firstGroupX;
                gridFirstGroupZ = firstGroupZ;
                return;
            }
            if (step >= (1 << 20)) {
                gridColumns = (int) Math.min(columns, MAX_TEXTURE_DIMENSION);
                gridRows = (int) Math.min(rows, MAX_TEXTURE_DIMENSION);
                gridStep = step;
                gridFirstGroupX = firstGroupX;
                gridFirstGroupZ = firstGroupZ;
                return;
            }
            step <<= 1;
        }
    }

    private int sampleColor(int groupStartChunkX, int groupStartChunkZ, int step) {
        int chunkX = groupStartChunkX + step / 2;
        int chunkZ = groupStartChunkZ + step / 2;
        return colorProvider == null ? UiTheme.MAP_BACKGROUND : colorProvider.colorAt(chunkX, chunkZ);
    }

    private void ensureTexture() {
        if (width <= 0 || height <= 0) {
            return;
        }
        computeGrid();
        if (!textureDirty && textureId != 0
            && gridStep == texStep
            && gridColumns == texColumns
            && gridRows == texRows) {
            long columnShift = ((long) texFirstGroupX - gridFirstGroupX) / gridStep;
            long rowShift = ((long) texFirstGroupZ - gridFirstGroupZ) / gridStep;
            if (columnShift == 0L && rowShift == 0L) {
                return;
            }
            if (Math.abs(columnShift) < texColumns && Math.abs(rowShift) < texRows) {
                shiftTextureData((int) columnShift, (int) rowShift, gridFirstGroupX, gridFirstGroupZ);
                texFirstGroupX = gridFirstGroupX;
                texFirstGroupZ = gridFirstGroupZ;
                uploadTexture();
                return;
            }
        }

        texStep = gridStep;
        texColumns = gridColumns;
        texRows = gridRows;
        texFirstGroupX = gridFirstGroupX;
        texFirstGroupZ = gridFirstGroupZ;
        int count = texColumns * texRows;
        if (texelColors == null || texelColors.length != count) {
            texelColors = new int[count];
        }
        int index = 0;
        for (int row = 0; row < texRows; row++) {
            int groupZ = texFirstGroupZ + row * texStep;
            for (int column = 0; column < texColumns; column++) {
                texelColors[index++] = sampleColor(texFirstGroupX + column * texStep, groupZ, texStep);
            }
        }
        uploadTexture();
        textureDirty = false;
    }

    private void shiftTextureData(int columnShift, int rowShift, int newFirstGroupX, int newFirstGroupZ) {
        int oldFirstGroupX = texFirstGroupX;
        int oldFirstGroupZ = texFirstGroupZ;

        if (columnShift != 0) {
            for (int row = 0; row < texRows; row++) {
                int rowOffset = row * texColumns;
                if (columnShift > 0) {
                    System.arraycopy(
                        texelColors,
                        rowOffset,
                        texelColors,
                        rowOffset + columnShift,
                        texColumns - columnShift);
                } else {
                    System.arraycopy(
                        texelColors,
                        rowOffset - columnShift,
                        texelColors,
                        rowOffset,
                        texColumns + columnShift);
                }
            }
            int fromColumn = columnShift > 0 ? 0 : texColumns + columnShift;
            int toColumn = columnShift > 0 ? columnShift : texColumns;
            for (int row = 0; row < texRows; row++) {
                int groupZ = oldFirstGroupZ + row * texStep;
                int rowOffset = row * texColumns;
                for (int column = fromColumn; column < toColumn; column++) {
                    texelColors[rowOffset + column] = sampleColor(newFirstGroupX + column * texStep, groupZ, texStep);
                }
            }
        }

        if (rowShift != 0) {
            if (rowShift > 0) {
                System.arraycopy(texelColors, 0, texelColors, rowShift * texColumns, (texRows - rowShift) * texColumns);
            } else {
                System
                    .arraycopy(texelColors, -rowShift * texColumns, texelColors, 0, (texRows + rowShift) * texColumns);
            }
            int fromRow = rowShift > 0 ? 0 : texRows + rowShift;
            int toRow = rowShift > 0 ? rowShift : texRows;
            for (int row = fromRow; row < toRow; row++) {
                int groupZ = newFirstGroupZ + row * texStep;
                int rowOffset = row * texColumns;
                for (int column = 0; column < texColumns; column++) {
                    texelColors[rowOffset + column] = sampleColor(newFirstGroupX + column * texStep, groupZ, texStep);
                }
            }
        }
    }

    private void uploadTexture() {
        int count = texColumns * texRows;
        int bytes = count * 4;
        if (uploadBuffer == null || uploadBuffer.capacity() < bytes) {
            uploadBuffer = BufferUtils.createByteBuffer(bytes);
        }
        uploadBuffer.clear();
        for (int i = 0; i < count; i++) {
            int color = texelColors[i];
            uploadBuffer.put((byte) (color >> 16));
            uploadBuffer.put((byte) (color >> 8));
            uploadBuffer.put((byte) color);
            uploadBuffer.put((byte) (color >>> 24));
        }
        uploadBuffer.flip();

        if (textureId == 0) {
            textureId = GL11.glGenTextures();
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        if (textureWidth != texColumns || textureHeight != texRows) {
            GL11.glTexImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                GL11.GL_RGBA,
                texColumns,
                texRows,
                0,
                GL11.GL_RGBA,
                GL11.GL_UNSIGNED_BYTE,
                uploadBuffer);
            textureWidth = texColumns;
            textureHeight = texRows;
        } else {
            GL11.glTexSubImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                0,
                0,
                texColumns,
                texRows,
                GL11.GL_RGBA,
                GL11.GL_UNSIGNED_BYTE,
                uploadBuffer);
        }
        int filter = texStep == 1 ? GL11.GL_NEAREST : GL11.GL_LINEAR;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
    }

    private void drawMapTexture() {
        if (textureId == 0) {
            return;
        }
        double gridWidth = (double) texColumns * texStep;
        double gridHeight = (double) texRows * texStep;
        float u0 = clamp01((float) ((viewLeft() - texFirstGroupX) / gridWidth));
        float u1 = clamp01((float) ((viewRight() - texFirstGroupX) / gridWidth));
        float v0 = clamp01((float) ((viewTop() - texFirstGroupZ) / gridHeight));
        float v1 = clamp01((float) ((viewBottom() - texFirstGroupZ) / gridHeight));

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        UiSprites.enableBlend();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0.0D, u0, v1);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, u1, v1);
        tessellator.addVertexWithUV(x + width, y, 0.0D, u1, v0);
        tessellator.addVertexWithUV(x, y, 0.0D, u0, v0);
        tessellator.draw();
    }

    private void drawGridOverlay() {
        if (!drawGrid || texStep != 1 || zoom < GRID_MIN_ZOOM) {
            return;
        }
        double left = viewLeft();
        double right = viewRight();
        double top = viewTop();
        double bottom = viewBottom();
        int firstBoundaryX = (int) Math.floor(left) + 1;
        int lastBoundaryX = (int) Math.ceil(right) - 1;
        int firstBoundaryZ = (int) Math.floor(top) + 1;
        int lastBoundaryZ = (int) Math.ceil(bottom) - 1;
        int verticalLines = Math.max(0, lastBoundaryX - firstBoundaryX + 1);
        int horizontalLines = Math.max(0, lastBoundaryZ - firstBoundaryZ + 1);
        if (verticalLines + horizontalLines == 0 || verticalLines + horizontalLines > 1024) {
            return;
        }

        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        float alpha = ((UiTheme.MAP_GRID >>> 24) & 255) / 255.0F;
        float red = ((UiTheme.MAP_GRID >>> 16) & 255) / 255.0F;
        float green = ((UiTheme.MAP_GRID >>> 8) & 255) / 255.0F;
        float blue = (UiTheme.MAP_GRID & 255) / 255.0F;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        UiSprites.enableBlend();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glColor4f(red, green, blue, alpha);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (int boundary = firstBoundaryX; boundary <= lastBoundaryX; boundary++) {
            int screenX = (int) Math.round(screenCenterX + (boundary - centerChunkX) * zoom);
            if (screenX <= x || screenX >= x + width) {
                continue;
            }
            tessellator.addVertex(screenX, y, 0.0D);
            tessellator.addVertex(screenX, y + height, 0.0D);
            tessellator.addVertex(screenX + 1, y + height, 0.0D);
            tessellator.addVertex(screenX + 1, y, 0.0D);
        }
        for (int boundary = firstBoundaryZ; boundary <= lastBoundaryZ; boundary++) {
            int screenY = (int) Math.round(screenCenterY + (boundary - centerChunkZ) * zoom);
            if (screenY <= y || screenY >= y + height) {
                continue;
            }
            tessellator.addVertex(x, screenY, 0.0D);
            tessellator.addVertex(x + width, screenY, 0.0D);
            tessellator.addVertex(x + width, screenY + 1, 0.0D);
            tessellator.addVertex(x, screenY + 1, 0.0D);
        }
        tessellator.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawHoverHighlight() {
        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        double chunkScreenX0 = screenCenterX + (hoveredChunkX - centerChunkX) * zoom;
        double chunkScreenY0 = screenCenterY + (hoveredChunkZ - centerChunkZ) * zoom;
        double chunkScreenX1 = chunkScreenX0 + zoom;
        double chunkScreenY1 = chunkScreenY0 + zoom;

        int left = Math.max(x, (int) Math.floor(chunkScreenX0));
        int top = Math.max(y, (int) Math.floor(chunkScreenY0));
        int right = Math.min(x + width - 1, (int) Math.ceil(chunkScreenX1) - 1);
        int bottom = Math.min(y + height - 1, (int) Math.ceil(chunkScreenY1) - 1);
        if (right < left) {
            right = left;
        }
        if (bottom < top) {
            bottom = top;
        }
        int color = UiTheme.MAP_HOVER;
        Gui.drawRect(left, top, right + 1, top + 1, color);
        Gui.drawRect(left, bottom, right + 1, bottom + 1, color);
        Gui.drawRect(left, top, left + 1, bottom + 1, color);
        Gui.drawRect(right, top, right + 1, bottom + 1, color);
    }

    private static float clamp01(float value) {
        return value < 0.0F ? 0.0F : (value > 1.0F ? 1.0F : value);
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
        if (inside && chunkAt(mouseX, mouseY, cell)) {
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

        if (width <= 0 || height <= 0) {
            return;
        }
        ensureTexture();
        drawMapTexture();
        drawGridOverlay();
        if (hovering) {
            drawHoverHighlight();
            if (drawTooltip && tooltipProvider != null && !contextMenu.isOpen()) {
                List<String> lines = tooltipProvider.linesAt(hoveredChunkX, hoveredChunkZ);
                if (lines != null && !lines.isEmpty()) {
                    UiTooltip.draw(lines, mouseX, mouseY);
                }
            }
        }
        if (contextMenu.isOpen()) {
            contextMenu.render(mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (contextMenu.isOpen()) {
            return contextMenu.mouseClicked(mouseX, mouseY, button);
        }
        if (!visible || !enabled || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        int[] cell = new int[2];
        if (chunkAt(mouseX, mouseY, cell)) {
            if (clickListener != null) {
                clickListener.onCell(cell[0], cell[1], button);
            }
            if (button == 1 && contextMenuProvider != null) {
                List<UiContextMenu.Item> items = contextMenuProvider.itemsAt(cell[0], cell[1]);
                if (items != null && !items.isEmpty()) {
                    contextMenu.setItems(items);
                    contextMenu.open(mouseX, mouseY);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {}
}
