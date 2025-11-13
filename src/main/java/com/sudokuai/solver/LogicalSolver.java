package com.sudokuai.solver;

import com.sudokuai.model.Grid;
import com.sudokuai.solver.strategies.HiddenPair;
import com.sudokuai.solver.strategies.HiddenSingle;
import com.sudokuai.solver.strategies.HiddenTriple;
import com.sudokuai.solver.strategies.LockedCandidates;
import com.sudokuai.solver.strategies.NakedPair;
import com.sudokuai.solver.strategies.NakedSingle;
import com.sudokuai.solver.strategies.NakedTriple;
import com.sudokuai.solver.strategies.Strategy;
import com.sudokuai.solver.strategies.XWing;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Runs the registered strategies until no further logical progress can be made.
 */
public class LogicalSolver {
    private final List<Strategy> strategies;

    public LogicalSolver() {
        this(defaultStrategies());
    }

    public LogicalSolver(List<Strategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }

    private static List<Strategy> defaultStrategies() {
        List<Strategy> list = new ArrayList<>();
        list.add(new NakedSingle());
        list.add(new HiddenSingle());
        list.add(new LockedCandidates());
        list.add(new NakedPair());
        list.add(new HiddenPair());
        list.add(new NakedTriple());
        list.add(new HiddenTriple());
        list.add(new XWing());
        return list;
    }

    public LogicalResult solve(Grid grid) {
        return solve(grid, LogicalListener.NOOP);
    }

    public LogicalResult solve(Grid grid, LogicalListener listener) {
        Objects.requireNonNull(grid, "grid");
        Objects.requireNonNull(listener, "listener");
        List<Step> steps = new ArrayList<>();
        boolean progress;
        do {
            progress = false;
            listener.beforeStep(grid);
            for (Strategy strategy : strategies) {
                var maybe = strategy.findAndApply(grid);
                if (maybe.isPresent()) {
                    steps.add(maybe.get());
                    listener.afterStep(grid, strategy, maybe.get());
                    progress = true;
                    break;
                }
            }
        } while (progress && !grid.isSolved());
        return new LogicalResult(grid.isSolved(), steps);
    }

    public record LogicalResult(boolean solved, List<Step> steps) {
        public LogicalResult {
            steps = List.copyOf(steps);
        }
    }

    public interface LogicalListener {
        LogicalListener NOOP = new LogicalListener() {
        };

        default void beforeStep(Grid grid) {
        }

        default void afterStep(Grid grid, Strategy strategy, Step step) {
        }
    }
}
