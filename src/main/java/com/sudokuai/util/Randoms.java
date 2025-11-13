package com.sudokuai.util;

import java.util.Random;

public final class Randoms {
    private Randoms() {
    }

    public static Random create(Long seed) {
        return seed == null ? new Random() : new Random(seed);
    }

    public static void shuffle(int[] array, Random rng) {
        for (int i = array.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = array[i];
            array[i] = array[j];
            array[j] = tmp;
        }
    }
}
