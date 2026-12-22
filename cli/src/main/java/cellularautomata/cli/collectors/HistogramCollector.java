package cellularautomata.cli.collectors;

import cellularautomata.core.ca2d.ICellularAutomata;
import cellularautomata.core.ca2d.IStatsCollector;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Per-step value histogram over the logical grid. CSV: {@code step,value,count}.
 *
 * @author Daniel Lagrava
 */
public final class HistogramCollector implements IStatsCollector {

    private final PrintStream out;
    private final List<String> rows = new ArrayList<>();

    public HistogramCollector(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out");
    }

    @Override
    public void onStep(int step, ICellularAutomata ca) {
        Map<Integer, Long> counts = new TreeMap<>();
        int sizeX = ca.getSizeX();
        int sizeY = ca.getSizeY();
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                counts.merge(Grids.getInt(ca, x, y), 1L, Long::sum);
            }
        }
        for (Map.Entry<Integer, Long> entry : counts.entrySet()) {
            rows.add(step + "," + entry.getKey() + "," + entry.getValue());
        }
    }

    @Override
    public void onFinish(ICellularAutomata ca) {
        out.println("step,value,count");
        for (String row : rows) {
            out.println(row);
        }
    }
}
