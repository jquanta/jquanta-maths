package jquanta.maths.exercises.level3;

import jquanta.maths.exercises.level3.TheQueueThatExplodes.Result;
import jquanta.maths.queues.WaitingLine;
import org.djunits.quantity.Duration;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.level3.TheQueueThatExplodes.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheQueueThatExplodesTest {

    @Test
    public void testNoLuck() {
        assertEquals(0, noLuck(perHour(48), SERVICE).si());
    }

    @Test
    public void testRandomTime() {
        Random random = new Random(1);
        double sum = 0;
        for (int i = 0; i < 1_000_000; i++) {
            sum += randomTime(SERVICE, random).si();
        }
        assertEquals(60, sum / 1_000_000, 0.3);
    }

    @Test
    public void testTable() {
        int[] customers = {30, 45, 48, 51, 54, 57, 59};
        double[] load = {0.5, 0.75, 0.8, 0.85, 0.9, 0.95, 0.98};
        double[] minutes = {1, 3, 4, 5.7, 9, 19, 59};
        for (int i = 0; i < customers.length; i++) {
            assertEquals(load[i], load(perHour(customers[i]), SERVICE), 0.005);
            assertEquals(minutes[i], minutes(waiting(perHour(customers[i]), SERVICE)), 0.05);
            assertEquals(minutes(waiting(perHour(customers[i]), SERVICE)),
                    minutes(new WaitingLine(perHour(customers[i]), SERVICE, 1).waiting()), 1e-9);
        }
        assertThrows(IllegalArgumentException.class, () -> waiting(perHour(61), SERVICE));
        assertThrows(IllegalArgumentException.class, () -> new WaitingLine(perHour(61), SERVICE, 1));
    }

    @Test
    public void testSimulation() {
        Random random = new Random(1);
        Result one = simulate(perHour(48), SERVICE, 1, CUSTOMERS, random);
        assertEquals(4, minutes(one.waiting()), 0.1);
        assertEquals(0.8, one.mustWait().value(), 0.005);
        assertEquals(9, minutes(simulate(perHour(54), SERVICE, 1, CUSTOMERS, random).waiting()), 0.5);

        WaitingLine two = new WaitingLine(perHour(96), SERVICE, 2);
        Result simulated = simulate(perHour(96), SERVICE, 2, CUSTOMERS, random);
        assertEquals(1.8, minutes(two.waiting()), 0.05);
        assertEquals(minutes(two.waiting()), minutes(simulated.waiting()), 0.05);
        assertEquals(two.chanceToWait().value(), simulated.mustWait().value(), 0.005);
    }

    @Test
    public void testLittle() {
        assertEquals(4, meanInside(0.8), 1e-9);
        assertEquals(4, little(perHour(48), waiting(perHour(48), SERVICE).add(SERVICE)), 1e-9);
        assertEquals(4, new WaitingLine(perHour(48), SERVICE, 1).peopleInside(), 1e-9);
        // In the picture: three and eight people are waiting
        assertEquals(3, new WaitingLine(perHour(48), SERVICE, 1).peopleWaiting(), 0.5);
        assertEquals(8, new WaitingLine(perHour(54), SERVICE, 1).peopleWaiting(), 0.5);
    }

    @Test
    public void testBeds() {
        int[] beds = {5, 10, 50, 200};
        double[] chance = {0.65, 0.53, 0.19, 0.015};
        for (int i = 0; i < beds.length; i++) {
            assertEquals(chance[i], beds(beds[i], 0.85).chanceToWait().value(), 0.005);
            assertEquals(0.85, beds(beds[i], 0.85).load(), 1e-9);
        }
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(2, minutes(simulate(perHour(48), SERVICE, 1, CUSTOMERS, new Random(1), false).waiting()), 0.05);

        WaitingLine fast = new WaitingLine(perHour(96), Duration.of(0.5, "min"), 1);
        WaitingLine slow = new WaitingLine(perHour(96), SERVICE, 2);
        assertEquals(2, minutes(fast.waiting()), 1e-9);
        assertEquals(2.5, minutes(fast.timeInside()), 1e-9);
        assertEquals(2.8, minutes(slow.timeInside()), 0.05);

        assertEquals(0.11, new WaitingLine(perHour(48), SERVICE, 1).chanceToWaitLongerThan(Duration.of(10, "min")).value(), 0.005);
    }
}
