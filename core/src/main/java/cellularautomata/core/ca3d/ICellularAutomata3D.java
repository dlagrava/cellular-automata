package cellularautomata.core.ca3d;

/**
 * 3D cellular automata lifecycle. Parallel to {@link ICellularAutomata}.
 */
public interface ICellularAutomata3D {

    void copyNeighborValues();

    void collision();

    void propagation();

    void postProcessing();

    void collisionAndPropagation();

    int getSizeX();

    int getSizeY();

    int getSizeZ();

    void exportValues(IExporter3D exporter);

    /**
     * Logical cell value as {@code int}. Integer engines implement this;
     * other value types throw {@link UnsupportedOperationException}.
     */
    default int getIntValue(int x, int y, int z) {
        throw new UnsupportedOperationException(
                getClass().getName() + " does not expose int cell values");
    }

    /**
     * Snapshot of logical interior cells as {@code int[][][]}.
     * Integer engines implement this; other value types throw
     * {@link UnsupportedOperationException}.
     */
    default int[][][] copyIntegerValues() {
        throw new UnsupportedOperationException(
                getClass().getName() + " does not expose int cell snapshots");
    }
}
