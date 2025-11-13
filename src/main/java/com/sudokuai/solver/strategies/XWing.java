package com.sudokuai.solver.strategies;

import com.sudokuai.core.BitMasks;
import com.sudokuai.model.Grid;
import com.sudokuai.solver.Step;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.sudokuai.solver.strategies.StrategySupport.eliminationString;

public class XWing implements Strategy {
    @Override
    public Optional<Step> findAndApply(Grid grid) {
        Optional<Step> rows = search(grid, true);
        if (rows.isPresent()) {
            return rows;
        }
        return search(grid, false);
    }

    private Optional<Step> search(Grid grid, boolean byRows) {
        for (int digit = 1; digit <= grid.size(); digit++) {
            Map<Integer, List<Integer>> lineToPositions = new HashMap<>();
            for (int line = 0; line < grid.size(); line++) {
                List<Integer> positions = collectPositions(grid, digit, line, byRows);
                if (positions.size() == 2) {
                    lineToPositions.put(line, positions);
                }
            }
            List<Integer> lines = new ArrayList<>(lineToPositions.keySet());
            Collections.sort(lines);
            for (int i = 0; i < lines.size(); i++) {
                for (int j = i + 1; j < lines.size(); j++) {
                    List<Integer> p1 = lineToPositions.get(lines.get(i));
                    List<Integer> p2 = lineToPositions.get(lines.get(j));
                    if (!p1.equals(p2)) {
                        continue;
                    }
                    List<String> eliminations = eliminate(grid, digit, lines.get(i), lines.get(j), p1, byRows);
                    if (!eliminations.isEmpty()) {
                        String orientation = byRows ? "row" : "column";
                        String explanation = "X-Wing on " + orientation + "s " + (lines.get(i) + 1) + " and "
                                + (lines.get(j) + 1) + " for digit " + digit;
                        return Optional.of(new Step(name(), List.of(), eliminations, explanation));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private List<Integer> collectPositions(Grid grid, int digit, int line, boolean byRows) {
        List<Integer> positions = new ArrayList<>();
        if (byRows) {
            for (int col = 0; col < grid.size(); col++) {
                int cell = line * grid.size() + col;
                if (grid.isEmpty(cell) && BitMasks.contains(grid.candidates(cell), digit)) {
                    positions.add(col);
                }
            }
        } else {
            for (int row = 0; row < grid.size(); row++) {
                int cell = row * grid.size() + line;
                if (grid.isEmpty(cell) && BitMasks.contains(grid.candidates(cell), digit)) {
                    positions.add(row);
                }
            }
        }
        Collections.sort(positions);
        return positions;
    }

    private List<String> eliminate(Grid grid, int digit, int lineA, int lineB, List<Integer> sharedPositions,
                                   boolean byRows) {
        int mask = BitMasks.maskForDigit(digit);
        List<String> eliminations = new ArrayList<>();
        if (byRows) {
            for (int col : sharedPositions) {
                for (int row = 0; row < grid.size(); row++) {
                    if (row == lineA || row == lineB) {
                        continue;
                    }
                    int cell = row * grid.size() + col;
                    if (!grid.isEmpty(cell)) {
                        continue;
                    }
                    int before = grid.candidates(cell);
                    if ((before & mask) == 0) {
                        continue;
                    }
                    grid.setCandidates(cell, before & ~mask);
                    eliminations.add(eliminationString(grid, cell, digit));
                }
            }
        } else {
            for (int row : sharedPositions) {
                for (int col = 0; col < grid.size(); col++) {
                    if (col == lineA || col == lineB) {
                        continue;
                    }
                    int cell = row * grid.size() + col;
                    if (!grid.isEmpty(cell)) {
                        continue;
                    }
                    int before = grid.candidates(cell);
                    if ((before & mask) == 0) {
                        continue;
                    }
                    grid.setCandidates(cell, before & ~mask);
                    eliminations.add(eliminationString(grid, cell, digit));
                }
            }
        }
        return eliminations;
    }

    @Override
    public String name() {
        return "X-Wing";
    }
}
