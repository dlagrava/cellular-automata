package cellularautomata.cli;

import cellularautomata.core.ca3d.ICellularAutomata3D;

import java.util.List;
import java.util.Objects;

/**
 * Headless N-step loop for 3D automata. Parallel to {@link BatchRunner}.
 */
public final class BatchRunner3D {

    public void run(ICellularAutomata3D ca, int steps, List<IStatsCollector3D> collectors) {
        Objects.requireNonNull(ca, "ca");
        Objects.requireNonNull(collectors, "collectors");
        if (steps < 0) {
            throw new IllegalArgumentException("steps must be non-negative: " + steps);
        }

        for (int step = 0; step < steps; step++) {
            ca.collisionAndPropagation();
            for (IStatsCollector3D collector : collectors) {
                collector.onStep(step, ca);
            }
        }
        for (IStatsCollector3D collector : collectors) {
            collector.onFinish(ca);
        }
    }
}
