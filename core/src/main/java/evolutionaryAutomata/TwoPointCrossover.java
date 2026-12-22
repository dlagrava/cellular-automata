package evolutionaryAutomata;

import java.util.Random;

/**
 * @deprecated Use {@link cellularautomata.core.evolution.TwoPointCrossover}.
 */
@Deprecated(since = "0.2", forRemoval = true)
public class TwoPointCrossover extends cellularautomata.core.evolution.TwoPointCrossover {

    public TwoPointCrossover() {
        super();
    }

    public TwoPointCrossover(Random rng) {
        super(rng);
    }
}
