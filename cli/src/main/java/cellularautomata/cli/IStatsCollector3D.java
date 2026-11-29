package cellularautomata.cli;

import cellularautomata.core.ca3d.ICellularAutomata3D;

/**
 * Observer for a 3D CA after each step. Parallel to {@code IStatsCollector} (2D).
 */
public interface IStatsCollector3D {

    void onStep(int step, ICellularAutomata3D ca);

    default void onFinish(ICellularAutomata3D ca) {}
}
