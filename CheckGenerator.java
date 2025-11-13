import com.sudokuai.generator.PuzzleGenerator;
import com.sudokuai.model.Grid;
import com.sudokuai.model.Symmetry;
import com.sudokuai.rating.Difficulty;
import com.sudokuai.rating.PuzzleRater;

public class CheckGenerator {
    public static void main(String[] args) {
        PuzzleGenerator generator = new PuzzleGenerator();
        Grid puzzle = generator.generate(Difficulty.MEDIUM, Symmetry.ROTATIONAL, 30, 40, new java.util.Random(42));
        PuzzleRater.Rating rating = new PuzzleRater().rate(puzzle.cloneDeep());
        System.out.println("Difficulty: " + rating.difficulty());
        System.out.println("Givens: " + (puzzle.cellCount() - puzzle.empties()));
    }
}
