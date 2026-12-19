package cellularautomata.cli.collectors;

import cellularautomata.core.ca2d.ICellularAutomata;
import cellularautomata.core.ca2d.IStatsCollector;
import cellularautomata.display.ColorMap;
import cellularautomata.display.HexImageWriter;
import cellularautomata.display.ImageWriter;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Writes one hex-raster GIF frame per step via {@link HexImageWriter}.
 */
public final class HexImageFramesCollector implements IStatsCollector {

    private final Path directory;
    private final ColorMap colorMap;
    private final int cellPx;
    private HexImageWriter writer;

    public HexImageFramesCollector(Path directory, ColorMap colorMap, int cellPx) {
        this.directory = Objects.requireNonNull(directory, "directory");
        this.colorMap = Objects.requireNonNull(colorMap, "colorMap");
        if (cellPx < 1) {
            throw new IllegalArgumentException("cellPx must be >= 1: " + cellPx);
        }
        this.cellPx = cellPx;
    }

    @Override
    public void onStep(int step, ICellularAutomata ca) {
        if (writer == null) {
            writer = new HexImageWriter(ca.getSizeX(), ca.getSizeY(), colorMap, cellPx);
        }
        Path file = directory.resolve("frame" + ImageWriter.padding(step, 6) + ".gif");
        writer.setFileName(file.toString());
        ca.exportValues(writer);
    }
}
