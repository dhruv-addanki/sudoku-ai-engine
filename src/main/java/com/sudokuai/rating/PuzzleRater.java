package com.sudokuai.rating;

import com.sudokuai.core.BitMasks;
import com.sudokuai.model.Grid;
import com.sudokuai.solver.LogicalSolver;
import com.sudokuai.solver.Step;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PuzzleRater {
    private static final List<String> STRATEGY_ORDER = List.of(
            "Naked Single",
            "Hidden Single",
            "Locked Candidates",
            "Naked Pair",
            "Hidden Pair",
            "Naked Triple",
            "Hidden Triple",
            "X-Wing"
    );
    private static final Map<String, Integer> STRATEGY_INDEX = buildIndex();

    private final LogicalSolver logicalSolver = new LogicalSolver();

    public Rating rate(Grid puzzle) {
        Grid working = puzzle.cloneDeep();
        working.initCandidates();
        MetricsCollector collector = new MetricsCollector();
        LogicalSolver.LogicalResult logical = logicalSolver.solve(working, collector);
        List<Step> steps = logical.steps();
        int hardestIndex = determineHardest(steps);
        Difficulty difficulty = classify(logical.solved(), hardestIndex, steps.size(), collector.averageCandidates());
        return new Rating(difficulty, steps.size(), hardestIndex, collector.averageCandidates(),
                collector.maxBranchingFactor(), steps);
    }

    private Difficulty classify(boolean solvedLogically, int hardestIndex, int stepCount, double avgCandidates) {
        if (!solvedLogically) {
            return Difficulty.EXPERT;
        }
        int nakedHiddenThreshold = Math.max(indexOf("Naked Single"), indexOf("Hidden Single"));
        if (hardestIndex <= nakedHiddenThreshold && stepCount < 50 && avgCandidates < 3.5) {
            return Difficulty.EASY;
        }
        int xwingIndex = indexOf("X-Wing");
        if (hardestIndex < xwingIndex && stepCount < 120) {
            return Difficulty.MEDIUM;
        }
        if (hardestIndex == xwingIndex || avgCandidates >= 4) {
            return Difficulty.HARD;
        }
        return Difficulty.MEDIUM;
    }

    private static int determineHardest(List<Step> steps) {
        int hardest = -1;
        for (Step step : steps) {
            hardest = Math.max(hardest, STRATEGY_INDEX.getOrDefault(step.strategy(), STRATEGY_ORDER.size()));
        }
        return hardest;
    }

    private static Map<String, Integer> buildIndex() {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < STRATEGY_ORDER.size(); i++) {
            map.put(STRATEGY_ORDER.get(i), i);
        }
        return map;
    }

    private static int indexOf(String strategy) {
        return STRATEGY_INDEX.getOrDefault(strategy, STRATEGY_ORDER.size());
    }

    public record Rating(Difficulty difficulty, int logicalStepCount, int hardestStrategyIndex,
                         double averageCandidateCount, int maxBranchingFactor, List<Step> steps) {
        public Rating {
            steps = List.copyOf(steps);
        }
    }

    private static final class MetricsCollector implements LogicalSolver.LogicalListener {
        private double pendingAverage;
        private double totalAverage;
        private int samples;
        private int maxBranchingFactor;

        @Override
        public void beforeStep(Grid grid) {
            pendingAverage = average(grid);
        }

        @Override
        public void afterStep(Grid grid, com.sudokuai.solver.strategies.Strategy strategy, Step step) {
            totalAverage += pendingAverage;
            samples++;
            int scope = Math.max(step.placements().size(), step.eliminations().size());
            maxBranchingFactor = Math.max(maxBranchingFactor, Math.max(1, scope));
        }

        private double average(Grid grid) {
            int total = 0;
            int empties = 0;
            for (int idx = 0; idx < grid.cellCount(); idx++) {
                if (!grid.isEmpty(idx)) {
                    continue;
                }
                total += BitMasks.bitCount(grid.candidates(idx));
                empties++;
            }
            if (empties == 0) {
                return 0.0;
            }
            return (double) total / empties;
        }

        public double averageCandidates() {
            return samples == 0 ? pendingAverage : totalAverage / samples;
        }

        public int maxBranchingFactor() {
            return maxBranchingFactor;
        }
    }
}
