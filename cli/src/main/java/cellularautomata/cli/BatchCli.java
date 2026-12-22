package cellularautomata.cli;

import cellularautomata.cli.collectors.DensityCollector;
import cellularautomata.cli.collectors.EmoticonFramesCollector;
import cellularautomata.cli.collectors.GeneticRulesCollector;
import cellularautomata.cli.collectors.HexImageFramesCollector;
import cellularautomata.cli.collectors.HistogramCollector;
import cellularautomata.cli.collectors.ImageFramesCollector;
import cellularautomata.cli.collectors.VolumeFramesCollector;
import cellularautomata.core.ca2d.ICellularAutomata;
import cellularautomata.core.ca3d.ICellularAutomata3D;
import cellularautomata.core.ca2d.IStatsCollector;
import cellularautomata.examples.windforestfire.WindForestFire;
import cellularautomata.examples.windforestfire.WindNeighborhood;
import cellularautomata.core.evolution.GeneticCellularAutomata;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Headless batch entry point: parse args, build CA + collectors, run {@link BatchRunner}.
 *
 * @author Daniel Lagrava
 */
public final class BatchCli {

    private static final Set<String> KNOWN_CA = Set.of(
            "game-of-life",
            "hex-life",
            "falling-sand",
            "forest-fire",
            "wind-forest-fire",
            "langtons-ant",
            "hpp",
            "parity",
            "time-tunnel",
            "west",
            "diffusion",
            "height-field-water",
            "cyclic",
            "brians-brain",
            "emoticon-hodge",
            "genetic-ca",
            "life-3d"
    );

    private static final Set<String> KNOWN_COLLECTORS = Set.of(
            "histogram",
            "density",
            "genetic-rules"
    );

    private static final int DEFAULT_SIZE = 200;
    private static final int DEFAULT_EMOTICON_SIZE = 30;
    private static final int DEFAULT_LIFE3D_SIZE = 32;
    private static final int DEFAULT_STEPS = 100;
    private static final int DEFAULT_PIXEL_SCALE = 2;

