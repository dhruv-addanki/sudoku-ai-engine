package com.sudokuai.solver;

import com.sudokuai.core.BitMasks;
import com.sudokuai.model.Grid;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Depth-first solver with MRV ordering and forward checking.
 */
public class BacktrackingSolver {
    public boolean solve(Grid grid, Random rng) {
        return solveWithStats(grid, rng).solved();
    }

    public SearchResult solveWithStats(Grid grid, Random rng) {
        Stats stats = new Stats();
        boolean solved = backtrack(grid, rng, 0, stats);
        return new SearchResult(solved, stats.nodesExplored, stats.maxDepth);
    }

    public int countSolutions(Grid grid, int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be >= 1");
        }
        return count(grid, limit, 0);
    }

    private boolean backtrack(Grid grid, Random rng, int depth, Stats stats) {
        stats.nodesExplored++;
        stats.maxDepth = Math.max(stats.maxDepth, depth);
        int cell = selectCell(grid, rng);
        if (cell == -1) {
            return true;
        }
        List<Integer> digits = candidateList(grid.candidates(cell));
        shuffle(digits, rng);
        for (int digit : digits) {
            Grid.ApplySnapshot snapshot = grid.apply(cell, digit, false);
            if (!hasContradiction(grid)) {
                if (backtrack(grid, rng, depth + 1, stats)) {
                    return true;
                }
            }
            grid.restore(snapshot);
        }
        return false;
    }

    private int count(Grid grid, int limit, int found) {
        if (found >= limit) {
            return found;
        }
        int cell = selectCell(grid, null);
        if (cell == -1) {
            return found + 1;
        }
        List<Integer> digits = candidateList(grid.candidates(cell));
        for (int digit : digits) {
            Grid.ApplySnapshot snapshot = grid.apply(cell, digit, false);
            if (!hasContradiction(grid)) {
                found = count(grid, limit, found);
            }
            grid.restore(snapshot);
            if (found >= limit) {
                return found;
            }
        }
        return found;
    }

    private static boolean hasContradiction(Grid grid) {
        for (int idx = 0; idx < grid.cellCount(); idx++) {
            if (grid.isEmpty(idx) && grid.candidates(idx) == 0) {
                return true;
            }
        }
        return false;
    }

    private int selectCell(Grid grid, Random rng) {
        int bestIdx = -1;
        int bestCount = Integer.MAX_VALUE;
        List<Integer> ties = new ArrayList<>();
        for (int idx = 0; idx < grid.cellCount(); idx++) {
            if (!grid.isEmpty(idx)) {
                continue;
            }
            int mask = grid.candidates(idx);
            int count = BitMasks.bitCount(mask);
            if (count == 0) {
                return idx;
            }
            if (count < bestCount) {
                bestCount = count;
                bestIdx = idx;
                ties.clear();
                ties.add(idx);
            } else if (count == bestCount) {
                ties.add(idx);
            }
        }
        if (ties.isEmpty()) {
            return bestIdx;
        }
        if (rng == null) {
            return ties.get(0);
        }
        return ties.get(rng.nextInt(ties.size()));
    }

    private static List<Integer> candidateList(int mask) {
        List<Integer> digits = new ArrayList<>();
        for (int digit : BitMasks.digits(mask)) {
            digits.add(digit);
        }
        return digits;
    }

    private static void shuffle(List<Integer> list, Random rng) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }
    public record SearchResult(boolean solved, int nodesExplored, int maxDepth) {
    }

    private static final class Stats {
        int nodesExplored = 0;
        int maxDepth = 0;
    }
}
