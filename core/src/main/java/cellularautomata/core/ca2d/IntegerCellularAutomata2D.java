/*
 *
 */

package cellularautomata.core.ca2d;


/**
 * A simple implementation of an integer valued CA.
 *
 * @author Daniel Lagrava
 */
public abstract class IntegerCellularAutomata2D implements ICellularAutomata {

    // the size of the Cellular Automata
    protected int sizeX;
    protected int sizeY;

    // the size of the cellular automata including the borders
    protected int realSizeX;
    protected int realSizeY;

    // borders to iterate only inside the CA
    protected int xStart;
    protected int yStart;
    protected int xEnd;
    protected int yEnd;

    // the containers of the cell information
    protected int[][] cells;
    // write buffer for synchronous updates
    private int[][] nextCells;
    // reusable neighbor-value scratch (length = neighborhood size)
    private final int[] neighborValues;

    // all information about the setup (i.e. Neighborhood and Boundary) are here
    protected Setup setup;

    /**
     * Contructor for an integer valued CellularAutomata
     *
     * @param sizeX_
     * @param sizeY_
     * @param setup_ a Setup object (containing the information about border and neighborhood)
     */
    public IntegerCellularAutomata2D(int sizeX_, int sizeY_, Setup setup_) {

        sizeX = sizeX_;
        sizeY = sizeY_;
        setup = setup_;
        CaGeometry2D.Bounds bounds = CaGeometry2D.initBoundsFromSetup(setup_);
        realSizeX = bounds.realSizeX;
        realSizeY = bounds.realSizeY;
        xStart = bounds.xStart;
        yStart = bounds.yStart;
        xEnd = bounds.xEnd;
        yEnd = bounds.yEnd;

        cells = new int[realSizeX][realSizeY];
        nextCells = new int[realSizeX][realSizeY];
        neighborValues = new int[setup.getNeighborNumber()];
    }


    public void copyNeighborValues() {
        setup.computeBorders(cells);
    }

    public void collision() {
        for (int iX = xStart; iX < xEnd; iX++) {
            for (int iY = yStart; iY < yEnd; iY++) {
                fillNeighborValues(iX, iY);
                nextCells[iX][iY] = applyRule(iX, iY, neighborValues);
            }
        }
        for (int iX = xStart; iX < xEnd; iX++) {
            for (int iY = yStart; iY < yEnd; iY++) {
                cells[iX][iY] = nextCells[iX][iY];
            }
        }
    }

    /**
     * Method to override if postprocessing is needed
     */
    public void postProcessing() {
        // NOT IMPLEMENTED
    }

    public void propagation() {
        // NOT IMPLEMENTED
    }

    /**
     * All in one CA step
     */
    public void collisionAndPropagation() {
        copyNeighborValues();
        collision();
        propagation();
        postProcessing();
    }

    /**
     * Return the x size of the CA (user)
     *
     * @return
     */
    public int getSizeX() {
        return sizeX;
    }

    /**
     * Return the y size of the CA (user)
     *
     * @return
     */
    public int getSizeY() {
        return sizeY;
    }

    private void fillNeighborValues(int x, int y) {
        int[][] neighbors = setup.getNeighborIndices(x, y);
        for (int iK = 0; iK < neighborValues.length; iK++) {
            neighborValues[iK] = cells[neighbors[iK][0]][neighbors[iK][1]];
        }
    }

    /**
     * This method must apply the rule intended for the evolution to the (x,y) cell
     * that has the neighbor information in the values multidimensional array.
     * Coordinates are storage indices (including boundary padding), matching
     * {@link Setup#getNeighborIndices(int, int)}; use {@link #getCell}/{@link #setCell}.
     *
     * @param x storage x
     * @param y storage y
     * @param values neighbor values
     * @return next cell value
     */
    public abstract int applyRule(int x, int y, int[] values);

    /**
     * Sends values from the CA to the writer.
     *
     * @param writer a class implementing the IExporter interface
     */
    public void exportValues(IExporter writer) {
        writer.writeIntegerValues(copyValues());
    }

    /**
     * Snapshot of logical interior cells {@code [0, sizeX) × [0, sizeY)}.
     *
     * @return a new matrix; does not include boundary padding
     */
    public int[][] copyValues() {
        int[][] values = new int[sizeX][sizeY];
        int width = setup.getBoundaryWidth();
        for (int iX = width; iX < realSizeX - width; iX++) {
            for (int iY = width; iY < realSizeY - width; iY++) {
                values[CaGeometry2D.toLogical(iX, width)][CaGeometry2D.toLogical(iY, width)] = cells[iX][iY];
            }
        }
        return values;
    }

    @Override
    public int[][] copyIntegerValues() {
        return copyValues();
    }

    /**
     * Replace logical interior cells from {@code values}.
     * Requires {@code values.length == sizeX} and each row length {@code sizeY}.
     *
     * @param values row-major logical grid
     */
    public void loadValues(int[][] values) {
        if (values == null) {
            throw new IllegalArgumentException("values is null");
        }
        if (values.length != sizeX) {
            throw new IllegalArgumentException(
                    "expected " + sizeX + " rows, got " + values.length);
        }
        for (int x = 0; x < sizeX; x++) {
            if (values[x] == null || values[x].length != sizeY) {
                int len = values[x] == null ? -1 : values[x].length;
                throw new IllegalArgumentException(
                        "row " + x + ": expected " + sizeY + " cols, got " + len);
            }
            for (int y = 0; y < sizeY; y++) {
                setValue(x, y, values[x][y]);
            }
        }
    }

    /**
     * Set a cell in logical user coordinates {@code [0, sizeX) × [0, sizeY)}.
     *
     * @param x logical x
     * @param y logical y
     * @param value cell value
     */
    public void setValue(int x, int y, int value) {
        CaGeometry2D.requireLogicalInBounds(x, y, sizeX, sizeY);
        int width = setup.getBoundaryWidth();
        cells[CaGeometry2D.toPadded(x, width)][CaGeometry2D.toPadded(y, width)] = value;
    }

    /**
     * Get a cell in logical user coordinates {@code [0, sizeX) × [0, sizeY)}.
     *
     * @param x logical x
     * @param y logical y
     * @return cell value
     */
    public int getValue(int x, int y) {
        CaGeometry2D.requireLogicalInBounds(x, y, sizeX, sizeY);
        int width = setup.getBoundaryWidth();
        return cells[CaGeometry2D.toPadded(x, width)][CaGeometry2D.toPadded(y, width)];
    }

    @Override
    public int getIntValue(int x, int y) {
        return getValue(x, y);
    }

    /**
     * Set a cell in padded storage coordinates (for rules / propagation).
     */
    protected void setCell(int x, int y, int value) {
        cells[x][y] = value;
    }

    /**
     * Get a cell in padded storage coordinates (for rules / propagation).
     */
    protected int getCell(int x, int y) {
        return cells[x][y];
    }

}
