package evolutionaryAutomata;

import cellularautomata.core.ca2d.Setup;

/**
 * @deprecated Use {@link cellularautomata.core.evolution.GeneticCellularAutomata}.
 */
@Deprecated(since = "0.2", forRemoval = true)
public class GeneticCellularAutomata extends cellularautomata.core.evolution.GeneticCellularAutomata {

    public GeneticCellularAutomata(int sizeX, int sizeY, Setup setup, int evolutionStep, boolean cellStatus) {
        super(sizeX, sizeY, setup, evolutionStep, cellStatus);
    }

    public GeneticCellularAutomata(int sizeX, int sizeY, Setup setup, int evolutionStep,
                                   boolean cellStatus, StartingPattern pattern) {
        super(sizeX, sizeY, setup, evolutionStep, cellStatus, pattern);
    }
}
