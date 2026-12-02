package cellularautomata.core;

import java.util.function.DoubleFunction;
import java.util.function.Supplier;

/**
 * Single switch that wires a {@link BoundaryType} to dimension-specific factory lambdas.
 */
public final class BoundaryWiring {

    private BoundaryWiring() {
    }

    public static <B> B create(
            BoundaryType type,
            Supplier<B> periodic,
            DoubleFunction<B> fixed,
            Supplier<B> reflexive,
            double... parameters) {
        return switch (type) {
            case PERIODIC -> periodic.get();
            case FIXED -> fixed.apply(parameters[0]);
            case REFLEXIVE -> reflexive.get();
        };
    }
}
