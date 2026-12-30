package jquanta.maths.exercises.level2;

import jquanta.maths.exercises.level2.RabbitsAndFoxes.Animals;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.maths.exercises.level2.RabbitsAndFoxes.*;
import static org.junit.jupiter.api.Assertions.*;

public class RabbitsAndFoxesTest {

    @Test
    public void testFirstDay() {
        Animals change = change(START);
        assertEquals(-3.0, change.rabbits(), 1e-9);
        assertEquals(0.8, change.foxes(), 1e-9);
    }

    @Test
    public void testBalance() {
        Animals balance = balance();
        assertEquals(4.0, balance.rabbits(), 1e-9);
        assertEquals(2.75, balance.foxes(), 1e-9);
        Animals change = change(balance);
        assertEquals(0, change.rabbits(), 1e-9);
        assertEquals(0, change.foxes(), 1e-9);
    }

    @Test
    public void testStep() {
        Animals next = START.after(change(START), STEP);
        assertEquals(5.85, next.rabbits(), 1e-9);
        assertEquals(4.04, next.foxes(), 1e-9);
        assertEquals(2001, simulate(START, STEP, DAYS).size());
    }

    @Test
    public void testSmallerSteps() {
        checkPeaks(simulate(START, STEP, DAYS), 8.53, 18.97);
        checkPeaks(simulate(START, 0.01, DAYS), 8.15, 9.27);
        checkPeaks(simulate(START, TINY_STEP, DAYS), 8.07, 8.16);
    }

    @Test
    public void testTinySteps() {
        List<Animals> tiny = simulate(START, TINY_STEP, DAYS);
        assertEquals(1.6, lowest(tiny, true), 0.05);
        assertEquals(8.2, highest(tiny, true), 0.05);
        assertEquals(1.6, lowest(tiny, false), 0.05);
        assertEquals(4.3, highest(tiny, false), 0.05);
        assertEquals(9.8, timeBetweenPeaks(tiny, TINY_STEP), 0.05);
    }

    @Test
    public void testBetterSteps() {
        List<Animals> better = simulateBetter(START, STEP, DAYS);
        checkPeaks(better, 8.06, 8.06);
        assertEquals(8.06, highest(better, true), 0.005);
        assertEquals(1.6, lowest(better, true), 0.05);
        assertEquals(1.6, lowest(better, false), 0.05);
        assertEquals(4.3, highest(better, false), 0.05);
        assertEquals(9.8, timeBetweenPeaks(better, STEP), 0.05);
        checkPeaks(simulateBetter(START, 0.5, DAYS), 8.09, 9.05);
    }

    /** Hunters shoot both animals, and still there are more rabbits. */
    @Test
    public void testHunters() {
        Animals balance = balance(HUNTING);
        assertEquals(5.0, balance.rabbits(), 1e-9);
        assertEquals(2.5, balance.foxes(), 1e-9);
        assertEquals(0, change(balance, HUNTING).rabbits(), 1e-9);
        assertEquals(0, change(balance, HUNTING).foxes(), 1e-9);

        Animals without = average(simulateBetter(START, STEP, DAYS));
        assertEquals(4.0, without.rabbits(), 0.01);
        assertEquals(2.75, without.foxes(), 0.01);
        Animals with = average(simulateWithHunters(START, STEP, DAYS, HUNTING));
        assertEquals(5.0, with.rabbits(), 0.01);
        assertEquals(2.5, with.foxes(), 0.01);

        // Twice as many hunters
        assertEquals(6.0, balance(0.2).rabbits(), 1e-9);
        assertEquals(2.25, balance(0.2).foxes(), 1e-9);
        assertEquals(6.0, average(simulateWithHunters(START, STEP, DAYS, 0.2)).rabbits(), 0.01);
        // Without any rabbits born, there is no balance anymore
        assertEquals(0, balance(RABBIT_BIRTHS).foxes(), 1e-9);
    }

    @Test
    public void testDisease() {
        List<Animals> disease = simulateWithDisease(START, STEP, DAYS, DISEASE_DAY);
        int day40 = stepsIn(DISEASE_DAY, STEP);
        List<Animals> before = simulateBetter(START, STEP, DISEASE_DAY);
        assertEquals(before.getLast().rabbits(), disease.get(day40).rabbits(), 1e-9);
        assertEquals(before.getLast().foxes() / 2, disease.get(day40).foxes(), 1e-9);
        assertEquals(4.3, before.getLast().foxes(), 0.05, "the foxes are at their top on day 40");

        List<Animals> after = disease.subList(day40 + 1, disease.size());
        assertEquals(2.6, lowest(after, true), 0.05);
        assertEquals(5.8, highest(after, true), 0.05);
    }

    @Test
    public void testSmallWaves() {
        assertEquals(9.47, smallWaveTime(), 0.005);
        assertEquals(9.47, timeBetweenPeaks(simulateBetter(SMALL, STEP, DAYS), STEP), 0.005);
        assertTrue(timeBetweenPeaks(simulateBetter(START, STEP, DAYS), STEP) > smallWaveTime(),
                "large waves take longer");
    }

    @Test
    public void testCharts() {
        assertNotNull(drawWaves(simulate(START, STEP, DAYS)));
        assertNotNull(drawCircles(simulate(START, STEP, DAYS), simulate(START, TINY_STEP, DAYS)));
    }

    private static void checkPeaks(List<Animals> all, double first, double last) {
        assertEquals(first, firstPeak(all), 0.006);
        assertEquals(last, lastPeak(all), 0.006);
    }
}
