package jquanta.maths.exercises.level1;

import jquanta.maths.exercises.level1.ExactNumbers.Fraction;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.level1.ExactNumbers.tenTimes;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ExactNumbersTest {

    private static final Fraction ONE = new Fraction(1, 1);

    @Test
    public void testDoubleIsNotExact() {
        assertNotEquals(0.3, 0.1 + 0.2);
        assertNotEquals(1.0, tenTimes(0.1));
    }

    @Test
    public void testFractionIsExact() {
        assertEquals(new Fraction(3, 10), new Fraction(1, 10).plus(new Fraction(2, 10)));
        assertEquals(new Fraction(5, 6), new Fraction(1, 2).plus(new Fraction(1, 3)));
        assertEquals(ONE, tenTimes(new Fraction(1, 10)));
    }

    @Test
    public void testSimplestWay() {
        assertEquals(new Fraction(1, 2), new Fraction(2, 4));
        assertEquals(new Fraction(-1, 2), new Fraction(1, -2));
        assertEquals(new Fraction(1, 2), new Fraction(-2, -4));
        assertEquals(new Fraction(0, 1), new Fraction(0, -5));
        assertThrows(IllegalArgumentException.class, () -> new Fraction(1, 0));
    }

    @Test
    public void testCamels() {
        Fraction will = new Fraction(1, 2).plus(new Fraction(1, 3)).plus(new Fraction(1, 9));
        assertEquals(new Fraction(17, 18), will);
        assertEquals(new Fraction(17, 1), will.times(new Fraction(18, 1)));
    }

    @Test
    public void testTooLargeIsRefused() {
        Fraction sum = new Fraction(0, 1);
        for (int i = 1; i <= 43; i++) {
            sum = sum.plus(new Fraction(1, i));
        }
        assertEquals(4.35, sum.value(), 0.005);
        Fraction last = sum;
        assertThrows(ArithmeticException.class, () -> last.plus(new Fraction(1, 44)));
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(new Fraction(4, 5), new Fraction(1, 2).plus(new Fraction(1, 4)).plus(new Fraction(1, 20)));
        assertEquals(0.75, 0.5 + 0.25);
    }

    @Test
    public void testPointsThatDisappeared() {
        ExactNumbers.Index index = ExactNumbers.playStockExchange(475, new Random(1657));
        assertEquals(712, index.exact() - index.thrownAway(), 3);
        assertEquals(0, index.exact() - index.rounded(), 2);
        // On average, you lose half of 0.001 with every change
        assertEquals(1.5, 3000 * 0.0005, 1e-12);
        // The real one
        assertEquals(574, 1098.892 - 524.811, 0.5);
        assertEquals(383, (1098.892 - 524.811) / 1.5, 0.5);
    }

    @Test
    public void testAMillionTimes() {
        double sum = 0;
        for (int i = 0; i < 1_000_000; i++) {
            sum += 0.1;
        }
        assertEquals(100_000.0000013, sum, 1e-7);
        assertNotEquals(100_000, sum);
    }
}
