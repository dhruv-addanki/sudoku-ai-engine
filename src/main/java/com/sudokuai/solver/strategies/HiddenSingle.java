package com.sudokuai.solver.strategies;

import com.sudokuai.model.Grid;
import com.sudokuai.model.HouseType;
import com.sudokuai.solver.Step;

import java.util.List;
import java.util.Optional;

import static com.sudokuai.solver.strategies.StrategySupport.digitsFromMask;

public class HiddenSingle implements Strategy {
    @Override
    public Optional<Step> findAndApply(Grid grid) {
        for (HouseType type : HouseType.values()) {
            for (int ordinal = 0; ordinal < grid.size(); ordinal++) {
                Optional<Step> maybe = inspectHouse(grid, type, ordinal);
                if (maybe.isPresent()) {
                    return maybe;
                }
            }
        }
        return Optional.empty();
    }

    private Optional<Step> inspectHouse(Grid grid, HouseType type, int ordinal) {
        int[] indexes = grid.peers().houseIndexes(type, ordinal);
        int[] counts = new int[grid.size() + 1];
        int[] lastSeen = new int[grid.size() + 1];
        for (int cell : indexes) {
            if (!grid.isEmpty(cell)) {
                continue;
            }
            int mask = grid.candidates(cell);
            for (int digit : digitsFromMask(mask)) {
                counts[digit]++;
                lastSeen[digit] = cell;
            }
        }
        for (int digit = 1; digit <= grid.size(); digit++) {
            if (counts[digit] == 1) {
                int target = lastSeen[digit];
                grid.apply(target, digit, false);
                String explanation = describe(type, ordinal) + " contains only one " + digit;
                return Optional.of(new Step(name(), List.of(target), List.of(), explanation));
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
        return "Hidden Single";
    }
}
