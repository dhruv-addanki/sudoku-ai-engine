package com.sudokuai.core;

/**
 * Bit-mask helpers for representing candidate sets. Supports puzzle sizes up to 16×16.
 */
public final class BitMasks {
    public static final int MAX_DIGITS = 16;
    public static final int[] DIGIT_MASKS = new int[MAX_DIGITS];

    static {
        for (int i = 0; i < MAX_DIGITS; i++) {
            DIGIT_MASKS[i] = 1 << i;
        }
    }

    private BitMasks() {
    }

    public static int maskForDigit(int digit) {
        if (digit <= 0 || digit > MAX_DIGITS) {
            throw new IllegalArgumentException("Digit out of range: " + digit);
        }
        return DIGIT_MASKS[digit - 1];
    }

    public static int all(int size) {
        if (size <= 0 || size > MAX_DIGITS) {
            throw new IllegalArgumentException("Unsupported size: " + size);
        }
        return (1 << size) - 1;
    }

    public static int bitCount(int mask) {
        return Integer.bitCount(mask);
    }

    public static int firstDigit(int mask) {
        return Integer.numberOfTrailingZeros(mask) + 1;
    }

    public static int lastDigit(int mask) {
        return 32 - Integer.numberOfLeadingZeros(mask);
    }

    public static boolean contains(int mask, int digit) {
        return (mask & maskForDigit(digit)) != 0;
    }

    public static int withoutDigit(int mask, int digit) {
        return mask & ~maskForDigit(digit);
    }

    public static int withDigit(int mask, int digit) {
        return mask | maskForDigit(digit);
    }

    public static Iterable<Integer> digits(int mask) {
        return () -> new java.util.Iterator<>() {
            private int working = mask;

            @Override
            public boolean hasNext() {
                return working != 0;
            }

            @Override
            public Integer next() {
                int digit = firstDigit(working);
                working &= working - 1;
                return digit;
            }
        };
    }
}
