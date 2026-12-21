package cellularautomata.examples;

import cellularautomata.core.ca2d.Setup;

import java.util.Random;

/**
 * HPP gas in two receptacles linked by a narrow tunnel. Sparse random fluid
 * starts on the left; diffusion into the right chamber demonstrates
 * reversibility when velocities are inverted (and sensitivity to a one-cell
 * perturbation).
 */
public class HPPTwoChambers extends HPP {

    private static final double DIRECTION_FILL_PROBABILITY = 0.25;

    public HPPTwoChambers(int sizeX, int sizeY, Setup setup) {
        super(sizeX, sizeY, setup);
    }

    @Override
    protected void initializeGeometry() {
        Random rng = new Random();
        int wallThickness = Math.max(8, Math.min(10, sizeX / 20));
        int wallStart = sizeX / 2 - wallThickness / 2;
        int wallEnd = wallStart + wallThickness;
        int baseTunnel = Math.max(3, Math.min(5, sizeY / 20));
        int tunnelHeight = Math.max(baseTunnel + 1, (int) Math.round(baseTunnel * 1.1));
        int gapStart = sizeY / 2 - tunnelHeight / 2;
        int gapEnd = gapStart + tunnelHeight;

        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                boolean outer = x == 0 || y == 0 || x == sizeX - 1 || y == sizeY - 1;
                boolean divider = x >= wallStart && x < wallEnd && (y < gapStart || y >= gapEnd);
                if (outer || divider) {
                    setValue(x, y, SOLID);
                } else if (x < wallStart) {
                    setValue(x, y, randomFluid(rng));
                }
            }
        }
    }

    private static int randomFluid(Random rng) {
        int value = 0;
        if (rng.nextDouble() < DIRECTION_FILL_PROBABILITY) {
            value |= NORTH;
        }
        if (rng.nextDouble() < DIRECTION_FILL_PROBABILITY) {
            value |= SOUTH;
        }
        if (rng.nextDouble() < DIRECTION_FILL_PROBABILITY) {
            value |= EAST;
        }
        if (rng.nextDouble() < DIRECTION_FILL_PROBABILITY) {
            value |= WEST;
        }
        return value;
    }

    @Override
    public void addParticle() {
        Random rng = new Random();
        int attempts = sizeX * sizeY;
        for (int i = 0; i < attempts; i++) {
            int x = rng.nextInt(sizeX);
            int y = rng.nextInt(sizeY);
            if ((getValue(x, y) & SOLID) == 0) {
                setValue(x, y, SOLID - 1);
                return;
            }
        }
    }
}
