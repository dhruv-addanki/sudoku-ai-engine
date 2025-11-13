package com.sudokuai.rating;

import com.sudokuai.io.Parser;
import com.sudokuai.model.Grid;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RatingTests {
    private static final String SOLVED = "534678912672195348198342567859761423426853791713924856961537284287419635345286179";
    private static final String MEDIUM = "..9748..1...6.7....2....9..7.....24.64.1.59.23.85.....9..2....1....4.5...5..7631..";
    private static final String TOUGH = "1....7.9.3..2...8..9..3..5.4..1..9.7..4...3..8..9..7.1..8..6..93...2..5.7.1....4";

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
