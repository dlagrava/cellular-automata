package cellularautomata.examples;

import cellularautomata.core.ca3d.IntegerCellularAutomata3D;
import cellularautomata.core.ca3d.Setup3D;

import java.util.Random;

/**
 * 3D Life rule 4555 (Carter Bays): survive with 4–5 Moore neighbors, born with exactly 5.
 */
public class Life3D extends IntegerCellularAutomata3D {

    public Life3D(int sizeX, int sizeY, int sizeZ, Setup3D setup) {
        super(sizeX, sizeY, sizeZ, setup);
        int[] palette = {0, 0, 0, 0, 0, 1}; // ~1/6 live
        Random rng = new Random();
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    setValue(x, y, z, palette[rng.nextInt(palette.length)]);
                }
            }
        }
    }

    @Override
    public int applyRule(int x, int y, int z, int[] values) {
        int sum = 0;
        for (int i = 1; i < values.length; i++) {
            sum += values[i];
        }
        if (values[0] == 1) {
            return (sum == 4 || sum == 5) ? 1 : 0;
        }
        return sum == 5 ? 1 : 0;
    }
}
