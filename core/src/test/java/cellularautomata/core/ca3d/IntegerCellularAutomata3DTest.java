package cellularautomata.core.ca3d;

import cellularautomata.core.BoundaryType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IntegerCellularAutomata3DTest {

    /** Trivial rule: next = self + 1 (ignores neighbors). */
    private static final class IncrementCA extends IntegerCellularAutomata3D {
        IncrementCA(int sizeX, int sizeY, int sizeZ, Setup3D setup) {
            super(sizeX, sizeY, sizeZ, setup);
        }

        @Override
        public int applyRule(int x, int y, int z, int[] values) {
            return values[0] + 1;
        }
    }

    @Test
    void oneStepIncrementsInteriorCells() {
        Setup3D setup = new Setup3D(
                BoundaryType.PERIODIC,
                NeighborhoodFactory3D.NeighborhoodType.VONNEUMANN,
                3, 3, 3);
        IncrementCA ca = new IncrementCA(3, 3, 3, setup);
        ca.setValue(1, 1, 1, 7);

        ca.collisionAndPropagation();

        assertEquals(8, ca.getValue(1, 1, 1));
        assertEquals(1, ca.getValue(0, 0, 0));
    }
}
