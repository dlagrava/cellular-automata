package cellularautomata.cli;

import cellularautomata.core.BoundaryType;
import cellularautomata.core.ca2d.NeighborhoodFactory;
import cellularautomata.core.ca2d.Setup;
import cellularautomata.display.HppColorMap;
import cellularautomata.display.ImageWriter;
import cellularautomata.display.IndexedColorMap;
import cellularautomata.examples.HPPTwoChambers;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Headless HPP two-chamber reversibility: N steps forward, reverse velocities,
 * N steps back. Optional one-cell perturbation at the midpoint. Frames written
 * every {@code --every T} steps (plus initial and final).
 */
public final class HPPReversibilityCli {

    private static final int DEFAULT_SIZE = 200;
    private static final int DEFAULT_STEPS = 100;
    private static final int DEFAULT_EVERY = 10;
    private static final int DEFAULT_PIXEL_SCALE = 3;

    private HPPReversibilityCli() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out, System.err);
        if (code != 0) {
            System.exit(code);
        }
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        Options options;
        try {
            options = parse(args);
        } catch (UsageException e) {
            err.println(e.getMessage());
            printUsage(err);
            return 2;
        }

        if (options.help) {
            printUsage(out);
            return 0;
        }

        try {
            Files.createDirectories(options.framesDir);
        } catch (IOException e) {
            err.println("Unable to create frames directory: " + e.getMessage());
            return 1;
        }

        Setup setup = new Setup(
                BoundaryType.PERIODIC,
                NeighborhoodFactory.NeighborhoodType.VONNEUMANN,
                options.size, options.size);
        HPPTwoChambers ca = new HPPTwoChambers(options.size, options.size, setup);
        IndexedColorMap colors = HppColorMap.create();
        ImageWriter writer = new ImageWriter(options.size, options.size, colors, options.pixelScale);

        int pivot = options.steps;
        int total = 2 * pivot;
        writeFrame(writer, options.framesDir, 0, pivot, ca);

        for (int t = 1; t <= pivot; t++) {
            ca.collisionAndPropagation();
            maybeWriteFrame(writer, options.framesDir, t, options.every, total, pivot, ca);
        }

        if (options.perturb) {
            ca.addParticle();
        }
        ca.reverse();

        for (int t = pivot + 1; t <= total; t++) {
            ca.collisionAndPropagation();
            maybeWriteFrame(writer, options.framesDir, t, options.every, total, pivot, ca);
        }

        out.println("Wrote frames to " + options.framesDir.toAbsolutePath()
                + " (size=" + options.size
                + ", steps=" + options.steps
                + ", total=" + total
                + ", every=" + options.every
                + ", perturb=" + options.perturb + ")");
        return 0;
    }

    private static void maybeWriteFrame(
            ImageWriter writer,
            Path dir,
            int step,
            int every,
            int total,
            int pivot,
            HPPTwoChambers ca) {
        if (step % every == 0 || step == total) {
            writeFrame(writer, dir, step, pivot, ca);
        }
    }

    private static void writeFrame(
            ImageWriter writer,
            Path dir,
            int step,
            int pivot,
            HPPTwoChambers ca) {
        Path file = dir.resolve("frame" + ImageWriter.padding(step, 6) + ".gif");
        writer.setFileName(file.toString());
        writer.setOverlayText(iterationText(step, pivot));
        ca.exportValues(writer);
    }

    /** Same wording as the JavaFX overlay. */
    static String iterationText(int step, int pivot) {
        if (step <= pivot) {
            return "it = " + step;
        }
        return "it = " + pivot + " + " + (step - pivot) + " (reverting)";
    }

    private static Options parse(String[] args) {
        Options options = new Options();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> options.help = true;
                case "--size" -> options.size = parsePositiveInt(requireValue(args, ++i, "--size"), "--size");
                case "--steps" -> options.steps = parsePositiveInt(requireValue(args, ++i, "--steps"), "--steps");
                case "--every", "-T" -> options.every = parsePositiveInt(requireValue(args, ++i, arg), arg);
                case "--frames" -> options.framesDir = Path.of(requireValue(args, ++i, "--frames"));
                case "--perturb" -> options.perturb = true;
                case "--pixel-scale", "--cell", "-n" -> options.pixelScale =
                        parsePositiveInt(requireValue(args, ++i, arg), arg);
                default -> throw new UsageException("Unknown argument: " + arg);
            }
        }
        if (options.help) {
            return options;
        }
        if (options.framesDir == null) {
            throw new UsageException("Specify --frames <dir>");
        }
        return options;
    }

    private static String requireValue(String[] args, int index, String flag) {
        if (index >= args.length) {
            throw new UsageException(flag + " requires a value");
        }
        return args[index];
    }

    private static int parsePositiveInt(String raw, String flag) {
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < 1) {
                throw new UsageException(flag + " must be >= 1");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new UsageException(flag + " must be an integer: " + raw);
        }
    }

    private static void printUsage(PrintStream out) {
        out.println("Usage: HPPReversibilityCli --frames <dir> [--size N] [--steps N] [--every T|-T T] [--perturb] [-n N]");
        out.println("  Runs N steps, reverses velocities, then N more (2N total).");
        out.println("  --frames <dir>      output directory for GIF frames (required)");
        out.println("  --size N            grid size (default " + DEFAULT_SIZE + ")");
        out.println("  --steps N           forward half-length; total evolution is 2N (default " + DEFAULT_STEPS + ")");
        out.println("  --every T, -T T     write a frame every T steps (default " + DEFAULT_EVERY + ")");
        out.println("                      also writes step 0 and the final step");
        out.println("  --perturb           flip one fluid cell at the midpoint before reverse");
        out.println("  -n, --cell, --pixel-scale N");
        out.println("                      each CA cell drawn as N×N pixels (default " + DEFAULT_PIXEL_SCALE + ")");
        out.println("  -h, --help          show this help");
    }

    static final class Options {
        boolean help;
        int size = DEFAULT_SIZE;
        int steps = DEFAULT_STEPS;
        int every = DEFAULT_EVERY;
        Path framesDir;
        boolean perturb;
        int pixelScale = DEFAULT_PIXEL_SCALE;
    }

    private static final class UsageException extends RuntimeException {
        UsageException(String message) {
            super(message);
        }
    }
}
