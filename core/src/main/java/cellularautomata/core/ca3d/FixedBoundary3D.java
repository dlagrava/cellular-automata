package cellularautomata.core.ca3d;

/**
 * Fixed-value boundary in 3D. Parallel to {@link FixedBoundary}.
 */
public class FixedBoundary3D implements IBoundary3D {

    private int value;
    private final int width;

    public FixedBoundary3D(INeighborhood3D neighborhood, int value) {
        this.value = value;
        width = neighborhood.getRadius();
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public void computeBorders(int[][][] ca) {
        int sizeX = ca.length;
        int sizeY = ca[0].length;
        int sizeZ = ca[0][0].length;

        for (int iL = 0; iL < width; iL++) {
            for (int iX = 0; iX < sizeX; iX++) {
                for (int iY = 0; iY < sizeY; iY++) {
                    ca[iX][iY][iL] = value;
                    ca[iX][iY][sizeZ - 1 - iL] = value;
                }
            }
            for (int iX = 0; iX < sizeX; iX++) {
                for (int iZ = 0; iZ < sizeZ; iZ++) {
                    ca[iX][iL][iZ] = value;
                    ca[iX][sizeY - 1 - iL][iZ] = value;
                }
            }
            for (int iY = 0; iY < sizeY; iY++) {
                for (int iZ = 0; iZ < sizeZ; iZ++) {
                    ca[iL][iY][iZ] = value;
                    ca[sizeX - 1 - iL][iY][iZ] = value;
                }
            }
        }
    }

    @Override
    public void setValue(int value) {
        this.value = value;
    }
}
