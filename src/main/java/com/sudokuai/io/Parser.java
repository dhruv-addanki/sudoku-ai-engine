package com.sudokuai.io;

import com.sudokuai.model.Grid;

import java.util.List;

/**
 * Parses textual Sudoku representations into Grid instances.
 */
public final class Parser {
    private Parser() {
    }

    public static Grid fromLine(String line) {
        String cleaned = line.replaceAll("\s", "");
        return fromString(cleaned);
    }

    public static Grid fromLines(List<String> lines) {
        StringBuilder builder = new StringBuilder();
        for (String line : lines) {
            builder.append(line.strip());
        }
        return fromString(builder.toString());
    }

    private static Grid fromString(String text) {
        if (text.length() == 0) {
            throw new IllegalArgumentException("Puzzle string is empty");
        }
        int size = (int) Math.sqrt(text.length());
        if (size * size != text.length()) {
            throw new IllegalArgumentException("Puzzle length must be a perfect square");
        }
        Grid grid = new Grid(size);
        for (int idx = 0; idx < text.length(); idx++) {
            char ch = text.charAt(idx);
            if (ch == '.' || ch == '0') {
                continue;
            }
            if (Character.isDigit(ch)) {
                int digit = ch - '0';
                if (digit < 1 || digit > size) {
                    throw new IllegalArgumentException("Digit out of bounds: " + ch);
                }
                grid.set(idx, digit);
                grid.setFixed(idx, true);
            } else {
                throw new IllegalArgumentException("Unsupported character: " + ch);
            }
        }
        grid.initCandidates();
        return grid;
    }
}
