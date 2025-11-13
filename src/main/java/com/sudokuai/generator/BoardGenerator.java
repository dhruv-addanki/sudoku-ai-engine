package com.sudokuai.generator;

import com.sudokuai.model.Grid;
import com.sudokuai.solver.BacktrackingSolver;

import java.util.Random;

/**
 * Generates filled boards using randomized backtracking.
 */
public class BoardGenerator {
    private final BacktrackingSolver solver = new BacktrackingSolver();
    private final int size;

    public BoardGenerator() {
        this(9);
    }

    public BoardGenerator(int size) {
        this.size = size;
    }

    public Grid generate(Random rng) {
        Grid grid = new Grid(size);
        grid.initCandidates();
        boolean solved = solver.solve(grid, rng);
        if (!solved) {
            throw new IllegalStateException("Failed to generate solved board");
        }
        for (int idx = 0; idx < grid.cellCount(); idx++) {
            grid.setFixed(idx, true);
        }
        return grid;
    }
}
