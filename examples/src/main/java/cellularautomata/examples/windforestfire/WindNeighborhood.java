package cellularautomata.examples.windforestfire;

import cellularautomata.core.OffsetNeighborhoods;
import cellularautomata.core.ca2d.INeighborhood;

/**
 * Fixed-size wind-biased neighborhood. Radius and neighbor count never change, so
 * {@code Setup} / {@code temporaryArrays} stay valid when wind is retuned live via
 * {@link #setWind(double, double)}.
 *
 * <p>Layout: self + isotropic Moore ring (radius 1) + downwind-biased slots.
 * Unused downwind slots are {@code {0,0}} (self) so they never invent burning
 * neighbors for a fuel cell.
 *
 * <p>{@link #getNeighborIndices(int, int)} returns a reusable buffer valid only
 * until the next call on this instance.
 */
public class WindNeighborhood implements INeighborhood {

    /** Max Chebyshev radius (borders + downwind reach). */
    public static final int MAX_RADIUS = 3;

    /** Speed in {@code [0, 1]} maps to reach {@code 0 .. MAX_RADIUS}. */
    public static final double MAX_SPEED = 1.0;

    private static final int[][] MOORE = {
            {0, 0},
            {1, 0},
            {0, 1},
            {-1, 0},
            {0, -1},
            {1, 1},
            {-1, 1},
            {-1, -1},
            {1, -1}
    };

    /** Extra slots beyond Moore for downwind / cone offsets. */
    private static final int DOWNWIND_SLOTS = 8;

    private static final int TOTAL = MOORE.length + DOWNWIND_SLOTS;

    private final int[][] offsets = new int[TOTAL][2];
    private final int[][] neighbors = new int[TOTAL][2];

    private double angleDeg;
    private double speed;

    public WindNeighborhood() {
        setWind(0.0, 0.0);
    }

    public WindNeighborhood(double angleDeg, double speed) {
        setWind(angleDeg, speed);
    }

    /**
     * Live wind update. Does not change {@link #getTotalNeighborNumber()} or
     * {@link #getRadius()}.
     *
     * @param angleDeg direction wind blows <em>to</em> (0° = +x, 90° = +y)
     * @param speed    {@code [0, 1]}; 0 = Moore only; ~0.5 already reaches distance 2;
     *                 1 = full {@link #MAX_RADIUS} cone
     */
    public void setWind(double angleDeg, double speed) {
        this.angleDeg = angleDeg;
        this.speed = clamp(speed, 0.0, MAX_SPEED);
        rebuildOffsets();
    }

    public double getAngleDeg() {
        return angleDeg;
    }

    public double getSpeed() {
        return speed;
    }

    @Override
    public int[][] getNeighborIndices(int x, int y) {
        return OffsetNeighborhoods.apply2D(x, y, offsets, neighbors);
    }

    @Override
    public int getTotalNeighborNumber() {
        return TOTAL;
    }

    @Override
    public int getRadius() {
        return MAX_RADIUS;
    }

    private void rebuildOffsets() {
        for (int i = 0; i < MOORE.length; i++) {
            offsets[i][0] = MOORE[i][0];
            offsets[i][1] = MOORE[i][1];
        }
        for (int i = MOORE.length; i < TOTAL; i++) {
            offsets[i][0] = 0;
            offsets[i][1] = 0;
        }

        // speed 0 → Moore only; modest speed already adds distance-2 downwind.
        int maxD = (int) Math.round(speed * MAX_RADIUS);
        if (maxD < 2) {
            return;
        }

        double rad = Math.toRadians(angleDeg);
        double wx = Math.cos(rad);
        double wy = Math.sin(rad);
        double px = -wy;
        double py = wx;

        int slot = MOORE.length;
        for (int d = 2; d <= maxD && slot < TOTAL; d++) {
            slot = addUnique(round(d * wx), round(d * wy), slot);
            // Widen the cone for farther reach.
            if (d >= 2 && maxD >= 3 && slot < TOTAL) {
                slot = addUnique(round(d * wx + px), round(d * wy + py), slot);
            }
            if (d >= 2 && maxD >= 3 && slot < TOTAL) {
                slot = addUnique(round(d * wx - px), round(d * wy - py), slot);
            }
        }
    }

    private int addUnique(int dx, int dy, int slot) {
        if (slot >= TOTAL) {
            return slot;
        }
        if (dx == 0 && dy == 0) {
            return slot;
        }
        if (chebyshev(dx, dy) > MAX_RADIUS) {
            return slot;
        }
        for (int i = 0; i < slot; i++) {
            if (offsets[i][0] == dx && offsets[i][1] == dy) {
                return slot;
            }
        }
        offsets[slot][0] = dx;
        offsets[slot][1] = dy;
        return slot + 1;
    }

    private static int chebyshev(int dx, int dy) {
        return Math.max(Math.abs(dx), Math.abs(dy));
    }

    private static int round(double v) {
        return (int) Math.round(v);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
