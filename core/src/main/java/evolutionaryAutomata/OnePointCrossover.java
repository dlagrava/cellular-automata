package evolutionaryAutomata;

import java.util.Random;

/**
 * @deprecated Use {@link cellularautomata.core.evolution.OnePointCrossover}.
 */
@Deprecated(since = "0.2", forRemoval = true)
public class OnePointCrossover extends cellularautomata.core.evolution.OnePointCrossover {

    public OnePointCrossover() {
        super();
    }

    public OnePointCrossover(Random rng) {
        super(rng);
    }
}
