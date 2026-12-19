package cellularautomata.demo;

import cellularautomata.core.ca2d.IExporter;
import cellularautomata.display.ColorMap;
import cellularautomata.display.HexRaster;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

/**
 * JavaFX {@link IExporter} that paints odd-r pointy-top hex cells into a
 * {@link WritableImage} via {@link HexRaster}. Background is opaque black so
 * gaps between hexes read as edges.
 */
public class HexCanvasExporter implements IExporter {

    private static final int BACKGROUND_ARGB = 0xFF000000;

    private final int width;
    private final int height;
    private final HexRaster raster;
    private final WritableImage image;
    private final ColorMap colorMap;

    public HexCanvasExporter(int width, int height, ColorMap colorMap) {
        this(width, height, colorMap, 8);
    }

    /**
     * @param cellPx hex size (center-to-vertex), passed to {@link HexRaster}
     */
    public HexCanvasExporter(int width, int height, ColorMap colorMap, int cellPx) {
        this.width = width;
        this.height = height;
        this.colorMap = colorMap;
        this.raster = new HexRaster(width, height, cellPx);
        this.image = new WritableImage(raster.getImageWidth(), raster.getImageHeight());
        // Gaps between hexes stay black; do not clear every frame — PixelWriter
        // updates are live, so a full clear flashes the view to empty (worst at
        // the bottom while columns are still being painted).
        clearBackground(image.getPixelWriter());
    }

    @Override
    public void writeIntegerValues(int[][] values) {
        PixelWriter pixels = image.getPixelWriter();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int argb = 0xFF000000 | colorMap.convertValue(values[x][y]);
                raster.paintCell(x, y, (px, py) -> pixels.setArgb(px, py, argb));
            }
        }
    }

    @Override
    public void writeDoubleValues(double[][] values) {
        PixelWriter pixels = image.getPixelWriter();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int argb = 0xFF000000 | colorMap.convertValue(values[x][y]);
                raster.paintCell(x, y, (px, py) -> pixels.setArgb(px, py, argb));
            }
        }
    }

    private void clearBackground(PixelWriter pixels) {
        int w = raster.getImageWidth();
        int h = raster.getImageHeight();
        for (int py = 0; py < h; py++) {
            for (int px = 0; px < w; px++) {
                pixels.setArgb(px, py, BACKGROUND_ARGB);
            }
        }
    }

    public WritableImage getImage() {
        return image;
    }

    public HexRaster getRaster() {
        return raster;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getCellPx() {
        return raster.getCellPx();
    }

    public int getImageWidth() {
        return raster.getImageWidth();
    }

    public int getImageHeight() {
        return raster.getImageHeight();
    }
}
