package cellularautomata.display;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Visual fixture: paints a small odd-r hex grid at large {@code cellPx} and
 * writes a PNG under {@code build/reports} for eyeballing gaps / aliasing.
 */
class HexRasterPreviewTest {

    private static final int GRID = 12;
    private static final int CELL_PX = 64;

    @Test
    void writesLargeHexPreviewPng() throws Exception {
        HexRaster raster = new HexRaster(GRID, GRID, CELL_PX);
        BufferedImage image = new BufferedImage(
                raster.getImageWidth(), raster.getImageHeight(), BufferedImage.TYPE_INT_RGB);

        int[][] values = pattern();
        GrayLevelColorMap colors = new GrayLevelColorMap(0, 3);
        for (int x = 0; x < GRID; x++) {
            for (int y = 0; y < GRID; y++) {
                int rgb = colors.convertValue(values[x][y]);
                raster.paintCell(x, y, (px, py) -> image.setRGB(px, py, rgb));
            }
        }

        Path dir = Path.of("build", "reports");
        Files.createDirectories(dir);
        Path out = dir.resolve("hex-raster-preview.png");
        assertTrue(ImageIO.write(image, "png", out.toFile()), "png write failed");
        assertTrue(Files.size(out) > 0);
        System.out.println("Hex raster preview: " + out.toAbsolutePath());
        System.out.println("Image size: " + raster.getImageWidth() + "x" + raster.getImageHeight()
                + " (cellPx=" + CELL_PX + ", grid=" + GRID + "x" + GRID + ")");
    }

    /**
     * 0 black / 1 mid / 2 light checker, plus a bright center cell and its six
     * hex neighbors so adjacency is obvious at large scale.
     */
    private static int[][] pattern() {
        int[][] v = new int[GRID][GRID];
        for (int x = 0; x < GRID; x++) {
            for (int y = 0; y < GRID; y++) {
                v[x][y] = ((x + y) & 1) == 0 ? 1 : 2;
            }
        }
        int cx = GRID / 2;
        int cy = GRID / 2;
        v[cx][cy] = 3;
        // odd-r hex neighbors of (cx, cy) — same offsets as HexOffsetNeighborhood
        int[][] even = {{1, 0}, {0, -1}, {-1, -1}, {-1, 0}, {-1, 1}, {0, 1}};
        int[][] odd = {{1, 0}, {1, -1}, {0, -1}, {-1, 0}, {0, 1}, {1, 1}};
        int[][] offs = (cy & 1) == 0 ? even : odd;
        for (int[] d : offs) {
            int nx = cx + d[0];
            int ny = cy + d[1];
            if (nx >= 0 && ny >= 0 && nx < GRID && ny < GRID) {
                v[nx][ny] = 3;
            }
        }
        return v;
    }
}
