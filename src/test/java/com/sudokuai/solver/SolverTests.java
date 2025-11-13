package com.sudokuai.solver;

import com.sudokuai.io.Parser;
import com.sudokuai.model.Grid;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SolverTests {
    private static final String EASY = "53..7....6..195....98....6.8...6...34..8.3..17...2...6....6...28....419..5....8..";
    private static final String HARD = "1....7.9.3..2...8..9..3..5.4..1..9.7..4...3..8..9..7.1..8..6..93...2..5.7.1....4";

    @Test
    void easyPuzzleSolvedLogicallyWithoutBacktracking() {
        Grid grid = Parser.fromLine(EASY);
        Solver solver = new Solver();
        Solver.SolveResult result = solver.solve(grid, false, new java.util.Random(0));
        assertTrue(result.solved());
        assertFalse(result.usedBacktracking());
        assertTrue(result.grid().isValid());
    }

    @Test
    void hardPuzzleFallsBackToBacktracking() {
        Grid grid = Parser.fromLine(HARD);
        Solver solver = new Solver();
        Solver.SolveResult result = solver.solve(grid, true, new java.util.Random(1));
        assertTrue(result.solved());
        assertTrue(result.usedBacktracking());
        assertTrue(result.grid().isValid());
    }
}
