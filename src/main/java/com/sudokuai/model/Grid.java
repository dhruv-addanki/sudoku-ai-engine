package com.sudokuai.model;

import com.sudokuai.core.BitMasks;
import com.sudokuai.core.Peers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Mutable Sudoku grid backed by primitive arrays for performance.
 */
public class Grid implements Cloneable {
    private final int size;
    private final int boxSize;
    private final int cellCount;
    private final int[] values;
    private final int[] candidates;
    private final boolean[] fixed;
    private final Peers peers;

    public Grid() {
        this(9);
    }

    public Grid(int size) {
        if (size != 4 && size != 9 && size != 16) {
            throw new IllegalArgumentException("Unsupported size: " + size);
        }
        this.size = size;
        this.boxSize = (int) Math.sqrt(size);
        this.cellCount = size * size;
        this.values = new int[cellCount];
        this.candidates = new int[cellCount];
        this.fixed = new boolean[cellCount];
        this.peers = Peers.ofSize(size);
        initCandidates();
    }

    private Grid(Grid other) {
        this.size = other.size;
        this.boxSize = other.boxSize;
        this.cellCount = other.cellCount;
        this.values = Arrays.copyOf(other.values, other.values.length);
        this.candidates = Arrays.copyOf(other.candidates, other.candidates.length);
        this.fixed = Arrays.copyOf(other.fixed, other.fixed.length);
        this.peers = Peers.ofSize(size);
    }

    public Grid cloneDeep() {
        return new Grid(this);
    }

    public int size() {
        return size;
    }

    public int cellCount() {
        return cellCount;
    }

    public int get(int idx) {
        return values[idx];
    }

    public void set(int idx, int value) {
        values[idx] = value;
    }

    public boolean isEmpty(int idx) {
        return values[idx] == 0;
    }

    public boolean isFixed(int idx) {
        return fixed[idx];
    }

    public void setFixed(int idx, boolean value) {
        fixed[idx] = value;
    }

    public int candidates(int idx) {
        return candidates[idx];
    }

    public void setCandidates(int idx, int mask) {
        candidates[idx] = mask;
    }

    public int rowOf(int idx) {
        return idx / size;
    }

    public int colOf(int idx) {
        return idx % size;
    }

    public int boxOf(int idx) {
        return (rowOf(idx) / boxSize) * boxSize + (colOf(idx) / boxSize);
    }

    public Peers peers() {
        return peers;
    }

    public void initCandidates() {
        int fullMask = BitMasks.all(size);
        Arrays.fill(candidates, fullMask);
        for (int idx = 0; idx < cellCount; idx++) {
            int value = values[idx];
            if (value != 0) {
                candidates[idx] = BitMasks.maskForDigit(value);
                eliminateFromPeers(idx, value, null);
            }
        }
    }

    public ApplySnapshot apply(int idx, int digit, boolean asGiven) {
        if (!isEmpty(idx)) {
            throw new IllegalStateException("Cell already filled at index " + idx);
        }
        int mask = BitMasks.maskForDigit(digit);
        if ((candidates[idx] & mask) == 0) {
            throw new IllegalArgumentException("Digit " + digit + " is not a candidate for cell " + idx);
        }
        int previousValue = values[idx];
        int previousCandidates = candidates[idx];
        boolean previousFixed = fixed[idx];
        values[idx] = digit;
        candidates[idx] = mask;
        if (asGiven) {
            fixed[idx] = true;
        }
        List<CandidateDelta> deltas = new ArrayList<>();
        eliminateFromPeers(idx, digit, deltas);
        return new ApplySnapshot(idx, previousValue, previousCandidates, previousFixed, deltas);
    }

    private void eliminateFromPeers(int idx, int digit, List<CandidateDelta> deltas) {
        int mask = BitMasks.maskForDigit(digit);
        for (int peerIdx : peers.peersOf(idx)) {
            if (values[peerIdx] != 0) {
                continue;
            }
            int before = candidates[peerIdx];
            int after = before & ~mask;
            if (after != before) {
                candidates[peerIdx] = after;
                if (deltas != null) {
                    deltas.add(new CandidateDelta(peerIdx, before));
                }
            }
        }
    }

    public void restore(ApplySnapshot snapshot) {
        values[snapshot.index] = snapshot.previousValue;
        candidates[snapshot.index] = snapshot.previousCandidates;
        fixed[snapshot.index] = snapshot.previousFixed;
        for (CandidateDelta delta : snapshot.deltas) {
            candidates[delta.index] = delta.previousMask;
        }
        if (snapshot.previousValue == 0) {
            values[snapshot.index] = 0;
        }
    }

    public boolean isSolved() {
        for (int value : values) {
            if (value == 0) {
                return false;
            }
        }
        return isValid();
    }

    public boolean isValid() {
        for (int row = 0; row < size; row++) {
            int mask = 0;
            for (int col = 0; col < size; col++) {
                int value = values[row * size + col];
                if (value == 0) {
                    continue;
                }
                int bit = BitMasks.maskForDigit(value);
                if ((mask & bit) != 0) {
                    return false;
                }
                mask |= bit;
            }
        }
        for (int col = 0; col < size; col++) {
            int mask = 0;
            for (int row = 0; row < size; row++) {
                int value = values[row * size + col];
                if (value == 0) {
                    continue;
                }
                int bit = BitMasks.maskForDigit(value);
                if ((mask & bit) != 0) {
                    return false;
                }
                mask |= bit;
            }
        }
        for (int boxRow = 0; boxRow < boxSize; boxRow++) {
            for (int boxCol = 0; boxCol < boxSize; boxCol++) {
                int mask = 0;
                for (int r = 0; r < boxSize; r++) {
                    for (int c = 0; c < boxSize; c++) {
                        int row = boxRow * boxSize + r;
                        int col = boxCol * boxSize + c;
                        int value = values[row * size + col];
                        if (value == 0) {
                            continue;
                        }
                        int bit = BitMasks.maskForDigit(value);
                        if ((mask & bit) != 0) {
                            return false;
                        }
                        mask |= bit;
                    }
                }
            }
        }
        return true;
    }

    public int[] valuesCopy() {
        return Arrays.copyOf(values, values.length);
    }

    public int empties() {
        int count = 0;
        for (int value : values) {
            if (value == 0) {
                count++;
            }
        }
        return count;
    }

    public static final class CandidateDelta {
        public final int index;
        public final int previousMask;

        public CandidateDelta(int index, int previousMask) {
            this.index = index;
            this.previousMask = previousMask;
        }
    }

    public static final class ApplySnapshot {
        private final int index;
        private final int previousValue;
        private final int previousCandidates;
        private final boolean previousFixed;
        private final List<CandidateDelta> deltas;

        private ApplySnapshot(int index, int previousValue, int previousCandidates, boolean previousFixed,
                              List<CandidateDelta> deltas) {
            this.index = index;
            this.previousValue = previousValue;
            this.previousCandidates = previousCandidates;
            this.previousFixed = previousFixed;
            this.deltas = List.copyOf(deltas);
        }

        public int index() {
            return index;
        }

        public int previousValue() {
            return previousValue;
        }

        public int previousCandidates() {
            return previousCandidates;
        }

        public boolean previousFixed() {
            return previousFixed;
        }

        public List<CandidateDelta> deltas() {
            return deltas;
        }
    }
}
