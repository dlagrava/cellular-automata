package cellularautomata.core.ca2d;

/**
 * @author Daniel Lagrava
 */
public class PeriodicBoundary implements IBoundary {

    int width;

    public PeriodicBoundary(int width_) {
        width = width_;
    }

    public PeriodicBoundary(INeighborhood neighborhood) {
        width = neighborhood.getRadius();
    }

    public int getWidth() {
        return width;
    }

    public void computeBorders(int[][] ca) {
        apply(ca.length, ca[0].length, (tx, ty, fx, fy) -> ca[tx][ty] = ca[fx][fy]);
    }

    public void computeBorders(double[][] ca) {
        apply(ca.length, ca[0].length, (tx, ty, fx, fy) -> ca[tx][ty] = ca[fx][fy]);
    }

    private void apply(int sizeX, int sizeY, CellCopy copy) {
        for (int iL = 0; iL < width; iL++) {
            for (int iX = 0; iX < sizeX; iX++) {
                copy.accept(iX, iL, iX, sizeY - iL - 2);
                copy.accept(iX, sizeY - 1 - iL, iX, iL + 1);
            }
            for (int iY = 0; iY < sizeY; iY++) {
                copy.accept(iL, iY, sizeX - iL - 2, iY);
                copy.accept(sizeX - 1 - iL, iY, iL + 1, iY);
            }
        }
    }

    public void setValue(int value) {
        setValue((double) value);
    }

    public void setValue(double value) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @FunctionalInterface
    private interface CellCopy {
        void accept(int toX, int toY, int fromX, int fromY);
    }

}
