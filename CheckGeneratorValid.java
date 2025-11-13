import com.sudokuai.generator.PuzzleGenerator;
import com.sudokuai.model.Grid;
import com.sudokuai.model.Symmetry;
import com.sudokuai.rating.Difficulty;

public class CheckGeneratorValid {
    public static void main(String[] args) {
        PuzzleGenerator generator = new PuzzleGenerator();
        Grid puzzle = generator.generate(Difficulty.MEDIUM, Symmetry.ROTATIONAL, 30, 40, new java.util.Random(42));
        System.out.println("Valid=" + puzzle.isValid());
    }
}
