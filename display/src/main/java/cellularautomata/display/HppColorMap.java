package cellularautomata.display;

/**
 * Palette for HPP cell values: empty chamber, gas density ramp, solid walls.
 */
public final class HppColorMap {

    /** Shared empty-chamber background. */
    public static final int CHAMBER_COLOR = 0x1A2332;
    /** Distinct wall / obstacle color (SOLID bit set). */
    public static final int SOLID_COLOR = 0x8B95A5;
    public static final int GAS_COLOR = 0xF0C040;

    /** HPP {@code SOLID} bit value; kept local so display stays free of examples. */
    private static final int SOLID = 16;

    private HppColorMap() {
    }

    /**
     * Indexed map covering 0–15 (fluid) and 16–31 (solid ± bounced particles).
     */
    public static IndexedColorMap create() {
        int[] colors = new int[SOLID * 2];
        colors[0] = CHAMBER_COLOR;
        for (int i = 1; i < SOLID; i++) {
            colors[i] = lerpRgb(CHAMBER_COLOR, GAS_COLOR, i / (double) (SOLID - 1));
        }
        for (int i = SOLID; i < colors.length; i++) {
            colors[i] = SOLID_COLOR;
        }
        return new IndexedColorMap(colors);
    }

    private static int lerpRgb(int from, int to, double t) {
        int fr = (from >> 16) & 0xFF;
        int fg = (from >> 8) & 0xFF;
        int fb = from & 0xFF;
        int tr = (to >> 16) & 0xFF;
        int tg = (to >> 8) & 0xFF;
        int tb = to & 0xFF;
        int r = (int) Math.round(fr + (tr - fr) * t);
        int g = (int) Math.round(fg + (tg - fg) * t);
        int b = (int) Math.round(fb + (tb - fb) * t);
        return (r << 16) | (g << 8) | b;
    }
}
