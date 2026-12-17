package cellularautomata.examples.windforestfire;

import cellularautomata.core.ca2d.IntegerCellularAutomata2D;
import cellularautomata.core.ca2d.Setup;

import java.util.Objects;
import java.util.Random;

/**
 * Wind-aware forest fire with auxiliary moisture and vegetation-height grids.
 * Primary state: {@link #EMPTY} / {@link #FUEL} / {@link #BURNING}. Spread uses the
 * shared {@link WindNeighborhood} (downwind reach + alignment boost).
 */
public class WindForestFire extends IntegerCellularAutomata2D {

    public static final int EMPTY = 0;
    public static final int FUEL = 1;
    public static final int BURNING = 2;

    public static final double DEFAULT_P = 0.01;
    public static final double DEFAULT_F = 0.0001;

    private static final double BASE_IGNITE = 0.55;
    private static final double BURN_RATE = 0.2;
    private static final double DRY_RATE = 0.002;
    /** Extra downwind ignition multiplier at full speed. */
    private static final double ALIGN_BOOST = 1.5;
    /** Upwind ignition factor at full speed (near-zero = hard against wind). */
    private static final double UPWIND_FACTOR = 0.08;
    private static final double MIN_FUEL_HEIGHT = 0.5;
    private static final double MAX_FUEL_HEIGHT = 2.0;
    private static final double INITIAL_FUEL_FRACTION = 0.35;

    private final WindNeighborhood wind;
    private final Random rng;

    private final double[][] moisture;
    private final double[][] height;

    private double p;
    private double f;

    public WindForestFire(int sizeX, int sizeY, Setup setup, WindNeighborhood wind) {
        this(sizeX, sizeY, setup, wind, DEFAULT_P, DEFAULT_F, new Random());
    }

    public WindForestFire(int sizeX, int sizeY, Setup setup, WindNeighborhood wind,
                          double p, double f, Random rng) {
        super(sizeX, sizeY, setup);
        this.wind = Objects.requireNonNull(wind, "wind");
        this.rng = Objects.requireNonNull(rng, "rng");
        if (p < 0.0 || p > 1.0) {
            throw new IllegalArgumentException("p must be in [0, 1]");
        }
        if (f < 0.0 || f > 1.0) {
            throw new IllegalArgumentException("f must be in [0, 1]");
        }
        this.p = p;
        this.f = f;
        moisture = new double[realSizeX][realSizeY];
        height = new double[realSizeX][realSizeY];
        resetTerrain();
    }

    public void setWind(double angleDeg, double speed) {
        wind.setWind(angleDeg, speed);
    }

    public void setGrowthP(double p) {
        if (p < 0.0 || p > 1.0) {
            throw new IllegalArgumentException("p must be in [0, 1]");
        }
        this.p = p;
    }

    public void setLightningF(double f) {
        if (f < 0.0 || f > 1.0) {
            throw new IllegalArgumentException("f must be in [0, 1]");
        }
        this.f = f;
    }

    public double getGrowthP() {
        return p;
    }

    public double getLightningF() {
        return f;
    }

    public WindNeighborhood getWindNeighborhood() {
        return wind;
    }

    /**
     * Clear the grid and seed random fuel patches with moisture / height.
     */
    public void resetTerrain() {
        for (int x = 0; x < realSizeX; x++) {
            for (int y = 0; y < realSizeY; y++) {
                cells[x][y] = EMPTY;
                moisture[x][y] = 0.0;
                height[x][y] = 0.0;
            }
        }
        for (int x = xStart; x < xEnd; x++) {
            for (int y = yStart; y < yEnd; y++) {
                if (rng.nextDouble() < INITIAL_FUEL_FRACTION) {
                    cells[x][y] = FUEL;
                    setRandomFuelAmount(x, y);
                    setRandomMoisture(x, y);
                }
            }
        }
    }

    @Override
    public int applyRule(int x, int y, int[] values) {
        int state = values[0];
        if (state == BURNING) {
            height[x][y] -= BURN_RATE;
            if (height[x][y] <= 0.0) {
                height[x][y] = 0.0;
                moisture[x][y] = 0.0;
                return EMPTY;
            }
            return BURNING;
        }
        if (state == FUEL) {
            moisture[x][y] = Math.max(0.0, moisture[x][y] - DRY_RATE);

            double bestIgnite = 0.0;
            boolean anyBurning = false;
            int[][] nbrs = wind.getNeighborIndices(x, y);
            for (int i = 1; i < values.length; i++) {
                if (values[i] != BURNING) {
                    continue;
                }
                anyBurning = true;
                int dx = nbrs[i][0] - x;
                int dy = nbrs[i][1] - y;
                double igniteProb = BASE_IGNITE
                        * (1.0 - moisture[x][y])
                        * heightFactor(height[x][y])
                        * windAlign(dx, dy);
                if (igniteProb > bestIgnite) {
                    bestIgnite = igniteProb;
                }
            }
            if (anyBurning && rng.nextDouble() < clampToUnit(bestIgnite)) {
                return BURNING;
            }
            double lightning = f * (1.0 - moisture[x][y]);
            return rng.nextDouble() < lightning ? BURNING : FUEL;
        }
        // EMPTY
        if (rng.nextDouble() < p) {
            setRandomFuelAmount(x, y);
            setRandomMoisture(x, y);
            return FUEL;
        }
        return EMPTY;
    }

    private void setRandomFuelAmount(int x, int y) {
        height[x][y] = MIN_FUEL_HEIGHT
                + rng.nextDouble() * (MAX_FUEL_HEIGHT - MIN_FUEL_HEIGHT);
    }

    private void setRandomMoisture(int x, int y) {
        moisture[x][y] = rng.nextDouble();
    }

    private static double heightFactor(double h) {
        if (h <= 0.0) {
            return 0.1;
        }
        return clampToUnit(h / MAX_FUEL_HEIGHT);
    }

    /**
     * Speed 0 → isotropic {@code 1}. Higher speed blends toward upwind
     * {@link #UPWIND_FACTOR} … downwind {@code 1 + ALIGN_BOOST}.
     */
    private double windAlign(int dx, int dy) {
        double s = wind.getSpeed();
        if (s <= 1e-9 || (dx == 0 && dy == 0)) {
            return 1.0;
        }
        double rad = Math.toRadians(wind.getAngleDeg());
        double wx = Math.cos(rad);
        double wy = Math.sin(rad);
        double len = Math.hypot(dx, dy);
        double align = (dx * wx + dy * wy) / len; // -1 upwind .. +1 downwind
        double t = (align + 1.0) * 0.5;           // 0 .. 1
        double directional = UPWIND_FACTOR + t * ((1.0 + ALIGN_BOOST) - UPWIND_FACTOR);
        return (1.0 - s) + s * directional;
    }

    private static double clampToUnit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
