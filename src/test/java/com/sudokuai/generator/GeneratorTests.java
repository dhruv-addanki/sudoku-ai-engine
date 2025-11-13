package com.sudokuai.generator;

import com.sudokuai.model.Grid;
import com.sudokuai.model.Symmetry;
import com.sudokuai.rating.Difficulty;
import com.sudokuai.rating.PuzzleRater;
import com.sudokuai.solver.BacktrackingSolver;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GeneratorTests {
    @Test
    void generatesUniqueRotationalPuzzleWithRequestedDifficulty() {
        PuzzleGenerator generator = new PuzzleGenerator();
        Grid puzzle = generator.generate(Difficulty.MEDIUM, Symmetry.ROTATIONAL, 30, 40, new Random(42));
        assertTrue(puzzle.isValid());
        assertEquals(1, new BacktrackingSolver().countSolutions(puzzle.cloneDeep(), 2));
        assertTrue(isSymmetric(puzzle, Symmetry.ROTATIONAL));
        PuzzleRater.Rating rating = new PuzzleRater().rate(puzzle.cloneDeep());
        assertEquals(Difficulty.MEDIUM, rating.difficulty());
    }

    private boolean isSymmetric(Grid grid, Symmetry symmetry) {
        for (int idx = 0; idx < grid.cellCount(); idx++) {
            int partner = symmetry.partner(idx, grid.size());
            if (grid.get(idx) != grid.get(partner)) {
                return false;
            }
        }
        return true;
    }
}
