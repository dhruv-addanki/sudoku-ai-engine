package com.sudokuai.solver.strategies;

import com.sudokuai.core.BitMasks;
import com.sudokuai.model.Grid;
import com.sudokuai.model.HouseType;
import com.sudokuai.solver.Step;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.sudokuai.solver.strategies.StrategySupport.digitsFromMask;
import static com.sudokuai.solver.strategies.StrategySupport.eliminationString;

/**
 * Implements pointing and claiming (box-line interactions).
 */
public class LockedCandidates implements Strategy {
    @Override
    public Optional<Step> findAndApply(Grid grid) {
        Optional<Step> pointing = pointing(grid);
        if (pointing.isPresent()) {
            return pointing;
        }
        return claiming(grid);
    }

    private Optional<Step> pointing(Grid grid) {
        int[][] boxes = grid.peers().boxes();
        for (int box = 0; box < boxes.length; box++) {
            List<Integer>[] buckets = initBuckets(grid.size());
            for (int cell : boxes[box]) {
                if (!grid.isEmpty(cell)) {
                    continue;
                }
                for (int digit : digitsFromMask(grid.candidates(cell))) {
                    buckets[digit].add(cell);
                }
            }
            for (int digit = 1; digit <= grid.size(); digit++) {
                List<Integer> cells = buckets[digit];
                if (cells.size() < 2) {
                    continue;
                }
                boolean sameRow = sameRow(grid, cells);
                boolean sameCol = sameCol(grid, cells);
                if (!sameRow && !sameCol) {
                    continue;
                }
                List<String> eliminations = new ArrayList<>();
                int mask = BitMasks.maskForDigit(digit);
                if (sameRow) {
                    int row = grid.rowOf(cells.get(0));
                    eliminations.addAll(eliminateFromHouse(grid, HouseType.ROW, row, mask, digit, cells));
                    if (!eliminations.isEmpty()) {
                        String explanation = "Box " + (box + 1) + " restricts " + digit + " to row " + (row + 1);
                        return Optional.of(new Step(name(), List.of(), eliminations, explanation));
                    }
                }
                if (sameCol) {
                    int col = grid.colOf(cells.get(0));
                    eliminations.addAll(eliminateFromHouse(grid, HouseType.COL, col, mask, digit, cells));
                    if (!eliminations.isEmpty()) {
                        String explanation = "Box " + (box + 1) + " restricts " + digit + " to column " + (col + 1);
                        return Optional.of(new Step(name(), List.of(), eliminations, explanation));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private Optional<Step> claiming(Grid grid) {
        for (HouseType type : new HouseType[]{HouseType.ROW, HouseType.COL}) {
            for (int ordinal = 0; ordinal < grid.size(); ordinal++) {
                Optional<Step> step = claimInHouse(grid, type, ordinal);
                if (step.isPresent()) {
                    return step;
                }
            }
        }
        return Optional.empty();
    }

    private Optional<Step> claimInHouse(Grid grid, HouseType type, int ordinal) {
        List<Integer>[] buckets = initBuckets(grid.size());
        for (int cell : grid.peers().houseIndexes(type, ordinal)) {
            if (!grid.isEmpty(cell)) {
                continue;
            }
            for (int digit : digitsFromMask(grid.candidates(cell))) {
                buckets[digit].add(cell);
            }
        }
        for (int digit = 1; digit <= grid.size(); digit++) {
            List<Integer> cells = buckets[digit];
            if (cells.size() < 2) {
                continue;
            }
            int box = grid.boxOf(cells.get(0));
            boolean sameBox = cells.stream().allMatch(c -> grid.boxOf(c) == box);
            if (!sameBox) {
                continue;
            }
            List<String> eliminations = eliminateFromBox(grid, box, digit, cells);
            if (!eliminations.isEmpty()) {
                String explanation = describe(type, ordinal) + " claims digit " + digit + " in box " + (box + 1);
                return Optional.of(new Step(name(), List.of(), eliminations, explanation));
            }
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    private static List<Integer>[] initBuckets(int size) {
        List<Integer>[] buckets = new List[size + 1];
        for (int i = 0; i <= size; i++) {
            buckets[i] = new ArrayList<>();
        }
        return buckets;
    }

    private static boolean sameRow(Grid grid, List<Integer> cells) {
        int row = grid.rowOf(cells.get(0));
        return cells.stream().allMatch(c -> grid.rowOf(c) == row);
    }

    private static boolean sameCol(Grid grid, List<Integer> cells) {
        int col = grid.colOf(cells.get(0));
        return cells.stream().allMatch(c -> grid.colOf(c) == col);
    }

    private List<String> eliminateFromHouse(Grid grid, HouseType type, int ordinal, int mask, int digit,
                                            List<Integer> protectedCells) {
        List<String> eliminations = new ArrayList<>();
        for (int cell : grid.peers().houseIndexes(type, ordinal)) {
            if (!grid.isEmpty(cell) || protectedCells.contains(cell)) {
                continue;
            }
            int before = grid.candidates(cell);
            if ((before & mask) == 0) {
                continue;
            }
            grid.setCandidates(cell, before & ~mask);
            eliminations.add(eliminationString(grid, cell, digit));
        }
        return eliminations;
    }

    private List<String> eliminateFromBox(Grid grid, int box, int digit, List<Integer> protectedCells) {
        int mask = BitMasks.maskForDigit(digit);
        List<String> eliminations = new ArrayList<>();
        for (int cell : grid.peers().boxes()[box]) {
            if (!grid.isEmpty(cell) || protectedCells.contains(cell)) {
                continue;
            }
            int before = grid.candidates(cell);
            if ((before & mask) == 0) {
                continue;
            }
            grid.setCandidates(cell, before & ~mask);
            eliminations.add(eliminationString(grid, cell, digit));
        }
        return eliminations;
    }

    private static String describe(HouseType type, int ordinal) {
        return switch (type) {
            case ROW -> "Row " + (ordinal + 1);
            case COL -> "Column " + (ordinal + 1);
            case BOX -> "Box " + (ordinal + 1);
        };
    }

    @Override
    public String name() {
        return "Locked Candidates";
    }
}
