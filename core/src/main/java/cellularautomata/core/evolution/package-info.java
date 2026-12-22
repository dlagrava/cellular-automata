/**
 * Evolutionary cellular automata: each cell owns a lookup-table genome.
 *
 * <p>Fitness is resource consumption (cell value {@code 1 → 0}). Periodically,
 * below-mean cells replace their LUT with a crossover offspring of themselves
 * and their fittest neighbor; optional bit-flip mutation may follow.
 *
 * <p>Typical init order:
 * <ol>
 *   <li>construct {@link cellularautomata.core.evolution.GeneticCellularAutomata}</li>
 *   <li>{@link cellularautomata.core.evolution.GeneticCellularAutomata#initializeRules}</li>
 *   <li>{@link cellularautomata.core.evolution.GeneticCellularAutomata#selectCrossoverType}</li>
 *   <li>optional {@link cellularautomata.core.evolution.GeneticCellularAutomata#selectMutation}</li>
 * </ol>
 *
 * <p>Export encodes each cell's LUT as a 32-bit integer (optionally masked by
 * the cell value) so rule diversity is visible in the renderer.
 *
 * @author Daniel Lagrava
 */
package cellularautomata.core.evolution;
