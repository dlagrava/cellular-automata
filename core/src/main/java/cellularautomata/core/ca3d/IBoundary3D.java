package cellularautomata.core.ca3d;

/**
 * 3D boundary condition. Parallel to {@link IBoundary}.
 */
public interface IBoundary3D {

    int getWidth();

    void computeBorders(int[][][] ca);

    void setValue(int value);
}
