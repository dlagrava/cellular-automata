package cellularautomata.core.ca3d;

/**
 * Factory for 3D neighborhoods. Parallel to {@link NeighborhoodFactory}.
 */
public class NeighborhoodFactory3D {

    public enum NeighborhoodType {VONNEUMANN, MOORE}

    public static INeighborhood3D generate(NeighborhoodType type) {
        switch (type) {
            case VONNEUMANN:
                return new VonNeumannNeighborhood3D();
            case MOORE:
                return new MooreNeighborhood3D();
            default:
                throw new IllegalArgumentException("Unknown neighborhood type: " + type);
        }
    }
}
