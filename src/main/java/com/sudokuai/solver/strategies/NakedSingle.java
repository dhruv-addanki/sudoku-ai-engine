package com.sudokuai.solver.strategies;

import com.sudokuai.core.BitMasks;
import com.sudokuai.io.Formatter;
import com.sudokuai.model.Grid;
import com.sudokuai.solver.Step;

import java.util.List;
import java.util.Optional;

public class NakedSingle implements Strategy {
    @Override
    public Optional<Step> findAndApply(Grid grid) {
        for (int idx = 0; idx < grid.cellCount(); idx++) {
            if (!grid.isEmpty(idx)) {
                continue;
            }
            int mask = grid.candidates(idx);
            if (BitMasks.bitCount(mask) == 1) {
                int digit = BitMasks.firstDigit(mask);
                grid.apply(idx, digit, false);
                String explanation = Formatter.cellName(grid.size(), idx) + " must be " + digit + " (sole candidate)";
                return Optional.of(new Step(name(), List.of(idx), List.of(), explanation));
            }
        }
        return Optional.empty();
    }

    @Override
    public String name() {
        return "Naked Single";
    }
}
