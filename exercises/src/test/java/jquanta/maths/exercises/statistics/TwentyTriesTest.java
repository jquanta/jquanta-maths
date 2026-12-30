package jquanta.maths.exercises.statistics;

import jquanta.common.Probability;
import jquanta.maths.exercises.statistics.TwentyTries.Experiment;
import jquanta.maths.stats.WelchTest;
import org.djunits.quantity.Duration;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.statistics.TwentyTries.*;
import static org.junit.jupiter.api.Assertions.*;

public class TwentyTriesTest {

    /** The table on the page: only food 18 seems to work. */
    @Test
    public void testFood18() {
        Random random = new Random(11);
        for (int food = 1; food <= FOODS; food++) {
            Experiment experiment = experiment(GROUP, random);
            Probability p = experiment.pValue(5000, random);
            assertEquals(food == 18, p.value() < LIMIT.value());
            if (food == 18) {
                assertEquals(53, experiment.difference().getInUnit(Duration.Unit.min), 0.5);
                assertEquals("0.2%", p.toString());
                assertEquals("483 to 525 minutes", minutes(experiment.withFood()));
                assertEquals("428 to 475 minutes", minutes(experiment.without()));
            }
        }
    }

    /** Shuffling and the formula of Welch agree. */
    @Test
    public void testShufflingLooksLikeTheFormula() {
        Random random = new Random(1);
        for (int i = 0; i < 5; i++) {
            Experiment experiment = experiment(GROUP, random);
            assertEquals(WelchTest.pValue(experiment.withFood(), experiment.without()).value(),
                    experiment.pValue(10_000, random).value(), 0.03);
        }
    }

    @Test
    public void testChanceToFindSomething() {
        assertEquals("64.2%", LIMIT.atLeastOnce(FOODS).toString());
        assertEquals("60.3%", LIMIT.atLeastOnce(18).toString());
        assertEquals("4.9%", new Probability(LIMIT.value() / FOODS).atLeastOnce(FOODS).toString());
        assertEquals(0.05, found(1, LIMIT, new Random(1)).value(), 0.01);
        assertEquals(0.642, found(FOODS, LIMIT, new Random(1)).value(), 0.02);
        assertEquals(0.049, found(FOODS, new Probability(LIMIT.value() / FOODS), new Random(1)).value(), 0.01);
    }

    @Test
    public void testStopWhenItWorks() {
        assertEquals(0.19, stopWhenItWorks(new Random(1)).value(), 0.02);
    }

    /** The answers of the extra challenge about a food that really gives 30 minutes. */
    @Test
    public void testFoodThatWorks() {
        Duration extra = new Duration(30, Duration.Unit.min);
        assertEquals(0.35, foundIfItWorks(extra, GROUP, new Random(1)).value(), 0.02);
        assertEquals(0.80, foundIfItWorks(extra, 45, new Random(1)).value(), 0.02);
    }
}
