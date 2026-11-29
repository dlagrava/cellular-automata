package cellularautomata.core.ca3d;

/**
 * Factory for 3D boundary conditions. Parallel to {@link BoundaryFactory}.
 */
public class BoundaryFactory3D {

    public enum BoundaryType {PERIODIC, FIXED, REFLEXIVE}

    public static IBoundary3D generateReflexiveBoundary(INeighborhood3D neighborhood) {
        return new ReflexiveBoundary3D(neighborhood);
    }

    public static IBoundary3D generatePeriodicBoundary(INeighborhood3D neighborhood) {
        return new PeriodicBoundary3D(neighborhood);
    }

    public static IBoundary3D generateFixedBoundary(INeighborhood3D neighborhood, int value) {
        return new FixedBoundary3D(neighborhood, value);
    }
}
