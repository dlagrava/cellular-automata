# cellular-automata

![CI](https://github.com/dlagrava/cellular-automata/actions/workflows/ci.yml/badge.svg)
![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)

Java 21 library for 2D and 3D cellular automata, with JavaFX demos, an LWJGL volume viewer, and a headless CLI.

Licensed under the [GNU GPLv3](LICENSE).

Rules live in a UI-free `core` module (`ca2d` / `ca3d`). Display goes through `IExporter` (grids → pixels or files). Batch runs use `IStatsCollector` for CSV / frame output without a UI.

| Falling Sand | Forest Fire | Time Tunnel |
|:------------:|:-----------:|:-----------:|
| ![Falling Sand](docs/media/falling-sand.gif) | ![Forest Fire](docs/media/forest-fire.gif) | ![Time Tunnel](docs/media/time-tunnel.gif) |

More animations: [gallery on GitHub Pages](https://dlagrava.github.io/cellular-automata/). Regenerate media with [`./scripts/generate-media.sh`](scripts/generate-media.sh) (JDK 21 + ffmpeg).

## Modules

```text
cellular-automata/
  core/      # publishable library (no JavaFX): ca2d / ca3d, LUTs, genetic CA
  display/   # ColorMap, ImageWriter
  examples/  # concrete rules
  cli/       # headless batch runner
  demo/      # JavaFX apps
  demo3d/    # LWJGL Life-3D volume viewer
```

| Module | Role | UI |
|--------|------|----|
| **core** | Engine: `cellularautomata.core.ca2d` / `ca3d`, shared LUTs, genetic CA, `IExporter`, `IStatsCollector` | None — publishable |
| **display** | `ColorMap`, `ImageWriter` | No JavaFX |
| **examples** | Concrete rules (`GameOfLife`, `HPP`, `Life3D`, …) | No JavaFX |
| **cli** | Headless batch: run a CA for N steps with pluggable collectors | No JavaFX |
| **demo** | JavaFX: picker shell + standalone showpieces | JavaFX only here |
| **demo3d** | LWJGL sparse volume view (`Demo3DApp`) | OpenGL via LWJGL |

Rule catalog and CLI ids: [examples/README.md](examples/README.md).

### Genetic CA (`cellularautomata.core.evolution`)

Each cell owns a lookup-table genome. Fitness counts resource consumption (`1→0`); every few steps, below-mean cells adopt a crossover offspring with their fittest neighbor (optional bit-flip mutation). Export shows each LUT as an integer so rule diversity is visible. Available in the demo picker and as CLI `--ca genetic-ca`.

```java
GeneticCellularAutomata genetic = new GeneticCellularAutomata(
        size, size, setup, evolutionStep, false); // optional StartingPattern
genetic.initializeRules(RuleDistribution.HORIZONTALSPLIT, rule1, rule2);
genetic.selectCrossoverType(CrossoverType.UNIFORM, 0.5); // or ONEPOINT / TWOPOINT
// genetic.selectMutation(0.01); // optional, off by default
```

## Requirements

- JDK 21
- A display for JavaFX / LWJGL demos
- ffmpeg (only if regenerating gallery GIFs)

## Run

```bash
./gradlew :demo:run                 # JavaFX picker (Play / Pause / Step / Reset)
./gradlew :demo:runHodgePodge       # HodgePodge standalone
./gradlew :demo:runEmoticonHodge    # Emoticon HodgePodge showpiece
./gradlew :demo:runHPPReversibility # HPP two-chamber reversibility
./gradlew :demo:runWindForestFire   # Wind forest-fire standalone
./gradlew :demo3d:run               # LWJGL Life-3D volume viewer
```

Interactive demos are the Gradle tasks above (no large GUI screencast in the gallery).

### Batch / CLI

Headless runs (no JavaFX): pick a CA, step count, and collectors (`density`, `histogram`, `genetic-rules`). Optional `--frames` writes GIFs; `--out` writes CSV (stdout if omitted).

```bash
./gradlew :cli:run --args='--ca game-of-life --size 200 --steps 500 --collect density,histogram --out out/run.csv'
./gradlew :cli:runHPPReversibility --args='--frames out/hpp --steps 200 --every 10'
```

Build the library jar alone:

```bash
./gradlew :core:jar
```

## Add a cellular automaton

1. Subclass `IntegerCellularAutomata2D` (or `IntegerCellularAutomata3D`) in `examples` — packages under `cellularautomata.examples`.
2. Construct a `Setup` with the boundary and neighborhood you need.
3. Implement `applyRule` — `values[0]` is the cell; the rest are neighbors in neighborhood order.
4. Export with `exportValues(IExporter)` (demo uses `CanvasExporter`; `ImageWriter` writes files).
5. Wire into `demo` (picker + factory + `ColorMap`) and/or `cli` (`BatchCli` known-CA map).

Minimal 2D sketch:

```java
public class MyRule extends IntegerCellularAutomata2D {
    public MyRule(int sizeX, int sizeY, Setup setup) {
        super(sizeX, sizeY, setup);
        // initialize cells…
    }

    @Override
    public int applyRule(int x, int y, int[] values) {
        // return next state for (x, y)
        return values[0];
    }
}
```

### Double-valued automata

`core` also provides `DoubleCellularAutomata2D` for continuous cell state (same `Setup` / neighborhood / boundary path, `applyRule` returns `double`). Wire them like integer rules: subclass in `examples`, export via `IExporter`, pick a continuous `ColorMap` (`JetColorMap`, `BlueColorMap`). See [examples/README.md](examples/README.md) for Diffusion and Height-Field Water.
