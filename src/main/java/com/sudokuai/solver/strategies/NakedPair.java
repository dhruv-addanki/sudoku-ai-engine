package com.sudokuai.solver.strategies;

import com.sudokuai.core.BitMasks;
import com.sudokuai.model.Grid;
import com.sudokuai.model.HouseType;
import com.sudokuai.solver.Step;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.sudokuai.solver.strategies.StrategySupport.digitsFromMask;
import static com.sudokuai.solver.strategies.StrategySupport.eliminationString;

public class NakedPair implements Strategy {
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
        Map<Integer, List<Integer>> maskToCells = new HashMap<>();
        for (int cell : indexes) {
            if (!grid.isEmpty(cell)) {
                continue;
            }
            int mask = grid.candidates(cell);
            if (BitMasks.bitCount(mask) != 2) {
                continue;
            }
            maskToCells.computeIfAbsent(mask, k -> new ArrayList<>()).add(cell);
        }
        for (var entry : maskToCells.entrySet()) {
            if (entry.getValue().size() == 2) {
                Set<Integer> pairCells = new HashSet<>(entry.getValue());
                int mask = entry.getKey();
                List<String> eliminations = new ArrayList<>();
                for (int cell : indexes) {
                    if (!grid.isEmpty(cell) || pairCells.contains(cell)) {
                        continue;
                    }
                    int before = grid.candidates(cell);
                    int after = before & ~mask;
                    if (after == before) {
                        continue;
                    }
                    grid.setCandidates(cell, after);
                    for (int digit : digitsFromMask(before & mask)) {
                        eliminations.add(eliminationString(grid, cell, digit));
                    }
                }
                if (!eliminations.isEmpty()) {
                    String explanation = describe(type, ordinal) + " naked pair removes candidates";
                    return Optional.of(new Step(name(), List.of(), eliminations, explanation));
                }
            }
        }
        return Optional.empty();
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
        return "Naked Pair";
    }
}
