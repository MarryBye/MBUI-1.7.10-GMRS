package com.marrybye.mbui.ui;

import java.nio.ByteBuffer;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Texture-backed zoomable map. The whole visible area is rendered as one
 * texture, so panning and zooming far out never add one draw call per cell.
 *
 * <p>
 * The map has two cell granularities. At far zoom a cell is a whole region
 * ({@link #getRegionSizeChunks()} chunks square); zooming in past
 * {@link #getChunkDetailZoom()} subdivides every region into chunk cells and
 * only then draws the chunk grid. Hover, tooltip, click and context-menu
 * callbacks receive the active cell coordinates together with a boolean that
 * tells the owner whether the cell is a region or a chunk. Legacy chunk-only
 * providers remain supported.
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

    /** Cell color provider; {@code region} is true for region cells and false for chunk cells. */
    public interface CellColorProvider {

        int colorAt(int cellX, int cellZ, boolean region);
    }

    public interface CellTooltipProvider {

        List<String> linesAt(int cellX, int cellZ, boolean region);
    }

    public interface CellActivationListener {

        void onCell(int cellX, int cellZ, boolean region, int button);
    }

    public interface CellContextMenuProvider {

        List<UiContextMenu.Item> itemsAt(int cellX, int cellZ, boolean region);
    }

    /** Optional map marker anchored in continuous chunk coordinates (chunk centers are integers + 0.5). */
    public static final class Marker {

        private final double chunkX;
        private final double chunkZ;
        private final int color;
        private final int size;

        public Marker(double chunkX, double chunkZ, int color) {
            this(chunkX, chunkZ, color, 3);
        }

        public Marker(double chunkX, double chunkZ, int color, int size) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.color = color;
            this.size = Math.max(1, size);
        }

        public double getChunkX() {
            return chunkX;
        }

        public double getChunkZ() {
            return chunkZ;
        }

        public int getColor() {
            return color;
        }

        public int getSize() {
            return size;
        }
    }

    public interface MarkerProvider {

        List<Marker> markers();
    }

    public interface CellDoubleClickListener {

        void onDoubleClick(int cellX, int cellZ, boolean region);
    }

    /**
     * Optional world-anchored raster layer drawn instead of the cell texture. The layer is queried every frame and
     * uploaded again only when the provider returns a different instance, so background generators can publish a new
     * immutable snapshot when ready.
     */
    public interface RasterLayerProvider {

        RasterLayer getRasterLayer();
    }

    /** Immutable ARGB raster mapped to continuous chunk coordinates. */
    public static final class RasterLayer {

        private final int[] pixels;
        private final int width;
        private final int height;
        private final double minChunkX;
        private final double minChunkZ;
        private final double maxChunkX;
        private final double maxChunkZ;

        public RasterLayer(int[] pixels, int width, int height, double minChunkX, double minChunkZ, double maxChunkX,
            double maxChunkZ) {
            this.pixels = pixels;
            this.width = width;
            this.height = height;
            this.minChunkX = minChunkX;
            this.minChunkZ = minChunkZ;
            this.maxChunkX = maxChunkX;
            this.maxChunkZ = maxChunkZ;
        }

        public int[] getPixels() {
            return pixels;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        public double getMinChunkX() {
            return minChunkX;
        }

        public double getMinChunkZ() {
            return minChunkZ;
        }

        public double getMaxChunkX() {
            return maxChunkX;
        }

        public double getMaxChunkZ() {
            return maxChunkZ;
        }
    }

    private static final float DEFAULT_MIN_ZOOM = 0.0625F;
    private static final float DEFAULT_MAX_ZOOM = 64.0F;
    private static final int DEFAULT_MAX_TEXELS = 8192;
    private static final int MAX_TEXTURE_DIMENSION = 4096;
    private static final float GRID_MIN_ZOOM = 4.0F;
    private static final int DEFAULT_REGION_SIZE_CHUNKS = 8;
    private static final float DEFAULT_CHUNK_DETAIL_ZOOM = 4.0F;

    private double centerChunkX = 0.5D;
    private double centerChunkZ = 0.5D;
    private float zoom = 8.0F;
    private float minZoom = DEFAULT_MIN_ZOOM;
    private float maxZoom = DEFAULT_MAX_ZOOM;
    private int maxTexels = DEFAULT_MAX_TEXELS;
    private int regionSizeChunks = DEFAULT_REGION_SIZE_CHUNKS;
    private float chunkDetailZoom = DEFAULT_CHUNK_DETAIL_ZOOM;
    private Boolean regionViewOverride;
    private boolean drawGrid = true;
    private CellColorProvider cellColorProvider;
    private ColorProvider colorProvider;
    private CellTooltipProvider cellTooltipProvider;
    private TooltipProvider tooltipProvider;
    private CellActivationListener cellClickListener;
    private CellDoubleClickListener cellDoubleClickListener;
    private CellActivationListener cellHoverListener;
    private CellListener clickListener;
    private CellListener hoverListener;
    private CellContextMenuProvider cellContextMenuProvider;
    private ContextMenuProvider contextMenuProvider;
    private MarkerProvider markerProvider;
    private RasterLayerProvider rasterLayerProvider;
    private final UiContextMenu contextMenu = new UiContextMenu();
    private boolean drawTooltip = true;
    private boolean drawHoverHighlight = true;
    private int tooltipMaxWidth = 220;
    private int hoveredChunkX = Integer.MIN_VALUE;
    private int hoveredChunkZ = Integer.MIN_VALUE;
    private int hoveredCellX = Integer.MIN_VALUE;
    private int hoveredCellZ = Integer.MIN_VALUE;
    private boolean hoveredRegion;
    private boolean hovering;
    private boolean hasSelectedCell;
    private int selectedCellX;
    private int selectedCellZ;
    private boolean selectedRegion;
    private long lastLeftClickTime;
    private int lastLeftClickCellX = Integer.MIN_VALUE;
    private int lastLeftClickCellZ = Integer.MIN_VALUE;
    private boolean lastLeftClickRegion;

    private int textureId;
    private int textureWidth;
    private int textureHeight;
    private int texColumns;
    private int texRows;
    private int texStep = 1;
    private int texFirstCellX;
    private int texFirstCellZ;
    private boolean texRegionView;
    private int texRegionSize = DEFAULT_REGION_SIZE_CHUNKS;
    private int[] texelColors;
    private int rasterTextureId;
    private int rasterTextureWidth;
    private int rasterTextureHeight;
    private RasterLayer currentRasterLayer;
    private RasterLayer uploadedRasterLayer;
    private ByteBuffer uploadBuffer;
    private boolean textureDirty = true;

    private int gridColumns;
    private int gridRows;
    private int gridStep = 1;
    private int gridFirstCellX;
    private int gridFirstCellZ;
    private boolean gridRegionView;
    private int gridRegionSize = DEFAULT_REGION_SIZE_CHUNKS;

    /**
     * Centers the map on the given chunk. Integer chunk coordinates are exact
     * chunk centers.
     */
    public UiChunkMap setCenterChunk(int chunkX, int chunkZ) {
        this.centerChunkX = chunkX + 0.5D;
        this.centerChunkZ = chunkZ + 0.5D;
        return this;
    }

    /** Places the viewport center at exact continuous chunk coordinates (chunk boundaries are integers). */
    public UiChunkMap setViewCenter(double chunkX, double chunkZ) {
        this.centerChunkX = chunkX;
        this.centerChunkZ = chunkZ;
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

    /** Exact continuous chunk X at the viewport center. */
    public double getViewCenterChunkX() {
        return centerChunkX;
    }

    /** Exact continuous chunk Z at the viewport center. */
    public double getViewCenterChunkZ() {
        return centerChunkZ;
    }

    public double getViewLeftChunkX() {
        return viewLeftChunks();
    }

    public double getViewRightChunkX() {
        return viewRightChunks();
    }

    public double getViewTopChunkZ() {
        return viewTopChunks();
    }

    public double getViewBottomChunkZ() {
        return viewBottomChunks();
    }

    /** Screen pixels per chunk. Values below 1 zoom out and aggregate cells per texel. */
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

    /** Number of chunks along one side of a region cell. */
    public UiChunkMap setRegionSizeChunks(int regionSizeChunks) {
        int safe = Math.max(1, Math.min(64, regionSizeChunks));
        if (this.regionSizeChunks != safe) {
            this.regionSizeChunks = safe;
            this.textureDirty = true;
            clearHover();
        }
        return this;
    }

    public int getRegionSizeChunks() {
        return regionSizeChunks;
    }

    /** Pixels per chunk at and above which a region cell subdivides into chunk cells. */
    public UiChunkMap setChunkDetailZoom(float chunkDetailZoom) {
        float safe = Math.max(minZoom, Math.min(maxZoom, chunkDetailZoom));
        if (this.chunkDetailZoom != safe) {
            this.chunkDetailZoom = safe;
            this.textureDirty = true;
            clearHover();
        }
        return this;
    }

    public float getChunkDetailZoom() {
        return chunkDetailZoom;
    }

    /** Forces region or chunk cell granularity independently of zoom; overrides the automatic zoom threshold. */
    public UiChunkMap setRegionView(boolean region) {
        Boolean value = Boolean.valueOf(region);
        if (!value.equals(regionViewOverride)) {
            regionViewOverride = value;
            textureDirty = true;
            clearHover();
        }
        return this;
    }

    /** Restores automatic region/chunk switching by zoom. */
    public UiChunkMap clearRegionViewOverride() {
        if (regionViewOverride != null) {
            regionViewOverride = null;
            textureDirty = true;
            clearHover();
        }
        return this;
    }

    /** True while regions are shown as single cells; false when chunks are individually visible. */
    public boolean isRegionView() {
        if (regionViewOverride != null) {
            return regionViewOverride.booleanValue();
        }
        return zoom < chunkDetailZoom;
    }

    /** Center chunk of a region cell. */
    public int regionCenterChunk(int regionCoord) {
        return regionCoord * regionSizeChunks + regionSizeChunks / 2;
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
        int safe = Math.max(256, maxTexels);
        if (this.maxTexels != safe) {
            this.maxTexels = safe;
            this.textureDirty = true;
        }
        return this;
    }

    public UiChunkMap setDrawGrid(boolean drawGrid) {
        this.drawGrid = drawGrid;
        return this;
    }

    /** Legacy chunk color provider. Region cells sample the center chunk of the region. */
    public UiChunkMap setColorProvider(ColorProvider colorProvider) {
        this.colorProvider = colorProvider;
        this.textureDirty = true;
        return this;
    }

    public UiChunkMap setCellColorProvider(CellColorProvider cellColorProvider) {
        this.cellColorProvider = cellColorProvider;
        this.textureDirty = true;
        return this;
    }

    public UiChunkMap setTooltipProvider(TooltipProvider tooltipProvider) {
        this.tooltipProvider = tooltipProvider;
        return this;
    }

    public UiChunkMap setCellTooltipProvider(CellTooltipProvider cellTooltipProvider) {
        this.cellTooltipProvider = cellTooltipProvider;
        return this;
    }

    public UiChunkMap setClickListener(CellListener clickListener) {
        this.clickListener = clickListener;
        return this;
    }

    public UiChunkMap setCellClickListener(CellActivationListener cellClickListener) {
        this.cellClickListener = cellClickListener;
        return this;
    }

    public UiChunkMap setHoverListener(CellListener hoverListener) {
        this.hoverListener = hoverListener;
        return this;
    }

    public UiChunkMap setCellHoverListener(CellActivationListener cellHoverListener) {
        this.cellHoverListener = cellHoverListener;
        return this;
    }

    public UiChunkMap setContextMenuProvider(ContextMenuProvider contextMenuProvider) {
        this.contextMenuProvider = contextMenuProvider;
        return this;
    }

    public UiChunkMap setCellContextMenuProvider(CellContextMenuProvider cellContextMenuProvider) {
        this.cellContextMenuProvider = cellContextMenuProvider;
        return this;
    }

    /** Optional overlay markers; the provider is queried while rendering and not cached by the component. */
    public UiChunkMap setMarkerProvider(MarkerProvider markerProvider) {
        this.markerProvider = markerProvider;
        return this;
    }

    public UiChunkMap setCellDoubleClickListener(CellDoubleClickListener cellDoubleClickListener) {
        this.cellDoubleClickListener = cellDoubleClickListener;
        return this;
    }

    /** Draws a world-anchored raster layer supplied by the provider instead of the built-in cell texture. */
    public UiChunkMap setRasterLayerProvider(RasterLayerProvider rasterLayerProvider) {
        this.rasterLayerProvider = rasterLayerProvider;
        this.uploadedRasterLayer = null;
        return this;
    }

    /** Selects the active cell highlighted by the selection square. */
    public UiChunkMap setSelectedCell(int cellX, int cellZ, boolean region) {
        this.selectedCellX = cellX;
        this.selectedCellZ = cellZ;
        this.selectedRegion = region;
        this.hasSelectedCell = true;
        return this;
    }

    public UiChunkMap clearSelectedCell() {
        this.hasSelectedCell = false;
        return this;
    }

    public boolean hasSelectedCell() {
        return hasSelectedCell;
    }

    public int getSelectedCellX() {
        return selectedCellX;
    }

    public int getSelectedCellZ() {
        return selectedCellZ;
    }

    public boolean isSelectedRegion() {
        return selectedRegion;
    }

    public UiChunkMap setDrawHoverHighlight(boolean drawHoverHighlight) {
        this.drawHoverHighlight = drawHoverHighlight;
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

    public UiChunkMap setTooltipMaxWidth(int tooltipMaxWidth) {
        this.tooltipMaxWidth = Math.max(60, tooltipMaxWidth);
        return this;
    }

    /** Actual chunk under the cursor. */
    public int getHoveredChunkX() {
        return hoveredChunkX;
    }

    /** Actual chunk under the cursor. */
    public int getHoveredChunkZ() {
        return hoveredChunkZ;
    }

    /** Active cell coordinate: region index in region view, chunk coordinate in chunk view. */
    public int getHoveredCellX() {
        return hoveredCellX;
    }

    /** Active cell coordinate: region index in region view, chunk coordinate in chunk view. */
    public int getHoveredCellZ() {
        return hoveredCellZ;
    }

    public boolean isHoveredRegion() {
        return hoveredRegion;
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
        if (rasterTextureId != 0) {
            GL11.glDeleteTextures(rasterTextureId);
            rasterTextureId = 0;
        }
        rasterTextureWidth = 0;
        rasterTextureHeight = 0;
        currentRasterLayer = null;
        uploadedRasterLayer = null;
        uploadBuffer = null;
        clearHover();
        hasSelectedCell = false;
        lastLeftClickTime = 0L;
        lastLeftClickCellX = Integer.MIN_VALUE;
        lastLeftClickCellZ = Integer.MIN_VALUE;
        textureDirty = true;
    }

    private void clearHover() {
        hoveredChunkX = Integer.MIN_VALUE;
        hoveredChunkZ = Integer.MIN_VALUE;
        hoveredCellX = Integer.MIN_VALUE;
        hoveredCellZ = Integer.MIN_VALUE;
        hoveredRegion = false;
        hovering = false;
    }

    private int activeCellSizeChunks() {
        return isRegionView() ? regionSizeChunks : 1;
    }

    /**
     * Fills {@code result} with actual chunk X/Z and active cell X/Z.
     * Result layout: 0 actual chunk X, 1 actual chunk Z, 2 active cell X,
     * 3 active cell Z.
     */
    private boolean cellAt(int mouseX, int mouseY, int[] result) {
        if (width <= 0 || height <= 0 || zoom <= 0.0F) {
            return false;
        }
        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        double chunkX = centerChunkX + (mouseX + 0.5D - screenCenterX) / zoom;
        double chunkZ = centerChunkZ + (mouseY + 0.5D - screenCenterY) / zoom;
        int actualChunkX = (int) Math.floor(chunkX);
        int actualChunkZ = (int) Math.floor(chunkZ);
        int cellSize = activeCellSizeChunks();
        result[0] = actualChunkX;
        result[1] = actualChunkZ;
        if (isRegionView()) {
            result[2] = Math.floorDiv(actualChunkX, cellSize);
            result[3] = Math.floorDiv(actualChunkZ, cellSize);
        } else {
            result[2] = actualChunkX;
            result[3] = actualChunkZ;
        }
        return true;
    }

    private double viewLeftChunks() {
        return centerChunkX - width / (2.0D * zoom);
    }

    private double viewRightChunks() {
        return centerChunkX + width / (2.0D * zoom);
    }

    private double viewTopChunks() {
        return centerChunkZ - height / (2.0D * zoom);
    }

    private double viewBottomChunks() {
        return centerChunkZ + height / (2.0D * zoom);
    }

    private double viewLeftCells() {
        return viewLeftChunks() / activeCellSizeChunks();
    }

    private double viewRightCells() {
        return viewRightChunks() / activeCellSizeChunks();
    }

    private double viewTopCells() {
        return viewTopChunks() / activeCellSizeChunks();
    }

    private double viewBottomCells() {
        return viewBottomChunks() / activeCellSizeChunks();
    }

    private void computeGrid() {
        int firstCellX = (int) Math.floor(viewLeftCells());
        int lastCellX = (int) Math.ceil(viewRightCells()) - 1;
        int firstCellZ = (int) Math.floor(viewTopCells());
        int lastCellZ = (int) Math.ceil(viewBottomCells()) - 1;
        int step = 1;
        while (true) {
            int firstGroupX = Math.floorDiv(firstCellX, step) * step;
            int firstGroupZ = Math.floorDiv(firstCellZ, step) * step;
            long columns = ((long) lastCellX - firstGroupX) / step + 1L;
            long rows = ((long) lastCellZ - firstGroupZ) / step + 1L;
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
                gridFirstCellX = firstGroupX;
                gridFirstCellZ = firstGroupZ;
                gridRegionView = isRegionView();
                gridRegionSize = regionSizeChunks;
                return;
            }
            if (step >= (1 << 20)) {
                gridColumns = (int) Math.min(columns, MAX_TEXTURE_DIMENSION);
                gridRows = (int) Math.min(rows, MAX_TEXTURE_DIMENSION);
                gridStep = step;
                gridFirstCellX = firstGroupX;
                gridFirstCellZ = firstGroupZ;
                gridRegionView = isRegionView();
                gridRegionSize = regionSizeChunks;
                return;
            }
            step <<= 1;
        }
    }

    private int colorAtCell(int cellX, int cellZ, boolean region) {
        if (cellColorProvider != null) {
            return cellColorProvider.colorAt(cellX, cellZ, region);
        }
        if (colorProvider != null) {
            if (region) {
                return colorProvider.colorAt(regionCenterChunk(cellX), regionCenterChunk(cellZ));
            }
            return colorProvider.colorAt(cellX, cellZ);
        }
        return UiTheme.MAP_BACKGROUND;
    }

    private int sampleColor(int groupStartCellX, int groupStartCellZ, int step, boolean region) {
        int cellX = groupStartCellX + step / 2;
        int cellZ = groupStartCellZ + step / 2;
        return colorAtCell(cellX, cellZ, region);
    }

    private void ensureTexture() {
        if (width <= 0 || height <= 0) {
            return;
        }
        computeGrid();
        if (!textureDirty && textureId != 0
            && gridStep == texStep
            && gridColumns == texColumns
            && gridRows == texRows
            && gridRegionView == texRegionView
            && gridRegionSize == texRegionSize) {
            long columnShift = ((long) texFirstCellX - gridFirstCellX) / gridStep;
            long rowShift = ((long) texFirstCellZ - gridFirstCellZ) / gridStep;
            if (columnShift == 0L && rowShift == 0L) {
                return;
            }
            if (Math.abs(columnShift) < texColumns && Math.abs(rowShift) < texRows) {
                shiftTextureData((int) columnShift, (int) rowShift, gridFirstCellX, gridFirstCellZ);
                texFirstCellX = gridFirstCellX;
                texFirstCellZ = gridFirstCellZ;
                uploadTexture();
                return;
            }
        }

        texStep = gridStep;
        texColumns = gridColumns;
        texRows = gridRows;
        texFirstCellX = gridFirstCellX;
        texFirstCellZ = gridFirstCellZ;
        texRegionView = gridRegionView;
        texRegionSize = gridRegionSize;
        int count = texColumns * texRows;
        if (texelColors == null || texelColors.length != count) {
            texelColors = new int[count];
        }
        int index = 0;
        for (int row = 0; row < texRows; row++) {
            int groupZ = texFirstCellZ + row * texStep;
            for (int column = 0; column < texColumns; column++) {
                texelColors[index++] = sampleColor(texFirstCellX + column * texStep, groupZ, texStep, texRegionView);
            }
        }
        uploadTexture();
        textureDirty = false;
    }

    private void shiftTextureData(int columnShift, int rowShift, int newFirstCellX, int newFirstCellZ) {
        int oldFirstCellX = texFirstCellX;
        int oldFirstCellZ = texFirstCellZ;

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
                int groupZ = oldFirstCellZ + row * texStep;
                int rowOffset = row * texColumns;
                for (int column = fromColumn; column < toColumn; column++) {
                    texelColors[rowOffset
                        + column] = sampleColor(newFirstCellX + column * texStep, groupZ, texStep, texRegionView);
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
                int groupZ = newFirstCellZ + row * texStep;
                int rowOffset = row * texColumns;
                for (int column = 0; column < texColumns; column++) {
                    texelColors[rowOffset
                        + column] = sampleColor(newFirstCellX + column * texStep, groupZ, texStep, texRegionView);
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
        float u0 = clamp01((float) ((viewLeftCells() - texFirstCellX) / gridWidth));
        float u1 = clamp01((float) ((viewRightCells() - texFirstCellX) / gridWidth));
        float v0 = clamp01((float) ((viewTopCells() - texFirstCellZ) / gridHeight));
        float v1 = clamp01((float) ((viewBottomCells() - texFirstCellZ) / gridHeight));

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

    private boolean prepareRasterTexture() {
        currentRasterLayer = null;
        RasterLayer layer;
        try {
            layer = rasterLayerProvider == null ? null : rasterLayerProvider.getRasterLayer();
        } catch (Throwable ignored) {
            return false;
        }
        if (layer == null || layer.getPixels() == null) {
            return false;
        }
        int layerWidth = layer.getWidth();
        int layerHeight = layer.getHeight();
        int[] pixels = layer.getPixels();
        if (layerWidth <= 0 || layerHeight <= 0 || pixels.length < layerWidth * layerHeight) {
            return false;
        }
        currentRasterLayer = layer;
        if (layer != uploadedRasterLayer || rasterTextureId == 0
            || rasterTextureWidth != layerWidth
            || rasterTextureHeight != layerHeight) {
            uploadRasterTexture(layer);
            uploadedRasterLayer = layer;
        }
        return rasterTextureId != 0;
    }

    private void uploadRasterTexture(RasterLayer layer) {
        int layerWidth = layer.getWidth();
        int layerHeight = layer.getHeight();
        int[] pixels = layer.getPixels();
        int count = layerWidth * layerHeight;
        int bytes = count * 4;
        if (uploadBuffer == null || uploadBuffer.capacity() < bytes) {
            uploadBuffer = BufferUtils.createByteBuffer(bytes);
        }
        uploadBuffer.clear();
        for (int i = 0; i < count; i++) {
            int color = pixels[i];
            uploadBuffer.put((byte) (color >> 16));
            uploadBuffer.put((byte) (color >> 8));
            uploadBuffer.put((byte) color);
            uploadBuffer.put((byte) (color >>> 24));
        }
        uploadBuffer.flip();

        if (rasterTextureId == 0) {
            rasterTextureId = GL11.glGenTextures();
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, rasterTextureId);
        if (rasterTextureWidth != layerWidth || rasterTextureHeight != layerHeight) {
            GL11.glTexImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                GL11.GL_RGBA,
                layerWidth,
                layerHeight,
                0,
                GL11.GL_RGBA,
                GL11.GL_UNSIGNED_BYTE,
                uploadBuffer);
            rasterTextureWidth = layerWidth;
            rasterTextureHeight = layerHeight;
        } else {
            GL11.glTexSubImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                0,
                0,
                layerWidth,
                layerHeight,
                GL11.GL_RGBA,
                GL11.GL_UNSIGNED_BYTE,
                uploadBuffer);
        }
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
    }

    private void drawRasterTexture() {
        if (rasterTextureId == 0 || currentRasterLayer == null) {
            return;
        }
        RasterLayer layer = currentRasterLayer;
        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        double x0 = screenCenterX + (layer.getMinChunkX() - centerChunkX) * zoom;
        double x1 = screenCenterX + (layer.getMaxChunkX() - centerChunkX) * zoom;
        double y0 = screenCenterY + (layer.getMinChunkZ() - centerChunkZ) * zoom;
        double y1 = screenCenterY + (layer.getMaxChunkZ() - centerChunkZ) * zoom;

        enableScissor();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, rasterTextureId);
        UiSprites.enableBlend();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x0, y1, 0.0D, 0.0D, 1.0D);
        tessellator.addVertexWithUV(x1, y1, 0.0D, 1.0D, 1.0D);
        tessellator.addVertexWithUV(x1, y0, 0.0D, 1.0D, 0.0D);
        tessellator.addVertexWithUV(x0, y0, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
        disableScissor();
    }

    private void enableScissor() {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int scale = resolution.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scale, mc.displayHeight - (y + height) * scale, width * scale, height * scale);
    }

    private void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private void drawGridPass(int stepChunks, int color, float minSpacingPixels) {
        if (zoom * stepChunks < minSpacingPixels) {
            return;
        }
        double left = viewLeftChunks();
        double right = viewRightChunks();
        double top = viewTopChunks();
        double bottom = viewBottomChunks();
        double firstBoundaryX = Math.floor(left / stepChunks) * stepChunks;
        if (firstBoundaryX <= left) {
            firstBoundaryX += stepChunks;
        }
        double lastBoundaryX = Math.ceil(right / stepChunks) * stepChunks;
        if (lastBoundaryX >= right) {
            lastBoundaryX -= stepChunks;
        }
        double firstBoundaryZ = Math.floor(top / stepChunks) * stepChunks;
        if (firstBoundaryZ <= top) {
            firstBoundaryZ += stepChunks;
        }
        double lastBoundaryZ = Math.ceil(bottom / stepChunks) * stepChunks;
        if (lastBoundaryZ >= bottom) {
            lastBoundaryZ -= stepChunks;
        }
        int verticalCount = lastBoundaryX >= firstBoundaryX
            ? (int) Math.round((lastBoundaryX - firstBoundaryX) / stepChunks) + 1
            : 0;
        int horizontalCount = lastBoundaryZ >= firstBoundaryZ
            ? (int) Math.round((lastBoundaryZ - firstBoundaryZ) / stepChunks) + 1
            : 0;
        if (verticalCount + horizontalCount == 0 || verticalCount + horizontalCount > 1024) {
            return;
        }

        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        float alpha = ((color >>> 24) & 255) / 255.0F;
        float red = ((color >>> 16) & 255) / 255.0F;
        float green = ((color >>> 8) & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        UiSprites.enableBlend();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glColor4f(red, green, blue, alpha);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (int i = 0; i < verticalCount; i++) {
            double boundary = firstBoundaryX + (double) i * stepChunks;
            int screenX = (int) Math.round(screenCenterX + (boundary - centerChunkX) * zoom);
            if (screenX <= x || screenX >= x + width) {
                continue;
            }
            tessellator.addVertex(screenX, y, 0.0D);
            tessellator.addVertex(screenX, y + height, 0.0D);
            tessellator.addVertex(screenX + 1, y + height, 0.0D);
            tessellator.addVertex(screenX + 1, y, 0.0D);
        }
        for (int i = 0; i < horizontalCount; i++) {
            double boundary = firstBoundaryZ + (double) i * stepChunks;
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

    private void drawGridOverlay() {
        if (!drawGrid) {
            return;
        }
        if (isRegionView()) {
            drawGridPass(regionSizeChunks, UiTheme.MAP_REGION_GRID, 3.5F);
            return;
        }
        if (zoom < GRID_MIN_ZOOM) {
            return;
        }
        drawGridPass(1, UiTheme.MAP_CHUNK_GRID, GRID_MIN_ZOOM);
        if (zoom * regionSizeChunks >= 9.0F) {
            drawGridPass(regionSizeChunks, UiTheme.MAP_REGION_GRID, 9.0F);
        }
    }

    private void drawMarkers() {
        if (markerProvider == null) {
            return;
        }
        List<Marker> markers;
        try {
            markers = markerProvider.markers();
        } catch (Throwable ignored) {
            return;
        }
        if (markers == null || markers.isEmpty()) {
            return;
        }
        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        for (Marker marker : markers) {
            if (marker == null) {
                continue;
            }
            int centerX = (int) Math.floor(screenCenterX + (marker.getChunkX() - centerChunkX) * zoom);
            int centerY = (int) Math.floor(screenCenterY + (marker.getChunkZ() - centerChunkZ) * zoom);
            if (centerX < x - 2 || centerX > x + width + 2 || centerY < y - 2 || centerY > y + height + 2) {
                continue;
            }
            int size = marker.getSize();
            int left = centerX - size / 2;
            int top = centerY - size / 2;
            Gui.drawRect(left - 1, top - 1, left + size + 1, top + size + 1, UiTheme.MAP_MARKER_BORDER);
            Gui.drawRect(left, top, left + size, top + size, marker.getColor());
        }
    }

    private void drawHoverHighlight() {
        drawCellHighlight(hoveredCellX, hoveredCellZ, UiTheme.MAP_HOVER, 1);
    }

    private void drawSelectionHighlight() {
        if (!hasSelectedCell || selectedRegion != isRegionView()) {
            return;
        }
        drawCellHighlight(selectedCellX, selectedCellZ, UiTheme.MAP_SELECTION, 2);
    }

    private void drawCellHighlight(int cellX, int cellZ, int color, int thickness) {
        double cellSize = activeCellSizeChunks();
        double screenCenterX = x + width / 2.0D;
        double screenCenterY = y + height / 2.0D;
        double cellScreenX0 = screenCenterX + (cellX * cellSize - centerChunkX) * zoom;
        double cellScreenY0 = screenCenterY + (cellZ * cellSize - centerChunkZ) * zoom;
        double cellScreenX1 = cellScreenX0 + zoom * cellSize;
        double cellScreenY1 = cellScreenY0 + zoom * cellSize;

        int rawLeft = (int) Math.floor(cellScreenX0);
        int rawTop = (int) Math.floor(cellScreenY0);
        int rawRight = (int) Math.ceil(cellScreenX1) - 1;
        int rawBottom = (int) Math.ceil(cellScreenY1) - 1;
        if (rawRight < x || rawLeft > x + width - 1 || rawBottom < y || rawTop > y + height - 1) {
            return;
        }
        int left = Math.max(x, rawLeft);
        int top = Math.max(y, rawTop);
        int right = Math.min(x + width - 1, rawRight);
        int bottom = Math.min(y + height - 1, rawBottom);
        if (right < left) {
            right = left;
        }
        if (bottom < top) {
            bottom = top;
        }
        int edge = Math.max(1, thickness);
        Gui.drawRect(left, top, right + 1, Math.min(bottom + 1, top + edge), color);
        Gui.drawRect(left, Math.max(top, bottom + 1 - edge), right + 1, bottom + 1, color);
        Gui.drawRect(left, top, Math.min(right + 1, left + edge), bottom + 1, color);
        Gui.drawRect(Math.max(left, right + 1 - edge), top, right + 1, bottom + 1, color);
    }

    private static float clamp01(float value) {
        return value < 0.0F ? 0.0F : (value > 1.0F ? 1.0F : value);
    }

    private List<String> tooltipAt(int cellX, int cellZ, boolean region) {
        if (cellTooltipProvider != null) {
            return cellTooltipProvider.linesAt(cellX, cellZ, region);
        }
        if (tooltipProvider != null) {
            if (region) {
                return tooltipProvider.linesAt(regionCenterChunk(cellX), regionCenterChunk(cellZ));
            }
            return tooltipProvider.linesAt(cellX, cellZ);
        }
        return null;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        int[] cell = new int[4];
        boolean inside = enabled && inside(mouseX, mouseY, x, y, width, height);
        boolean regionView = isRegionView();
        int newHoverCellX = Integer.MIN_VALUE;
        int newHoverCellZ = Integer.MIN_VALUE;
        int newHoverChunkX = Integer.MIN_VALUE;
        int newHoverChunkZ = Integer.MIN_VALUE;
        if (inside && cellAt(mouseX, mouseY, cell)) {
            newHoverChunkX = cell[0];
            newHoverChunkZ = cell[1];
            newHoverCellX = cell[2];
            newHoverCellZ = cell[3];
        }
        hovering = newHoverCellX != Integer.MIN_VALUE;
        if (hovering && (newHoverCellX != hoveredCellX || newHoverCellZ != hoveredCellZ
            || newHoverChunkX != hoveredChunkX
            || newHoverChunkZ != hoveredChunkZ
            || regionView != hoveredRegion)) {
            hoveredChunkX = newHoverChunkX;
            hoveredChunkZ = newHoverChunkZ;
            hoveredCellX = newHoverCellX;
            hoveredCellZ = newHoverCellZ;
            hoveredRegion = regionView;
            if (cellHoverListener != null) {
                cellHoverListener.onCell(hoveredCellX, hoveredCellZ, hoveredRegion, -1);
            } else if (hoverListener != null) {
                if (hoveredRegion) {
                    hoverListener.onCell(regionCenterChunk(hoveredCellX), regionCenterChunk(hoveredCellZ), -1);
                } else {
                    hoverListener.onCell(hoveredCellX, hoveredCellZ, -1);
                }
            }
        } else if (!hovering) {
            hoveredChunkX = Integer.MIN_VALUE;
            hoveredChunkZ = Integer.MIN_VALUE;
            hoveredCellX = Integer.MIN_VALUE;
            hoveredCellZ = Integer.MIN_VALUE;
        }

        if (width <= 0 || height <= 0) {
            return;
        }
        Gui.drawRect(x, y, x + width, y + height, UiTheme.MAP_BACKGROUND);
        if (rasterLayerProvider != null) {
            if (prepareRasterTexture()) {
                drawRasterTexture();
            }
        } else {
            ensureTexture();
            drawMapTexture();
        }
        drawGridOverlay();
        drawMarkers();
        if (hovering && drawHoverHighlight) {
            drawHoverHighlight();
        }
        drawSelectionHighlight();
        if (hovering && drawTooltip && !contextMenu.isOpen()) {
            List<String> lines = tooltipAt(hoveredCellX, hoveredCellZ, hoveredRegion);
            if (lines != null && !lines.isEmpty()) {
                UiTooltip.draw(lines, mouseX, mouseY, tooltipMaxWidth);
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
        int[] cell = new int[4];
        if (cellAt(mouseX, mouseY, cell)) {
            boolean region = isRegionView();
            int cellX = cell[2];
            int cellZ = cell[3];
            if (cellClickListener != null) {
                cellClickListener.onCell(cellX, cellZ, region, button);
            } else if (clickListener != null) {
                if (region) {
                    clickListener.onCell(regionCenterChunk(cellX), regionCenterChunk(cellZ), button);
                } else {
                    clickListener.onCell(cellX, cellZ, button);
                }
            }
            if (button == 0) {
                long now = System.currentTimeMillis();
                boolean doubleClick = lastLeftClickTime != 0L && now - lastLeftClickTime <= 320L
                    && lastLeftClickCellX == cellX
                    && lastLeftClickCellZ == cellZ
                    && lastLeftClickRegion == region;
                if (doubleClick) {
                    lastLeftClickTime = 0L;
                    if (cellDoubleClickListener != null) {
                        cellDoubleClickListener.onDoubleClick(cellX, cellZ, region);
                    }
                } else {
                    lastLeftClickTime = now;
                    lastLeftClickCellX = cellX;
                    lastLeftClickCellZ = cellZ;
                    lastLeftClickRegion = region;
                }
            }
            if (button == 1) {
                List<UiContextMenu.Item> items = null;
                if (cellContextMenuProvider != null) {
                    items = cellContextMenuProvider.itemsAt(cellX, cellZ, region);
                } else if (contextMenuProvider != null) {
                    if (region) {
                        items = contextMenuProvider.itemsAt(regionCenterChunk(cellX), regionCenterChunk(cellZ));
                    } else {
                        items = contextMenuProvider.itemsAt(cellX, cellZ);
                    }
                }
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
