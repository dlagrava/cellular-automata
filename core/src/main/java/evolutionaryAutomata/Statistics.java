package evolutionaryAutomata;

import cellularautomata.core.LookupTable;

/**
 * @deprecated Use {@link cellularautomata.core.evolution.Statistics}.
 */
@Deprecated(since = "0.2", forRemoval = true)
public class Statistics extends cellularautomata.core.evolution.Statistics {

    public Statistics(LookupTable rule1, LookupTable rule2) {
        super(rule1, rule2);
    }
}
