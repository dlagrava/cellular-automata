package cellularautomata.core.ca3d;

/**
 * Reflective boundary in 3D. Parallel to {@link ReflexiveBoundary}.
 */
public class ReflexiveBoundary3D implements IBoundary3D {

    private final int width;

    public ReflexiveBoundary3D(INeighborhood3D neighborhood) {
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

        for (int i = 0; i < width; i++) {
            for (int iX = 0; iX < sizeX; iX++) {
                for (int iY = 0; iY < sizeY; iY++) {
                    ca[iX][iY][width - i - 1] = ca[iX][iY][width + i + 1];
                    ca[iX][iY][sizeZ - i - 1] = ca[iX][iY][sizeZ - width - i - 2];
                }
            }
            for (int iX = 0; iX < sizeX; iX++) {
                for (int iZ = 0; iZ < sizeZ; iZ++) {
                    ca[iX][width - i - 1][iZ] = ca[iX][width + i + 1][iZ];
                    ca[iX][sizeY - i - 1][iZ] = ca[iX][sizeY - width - i - 2][iZ];
                }
            }
            for (int iY = 0; iY < sizeY; iY++) {
                for (int iZ = 0; iZ < sizeZ; iZ++) {
                    ca[width - i - 1][iY][iZ] = ca[width + i + 1][iY][iZ];
                    ca[sizeX - i - 1][iY][iZ] = ca[sizeX - width - i - 2][iY][iZ];
                }
            }
        }
    }

    @Override
    public void setValue(int value) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
