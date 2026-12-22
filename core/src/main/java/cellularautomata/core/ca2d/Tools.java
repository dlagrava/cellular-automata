package cellularautomata.core.ca2d;

import java.util.Arrays;
import java.util.Random;

/**
 * @author lagravas
 */
public class Tools {

    /**
     * @param table
     * @param value
     */
    public static void initializeHalfWithValue(int[][] table, int value) {
        for (int iX = 0; iX < table.length; ++iX) {
            for (int iY = 0; iY < table[iX].length / 2; ++iY) {
                table[iX][iY] = value;
            }
        }
    }

    /**
     * @param table
     * @param value
     * @param radius
     */
    public static void initializeCircle(int[][] table, int value, int[] center, int radius) {
        for (int iX = 0; iX < table.length; ++iX) {
            for (int iY = 0; iY < table[iX].length; ++iY) {
                if ((iX - center[0]) * (iX - center[0]) + (iY - center[1]) * (iY - center[1]) == radius * radius) {
                    table[iX][iY] = value;
                }
            }
        }

    }


    public static void initializeDisk(int[][] table, int value, int[] center, int radius) {
        for (int iX = 0; iX < table.length; ++iX) {
            for (int iY = 0; iY < table[iX].length; ++iY) {
                if ((iX - center[0]) * (iX - center[0]) + (iY - center[1]) * (iY - center[1]) <= radius * radius) {
                    table[iX][iY] = value;
                }
            }
        }

    }

    public static void initializeDisk(double[][] table, double value, int[] center, int radius) {
        for (int iX = 0; iX < table.length; ++iX) {
            for (int iY = 0; iY < table[iX].length; ++iY) {
                if ((iX - center[0]) * (iX - center[0]) + (iY - center[1]) * (iY - center[1]) <= radius * radius) {
                    table[iX][iY] = value;
                }
            }
        }

    }


    /**
     * @param table
     * @param value
     * @param cornerX
     * @param cornerY
     */
    public static void initializeFilledSquare(int[][] table, int value, int cornerX, int cornerY, int side) {
        for (int iX = cornerX; iX < cornerX + side; ++iX) {
            for (int iY = cornerY; iY < cornerY + side; ++iY) {
                table[iX][iY] = value;
            }
        }
    }

    public static void initializeEmptySquare(int[][] table, int value, int cornerX, int cornerY, int side) {

        for (int iX = cornerX; iX < cornerX + side; ++iX) {
            table[iX][cornerY] = value;
            table[iX][cornerY + side - 1] = value;
        }

        for (int iY = cornerY; iY < cornerY + side; ++iY) {
            table[cornerX][iY] = value;
            table[cornerX + side - 1][iY] = value;
        }

    }

    /**
     * Initialize a 2D array with random picks from {@code values}.
     */
    public static void initializeRandom(int[][] table, int[] values) {
        initializeRandom(table, values, new Random());
    }

    /**
     * Seeded variant for reproducible examples / CLI.
     */
    public static void initializeRandom(int[][] table, int[] values, long seed) {
        initializeRandom(table, values, new Random(seed));
    }

    /**
     * Initialize a 2D array with random picks from {@code values} using {@code rng}.
     */
    public static void initializeRandom(int[][] table, int[] values, Random rng) {
        for (int iX = 0; iX < table.length; ++iX) {
            for (int iY = 0; iY < table[iX].length; ++iY) {
                table[iX][iY] = values[rng.nextInt(values.length)];
            }
        }
    }

    /**
     * Return the min value of the 2D Array
     *
     * @param values a 2D Array
     * @return the min value of the 2D Array or Integer.MAX_VALUE
     */
    public static int getMin(int[][] values) {
        return Arrays.stream(values)
                .flatMapToInt(Arrays::stream)
                .min()
                .orElse(Integer.MAX_VALUE);
    }

    public static int getMax(int[][] values) {
        return Arrays.stream(values)
                .flatMapToInt(Arrays::stream)
                .max()
                .orElse(Integer.MIN_VALUE);
    }

    /**
     * Return the min value of the 2D array.
     *
     * @param values a 2D array
     * @return the min value, or {@link Double#POSITIVE_INFINITY} if empty
     */
    public static double getMin(double[][] values) {
        return Arrays.stream(values)
                .flatMapToDouble(Arrays::stream)
                .min()
                .orElse(Double.POSITIVE_INFINITY);
    }

    public static double getMax(double[][] values) {
        return Arrays.stream(values)
                .flatMapToDouble(Arrays::stream)
                .max()
                .orElse(Double.NEGATIVE_INFINITY);
    }

}
