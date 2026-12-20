package huygens.exercises.level1;

import huygens.maths.chance.Probability;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static huygens.exercises.level1.TheSameBirthday.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class TheSameBirthdayTest {

    private final Random random = new Random(1657);

    @Test
    public void testSmallestGroups() {
        assertFalse(hasSameBirthday(1, random));
        assertTrue(hasSameBirthday(366, random));
        assertEquals(1.0 / 365, exact(2).value(), 1e-12);
        assertEquals(new Probability(1), exact(366));
    }

    @Test
    public void testExact() {
        double[][] percentages = {{10, 11.7}, {20, 41.1}, {23, 50.7}, {30, 70.6}, {40, 89.1}, {50, 97.0}, {60, 99.4}};
        for (double[] row : percentages) {
            assertEquals(row[1], 100 * exact((int) row[0]).value(), 0.05);
        }
        assertEquals(23, peopleNeeded());
    }

    @Test
    public void testSimulationAgreesWithExact() {
        for (int people : new int[] {10, 23, 50}) {
            assertEquals(exact(people).value(), simulate(people, GROUPS, random).value(), 0.01);
        }
    }

    @Test
    public void testSameAsYou() {
        assertEquals(6.1, 100 * sameAsYou(23).value(), 0.05);
        assertEquals(39.3, 100 * sameAsYou(182).value(), 0.05);
        assertTrue(sameAsYou(252).value() < 0.5);
        assertTrue(sameAsYou(253).value() > 0.5);
    }

    @Test
    public void testMoreThanAYearIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> exact(367));
    }
}
