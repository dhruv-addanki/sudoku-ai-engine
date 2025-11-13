package com.sudokuai.util;

public final class Stopwatch {
    private final long startNanos;

    private Stopwatch() {
        this.startNanos = System.nanoTime();
    }

    public static Stopwatch startNew() {
        return new Stopwatch();
    }

    public long elapsedMillis() {
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }

    public long elapsedSeconds() {
        return elapsedMillis() / 1000L;
    }
}
