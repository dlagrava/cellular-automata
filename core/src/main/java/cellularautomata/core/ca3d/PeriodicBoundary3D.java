package cellularautomata.core.ca3d;

/**
 * Periodic (wrap-around) boundary in 3D. Parallel to {@link PeriodicBoundary}.
 */
public class PeriodicBoundary3D implements IBoundary3D {

    private final int width;

    public PeriodicBoundary3D(int width_) {
        width = width_;
    }

    public PeriodicBoundary3D(INeighborhood3D neighborhood) {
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
                    ca[iX][iY][iL] = ca[iX][iY][sizeZ - iL - 2];
                    ca[iX][iY][sizeZ - 1 - iL] = ca[iX][iY][iL + 1];
                }
            }
            for (int iX = 0; iX < sizeX; iX++) {
                for (int iZ = 0; iZ < sizeZ; iZ++) {
                    ca[iX][iL][iZ] = ca[iX][sizeY - iL - 2][iZ];
                    ca[iX][sizeY - 1 - iL][iZ] = ca[iX][iL + 1][iZ];
                }
            }
            for (int iY = 0; iY < sizeY; iY++) {
                for (int iZ = 0; iZ < sizeZ; iZ++) {
                    ca[iL][iY][iZ] = ca[sizeX - iL - 2][iY][iZ];
                    ca[sizeX - 1 - iL][iY][iZ] = ca[iL + 1][iY][iZ];
                }
            }
        }
    }

    @Override
    public void setValue(int value) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
