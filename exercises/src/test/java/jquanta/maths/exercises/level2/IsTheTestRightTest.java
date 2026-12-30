package jquanta.maths.exercises.level2;

import jquanta.common.Probability;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.level2.IsTheTestRight.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class IsTheTestRightTest {

    @Test
    public void testOneTest() {
        // Of 1000 people, 10 are ill and 8 of them are found. Of the 990 others, 99 get a false alarm
        assertEquals(8.0 / (8 + 99), illIfPositive(ILL, TEST).value(), 1e-12);
        assertEquals(2.0 / (2 + 891), illIfNegative(ILL, TEST).value(), 1e-12);
        assertEquals(illIfPositive(ILL, TEST).value(), simulate(ILL, TEST, 1_000_000, new Random(1657)).value(), 0.005);
    }

    @Test
    public void testMoreTests() {
        Probability ill = ILL;
        for (double expected : new double[] {7.5, 39.3, 83.8, 97.6}) {
            ill = illIfPositive(ill, TEST);
            assertEquals(expected, 100 * ill.value(), 0.05);
        }
    }

    @Test
    public void testHowManyPeopleAreIll() {
        int[][] percentages = {{1, 7}, {5, 30}, {10, 47}, {20, 67}, {50, 89}};
        for (int[] row : percentages) {
            assertEquals(row[1], 100 * illIfPositive(Probability.of(row[0], 100), TEST).value(), 0.6);
        }
    }

    /** Of 900 people, 100 are ill: 80 right alarms, and also 80 false ones. */
    @Test
    public void testHeadsOrTails() {
        assertEquals(0.5, illIfPositive(Probability.of(1, 9), TEST).value(), 1e-12);
    }

    @Test
    public void testBetterTests() {
        assertEquals(45, 100 * illIfPositive(ILL, new MedicalTest(TEST.findsIll(), Probability.of(1, 100))).value(), 0.5);
        assertEquals(9, 100 * illIfPositive(ILL, new MedicalTest(new Probability(1), TEST.falseAlarm())).value(), 0.5);
    }
}
