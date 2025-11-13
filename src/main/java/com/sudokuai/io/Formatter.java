package com.sudokuai.io;

import com.sudokuai.core.BitMasks;
import com.sudokuai.model.Grid;
import com.sudokuai.solver.Step;

import java.util.List;

/**
 * Renders grids and solver steps in human-friendly formats.
 */
public final class Formatter {
    private Formatter() {
    }

    public static String toLine(Grid grid) {
        StringBuilder sb = new StringBuilder();
        for (int idx = 0; idx < grid.cellCount(); idx++) {
            int value = grid.get(idx);
            sb.append(value == 0 ? '.' : value);
        }
        return sb.toString();
    }

    public static String toAscii(Grid grid) {
        int size = grid.size();
        int boxSize = (int) Math.sqrt(size);
        StringBuilder sb = new StringBuilder();
        String horizontal = buildHorizontal(size, boxSize);
        for (int row = 0; row < size; row++) {
            if (row % boxSize == 0) {
                sb.append(horizontal).append('\n');
            }
            for (int col = 0; col < size; col++) {
                if (col % boxSize == 0) {
                    sb.append('|');
                }
                int value = grid.get(row * size + col);
                sb.append(' ').append(value == 0 ? '.' : value);
            }
            sb.append(" |").append('\n');
        }
        sb.append(horizontal);
        return sb.toString();
    }

    private static String buildHorizontal(int size, int boxSize) {
        StringBuilder sb = new StringBuilder();
        sb.append('+');
        for (int col = 0; col < size; col++) {
            sb.append("--");
            if ((col + 1) % boxSize == 0) {
                sb.append('+');
            }
        }
        return sb.toString();
    }

    public static String toJson(List<Step> steps) {
        StringBuilder sb = new StringBuilder();
        sb.append('{').append("\"steps\":[");
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('{')
                    .append("\"strategy\":\"").append(escape(step.strategy())).append('\"')
                    .append(',').append("\"placements\":").append(intArray(step.placements()))
                    .append(',').append("\"eliminations\":").append(stringArray(step.eliminations()))
                    .append(',').append("\"explanation\":\"").append(escape(step.explanation())).append('\"')
                    .append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String intArray(List<Integer> ints) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < ints.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(ints.get(i));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String stringArray(List<String> strings) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < strings.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('\"').append(escape(strings.get(i))).append('\"');
        }
        sb.append(']');
        return sb.toString();
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static String cellName(int size, int index) {
        int row = index / size + 1;
        int col = index % size + 1;
        return "r" + row + "c" + col;
    }

    public static String printCandidates(Grid grid) {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < grid.size(); row++) {
            for (int col = 0; col < grid.size(); col++) {
                int idx = row * grid.size() + col;
                if (grid.isEmpty(idx)) {
                    sb.append(cellName(grid.size(), idx)).append(':')
                            .append(candidateString(grid.candidates(idx))).append(' ');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static String candidateString(int mask) {
        StringBuilder sb = new StringBuilder();
        for (int digit : BitMasks.digits(mask)) {
            sb.append(digit);
        }
        return sb.toString();
    }
}
