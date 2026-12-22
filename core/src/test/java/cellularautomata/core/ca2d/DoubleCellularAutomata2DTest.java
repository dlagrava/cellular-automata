package cellularautomata.core.ca2d;

import cellularautomata.core.BoundaryType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DoubleCellularAutomata2DTest {

    private DoubleCellularAutomata2D ca;

    @BeforeEach
    void setUp() {
        Setup setup = new Setup(
                BoundaryType.PERIODIC,
                NeighborhoodFactory.NeighborhoodType.VONNEUMANN,
                3,
                2);
        ca = new DoubleCellularAutomata2D(3, 2, setup) {
            @Override
            public double applyRule(int x, int y, double[] values) {
                return values[0];
            }
        };
    }

    @Test
    void copyLoadValuesRoundTrip() {
        ca.setValue(0, 0, 1.5);
        ca.setValue(0, 1, 2.5);
        ca.setValue(1, 0, 3.5);
        ca.setValue(1, 1, 4.5);
        ca.setValue(2, 0, 5.5);
        ca.setValue(2, 1, 6.5);

        double[][] snapshot = ca.copyValues();
        assertArrayEquals(new double[]{1.5, 2.5}, snapshot[0]);
        assertArrayEquals(new double[]{3.5, 4.5}, snapshot[1]);
        assertArrayEquals(new double[]{5.5, 6.5}, snapshot[2]);

        DoubleCellularAutomata2D other = newBlankCa(3, 2);
        other.loadValues(snapshot);
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 2; y++) {
                assertEquals(ca.getValue(x, y), other.getValue(x, y));
            }
        }
    }

    @Test
    void loadValuesRejectsWrongDimensions() {
        assertThrows(IllegalArgumentException.class, () -> ca.loadValues(new double[2][2]));
        assertThrows(IllegalArgumentException.class, () -> ca.loadValues(new double[3][3]));
        assertThrows(IllegalArgumentException.class, () -> ca.loadValues(new double[][]{
                {1, 2},
                {3},
                {5, 6}
        }));
        assertThrows(IllegalArgumentException.class, () -> ca.loadValues(null));
    }

    @Test
    void intReadApiUnsupported() {
        assertThrows(UnsupportedOperationException.class, () -> ca.getIntValue(0, 0));
        assertThrows(UnsupportedOperationException.class, ca::copyIntegerValues);
    }

    private static DoubleCellularAutomata2D newBlankCa(int sizeX, int sizeY) {
        Setup setup = new Setup(
                BoundaryType.PERIODIC,
                NeighborhoodFactory.NeighborhoodType.VONNEUMANN,
                sizeX,
                sizeY);
        return new DoubleCellularAutomata2D(sizeX, sizeY, setup) {
            @Override
            public double applyRule(int x, int y, double[] values) {
                return values[0];
            }
        };
    }
}
