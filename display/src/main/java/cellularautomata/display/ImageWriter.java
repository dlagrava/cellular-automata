package cellularautomata.display;

import cellularautomata.core.ca2d.IExporter;
import cellularautomata.core.ca2d.Tools;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This class takes a ColorMap object and writes an image that represents the state
 * of the cellular automata at that moment.
 *
 * @author Daniel Lagrava
 */
public class ImageWriter implements IExporter {

    private final int width;
    private final int height;
    private final int cellPx;
    private final BufferedImage image;
    private final ColorMap colorMap;
    private String fileName;
    private boolean isDynamic = false; // recompute the color map if needed
    private String overlayText;

    public ImageWriter(int width, int height, ColorMap colorMap) {
        this(width, height, colorMap, 1);
    }

    /**
     * @param cellPx pixels per cell edge ({@code n×n} screen pixels per CA cell)
     */
    public ImageWriter(int width, int height, ColorMap colorMap, int cellPx) {
        if (cellPx < 1) {
            throw new IllegalArgumentException("cellPx must be >= 1: " + cellPx);
        }
        this.width = width;
        this.height = height;
        this.cellPx = cellPx;
        image = new BufferedImage(width * cellPx, height * cellPx, BufferedImage.TYPE_INT_RGB);
        this.colorMap = colorMap;
    }

    public void writeIntegerValues(int[][] values) {
        try {
            String outputFile = fileName;
            FileOutputStream stream = new FileOutputStream(outputFile);

            // if dynamic colormap, recompute the min and max
            if (isDynamic) {
                // Retrieve the min and max values to update the colorMap
                int min = Tools.getMin(values);
                int max = Tools.getMax(values);
                // set new colorMap min and max
                colorMap.setMinValue(min);
                colorMap.setMaxValue(max);
            }
            // writing the data in the image
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    fillCell(i, j, colorMap.convertValue(values[i][j]));
                }
            }
            paintOverlay();
            ImageIO.write(image, "gif", stream);

        } catch (IOException ex) {
            Logger.getLogger(ImageWriter.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void writeDoubleValues(double[][] values) {
        try {
            String outputFile = fileName;
            FileOutputStream stream = new FileOutputStream(outputFile);

            if (isDynamic) {
                double min = Tools.getMin(values);
                double max = Tools.getMax(values);
                colorMap.setMinValue(min);
                colorMap.setMaxValue(max);
            }
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    fillCell(i, j, colorMap.convertValue(values[i][j]));
                }
            }
            paintOverlay();
            ImageIO.write(image, "gif", stream);

        } catch (IOException ex) {
            Logger.getLogger(ImageWriter.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void paintOverlay() {
        if (overlayText == null || overlayText.isEmpty()) {
            return;
        }
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int fontSize = Math.max(12, Math.min(28, image.getWidth() / 28));
            Font font = new Font(Font.MONOSPACED, Font.BOLD, fontSize);
            g.setFont(font);
            FontRenderContext frc = g.getFontRenderContext();
            Rectangle2D bounds = font.getStringBounds(overlayText, frc);
            int pad = Math.max(4, fontSize / 3);
            int boxW = (int) Math.ceil(bounds.getWidth()) + pad * 2;
            int boxH = (int) Math.ceil(bounds.getHeight()) + pad * 2;
            int x = pad;
            int y = pad;
            g.setColor(new Color(0, 0, 0, 140));
            g.fillRoundRect(x, y, boxW, boxH, 6, 6);
            g.setColor(Color.WHITE);
            int textY = y + pad - (int) bounds.getY();
            g.drawString(overlayText, x + pad, textY);
        } finally {
            g.dispose();
        }
    }

    private void fillCell(int cellX, int cellY, int rgb) {
        int px = cellX * cellPx;
        int py = cellY * cellPx;
        for (int dx = 0; dx < cellPx; dx++) {
            for (int dy = 0; dy < cellPx; dy++) {
                image.setRGB(px + dx, py + dy, rgb);
            }
        }
    }

    public static String padding(int x, int length) {
        String number = Integer.toString(x);
        char[] res = new char[length];

        Arrays.fill(res, '0');

        String zeros = new String(res);
        int neededZeros = length - number.length();

        return zeros.substring(0, neededZeros) + number;

    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Optional caption drawn top-left on the next write (null/empty = none).
     */
    public void setOverlayText(String overlayText) {
        this.overlayText = overlayText;
    }

    public void setDynamic(boolean dynamic) {
        isDynamic = dynamic;
    }

}
