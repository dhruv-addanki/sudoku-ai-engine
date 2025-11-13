package com.sudokuai.core;

import com.sudokuai.model.HouseType;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Precomputed lookup tables for peer relationships in an N×N Sudoku grid (N ∈ {4, 9, 16}).
 */
public final class Peers {
    private static final Map<Integer, Peers> CACHE = new ConcurrentHashMap<>();

    public static Peers ofSize(int size) {
        return CACHE.computeIfAbsent(size, Peers::new);
    }

    private final int size;
    private final int boxSize;
    private final int cellCount;
    private final int[][] peers;
    private final int[][] rowPeers;
    private final int[][] colPeers;
    private final int[][] boxPeers;
    private final int[][] rows;
    private final int[][] cols;
    private final int[][] boxes;

    private Peers(int size) {
        if (size != 4 && size != 9 && size != 16) {
            throw new IllegalArgumentException("Unsupported size: " + size);
        }
        this.size = size;
        this.boxSize = (int) Math.sqrt(size);
        if (boxSize * boxSize != size) {
            throw new IllegalArgumentException("Size must be a perfect square: " + size);
        }
        this.cellCount = size * size;
        this.rows = new int[size][size];
        this.cols = new int[size][size];
        this.boxes = new int[size][size];
        buildHouseIndexes();
        this.rowPeers = new int[cellCount][];
        this.colPeers = new int[cellCount][];
        this.boxPeers = new int[cellCount][];
        this.peers = new int[cellCount][];
        buildPeers();
    }

    private void buildHouseIndexes() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int idx = r * size + c;
                rows[r][c] = idx;
                cols[c][r] = idx;
                int boxIndex = (r / boxSize) * boxSize + (c / boxSize);
                int posInBox = (r % boxSize) * boxSize + (c % boxSize);
                boxes[boxIndex][posInBox] = idx;
            }
        }
    }

    private void buildPeers() {
        for (int idx = 0; idx < cellCount; idx++) {
            int row = idx / size;
            int col = idx % size;
            int box = (row / boxSize) * boxSize + (col / boxSize);
            rowPeers[idx] = exclude(rows[row], idx);
            colPeers[idx] = exclude(cols[col], idx);
            boxPeers[idx] = exclude(boxes[box], idx);
            Set<Integer> combined = new LinkedHashSet<>();
            addAll(combined, rowPeers[idx]);
            addAll(combined, colPeers[idx]);
            addAll(combined, boxPeers[idx]);
            peers[idx] = combined.stream().mapToInt(Integer::intValue).toArray();
        }
    }

    private static void addAll(Set<Integer> set, int[] items) {
        for (int value : items) {
            set.add(value);
        }
    }

    private static int[] exclude(int[] source, int indexToSkip) {
        int[] copy = new int[source.length - 1];
        int ptr = 0;
        for (int value : source) {
            if (value == indexToSkip) {
                continue;
            }
            copy[ptr++] = value;
        }
        return copy;
    }

    public int size() {
        return size;
    }

    public int[] peersOf(int index) {
        return peers[index];
    }

    public int[] rowPeersOf(int index) {
        return rowPeers[index];
    }

    public int[] colPeersOf(int index) {
        return colPeers[index];
    }

    public int[] boxPeersOf(int index) {
        return boxPeers[index];
    }

    public int[] houseIndexes(HouseType type, int ordinal) {
        return switch (type) {
            case ROW -> rows[ordinal];
            case COL -> cols[ordinal];
            case BOX -> boxes[ordinal];
        };
    }

    public int[][] rows() {
        return rows;
    }

    public int[][] cols() {
        return cols;
    }

    public int[][] boxes() {
        return boxes;
    }
}
