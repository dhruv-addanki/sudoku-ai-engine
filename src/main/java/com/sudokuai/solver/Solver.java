package com.sudokuai.solver;

import com.sudokuai.model.Grid;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Hybrid solver that runs logical strategies before falling back to backtracking.
 */
public class Solver {
    private final LogicalSolver logicalSolver;
    private final BacktrackingSolver backtrackingSolver;

    public Solver() {
        this(new LogicalSolver(), new BacktrackingSolver());
    }

    public Solver(LogicalSolver logicalSolver, BacktrackingSolver backtrackingSolver) {
        this.logicalSolver = logicalSolver;
        this.backtrackingSolver = backtrackingSolver;
    }

    public SolveResult solve(Grid grid, boolean allowBacktracking, Random rng) {
        grid.initCandidates();
        List<Step> steps = new ArrayList<>();
        LogicalSolver.LogicalResult logical = logicalSolver.solve(grid);
        steps.addAll(logical.steps());
        boolean solved = logical.solved();
        boolean usedBacktracking = false;
        if (!solved && allowBacktracking) {
            BacktrackingSolver.SearchResult searchResult = backtrackingSolver.solveWithStats(grid, rng);
            solved = searchResult.solved();
            usedBacktracking = solved;
            if (searchResult.solved()) {
                String explanation = "Resolved via backtracking (nodes=" + searchResult.nodesExplored()
                        + ", depth=" + searchResult.maxDepth() + ")";
                steps.add(new Step("Backtracking", List.of(), List.of(), explanation));
            }
        }
        return new SolveResult(grid, steps, solved, usedBacktracking);
    }

    public record SolveResult(Grid grid, List<Step> steps, boolean solved, boolean usedBacktracking) {
        public SolveResult {
            steps = List.copyOf(steps);
        }
    }
}
