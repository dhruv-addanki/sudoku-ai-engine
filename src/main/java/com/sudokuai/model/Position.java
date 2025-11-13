package com.sudokuai.model;

/**
 * Immutable row/column coordinate inside a grid (0-based internally).
 */
public record Position(int row, int col) {
    public Position {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("Row and column must be non-negative");
        }
    }

    public int toIndex(int size) {
        return row * size + col;
    }

    public static Position fromIndex(int size, int index) {
        return new Position(index / size, index % size);
    }
}
