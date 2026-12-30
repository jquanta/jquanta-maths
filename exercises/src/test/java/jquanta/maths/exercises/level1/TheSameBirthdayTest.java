package jquanta.maths.exercises.level1;

import jquanta.common.Probability;
import org.junit.jupiter.api.Test;

import java.time.Month;
import java.time.MonthDay;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static jquanta.maths.exercises.level1.TheSameBirthday.*;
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
        double[][] percentages = {{10, 11.7}, {20, 41.1}, {22, 47.6}, {23, 50.7}, {30, 70.6}, {40, 89.1}, {50, 97.0}, {60, 99.4}};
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
    public void testExtraChallenges() {
        assertTrue(same(4, 12) < 0.5);
        assertEquals(0.62, same(5, 12), 0.005);
        assertEquals(0.5, same(120, 10_000), 0.02);
    }

    private static double same(int people, int choices) {
        Probability allDifferent = new Probability(1);
        for (int i = 0; i < people; i++) {
            allDifferent = allDifferent.and(Probability.of(choices - i, choices));
        }
        return allDifferent.not().value();
    }

    @Test
    public void testMoreThanAYearIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> exact(367));
    }

    @Test
    public void testAllBirths() {
        List<Births> all = Births.UNITED_STATES;
        assertEquals(366, all.size());
        Set<MonthDay> days = new HashSet<>();
        all.forEach(births -> assertTrue(days.add(births.day())));
        assertEquals(62_187_024, ALL_BABIES);
        assertEquals(babies(Month.FEBRUARY, 29), all.stream().mapToInt(Births::babies).min().orElseThrow());
    }

    @Test
    public void testSpecialDays() {
        List<Births> sorted = Births.UNITED_STATES.stream().sorted(Comparator.comparingInt(Births::babies)).toList();
        assertEquals(List.of(MonthDay.of(2, 29), MonthDay.of(12, 25), MonthDay.of(1, 1), MonthDay.of(12, 24), MonthDay.of(7, 4)),
                sorted.subList(0, 5).stream().map(Births::day).toList());
        assertEquals(MonthDay.of(9, 12), sorted.getLast().day());

        double normal = (ALL_BABIES - babies(Month.FEBRUARY, 29)) / 365.0;
        assertEquals(11_350, normal / 15, 5);
        assertEquals(0.57, babies(Month.DECEMBER, 25) / normal, 0.005);
        assertEquals(1.12, babies(Month.SEPTEMBER, 12) / normal, 0.005);
        // The busiest day has almost twice as many babies as Christmas
        assertEquals(1.98, (double) babies(Month.SEPTEMBER, 12) / babies(Month.DECEMBER, 25), 0.01);
    }

    private static int babies(Month month, int day) {
        return Births.UNITED_STATES.stream().filter(births -> births.day().equals(MonthDay.of(month, day)))
                .mapToInt(Births::babies).findFirst().orElseThrow();
    }

    @Test
    public void testRealBirthdays() {
        assertEquals(50.79, 100 * exactReal(23).value(), 0.005);
        assertEquals(50.73, 100 * exact(23).value(), 0.005);
        assertTrue(exactReal(22).value() < 0.5);
        assertEquals(exactReal(23).value(), simulateReal(23, GROUPS, random).value(), 0.01);
        assertEquals(0, exactReal(1).value(), 1e-9);
        // How often is 25 December chosen?
        int christmas = 0;
        for (int i = 0; i < 1_000_000; i++) {
            if (randomRealBirthday(random).equals(MonthDay.of(12, 25))) {
                christmas++;
            }
        }
        assertEquals(1_000_000.0 * babies(Month.DECEMBER, 25) / ALL_BABIES, christmas, 200);
    }
}
