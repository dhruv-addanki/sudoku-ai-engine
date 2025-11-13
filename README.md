# sudoku-ai

Production-grade Sudoku generator, solver, and rater written in Java 17. The project couples fast constraint propagation with explainable human-style logic, then falls back to MRV-guided backtracking only when necessary. Every decision is logged as a `Step`, so puzzles can be analyzed, rated, and replayed from the CLI.

## Features
- **Hybrid solver** – runs Naked/Hidden Singles through X-Wing, then switches to randomized MRV backtracking with forward checking.
- **Explainable steps** – each logical deduction or elimination is logged with human-readable context for CLI playback or JSON export.
- **Puzzle generator** – carves symmetric puzzles from full boards, enforcing uniqueness and a target difficulty band.
- **Difficulty rater** – evaluates logical transcripts, entropy, and branching metrics to categorize puzzles as Easy/Medium/Hard/Expert.
- **Rich I/O** – parse 81-char or 9-line boards, render ASCII grids, single-line strings, candidate dumps, or JSON step logs.
- **CLI workflows** – generate, solve, rate, and validate puzzles with deterministic seeds for reproducibility.

## Build & Test
```bash
./gradlew clean build
```
This compiles sources, runs the JUnit 5 test suite, and produces `build/libs/sudoku-ai.jar` with the correct `Main-Class` manifest.

## Usage
```
java -jar build/libs/sudoku-ai.jar generate [--difficulty easy|medium|hard|expert] \
  [--symmetry rotational|none|horizontal|vertical] [--seed SEED] [--print-candidates]
java -jar build/libs/sudoku-ai.jar solve --puzzle "<81-chars>" [--explain] [--no-backtracking] [--seed SEED]
java -jar build/libs/sudoku-ai.jar rate --puzzle "<81-chars>"
java -jar build/libs/sudoku-ai.jar validate --puzzle "<81-chars>"
```
Examples:

```bash
# Generate a hard, rotationally symmetric puzzle with ASCII + line formats
java -jar build/libs/sudoku-ai.jar generate --difficulty hard --symmetry rotational --seed 1337

# Solve with a narrated step log
java -jar build/libs/sudoku-ai.jar solve --puzzle "53..7....6..195....98....6.8...6...34..8.3..17...2...6....6...28....419..5....8.." --explain

# Rate a puzzle and inspect entropy metrics
java -jar build/libs/sudoku-ai.jar rate --puzzle "..9748..1...6.7....2....9..7.....24.64.1.59.23.85.....9..2....1....4.5...5..7631.."

# Validate givens + uniqueness before sharing
java -jar build/libs/sudoku-ai.jar validate --puzzle "1....7.9.3..2...8..9..3..5.4..1..9.7..4...3..8..9..7.1..8..6..93...2..5.7.1....4"
```

## Architecture Highlights
- **Model layer** – `Grid` stores values, candidate bitmasks, and fixed clues, backed by precomputed `Peers` for rows/cols/boxes.
- **Core utilities** – `BitMasks`, `Validation`, and `Peers` provide fast primitive operations used by every strategy.
- **Logical strategies** – `Strategy` interface with concrete tactics: Naked/Hidden Singles, Locked Candidates, Naked/Hidden Pairs & Triples, and X-Wing. Each writes a detailed `Step` describing placements and eliminations.
- **Backtracking** – MRV cell selection plus randomized value ordering (seedable) and aggressive forward checking. Also used for uniqueness checks.
- **Generator** – builds a solved board, removes symmetric clue pairs while preserving uniqueness, and retries until the `PuzzleRater` matches the requested difficulty and givens bounds.
- **Rating** – runs the logical solver with instrumentation to capture hardest strategy, step count, entropy (average candidate count), and branching. Maps metrics into Difficulty bins.
- **CLI** – thin command dispatcher that wires together parser/formatter, generator, solver, rater, and validator flows.

## Difficulty Rating
1. Run the logical solver only, capturing each strategy used and the candidate entropy before every step.
2. Compute metrics: hardest strategy index, logical step count, average empty-cell candidates, and max branching (placements vs eliminations).
3. Map metrics to difficulty:
   - **Easy** – Singles-only, low entropy, <50 steps.
   - **Medium** – Uses pairs/triples but not X-Wing; <120 logical steps.
   - **Hard** – Requires X-Wing or high entropy.
   - **Expert** – Logical solver stalls; puzzle needs backtracking.
The full step log is available for downstream visualizers through `Formatter.toJson`.

## Performance
- Solves typical human-grade puzzles instantly; hardest expert puzzles hand off to backtracking that still finishes in milliseconds.
- Generator usually finds a matching puzzle within a few dozen attempts (seconds) thanks to MRV seeding and fast uniqueness checks.

## Contributing
1. Fork & branch from `main`.
2. Keep code formatted (Google style works fine) and favor small, well-tested commits.
3. Add or update JUnit tests for new functionality.
4. Open a PR outlining the strategy or heuristic changes.

## License
[MIT](LICENSE)
