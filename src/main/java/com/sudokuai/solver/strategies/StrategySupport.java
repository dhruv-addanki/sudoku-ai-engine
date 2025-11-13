package com.sudokuai.solver.strategies;

import com.sudokuai.core.BitMasks;
import com.sudokuai.io.Formatter;
import com.sudokuai.model.Grid;

import java.util.ArrayList;
import java.util.List;

final class StrategySupport {
    private StrategySupport() {
    }

    static List<Integer> digitsFromMask(int mask) {
        List<Integer> digits = new ArrayList<>();
        for (int digit : BitMasks.digits(mask)) {
            digits.add(digit);
        }
        return digits;
    }

    static String eliminationString(Grid grid, int index, int digit) {
        return Formatter.cellName(grid.size(), index) + "≠" + digit;
    }
}
