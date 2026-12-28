package jquanta.maths.exercises.statistics;

import jquanta.maths.exercises.statistics.TheAverageIncome.Income;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.maths.exercises.statistics.TheAverageIncome.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheAverageIncomeTest {

    private static final List<Income> WITH_PLAYER = with(STREET, FOOTBALL_PLAYER);

    @Test
    public void testStreet() {
        assertEquals(37_000, mean(STREET).euros());
        assertEquals(36_000, median(STREET).euros());
        assertEquals(5 / 9.0, belowMean(STREET).value(), 1e-9);
    }

    @Test
    public void testFootballPlayer() {
        assertEquals(533_300, mean(WITH_PLAYER).euros());
        assertEquals(37_500, median(WITH_PLAYER).euros());
        assertEquals(0.9, belowMean(WITH_PLAYER).value(), 1e-9);
    }

    @Test
    public void testHeights() {
        assertEquals(171.4, heights().mean().getInUnit(), 0.05);
        assertEquals(171.0, heights().median().getInUnit(), 0.05);
        assertEquals(181.5, withTallest().mean().getInUnit(), 0.05);
        assertEquals(172.5, withTallest().median().getInUnit(), 0.05);
    }

    @Test
    public void testDutchWealth() {
        double mean = DUTCH_WEALTH / DUTCH_HOUSEHOLDS;
        assertEquals(332_000, mean, 500);
        assertEquals(2.4, mean / DUTCH_MEDIAN_WEALTH, 0.05);
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Income(-1));
    }
}
