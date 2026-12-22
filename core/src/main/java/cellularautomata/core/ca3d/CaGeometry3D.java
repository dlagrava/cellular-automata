package cellularautomata.core.ca3d;

/**
 * Shared padded-grid geometry for {@link IntegerCellularAutomata3D}.
 * Package-private; parallel to {@link cellularautomata.core.ca2d.CaGeometry2D}.
 */
final class CaGeometry3D {

    private CaGeometry3D() {
    }

    static final class Bounds {
        final int realSizeX;
        final int realSizeY;
        final int realSizeZ;
        final int xStart;
        final int yStart;
        final int zStart;
        final int xEnd;
        final int yEnd;
        final int zEnd;

        Bounds(int realSizeX, int realSizeY, int realSizeZ,
               int xStart, int yStart, int zStart,
               int xEnd, int yEnd, int zEnd) {
            this.realSizeX = realSizeX;
            this.realSizeY = realSizeY;
            this.realSizeZ = realSizeZ;
            this.xStart = xStart;
            this.yStart = yStart;
            this.zStart = zStart;
            this.xEnd = xEnd;
            this.yEnd = yEnd;
            this.zEnd = zEnd;
        }
    }

    static Bounds initBoundsFromSetup(Setup3D setup) {
        int realSizeX = setup.getX();
        int realSizeY = setup.getY();
        int realSizeZ = setup.getZ();
        int start = setup.getBoundaryWidth();
        return new Bounds(
                realSizeX, realSizeY, realSizeZ,
                start, start, start,
                realSizeX - start, realSizeY - start, realSizeZ - start);
    }

    static void requireLogicalInBounds(int x, int y, int z, int sizeX, int sizeY, int sizeZ) {
        if (x < 0 || x >= sizeX || y < 0 || y >= sizeY || z < 0 || z >= sizeZ) {
            throw new IndexOutOfBoundsException(
                    "logical (" + x + "," + y + "," + z + ") outside [0," + sizeX
                            + ")×[0," + sizeY + ")×[0," + sizeZ + ")");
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
