package cellularautomata.examples;

import cellularautomata.core.BoundaryType;
import cellularautomata.core.ca2d.NeighborhoodFactory;
import cellularautomata.core.ca2d.Setup;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HexLifeTest {

    /**
     * Classic B2/S34H period-2 “duo”: two edge-adjacent live cells flip to their
     * two shared hex neighbors, then back.
     */
    @Test
    void duoOscillatesPeriod2() {
        HexLife ca = blank(8, 8);
        // even-row E–W pair; shared neighbors are (2,1) and (2,3)
        ca.setValue(2, 2, 1);
        ca.setValue(3, 2, 1);

        ca.collisionAndPropagation();

        assertEquals(0, ca.getValue(2, 2));
        assertEquals(0, ca.getValue(3, 2));
        assertEquals(1, ca.getValue(2, 1));
        assertEquals(1, ca.getValue(2, 3));

        ca.collisionAndPropagation();

        assertEquals(1, ca.getValue(2, 2));
        assertEquals(1, ca.getValue(3, 2));
        assertEquals(0, ca.getValue(2, 1));
        assertEquals(0, ca.getValue(2, 3));
    }

    private static HexLife blank(int sizeX, int sizeY) {
        int evenX = Math.max(2, sizeX & ~1);
        int evenY = Math.max(2, sizeY & ~1);
        Setup setup = new Setup(
                BoundaryType.PERIODIC,
                NeighborhoodFactory.NeighborhoodType.HEX,
                evenX,
                evenY);
        HexLife ca = new HexLife(evenX, evenY, setup);
        for (int x = 0; x < evenX; x++) {
            for (int y = 0; y < evenY; y++) {
                ca.setValue(x, y, 0);
            }
        }
        return ca;
    }
}
