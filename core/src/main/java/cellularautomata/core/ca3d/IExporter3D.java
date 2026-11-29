package cellularautomata.core.ca3d;

/**
 * Export a 3D cellular automata state. Parallel to {@link IExporter}.
 */
public interface IExporter3D {

    /**
     * Receive a volume of integer values {@code [sizeX][sizeY][sizeZ]}.
     */
    void writeIntegerValues(int[][][] values);
}
