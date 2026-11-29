package cellularautomata.core.ca3d;

/**
 * 3D cellular automata lifecycle. Parallel to {@link ICellularAutomata}.
 */
public interface ICellularAutomata3D {

    void copyNeighborValues();

    void collision();

    void propagation();

    void postProcessing();

    void collisionAndPropagation();

    int getSizeX();

    int getSizeY();

    int getSizeZ();

    void exportValues(IExporter3D exporter);
}
