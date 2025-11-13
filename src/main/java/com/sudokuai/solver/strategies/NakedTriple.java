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

public class NakedTriple implements Strategy {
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
        for (int i = 0; i < indexes.length; i++) {
            int c1 = indexes[i];
            if (!grid.isEmpty(c1)) {
                continue;
            }
            int m1 = grid.candidates(c1);
            if (BitMasks.bitCount(m1) < 2 || BitMasks.bitCount(m1) > 3) {
                continue;
            }
            for (int j = i + 1; j < indexes.length; j++) {
                int c2 = indexes[j];
                if (!grid.isEmpty(c2)) {
                    continue;
                }
                int m2 = grid.candidates(c2);
                if (BitMasks.bitCount(m2) < 2 || BitMasks.bitCount(m2) > 3) {
                    continue;
                }
                for (int k = j + 1; k < indexes.length; k++) {
                    int c3 = indexes[k];
                    if (!grid.isEmpty(c3)) {
                        continue;
                    }
                    int m3 = grid.candidates(c3);
                    if (BitMasks.bitCount(m3) < 2 || BitMasks.bitCount(m3) > 3) {
                        continue;
                    }
                    int union = m1 | m2 | m3;
                    if (BitMasks.bitCount(union) != 3) {
                        continue;
                    }
                    if ((m1 & ~union) != 0 || (m2 & ~union) != 0 || (m3 & ~union) != 0) {
                        continue;
                    }
                    Set<Integer> tripleCells = Set.of(c1, c2, c3);
                    List<String> eliminations = eliminateOthers(grid, indexes, tripleCells, union);
                    if (!eliminations.isEmpty()) {
                        String explanation = describe(type, ordinal) + " naked triple removes candidates";
                        return Optional.of(new Step(name(), List.of(), eliminations, explanation));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private List<String> eliminateOthers(Grid grid, int[] house, Set<Integer> tripleCells, int unionMask) {
        List<String> eliminations = new ArrayList<>();
        for (int cell : house) {
            if (!grid.isEmpty(cell) || tripleCells.contains(cell)) {
                continue;
            }
            int before = grid.candidates(cell);
            int removal = before & unionMask;
            if (removal == 0) {
                continue;
            }
            grid.setCandidates(cell, before & ~unionMask);
            for (int digit : digitsFromMask(removal)) {
                eliminations.add(eliminationString(grid, cell, digit));
            }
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
        return "Naked Triple";
    }
}
