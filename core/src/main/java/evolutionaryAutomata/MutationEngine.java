package evolutionaryAutomata;

import java.util.Random;

/**
 * @deprecated Use {@link cellularautomata.core.evolution.MutationEngine}.
 */
@Deprecated(since = "0.2", forRemoval = true)
public class MutationEngine extends cellularautomata.core.evolution.MutationEngine {

    public MutationEngine(double mutationProbability, int tableSize) {
        super(mutationProbability, tableSize);
    }

    public MutationEngine(double mutationProbability, int tableSize, Random rng) {
        super(mutationProbability, tableSize, rng);
    }
}
