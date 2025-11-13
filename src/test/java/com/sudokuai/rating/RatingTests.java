package com.sudokuai.rating;

import com.sudokuai.io.Parser;
import com.sudokuai.model.Grid;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RatingTests {
    private static final String SOLVED = "534678912672195348198342567859761423426853791713924856961537284287419635345286179";
    private static final String MEDIUM = "53..7...267....34819.....678...614...268....171392....961537........96..3..286179";
    private static final String TOUGH = ".3.6.8.1.6.2.9.3.8.9.3.2.6.8.9.6.4.3.2.8.3.9.7.3.2.8.6.6.5.7.8.2.7.1.6.5.4.2.6.7.";

    @Test
    void solvedGridCountsAsEasy() {
        Grid grid = Parser.fromLine(SOLVED);
        PuzzleRater.Rating rating = new PuzzleRater().rate(grid);
        assertEquals(Difficulty.EASY, rating.difficulty());
    }

    @Test
    void mediumPuzzleFallsIntoMediumBand() {
        Grid grid = Parser.fromLine(MEDIUM);
        PuzzleRater.Rating rating = new PuzzleRater().rate(grid);
        assertEquals(Difficulty.MEDIUM, rating.difficulty());
    }

    @Test
    void hardPuzzleNeedingBacktrackingRatedExpert() {
        Grid grid = Parser.fromLine(TOUGH);
        PuzzleRater.Rating rating = new PuzzleRater().rate(grid);
        assertEquals(Difficulty.EXPERT, rating.difficulty());
    }
}
