package jquanta.maths.exercises.information;

import jquanta.maths.information.Distribution;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.information.TwentyQuestions.*;
import static org.junit.jupiter.api.Assertions.*;

public class TwentyQuestionsTest {

    private static final String ENGLISH = Text.ENGLISH.letters();

    @Test
    public void testQuestions() {
        assertEquals(20, mostQuestions(MILLION));
        assertEquals(20, mostQuestions(1 << 20));
        assertEquals(21, questions(1, (1 << 20) + 1));
        assertEquals(0, questions(1, 1));
    }

    @Test
    public void testSurprise() {
        Distribution<Character> letters = Distribution.ofText(ENGLISH);
        assertEquals(27, letters.symbols().size());
        assertEquals("10.4%", letters.probability('E').toString());
        assertEquals("3.3 bits", letters.surprise('E').toString());
        assertEquals("9.3 bits", letters.surprise('Q').toString());
        assertEquals("11.3 bits", letters.surprise('Z').toString());
    }

    @Test
    public void testThreeLanguages() {
        assertEquals(4.08, entropy(ENGLISH), 0.005);
        assertEquals(4.01, entropy(Text.DUTCH.letters()), 0.005);
        assertEquals(4.08, entropy(Text.DANISH.letters()), 0.005);
        assertEquals(Distribution.ofText(ENGLISH).entropy().bits(), entropy(ENGLISH), 1e-12);
    }

    @Test
    public void testOneLetterBefore() {
        assertEquals(entropy(ENGLISH), entropyAfter(ENGLISH, 0), 1e-12);
        assertEquals(3.18, entropyAfter(ENGLISH, 1), 0.005);
        assertEquals(3.02, entropyAfter(Text.DUTCH.letters(), 1), 0.005);
        assertEquals(3.18, entropyAfter(Text.DANISH.letters(), 1), 0.005);
    }

    /** Too good to be true: even in shuffled letters, you can "predict" the next one, if you remember enough of them. */
    @Test
    public void testShuffled() {
        String shuffled = shuffled(ENGLISH, new Random(1));
        assertEquals(entropy(ENGLISH), entropy(shuffled), 1e-9);
        double[] english = {4.08, 3.18, 2.11, 1.18, 0.72, 0.50, 0.34};
        double[] mixed = {4.08, 4.0, 3.4, 1.5, 0.24, 0.02, 0};
        for (int known = 0; known <= 6; known++) {
            assertEquals(english[known], entropyAfter(ENGLISH, known), 0.006);
            assertEquals(mixed[known], entropyAfter(shuffled, known), 0.06);
        }
    }

    @Test
    public void testPlague() {
        String plague = Text.PLAGUE.letters();
        assertEquals(9609, plague.length());
        assertEquals(1.99, entropy(plague), 0.005);
        assertEquals(1.98, entropyAfter(plague, 1), 0.005);
        assertEquals(2.5, zipped(plague), 0.05);
        assertEquals(2.7, zipped(ENGLISH), 0.05);
    }

    /** More letters help, until most groups are new. */
    @Test
    public void testHonest() {
        double[] right = {0.17, 0.28, 0.45, 0.54, 0.50, 0.43, 0.37};
        double[] unknown = {0, 0, 0.01, 0.11, 0.26, 0.39, 0.50};
        for (int known = 0; known <= 6; known++) {
            assertEquals(right[known], honestTest(ENGLISH, known).right(), 0.006);
            assertEquals(unknown[known], honestTest(ENGLISH, known).unknown(), 0.006);
        }
    }

    @Test
    public void testThirtyQuestions() {
        assertEquals(1_073_741_824, 1 << 30);
        assertEquals(1024, (1 << 30) / (1 << 20));
    }
}
