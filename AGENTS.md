# AGENTS

Java 21 / Gradle multi-module cellular automata project. Prefer `README.md` for human docs; this file is agent constraints.

## Modules

| Module | Role | UI / JavaFX? |
|--------|------|--------------|
| `core` | Engine: `core.ca2d` / `core.ca3d` packages, shared LUTs, genetic CA | **No** — keep publishable / UI-free |
| `display` | `ColorMap`, `ImageWriter`, image helpers (depends on `core`) | No JavaFX |
| `examples` | Concrete rules (`GameOfLife`, `HPP`, …) | No JavaFX |
| `cli` | Headless batch (`BatchCli`, collectors) | **No** — no JavaFX |
| `demo` | JavaFX app (`DemoApp`, `CanvasExporter`) | **Yes** — only place for JavaFX |
| `demo3d` | LWJGL sparse volume view (`Demo3DApp`) | **No JavaFX** — OpenGL via LWJGL |

Do not add JavaFX (or demo-only types) to `core`, `display`, `examples`, or `cli`. Keep JavaFX in `demo` only; 3D interactive view lives in `demo3d`.

## Commands

```bash
./gradlew :demo:run          # JavaFX demo
./gradlew :demo:runHodgePodge # HodgePodge standalone JavaFX app
./gradlew :demo:runEmoticonHodge # Emoticon HodgePodge showpiece
./gradlew :demo:runHPPReversibility # HPP two-chamber reversibility demo
./gradlew :demo3d:run        # LWJGL Life-3D volume viewer
./gradlew :cli:run --args='--ca game-of-life --steps 500 --collect density'  # headless batch
./gradlew :cli:runHPPReversibility --args='--frames out/hpp --steps 200 --every 10'  # HPP reverse frames
./gradlew :core:jar          # library jar
./gradlew :core:test         # core unit tests
./gradlew test               # all modules
```

JDK 21 required.

## Add a rule

1. Subclass `IntegerCellularAutomata2D` (`cellularautomata.core.ca2d`) in `examples`.
2. Build a `Setup` (boundary + neighborhood); implement `applyRule(x, y, values)` — `values[0]` is the cell.
3. Wire into `demo` via `DemoApp` picker + factory + a `ColorMap` from `display`.

Export via `exportValues(IExporter)` — demo uses `CanvasExporter`; files via `ImageWriter`.

## Style

- Match existing Java style in the target module; minimal diffs.
- No unsolicited docs/tests/refactors.
- Prefer extending existing factories (`BoundaryFactory`, `NeighborhoodFactory`, `LookupTableFactory`) over parallel APIs.
