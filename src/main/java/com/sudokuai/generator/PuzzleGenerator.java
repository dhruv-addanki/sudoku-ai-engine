package com.sudokuai.generator;

import com.sudokuai.model.Grid;
import com.sudokuai.model.Symmetry;
import com.sudokuai.rating.Difficulty;
import com.sudokuai.rating.PuzzleRater;
import com.sudokuai.solver.BacktrackingSolver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Removes clues from solved boards while preserving uniqueness and matching difficulty targets.
 */
public class PuzzleGenerator {
    private final BoardGenerator boardGenerator;
    private final BacktrackingSolver solver;
    private final PuzzleRater rater;
    private final int maxAttempts;

    public PuzzleGenerator() {
        this(new BoardGenerator(), new BacktrackingSolver(), new PuzzleRater(), 80);
    }

    public PuzzleGenerator(BoardGenerator boardGenerator, BacktrackingSolver solver, PuzzleRater rater,
                           int maxAttempts) {
        this.boardGenerator = boardGenerator;
        this.solver = solver;
        this.rater = rater;
        this.maxAttempts = maxAttempts;
    }

    public Grid generate(Difficulty target, Symmetry symmetry, int minGivens, int maxGivens, Random rng) {
        if (minGivens > maxGivens) {
            throw new IllegalArgumentException("minGivens must be <= maxGivens");
        }
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(symmetry, "symmetry");
        Random random = rng == null ? new Random() : rng;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            Grid solution = boardGenerator.generate(random);
            Grid puzzle = solution.cloneDeep();
            markFixed(puzzle);
            int givens = puzzle.cellCount();
            givens = carve(puzzle, symmetry, minGivens, random, givens);
            if (givens < minGivens || givens > maxGivens) {
                continue;
            }
            if (!puzzle.isValid()) {
                continue;
            }
            PuzzleRater.Rating rating = rater.rate(puzzle.cloneDeep());
            if (rating.difficulty() == target) {
                puzzle.initCandidates();
                return puzzle;
            }
        }
        throw new IllegalStateException("Unable to generate puzzle for " + target + " within attempts");
    }

    private static void markFixed(Grid grid) {
        for (int idx = 0; idx < grid.cellCount(); idx++) {
            if (grid.get(idx) != 0) {
                grid.setFixed(idx, true);
            }
        }
    }

    private int carve(Grid grid, Symmetry symmetry, int minGivens, Random rng, int givens) {
        List<Integer> seeds = baseIndexes(grid.size(), symmetry);
        Collections.shuffle(seeds, rng);
        for (int seed : seeds) {
            List<Integer> group = activeCells(grid, symmetryGroup(seed, symmetry, grid.size()));
            if (group.isEmpty()) {
                continue;
            }
            if (givens - group.size() < minGivens) {
                continue;
            }
            List<Integer> backupValues = new ArrayList<>();
            for (int cell : group) {
                backupValues.add(grid.get(cell));
                grid.set(cell, 0);
                grid.setFixed(cell, false);
            }
            grid.initCandidates();
            if (solver.countSolutions(grid, 2) == 1) {
                givens -= group.size();
            } else {
                for (int i = 0; i < group.size(); i++) {
                    int cell = group.get(i);
                    grid.set(cell, backupValues.get(i));
                    grid.setFixed(cell, true);
                }
                grid.initCandidates();
            }
        }
        return givens;
    }

    private static List<Integer> activeCells(Grid grid, List<Integer> cells) {
        List<Integer> active = new ArrayList<>();
        for (int cell : cells) {
            if (grid.get(cell) != 0) {
                active.add(cell);
            }
        }
        return active;
    }

    private static List<Integer> baseIndexes(int size, Symmetry symmetry) {
        List<Integer> indexes = new ArrayList<>();
        int cellCount = size * size;
        for (int idx = 0; idx < cellCount; idx++) {
            int partner = symmetry.partner(idx, size);
            if (symmetry == Symmetry.NONE || idx <= partner) {
                indexes.add(idx);
            }
        }
        return indexes;
    }

    private static List<Integer> symmetryGroup(int index, Symmetry symmetry, int size) {
        Set<Integer> set = new LinkedHashSet<>();
        set.add(index);
        int partner = symmetry.partner(index, size);
        set.add(partner);
        return new ArrayList<>(set);
    }
}