    private BatchCli() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out, System.err);
        if (code != 0) {
            System.exit(code);
        }
    }

    /**
     * Parse args and run a batch (or print usage / errors). Package-visible for tests later.
     *
     * @return process exit code (0 = success)
     */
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

        if (ExampleFactory.is3D(options.ca)) {
            return run3D(options, out, err);
        }

        ICellularAutomata ca;
        try {
            ca = createCa(options);
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            return 1;
        }

        PrintStream csvOut = out;
        boolean closeCsv = false;
        try {
            if (needsCsv(options)) {
                if (options.out != null) {
                    Path csvPath = Path.of(options.out);
                    Path parent = csvPath.getParent();
                    if (parent != null) {
                        Files.createDirectories(parent);
                    }
                    OutputStream stream = Files.newOutputStream(csvPath);
                    csvOut = new PrintStream(stream, true, StandardCharsets.UTF_8);
                    closeCsv = true;
                }
            }

            List<IStatsCollector> collectors = createCollectors(options, ca, csvOut);
            new BatchRunner().run(ca, options.steps, collectors);
            return 0;
        } catch (UsageException e) {
            err.println(e.getMessage());
            return 2;
        } catch (IOException e) {
            err.println(e.getMessage());
            return 1;
        } finally {
            if (closeCsv) {
                csvOut.close();
            }
        }
    }

    private static int run3D(Options options, PrintStream out, PrintStream err) {
        if (!options.collect.isEmpty()) {
            err.println("life-3d does not support --collect yet; use --frames");
            return 2;
        }
        if (options.framesDir == null) {
            err.println("life-3d requires --frames");
            return 2;
        }

        ICellularAutomata3D ca;
        try {
            ca = ExampleFactory.create3D(options.ca, options.size);
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            return 1;
        }

        try {
            Path dir = Path.of(options.framesDir);
            Files.createDirectories(dir);
            List<IStatsCollector3D> collectors = List.of(
                    new VolumeFramesCollector(dir, ExampleFactory.colorMap(options.ca), options.pixelScale));
            new BatchRunner3D().run(ca, options.steps, collectors);
            return 0;
        } catch (IOException e) {
            err.println(e.getMessage());
            return 1;
        }
    }

    static Options parse(String[] args) {
        Options options = new Options();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> options.help = true;
                case "--ca" -> options.ca = requireValue(args, ++i, "--ca");
                case "--size" -> {
                    options.size = parsePositiveInt(requireValue(args, ++i, "--size"), "--size");
                    options.sizeSet = true;
                }
                case "--steps" -> options.steps = parseNonNegativeInt(requireValue(args, ++i, "--steps"), "--steps");
                case "--collect" -> options.collect = splitCsv(requireValue(args, ++i, "--collect"));
                case "--out" -> options.out = requireValue(args, ++i, "--out");
                case "--frames" -> options.framesDir = requireValue(args, ++i, "--frames");
                case "--pixel-scale" -> options.pixelScale = parsePositiveInt(
                        requireValue(args, ++i, "--pixel-scale"), "--pixel-scale");
                case "--histogram-file" -> options.histogramFile = requireValue(args, ++i, "--histogram-file");
                case "--wind-angle" -> {
                    options.windAngleDeg = parseDouble(requireValue(args, ++i, "--wind-angle"), "--wind-angle");
                    options.windParamsSet = true;
                }
                case "--wind-speed" -> {
                    options.windSpeed = parseUnitInterval(
                            requireValue(args, ++i, "--wind-speed"), "--wind-speed");
                    options.windParamsSet = true;
                }
                case "--p" -> {
                    options.growthP = parseUnitInterval(requireValue(args, ++i, "--p"), "--p");
                    options.windParamsSet = true;
                }
                case "--f" -> {
                    options.lightningF = parseUnitInterval(requireValue(args, ++i, "--f"), "--f");
                    options.windParamsSet = true;
                }
                default -> throw new UsageException("Unknown argument: " + arg);
            }
        }

        if (options.help) {
            return options;
        }
        if (options.ca == null || options.ca.isBlank()) {
            throw new UsageException("Missing required --ca");
        }
        String caId = options.ca.toLowerCase(Locale.ROOT);
        if (!KNOWN_CA.contains(caId)) {
            throw new UsageException("Unknown --ca '" + options.ca + "'. Expected one of: " + String.join(", ", KNOWN_CA));
        }
        options.ca = caId;
        if (options.windParamsSet && !"wind-forest-fire".equals(caId)) {
            throw new UsageException(
                    "--wind-angle / --wind-speed / --p / --f require --ca wind-forest-fire");
        }
        if ("emoticon-hodge".equals(caId) && !options.sizeSet) {
            options.size = DEFAULT_EMOTICON_SIZE;
        }
        if ("life-3d".equals(caId) && !options.sizeSet) {
            options.size = DEFAULT_LIFE3D_SIZE;
        }

        if (options.collect.isEmpty() && options.framesDir == null) {
            throw new UsageException("Specify --collect and/or --frames");
        }
        for (String id : options.collect) {
            if (!KNOWN_COLLECTORS.contains(id)) {
                throw new UsageException(
                        "Unknown collector '" + id + "'. Expected one of: " + String.join(", ", KNOWN_COLLECTORS));
            }
        }
        return options;
    }

    private static ICellularAutomata createCa(Options options) {
        if ("wind-forest-fire".equals(options.ca)) {
            return ExampleFactory.createWindForestFire(
                    options.size,
                    options.windAngleDeg,
                    options.windSpeed,
                    options.growthP,
                    options.lightningF);
        }
        return ExampleFactory.create(options.ca, options.size);
    }

    private static boolean needsCsv(Options options) {
        return !options.collect.isEmpty();
    }

    private static List<IStatsCollector> createCollectors(
            Options options, ICellularAutomata ca, PrintStream csvOut) throws IOException {
        List<IStatsCollector> collectors = new ArrayList<>();
        for (String id : options.collect) {
            switch (id) {
                case "histogram" -> collectors.add(new HistogramCollector(csvOut));
                case "density" -> collectors.add(new DensityCollector(csvOut));
                case "genetic-rules" -> {
                    if (!(ca instanceof GeneticCellularAutomata)) {
                        throw new UsageException("genetic-rules requires --ca genetic-ca");
                    }
                    collectors.add(new GeneticRulesCollector(csvOut, options.histogramFile));
                }
                default -> throw new UsageException("Unknown collector '" + id + "'");
            }
        }
        if (options.framesDir != null) {
            Path dir = Path.of(options.framesDir);
            Files.createDirectories(dir);
            if ("emoticon-hodge".equals(options.ca)) {
                collectors.add(new EmoticonFramesCollector(dir, ExampleFactory.EMOTICON_N));
            } else if ("hex-life".equals(options.ca)) {
                collectors.add(new HexImageFramesCollector(
                        dir, ExampleFactory.colorMap(options.ca), options.pixelScale));
            } else {
                collectors.add(new ImageFramesCollector(
                        dir, ExampleFactory.colorMap(options.ca), options.pixelScale));
            }
        }
        return collectors;
    }

    private static String requireValue(String[] args, int index, String flag) {
        if (index >= args.length) {
            throw new UsageException(flag + " requires a value");
        }
        return args[index];
    }

    private static int parsePositiveInt(String raw, String flag) {
        int value = parseInt(raw, flag);
        if (value <= 0) {
            throw new UsageException(flag + " must be positive: " + raw);
        }
        return value;
    }

    private static int parseNonNegativeInt(String raw, String flag) {
        int value = parseInt(raw, flag);
        if (value < 0) {
            throw new UsageException(flag + " must be non-negative: " + raw);
        }
        return value;
    }

    private static int parseInt(String raw, String flag) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new UsageException(flag + " must be an integer: " + raw);
        }
    }

    private static double parseDouble(String raw, String flag) {
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new UsageException(flag + " must be a number: " + raw);
        }
    }

    private static double parseUnitInterval(String raw, String flag) {
        double value = parseDouble(raw, flag);
        if (value < 0.0 || value > 1.0) {
            throw new UsageException(flag + " must be in [0, 1]: " + raw);
        }
        return value;
    }

    private static List<String> splitCsv(String raw) {
        LinkedHashSet<String> ids = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String id = part.trim().toLowerCase(Locale.ROOT);
            if (!id.isEmpty()) {
                ids.add(id);
            }
        }
        return new ArrayList<>(ids);
    }

    private static void printUsage(PrintStream out) {
        out.println("Usage: BatchCli --ca <id> [--size N] [--steps N] --collect <ids> [--out path] [--frames dir] [--histogram-file path]");
        out.println("  --ca                one of: " + String.join(", ", KNOWN_CA));
        out.println("  --size              grid size (default " + DEFAULT_SIZE
                + "; emoticon-hodge default " + DEFAULT_EMOTICON_SIZE
                + "; life-3d default " + DEFAULT_LIFE3D_SIZE + ")");
        out.println("  --steps             steps to run (default " + DEFAULT_STEPS + ")");
        out.println("  --collect           comma list: " + String.join(", ", KNOWN_COLLECTORS));
        out.println("  --out               CSV path (stdout if omitted)");
        out.println("  --frames <dir>      write GIF frames (emoji tiles for emoticon-hodge;"
                + " slice + max-proj for life-3d)");
        out.println("  --pixel-scale N     GIF cell size in pixels (default " + DEFAULT_PIXEL_SCALE
                + "; ignored for emoticon-hodge)");
        out.println("  --histogram-file    genetic-rules finish histogram path");
        out.println("  --wind-angle DEG    wind-forest-fire: blow-to angle (default "
                + ExampleFactory.DEFAULT_WIND_ANGLE_DEG + "; 0=+x, 90=+y)");
        out.println("  --wind-speed S      wind-forest-fire: speed in [0, "
                + WindNeighborhood.MAX_SPEED + "] (default "
                + ExampleFactory.DEFAULT_WIND_SPEED + ")");
        out.println("  --p P               wind-forest-fire: growth prob in [0, 1] (default "
                + WindForestFire.DEFAULT_P + ")");
        out.println("  --f F               wind-forest-fire: lightning prob in [0, 1] (default "
                + WindForestFire.DEFAULT_F + ")");
        out.println("  -h, --help          show this help");
    }

    static final class Options {
        boolean help;
        String ca;
        int size = DEFAULT_SIZE;
        boolean sizeSet;
        int steps = DEFAULT_STEPS;
        List<String> collect = List.of();
        String out;
        String framesDir;
        int pixelScale = DEFAULT_PIXEL_SCALE;
        String histogramFile;
        boolean windParamsSet;
        double windAngleDeg = ExampleFactory.DEFAULT_WIND_ANGLE_DEG;
        double windSpeed = ExampleFactory.DEFAULT_WIND_SPEED;
        double growthP = WindForestFire.DEFAULT_P;
        double lightningF = WindForestFire.DEFAULT_F;
    }

    private static final class UsageException extends RuntimeException {
        UsageException(String message) {
            super(message);
        }
    }

}
