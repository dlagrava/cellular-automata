package cellularautomata.display;

import cellularautomata.core.ca2d.IExporter;
import cellularautomata.core.ca2d.Tools;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AWT {@link IExporter} that paints odd-r pointy-top hex cells into a GIF via
 * {@link HexRaster}. Background stays black so unpainted gaps read as edges.
 */
public class HexImageWriter implements IExporter {

    private static final Color BACKGROUND = Color.BLACK;

    private final int width;
    private final int height;
    private final HexRaster raster;
    private final BufferedImage image;
    private final ColorMap colorMap;
    private String fileName;
    private boolean isDynamic = false;

    public HexImageWriter(int width, int height, ColorMap colorMap) {
        this(width, height, colorMap, 8);
    }

    /**
     * @param cellPx hex size (center-to-vertex), passed to {@link HexRaster}
     */
    public HexImageWriter(int width, int height, ColorMap colorMap, int cellPx) {
        this.width = width;
        this.height = height;
        this.raster = new HexRaster(width, height, cellPx);
        this.image = new BufferedImage(
                raster.getImageWidth(), raster.getImageHeight(), BufferedImage.TYPE_INT_RGB);
        this.colorMap = colorMap;
    }

    @Override
    public void writeIntegerValues(int[][] values) {
        try {
            if (isDynamic) {
                colorMap.setMinValue(Tools.getMin(values));
                colorMap.setMaxValue(Tools.getMax(values));
            }
            clearBackground();
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int rgb = colorMap.convertValue(values[x][y]);
                    raster.paintCell(x, y, (px, py) -> image.setRGB(px, py, rgb));
                }
            }
            try (FileOutputStream stream = new FileOutputStream(fileName)) {
                ImageIO.write(image, "gif", stream);
            }
        } catch (IOException ex) {
            Logger.getLogger(HexImageWriter.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void writeDoubleValues(double[][] values) {
        try {
            if (isDynamic) {
                colorMap.setMinValue(Tools.getMin(values));
                colorMap.setMaxValue(Tools.getMax(values));
            }
            clearBackground();
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int rgb = colorMap.convertValue(values[x][y]);
                    raster.paintCell(x, y, (px, py) -> image.setRGB(px, py, rgb));
                }
            }
            try (FileOutputStream stream = new FileOutputStream(fileName)) {
                ImageIO.write(image, "gif", stream);
            }
        } catch (IOException ex) {
            Logger.getLogger(HexImageWriter.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void clearBackground() {
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(BACKGROUND);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
        } finally {
            g.dispose();
        }
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setDynamic(boolean dynamic) {
        isDynamic = dynamic;
    }

    public HexRaster getRaster() {
        return raster;
    }

    public int getImageWidth() {
        return raster.getImageWidth();
    }

    public int getImageHeight() {
        return raster.getImageHeight();
    }
}
