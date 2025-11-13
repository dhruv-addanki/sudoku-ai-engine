package com.sudokuai.model;

/**
 * Symmetry helpers for puzzle generation.
 */
public enum Symmetry {
    NONE {
        @Override
        public int partner(int index, int size) {
            return index;
        }
    },
    ROTATIONAL {
        @Override
        public int partner(int index, int size) {
            int row = index / size;
            int col = index % size;
            int partnerRow = size - 1 - row;
            int partnerCol = size - 1 - col;
            return partnerRow * size + partnerCol;
        }
    },
    HORIZONTAL {
        @Override
        public int partner(int index, int size) {
            int row = index / size;
            int col = index % size;
            int partnerCol = size - 1 - col;
            return row * size + partnerCol;
        }
    },
    VERTICAL {
        @Override
        public int partner(int index, int size) {
            int row = index / size;
            int col = index % size;
            int partnerRow = size - 1 - row;
            return partnerRow * size + col;
        }
    };

    public abstract int partner(int index, int size);
}
