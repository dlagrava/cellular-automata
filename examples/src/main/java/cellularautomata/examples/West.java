package cellularautomata.examples;

import cellularautomata.core.ca2d.BoundaryFactory;
import cellularautomata.core.ca2d.ICellularAutomata;
import cellularautomata.core.ca2d.IntegerCellularAutomata2D;
import cellularautomata.core.ca2d.NeighborhoodFactory;
import cellularautomata.core.ca2d.Setup;
import cellularautomata.core.ca2d.Tools;
import cellularautomata.display.ColorMap;
import cellularautomata.display.GrayLevelColorMap;
import cellularautomata.display.ImageWriter;

/**
 * @author Daniel Lagrava
 */
public class West extends IntegerCellularAutomata2D {
    /**
     * Constructor of the West CA
     *
     * @param sizeX
     * @param sizeY
     * @param setup
     */
    public West(int sizeX, int sizeY, Setup setup) {
        super(sizeX, sizeY, setup);
        int[] center = {sizeX / 2, sizeY / 2};
        Tools.initializeCircle(cells, 1, center, sizeX / 3);
    }

    /**
     * West motion: copy the east neighbor (Von Neumann values[1] = (x+1,y)).
     * Ones then travel left (−x); not the west/left neighbor at values[3].
     *
     * @param x
     * @param y
     * @param values
     * @return
     */
    @Override
    public int applyRule(int x, int y, int[] values) {
        return values[1];
    }

    public static void main(String[] args) {
        int sizeX = 127;
        int sizeY = 127;
        int iterations = 400;


        Setup setup = new Setup(BoundaryFactory.BoundaryType.PERIODIC, NeighborhoodFactory.NeighborhoodType.VONNEUMANN, sizeX, sizeY);
        ICellularAutomata ca = new West(sizeX, sizeY, setup);

        ColorMap colorMap = new GrayLevelColorMap(0, 1);
        ImageWriter writer = new ImageWriter(sizeX, sizeY, colorMap);


        for (int iT = 0; iT < iterations; iT++) {
            writer.setFileName("/tmp/output" + ImageWriter.padding(iT, 6) + ".gif");
            ca.exportValues(writer);
            // evolution steps
            ca.copyNeighborValues();
            ca.collision();
            ca.postProcessing();

        }

    }


}
