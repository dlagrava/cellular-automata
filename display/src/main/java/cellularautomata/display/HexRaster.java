package cellularautomata.display;

/**
 * Odd-r pointy-top hex layout: cell centers and a shared in-hex pixel mask.
 * Horizontal pitch {@code √3 · size}, vertical {@code 1.5 · size}; odd {@code y}
 * rows shift +½ horizontal pitch. Image size is derived from the grid, not
 * {@code W·scale × H·scale} squares.
 */
public final class HexRaster {

    @FunctionalInterface
    public interface PixelSink {
        void set(int px, int py);
    }

    private final int gridW;
    private final int gridH;
    private final int cellPx;
    private final double size;
    private final double horizPitch;
    private final double vertPitch;
    private final int imageWidth;
    private final int imageHeight;
    private final boolean[] mask;
    private final int maskW;
    private final int maskH;
    private final int maskCx;
    private final int maskCy;

    /**
     * @param cellPx hex size (center-to-vertex distance in pixels)
     */
    public HexRaster(int gridW, int gridH, int cellPx) {
        if (gridW < 1 || gridH < 1) {
            throw new IllegalArgumentException("grid dimensions must be >= 1");
        }
        if (cellPx < 1) {
            throw new IllegalArgumentException("cellPx must be >= 1: " + cellPx);
        }
        this.gridW = gridW;
        this.gridH = gridH;
        this.cellPx = cellPx;
        this.size = cellPx;
        this.horizPitch = Math.sqrt(3.0) * size;
        this.vertPitch = 1.5 * size;

        double maxCx = centerX(gridW - 1, 1);
        double maxCy = centerY(0, gridH - 1);
        double halfW = horizPitch * 0.5;
        this.imageWidth = (int) Math.ceil(maxCx + halfW + 0.5);
        this.imageHeight = (int) Math.ceil(maxCy + size + 0.5);

        this.maskW = (int) Math.ceil(horizPitch) + 3;
        this.maskH = (int) Math.ceil(2.0 * size) + 3;
        this.maskCx = maskW / 2;
        this.maskCy = maskH / 2;
        this.mask = new boolean[maskW * maskH];
        for (int my = 0; my < maskH; my++) {
            for (int mx = 0; mx < maskW; mx++) {
                double dx = (mx - maskCx) + 0.5;
                double dy = (my - maskCy) + 0.5;
                mask[my * maskW + mx] = contains(dx, dy, size);
            }
        }
    }

    /** Pixel-space center of cell {@code (x, y)} (odd-r). */
    public double centerX(int x, int y) {
        return horizPitch * (x + 0.5 + 0.5 * (y & 1));
    }

    /** Pixel-space center of cell {@code (x, y)}. */
    public double centerY(int x, int y) {
        return size + vertPitch * y;
    }

    /**
     * Invokes {@code sink} for each image pixel inside the hex for cell
     * {@code (cellX, cellY)}. Pixels outside the image are skipped.
     */
    public void paintCell(int cellX, int cellY, PixelSink sink) {
        int cx = (int) Math.round(centerX(cellX, cellY));
        int cy = (int) Math.round(centerY(cellX, cellY));
        for (int my = 0; my < maskH; my++) {
            int row = my * maskW;
            for (int mx = 0; mx < maskW; mx++) {
                if (!mask[row + mx]) {
                    continue;
                }
                int px = cx - maskCx + mx;
                int py = cy - maskCy + my;
                if (px >= 0 && py >= 0 && px < imageWidth && py < imageHeight) {
                    sink.set(px, py);
                }
            }
        }
    }

    public int getGridW() {
        return gridW;
    }

    public int getGridH() {
        return gridH;
    }

    public int getCellPx() {
        return cellPx;
    }

    public int getImageWidth() {
        return imageWidth;
    }

    public int getImageHeight() {
        return imageHeight;
    }

    /** Point-in-hex for pointy-top; {@code (dx, dy)} relative to cell center. */
    static boolean contains(double dx, double dy, double size) {
        double q = (Math.sqrt(3.0) / 3.0 * dx - dy / 3.0) / size;
        double r = (2.0 / 3.0 * dy) / size;
        double s = -q - r;
        // ≤0.5 = one Voronoi cell for Red Blob size (center→vertex); ≤1.0 overlaps neighbors
        return Math.max(Math.abs(q), Math.max(Math.abs(r), Math.abs(s))) <= 0.5;
    }
}
