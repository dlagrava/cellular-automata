package cellularautomata.core.ca2d;

/**
 * @author Daniel Lagrava
 */
public class ReflexiveBoundary implements IBoundary {

    private final int width;

    public ReflexiveBoundary(INeighborhood neighborhood) {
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
        for (int i = 0; i < width; i++) {
            for (int iX = 0; iX < sizeX; iX++) {
                copy.accept(iX, width - i - 1, iX, width + i + 1);
                copy.accept(iX, sizeY - i - 1, iX, sizeY - width - i - 2);
            }
            for (int iY = 0; iY < sizeY; iY++) {
                copy.accept(width - i - 1, iY, width + i + 1, iY);
                copy.accept(sizeX - i - 1, iY, sizeX - i - 2, iY);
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
