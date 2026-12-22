package cellularautomata.cli.collectors;

import cellularautomata.core.ca2d.ICellularAutomata;

/**
 * Shared cell-read helpers for collectors.
 */
final class Grids {

    private Grids() {
    }

    static int getInt(ICellularAutomata ca, int x, int y) {
        return ca.getIntValue(x, y);
    }
}
