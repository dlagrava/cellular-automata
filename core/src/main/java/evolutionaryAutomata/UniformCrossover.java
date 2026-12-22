package evolutionaryAutomata;

import java.util.Random;

/**
 * @deprecated Use {@link cellularautomata.core.evolution.UniformCrossover}.
 */
@Deprecated(since = "0.2", forRemoval = true)
public class UniformCrossover extends cellularautomata.core.evolution.UniformCrossover {

    public UniformCrossover() {
        super();
    }

    public UniformCrossover(Random rng) {
        super(rng);
    }
}
