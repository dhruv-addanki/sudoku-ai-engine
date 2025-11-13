package com.sudokuai.core;

/**
 * Utility validation routines for fully populated grids.
 */
public final class Validation {
    private Validation() {
    }

    public static boolean isCompleteValid(int[] values, int size) {
        if (values.length != size * size) {
            return false;
        }
        int expectedMask = BitMasks.all(size);
        for (int row = 0; row < size; row++) {
            int mask = 0;
            for (int col = 0; col < size; col++) {
                int value = values[row * size + col];
                if (value <= 0 || value > size) {
                    return false;
                }
                mask |= BitMasks.maskForDigit(value);
            }
            if (mask != expectedMask) {
                return false;
            }
        }
        for (int col = 0; col < size; col++) {
            int mask = 0;
            for (int row = 0; row < size; row++) {
                int value = values[row * size + col];
                if (value <= 0 || value > size) {
                    return false;
                }
                mask |= BitMasks.maskForDigit(value);
            }
            if (mask != expectedMask) {
                return false;
            }
        }
        int boxSize = (int) Math.sqrt(size);
        for (int boxRow = 0; boxRow < boxSize; boxRow++) {
            for (int boxCol = 0; boxCol < boxSize; boxCol++) {
                int mask = 0;
                for (int r = 0; r < boxSize; r++) {
                    for (int c = 0; c < boxSize; c++) {
                        int row = boxRow * boxSize + r;
                        int col = boxCol * boxSize + c;
                        int value = values[row * size + col];
                        if (value <= 0 || value > size) {
                            return false;
                        }
                        mask |= BitMasks.maskForDigit(value);
                    }
                }
                if (mask != expectedMask) {
                    return false;
                }
            }
        }
        return true;
    }
}
