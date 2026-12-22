package cellularautomata.core.ca3d;

/**
 * Integer-valued 3D cellular automata. Parallel to {@link cellularautomata.core.ca2d.IntegerCellularAutomata2D}.
 */
public abstract class IntegerCellularAutomata3D implements ICellularAutomata3D {

    protected int sizeX;
    protected int sizeY;
    protected int sizeZ;

    protected int realSizeX;
    protected int realSizeY;
    protected int realSizeZ;

    protected int xStart;
    protected int yStart;
    protected int zStart;
    protected int xEnd;
    protected int yEnd;
    protected int zEnd;

    protected int[][][] cells;
    private int[][][] nextCells;
    private final int[] neighborValues;

    protected Setup3D setup;

    public IntegerCellularAutomata3D(int sizeX_, int sizeY_, int sizeZ_, Setup3D setup_) {
        sizeX = sizeX_;
        sizeY = sizeY_;
        sizeZ = sizeZ_;
        setup = setup_;

        realSizeX = setup_.getX();
        realSizeY = setup_.getY();
        realSizeZ = setup_.getZ();

        xStart = yStart = zStart = setup_.getBoundaryWidth();
        xEnd = realSizeX - xStart;
        yEnd = realSizeY - yStart;
        zEnd = realSizeZ - zStart;

        cells = new int[realSizeX][realSizeY][realSizeZ];
        nextCells = new int[realSizeX][realSizeY][realSizeZ];
        neighborValues = new int[setup.getNeighborNumber()];
    }

    @Override
    public void copyNeighborValues() {
        setup.computeBorders(cells);
    }

    @Override
    public void collision() {
        for (int iX = xStart; iX < xEnd; iX++) {
            for (int iY = yStart; iY < yEnd; iY++) {
                for (int iZ = zStart; iZ < zEnd; iZ++) {
                    fillNeighborValues(iX, iY, iZ);
                    nextCells[iX][iY][iZ] = applyRule(iX, iY, iZ, neighborValues);
                }
            }
        }
        for (int iX = xStart; iX < xEnd; iX++) {
            for (int iY = yStart; iY < yEnd; iY++) {
                for (int iZ = zStart; iZ < zEnd; iZ++) {
                    cells[iX][iY][iZ] = nextCells[iX][iY][iZ];
                }
            }
        }
    }

    @Override
    public void postProcessing() {
        // NOT IMPLEMENTED
    }

    @Override
    public void propagation() {
        // NOT IMPLEMENTED
    }

    @Override
    public void collisionAndPropagation() {
        copyNeighborValues();
        collision();
        propagation();
        postProcessing();
    }

    @Override
    public int getSizeX() {
        return sizeX;
    }

    @Override
    public int getSizeY() {
        return sizeY;
    }

    @Override
    public int getSizeZ() {
        return sizeZ;
    }

    private void fillNeighborValues(int x, int y, int z) {
        int[][] neighbors = setup.getNeighborIndices(x, y, z);
        for (int iK = 0; iK < neighborValues.length; iK++) {
            neighborValues[iK] = cells[neighbors[iK][0]][neighbors[iK][1]][neighbors[iK][2]];
        }
    }

    /**
     * Apply the evolution rule at storage coordinates (x, y, z).
     * {@code values[0]} is the cell; remaining entries are neighbors.
     */
    public abstract int applyRule(int x, int y, int z, int[] values);

    @Override
    public void exportValues(IExporter3D writer) {
        writer.writeIntegerValues(copyValues());
    }

    /**
     * Snapshot of logical interior cells {@code [0, sizeX) × [0, sizeY) × [0, sizeZ)}.
     */
    public int[][][] copyValues() {
        int[][][] values = new int[sizeX][sizeY][sizeZ];
        int width = setup.getBoundaryWidth();
        for (int iX = width; iX < realSizeX - width; iX++) {
            for (int iY = width; iY < realSizeY - width; iY++) {
                for (int iZ = width; iZ < realSizeZ - width; iZ++) {
                    values[iX - width][iY - width][iZ - width] = cells[iX][iY][iZ];
                }
            }
        }
        return values;
    }

    /**
     * Replace logical interior cells from {@code values}.
     * Requires {@code values.length == sizeX}, each plane {@code sizeY}, each row {@code sizeZ}.
     */
    public void loadValues(int[][][] values) {
        if (values == null) {
            throw new IllegalArgumentException("values is null");
        }
        if (values.length != sizeX) {
            throw new IllegalArgumentException(
                    "expected " + sizeX + " x-slices, got " + values.length);
        }
        for (int x = 0; x < sizeX; x++) {
            if (values[x] == null || values[x].length != sizeY) {
                int len = values[x] == null ? -1 : values[x].length;
                throw new IllegalArgumentException(
                        "x=" + x + ": expected " + sizeY + " y-slices, got " + len);
            }
            for (int y = 0; y < sizeY; y++) {
                if (values[x][y] == null || values[x][y].length != sizeZ) {
                    int len = values[x][y] == null ? -1 : values[x][y].length;
                    throw new IllegalArgumentException(
                            "x=" + x + ",y=" + y + ": expected " + sizeZ + " z, got " + len);
                }
                for (int z = 0; z < sizeZ; z++) {
                    setValue(x, y, z, values[x][y][z]);
                }
            }
        }
    }

    /**
     * Set a cell in logical user coordinates {@code [0, sizeX) × [0, sizeY) × [0, sizeZ)}.
     */
    public void setValue(int x, int y, int z, int value) {
        requireLogicalInBounds(x, y, z);
        int width = setup.getBoundaryWidth();
        cells[x + width][y + width][z + width] = value;
    }

    /**
     * Get a cell in logical user coordinates {@code [0, sizeX) × [0, sizeY) × [0, sizeZ)}.
     */
    public int getValue(int x, int y, int z) {
        requireLogicalInBounds(x, y, z);
        int width = setup.getBoundaryWidth();
        return cells[x + width][y + width][z + width];
    }

    protected void setCell(int x, int y, int z, int value) {
        cells[x][y][z] = value;
    }

    protected int getCell(int x, int y, int z) {
        return cells[x][y][z];
    }

    private void requireLogicalInBounds(int x, int y, int z) {
        if (x < 0 || x >= sizeX || y < 0 || y >= sizeY || z < 0 || z >= sizeZ) {
            throw new IndexOutOfBoundsException(
                    "logical (" + x + "," + y + "," + z + ") outside [0," + sizeX
                            + ")×[0," + sizeY + ")×[0," + sizeZ + ")");
        }
    }
}
