package cellularautomata.core.ca2d;

/**
 * A boundary containing a fixed value. The value can be modified by using the setValue()
 * method, so that conditions that vary with the time can be implemented.
 *
 * @author Daniel Lagrava
 */
public class FixedBoundary implements IBoundary {

    private double value;
    private int width;

    public FixedBoundary(INeighborhood neighborhood, double value) {
        this.value = value;
        width = neighborhood.getRadius();
    }

    public int getWidth() {
        return width;
    }

    /**
     * Fill the corresponding "boundary" sites in the CA.
     *
     * @param ca
     */
    public void computeBorders(int[][] ca) {
        int stored = (int) value;
        apply(ca.length, ca[0].length, (x, y) -> ca[x][y] = stored);
    }

    public void computeBorders(double[][] ca) {
        double stored = value;
        apply(ca.length, ca[0].length, (x, y) -> ca[x][y] = stored);
    }

    private void apply(int sizeX, int sizeY, CellSet set) {
        for (int iL = 0; iL < width; iL++) {
            for (int iX = 0; iX < sizeX; iX++) {
                set.accept(iX, iL);
                set.accept(iX, sizeY - 1 - iL);
            }
            for (int iY = 0; iY < sizeY; iY++) {
                set.accept(iL, iY);
                set.accept(sizeX - 1 - iL, iY);
            }
        }
    }

    /**
     * Change the value on the boundary
     *
     * @param value
     */
    public void setValue(int value) {
        setValue((double) value);
    }

    /**
     * Change the value on the boundary
     *
     * @param value
     */
    public void setValue(double value) {
        this.value = value;
    }

    @FunctionalInterface
    private interface CellSet {
        void accept(int x, int y);
    }

}
