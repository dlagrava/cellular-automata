package cellularautomata.core.ca2d;

import cellularautomata.core.BoundaryType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class IntegerReadApiTest {

    @Test
    void interfaceReadApiMatchesConcrete() {
        Setup setup = new Setup(
                BoundaryType.PERIODIC,
                NeighborhoodFactory.NeighborhoodType.VONNEUMANN,
                2,
                2);
        IntegerCellularAutomata2D ca = new IntegerCellularAutomata2D(2, 2, setup) {
            @Override
            public int applyRule(int x, int y, int[] values) {
                return values[0];
            }
        };
        ca.setValue(0, 0, 7);
        ca.setValue(1, 1, 9);

        ICellularAutomata view = ca;
        assertEquals(7, view.getIntValue(0, 0));
        assertEquals(9, view.getIntValue(1, 1));
        assertArrayEquals(new int[][]{{7, 0}, {0, 9}}, view.copyIntegerValues());
    }
}
