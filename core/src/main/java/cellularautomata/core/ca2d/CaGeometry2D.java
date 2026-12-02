package cellularautomata.core.ca2d;

/**
 * Shared padded-grid geometry for {@link IntegerCellularAutomata2D} and
 * {@link DoubleCellularAutomata2D}. Package-private; not for 3D engines.
 */
final class CaGeometry2D {

    private CaGeometry2D() {
    }

    static final class Bounds {
        final int realSizeX;
        final int realSizeY;
        final int xStart;
        final int yStart;
        final int xEnd;
        final int yEnd;

        Bounds(int realSizeX, int realSizeY, int xStart, int yStart, int xEnd, int yEnd) {
            this.realSizeX = realSizeX;
            this.realSizeY = realSizeY;
            this.xStart = xStart;
            this.yStart = yStart;
            this.xEnd = xEnd;
            this.yEnd = yEnd;
        }
    }

    static Bounds initBoundsFromSetup(Setup setup) {
        int realSizeX = setup.getX();
        int realSizeY = setup.getY();
        int start = setup.getBoundaryWidth();
        return new Bounds(realSizeX, realSizeY, start, start, realSizeX - start, realSizeY - start);
    }

    static void requireLogicalInBounds(int x, int y, int sizeX, int sizeY) {
        if (x < 0 || x >= sizeX || y < 0 || y >= sizeY) {
            throw new IndexOutOfBoundsException(
                    "logical (" + x + "," + y + ") outside [0," + sizeX + ")×[0," + sizeY + ")");
        }
    }

    /** Logical user index → padded storage index. */
    static int toPadded(int logical, int boundaryWidth) {
        return logical + boundaryWidth;
    }

    /** Padded storage index → logical user index. */
    static int toLogical(int padded, int boundaryWidth) {
        return padded - boundaryWidth;
    }
}
