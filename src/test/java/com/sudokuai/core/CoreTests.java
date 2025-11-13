package com.sudokuai.core;

import com.sudokuai.model.Grid;
import com.sudokuai.model.HouseType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoreTests {
    @Test
    void peersContainTwentyCellsForNineByNine() {
        Peers peers = Peers.ofSize(9);
        assertEquals(20, peers.peersOf(0).length);
        assertEquals(20, peers.peersOf(80).length);
    }

    @Test
    void houseIndexesCoverRows() {
        Peers peers = Peers.ofSize(9);
        int[] firstRow = peers.houseIndexes(HouseType.ROW, 0);
        assertEquals(9, firstRow.length);
        for (int i = 0; i < 9; i++) {
            assertEquals(i, firstRow[i]);
        }
    }

    @Test
    void bitMasksBehaveCorrectly() {
        int mask = BitMasks.maskForDigit(3) | BitMasks.maskForDigit(5);
        assertEquals(2, BitMasks.bitCount(mask));
        assertTrue(BitMasks.contains(mask, 3));
        assertFalse(BitMasks.contains(mask, 4));
        assertEquals(mask | BitMasks.maskForDigit(7), BitMasks.withDigit(mask, 7));
        assertEquals(BitMasks.maskForDigit(5), BitMasks.withoutDigit(mask, 3));
    }

    @Test
    void gridCloneProducesIndependentCopy() {
        Grid grid = new Grid();
        grid.set(0, 5);
        Grid clone = grid.cloneDeep();
        clone.set(0, 6);
        assertEquals(5, grid.get(0));
        assertEquals(6, clone.get(0));
    }
}
