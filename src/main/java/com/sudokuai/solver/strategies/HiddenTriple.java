package com.sudokuai.solver.strategies;

import com.sudokuai.core.BitMasks;
import com.sudokuai.model.Grid;
import com.sudokuai.model.HouseType;
import com.sudokuai.solver.Step;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.sudokuai.solver.strategies.StrategySupport.digitsFromMask;
import static com.sudokuai.solver.strategies.StrategySupport.eliminationString;

public class HiddenTriple implements Strategy {
    @Override
    public Optional<Step> findAndApply(Grid grid) {
        for (HouseType type : HouseType.values()) {
            for (int ordinal = 0; ordinal < grid.size(); ordinal++) {
                Optional<Step> step = inspectHouse(grid, type, ordinal);
                if (step.isPresent()) {
                    return step;
                }
            }
        }
        return Optional.empty();
    }

    private Optional<Step> inspectHouse(Grid grid, HouseType type, int ordinal) {
        int[] indexes = grid.peers().houseIndexes(type, ordinal);
        List<Integer>[] digitCells = initBuckets(grid.size());
        for (int cell : indexes) {
            if (!grid.isEmpty(cell)) {
                continue;
            }
            for (int digit : digitsFromMask(grid.candidates(cell))) {
                digitCells[digit].add(cell);
            }
        }
        for (int d1 = 1; d1 <= grid.size(); d1++) {
            if (digitCells[d1].isEmpty() || digitCells[d1].size() > 3) {
                continue;
            }
            for (int d2 = d1 + 1; d2 <= grid.size(); d2++) {
                if (digitCells[d2].isEmpty() || digitCells[d2].size() > 3) {
                    continue;
                }
                for (int d3 = d2 + 1; d3 <= grid.size(); d3++) {
                    if (digitCells[d3].isEmpty() || digitCells[d3].size() > 3) {
                        continue;
                    }
                    Set<Integer> unionCells = new HashSet<>();
                    unionCells.addAll(digitCells[d1]);
                    unionCells.addAll(digitCells[d2]);
                    unionCells.addAll(digitCells[d3]);
                    if (unionCells.size() != 3) {
                        continue;
                    }
                    int allowedMask = BitMasks.maskForDigit(d1) | BitMasks.maskForDigit(d2) | BitMasks.maskForDigit(d3);
                    List<String> eliminations = new ArrayList<>();
                    for (int cell : unionCells) {
                        int before = grid.candidates(cell);
                        int after = before & allowedMask;
                        if (after == before) {
                            continue;
                        }
                        grid.setCandidates(cell, after);
                        for (int digit : digitsFromMask(before & ~allowedMask)) {
                            eliminations.add(eliminationString(grid, cell, digit));
                        }
                    }
                    if (!eliminations.isEmpty()) {
                        String explanation = describe(type, ordinal) + " hidden triple (" + d1 + ", " + d2 + ", " + d3 + ")";
                        return Optional.of(new Step(name(), List.of(), eliminations, explanation));
                    }
                }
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

    private static String describe(HouseType type, int ordinal) {
        return switch (type) {
            case ROW -> "Row " + (ordinal + 1);
            case COL -> "Column " + (ordinal + 1);
            case BOX -> "Box " + (ordinal + 1);
        };
    }

    @Override
    public String name() {
        return "Hidden Triple";
    }
}
