package cellularautomata.cli.collectors;

import cellularautomata.cli.IStatsCollector3D;
import cellularautomata.core.ca3d.ICellularAutomata3D;
import cellularautomata.core.ca3d.IExporter3D;
import cellularautomata.display.ColorMap;
import cellularautomata.display.ImageWriter;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Writes mid-Z slice and Z max-projection GIF frames via {@link ImageWriter}.
 */
public final class VolumeFramesCollector implements IStatsCollector3D {

    private final Path directory;
    private final ColorMap colorMap;
    private final int cellPx;
    private ImageWriter sliceWriter;
    private ImageWriter maxProjWriter;
    private int midZ = -1;

    public VolumeFramesCollector(Path directory, ColorMap colorMap) {
        this(directory, colorMap, 2);
    }

    public VolumeFramesCollector(Path directory, ColorMap colorMap, int cellPx) {
        this.directory = Objects.requireNonNull(directory, "directory");
        this.colorMap = Objects.requireNonNull(colorMap, "colorMap");
        if (cellPx < 1) {
            throw new IllegalArgumentException("cellPx must be >= 1: " + cellPx);
        }
        this.cellPx = cellPx;
    }

    @Override
    public void onStep(int step, ICellularAutomata3D ca) {
        int sizeX = ca.getSizeX();
        int sizeY = ca.getSizeY();
        int sizeZ = ca.getSizeZ();
        if (sliceWriter == null) {
            sliceWriter = new ImageWriter(sizeX, sizeY, colorMap, cellPx);
            maxProjWriter = new ImageWriter(sizeX, sizeY, colorMap, cellPx);
            midZ = sizeZ / 2;
        }

        String pad = ImageWriter.padding(step, 6);
        Path sliceFile = directory.resolve("slice_z" + midZ + "_frame" + pad + ".gif");
        Path maxFile = directory.resolve("maxproj_z_frame" + pad + ".gif");

        ca.exportValues(new IExporter3D() {
            @Override
            public void writeIntegerValues(int[][][] values) {
                int[][] slice = new int[sizeX][sizeY];
                int[][] maxProj = new int[sizeX][sizeY];
                for (int x = 0; x < sizeX; x++) {
                    for (int y = 0; y < sizeY; y++) {
                        slice[x][y] = values[x][y][midZ];
                        int max = values[x][y][0];
                        for (int z = 1; z < sizeZ; z++) {
                            int v = values[x][y][z];
                            if (v > max) {
                                max = v;
                            }
                        }
                        maxProj[x][y] = max;
                    }
                }
                sliceWriter.setFileName(sliceFile.toString());
                sliceWriter.writeIntegerValues(slice);
                maxProjWriter.setFileName(maxFile.toString());
                maxProjWriter.writeIntegerValues(maxProj);
            }
        });
    }
}
