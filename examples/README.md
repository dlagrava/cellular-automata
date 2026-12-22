# Example rules

Concrete automata under `cellularautomata.examples` (and `…examples.windforestfire`). Most appear in the JavaFX demo picker and as CLI `--ca` ids (kebab-case below). Genetic CA lives in `core` (`cellularautomata.core.evolution`) but is exposed the same way.

CLI ids: `game-of-life`, `hex-life`, `falling-sand`, `forest-fire`, `wind-forest-fire`, `langtons-ant`, `hpp`, `parity`, `time-tunnel`, `west`, `diffusion`, `height-field-water`, `cyclic`, `brians-brain`, `emoticon-hodge`, `genetic-ca`, `life-3d`.

Standalone demos (not all have a matching `--ca`):

```bash
./gradlew :demo:runHodgePodge
./gradlew :demo:runEmoticonHodge
./gradlew :demo:runWindForestFire
./gradlew :demo:runHPPReversibility
./gradlew :demo3d:run
./gradlew :cli:runHPPReversibility --args='--frames out/hpp --steps 200 --every 10'
```

## Integer rules (2D)

### Game of Life

Conway’s Life: B3/S23 on a binary grid. CLI: `game-of-life`.

### Hex Life

Hexagonal Life on odd-r offset storage (`NeighborhoodType.HEX`): B2/S34. CLI forces even size. CLI: `hex-life`.

### Falling Sand

Three states — void, sand, glass — with Margolus-style falling-sand dynamics. CLI: `falling-sand`.

### Forest Fire

Drossel–Schwabl model: empty / tree / burning, with tree growth probability `p` and lightning probability `f` (`f ≪ p`). CLI: `forest-fire`.

### Wind Forest Fire

Wind-aware forest fire (`WindForestFire` + `WindNeighborhood`): empty / fuel / burning, plus moisture and vegetation-height auxiliaries. Spread biases downwind. CLI: `wind-forest-fire`. Extra flags: `--wind-angle DEG` (default `0` = +x), `--wind-speed S` (default `0.75`), `--p`, `--f`. Standalone UI: `./gradlew :demo:runWindForestFire`.

### Langton’s Ant

Classic Langton ant(s) on a black/white grid: turn and flip the cell under each ant. CLI: `langtons-ant`.

### HPP

Hardy–Pomeau–Pazzis lattice gas: particles on four lattice directions with collisions and solid walls. CLI: `hpp`.

### HPP two-chamber / reversibility

`HPPTwoChambers` extends HPP: sparse fluid in the left chamber, solid divider with a narrow tunnel. Demo and headless CLI run forward steps, reverse velocities, and export frames (optional one-cell perturb). No BatchCli `--ca` id — use:

```bash
./gradlew :demo:runHPPReversibility
./gradlew :cli:runHPPReversibility --args='--frames out/hpp --steps 200 --every 10'
```

### Parity

Each cell becomes the sum of its neighbors modulo 2. CLI: `parity`.

### Time Tunnel

Two-bit history rule: each cell stores the previous and current bit for reversible-style tunneling patterns. CLI: `time-tunnel`.

### West

Copies the east neighbor (Von Neumann); patterns drift left (−x). CLI: `west`.

### Cyclic

Griffeath cyclic CA: states `0 .. n−1` (default **n = 20**). A cell at `s` becomes `(s + 1) mod n` when at least `threshold` neighbors already hold that successor (default threshold `1`). Demo/CLI use PERIODIC + Moore. CLI: `cyclic`.

### Brian's Brain

Three states — off / on / dying. Off turns on with exactly two on neighbors; on → dying → off. Demo/CLI use PERIODIC + Moore. CLI: `brians-brain`.

### HodgePodge

Gerhardt–Schuster hodgepodge machine: healthy (`0`), infected (`1..n−1`), ill (`n`). Infection/ill neighbor counts drive infection; infected cells average the neighborhood and grow by `g`; ill cells recover. Defaults: `n=100`, `k1=2`, `k2=3`, `g=3`. No BatchCli `--ca` for the generic rule — standalone UI only: `./gradlew :demo:runHodgePodge`.

### Emoticon HodgePodge

Same `HodgePodge` rule with a small grid and `n` mapped onto an emoji face ladder (`paintNineSquareGroups`). CLI default size `30`; `--frames` writes emoji-tile GIFs. CLI: `emoticon-hodge`. Standalone UI: `./gradlew :demo:runEmoticonHodge`.

### Genetic CA

Per-cell LUT genomes with periodic crossover (`GeneticCellularAutomata` in `core`). CLI seeds a horizontal West/Parity split and uniform crossover. Collector `genetic-rules` needs `--ca genetic-ca` (optional `--histogram-file`). CLI: `genetic-ca`.

## Double-valued rules (2D)

Both use `DoubleCellularAutomata2D` (Von Neumann; prefer PERIODIC or FIXED).

### Diffusion

Discrete heat diffusion: each cell becomes the mean of itself and its N/E/S/W neighbors. CLI: `diffusion`.

### Height-Field Water

Toy height-field “water”: exported state is height `h`; a private velocity field drives ripples. Not a real shallow-water solver. CLI: `height-field-water`.

## 3D rules

### Life 3D

Carter Bays rule 4555 on a cubic Moore grid (`IntegerCellularAutomata3D`): survive with 4–5 neighbors, birth with exactly 5. CLI default size `32`; no `--collect` yet — use `--frames` (mid-slice + max-projection GIFs). CLI: `life-3d`. Interactive volume view: `./gradlew :demo3d:run`.
