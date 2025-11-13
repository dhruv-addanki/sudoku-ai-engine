package com.sudokuai.model;

/**
 * Light-weight mutable cell wrapper. Grids primarily operate on array indexes for speed, but
 * dedicated components (formatters, logs) can use this class for clarity.
 */
public final class Cell {
    private final int index;
    private final int size;
    private int value;
    private boolean fixed;

    public Cell(int size, int index, int value, boolean fixed) {
        this.size = size;
        this.index = index;
        this.value = value;
        this.fixed = fixed;
    }

    public int index() {
        return index;
    }

    public int row() {
        return index / size;
    }

    public int col() {
        return index % size;
    }

    public int value() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isFixed() {
        return fixed;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }

    public Position toPosition() {
        return Position.fromIndex(size, index);
    }
}
