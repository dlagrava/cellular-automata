/*
 *
 */

package cellularautomata.core.ca2d;


/**
 * @author Daniel Lagrava
 */
public interface ICellularAutomata {

    /**
     *
     */
    public void copyNeighborValues();

    /**
     *
     */
    public void collision();

    /**
     *
     */
    public void propagation();

    /**
     *
     */
    public void postProcessing();

    /**
     *
     */
    public void collisionAndPropagation();

    /**
     *
     */
    int getSizeX();

    /**
     *
     */
    int getSizeY();

    /**
     * @param exporter The exporter to use to show the CA values
     */
    void exportValues(IExporter exporter);

    /**
     * Logical cell value as {@code int}. Integer engines implement this;
     * other value types throw {@link UnsupportedOperationException}.
     */
    default int getIntValue(int x, int y) {
        throw new UnsupportedOperationException(
                getClass().getName() + " does not expose int cell values");
    }

    /**
     * Snapshot of logical interior cells as {@code int[][]}.
     * Integer engines implement this; other value types throw
     * {@link UnsupportedOperationException}.
     */
    default int[][] copyIntegerValues() {
        throw new UnsupportedOperationException(
                getClass().getName() + " does not expose int cell snapshots");
    }
}
