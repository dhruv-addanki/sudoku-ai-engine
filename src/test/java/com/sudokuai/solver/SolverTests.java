package com.sudokuai.solver;

import com.sudokuai.io.Parser;
import com.sudokuai.model.Grid;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SolverTests {
    private static final String EASY = "53..7...267....34819.....678...614...268....171392....961537........96..3..286179";
    private static final String HARD = ".3.6.8.1.6.2.9.3.8.9.3.2.6.8.9.6.4.3.2.8.3.9.7.3.2.8.6.6.5.7.8.2.7.1.6.5.4.2.6.7.";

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
