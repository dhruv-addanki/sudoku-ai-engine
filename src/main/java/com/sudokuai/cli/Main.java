package com.sudokuai.cli;

import com.sudokuai.generator.PuzzleGenerator;
import com.sudokuai.io.Formatter;
import com.sudokuai.io.Parser;
import com.sudokuai.model.Grid;
import com.sudokuai.model.Symmetry;
import com.sudokuai.rating.Difficulty;
import com.sudokuai.rating.PuzzleRater;
import com.sudokuai.solver.Solver;
import com.sudokuai.solver.Step;
import com.sudokuai.util.Randoms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            usage();
            return;
        }
        String command = args[0];
        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        try {
            switch (command) {
                case "generate" -> handleGenerate(rest);
                case "solve" -> handleSolve(rest);
                case "rate" -> handleRate(rest);
                case "validate" -> handleValidate(rest);
                default -> {
                    System.err.println("Unknown command: " + command);
                    usage();
                }
            }
        } catch (IllegalArgumentException ex) {
            System.err.println("Error: " + ex.getMessage());
        }
    }

    private static void handleGenerate(String[] args) {
        CliOptions options = CliOptions.parse(args);
        Difficulty difficulty = options.difficulty != null ? options.difficulty : Difficulty.MEDIUM;
        Symmetry symmetry = options.symmetry != null ? options.symmetry : Symmetry.ROTATIONAL;
        Random rng = Randoms.create(options.seed);
        int[] bounds = boundsForDifficulty(difficulty);
        PuzzleGenerator generator = new PuzzleGenerator();
        Grid puzzle = generator.generate(difficulty, symmetry, bounds[0], bounds[1], rng);
        PuzzleRater.Rating rating = new PuzzleRater().rate(puzzle.cloneDeep());
        System.out.println(Formatter.toAscii(puzzle));
        System.out.println("Line: " + Formatter.toLine(puzzle));
        System.out.println("Difficulty: " + rating.difficulty());
        System.out.println("Logical steps: " + rating.logicalStepCount()
                + ", hardest index: " + rating.hardestStrategyIndex()
                + ", avg candidates: " + String.format(Locale.US, "%.2f", rating.averageCandidateCount()));
        if (options.printCandidates) {
            System.out.println(Formatter.printCandidates(puzzle));
        }
    }

    private static void handleSolve(String[] args) {
        CliOptions options = CliOptions.parse(args);
        if (options.puzzle == null) {
            throw new IllegalArgumentException("--puzzle is required");
        }
        Grid grid = Parser.fromLine(options.puzzle);
        Solver solver = new Solver();
        Random rng = Randoms.create(options.seed);
        Solver.SolveResult result = solver.solve(grid, !options.noBacktracking, rng);
        if (options.explain) {
            printSteps(result.grid(), result.steps());
        }
        System.out.println(Formatter.toAscii(result.grid()));
        System.out.println("Solved: " + result.solved() + ", used backtracking: " + result.usedBacktracking());
        System.out.println("Line: " + Formatter.toLine(result.grid()));
    }

    private static void handleRate(String[] args) {
        CliOptions options = CliOptions.parse(args);
        if (options.puzzle == null) {
            throw new IllegalArgumentException("--puzzle is required");
        }
        Grid grid = Parser.fromLine(options.puzzle);
        PuzzleRater.Rating rating = new PuzzleRater().rate(grid);
        System.out.println("Difficulty: " + rating.difficulty());
        System.out.println("Logical steps: " + rating.logicalStepCount());
        System.out.println("Hardest strategy index: " + rating.hardestStrategyIndex());
        System.out.println("Average candidates: " + String.format(Locale.US, "%.2f", rating.averageCandidateCount()));
        System.out.println("Max branching: " + rating.maxBranchingFactor());
    }

    private static void handleValidate(String[] args) {
        CliOptions options = CliOptions.parse(args);
        if (options.puzzle == null) {
            throw new IllegalArgumentException("--puzzle is required");
        }
        Grid grid = Parser.fromLine(options.puzzle);
        if (!grid.isValid()) {
            System.out.println("Initial clues conflict.");
            return;
        }
        int solutions = new com.sudokuai.solver.BacktrackingSolver().countSolutions(grid.cloneDeep(), 2);
        if (solutions == 1) {
            System.out.println("Puzzle is valid and has a unique solution.");
        } else if (solutions == 0) {
            System.out.println("Puzzle has no solution.");
        } else {
            System.out.println("Puzzle has multiple solutions.");
        }
    }

    private static void printSteps(Grid grid, List<Step> steps) {
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            StringBuilder line = new StringBuilder();
            line.append('#').append(i + 1).append(' ').append(step.strategy()).append(':').append(' ')
                    .append(step.explanation());
            if (!step.placements().isEmpty()) {
                line.append(" [");
                for (int j = 0; j < step.placements().size(); j++) {
                    int cell = step.placements().get(j);
                    if (j > 0) {
                        line.append(", ");
                    }
                    line.append(Formatter.cellName(grid.size(), cell)).append('=')
                            .append(grid.get(cell));
                }
                line.append(']');
            }
            if (!step.eliminations().isEmpty()) {
                line.append(" (eliminated ");
                for (int j = 0; j < step.eliminations().size(); j++) {
                    if (j > 0) {
                        line.append(", ");
                    }
                    line.append(step.eliminations().get(j));
                }
                line.append(')');
            }
            System.out.println(line);
        }
    }

    private static int[] boundsForDifficulty(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> new int[]{36, 45};
            case MEDIUM -> new int[]{30, 38};
            case HARD -> new int[]{24, 32};
            case EXPERT -> new int[]{17, 28};
        };
    }

    private static void usage() {
        System.out.println("Usage:\n" +
                "  java -jar sudoku-ai.jar generate [--difficulty easy|medium|hard|expert] " +
                "[--symmetry rotational|none|horizontal|vertical] [--seed N] [--print-candidates]\n" +
                "  java -jar sudoku-ai.jar solve --puzzle \"<81-chars>\" [--explain] [--no-backtracking]\n" +
                "  java -jar sudoku-ai.jar rate --puzzle \"<81-chars>\"\n" +
                "  java -jar sudoku-ai.jar validate --puzzle \"<81-chars>\"");
    }

    private static final class CliOptions {
        Difficulty difficulty;
        Symmetry symmetry;
        boolean printCandidates;
        boolean explain;
        boolean noBacktracking;
        String puzzle;
        Long seed;

        static CliOptions parse(String[] args) {
            CliOptions options = new CliOptions();
            try {
                for (int i = 0; i < args.length; i++) {
                    String arg = args[i];
                    switch (arg) {
                        case "--difficulty" -> options.difficulty = Difficulty.valueOf(args[++i].toUpperCase(Locale.ROOT));
                        case "--symmetry" -> options.symmetry = parseSymmetry(args[++i]);
                        case "--print-candidates" -> options.printCandidates = true;
                        case "--explain" -> options.explain = true;
                        case "--no-backtracking" -> options.noBacktracking = true;
                        case "--puzzle" -> options.puzzle = args[++i];
                        case "--seed" -> options.seed = Long.parseLong(args[++i]);
                        default -> throw new IllegalArgumentException("Unknown option: " + arg);
                    }
                }
            } catch (ArrayIndexOutOfBoundsException ex) {
                throw new IllegalArgumentException("Missing value for option near end of arguments");
            }
            return options;
        }

        private static Symmetry parseSymmetry(String value) {
            return switch (value.toLowerCase(Locale.ROOT)) {
                case "rotational" -> Symmetry.ROTATIONAL;
                case "horizontal" -> Symmetry.HORIZONTAL;
                case "vertical" -> Symmetry.VERTICAL;
                case "none" -> Symmetry.NONE;
                default -> throw new IllegalArgumentException("Unknown symmetry: " + value);
            };
        }
    }
}
