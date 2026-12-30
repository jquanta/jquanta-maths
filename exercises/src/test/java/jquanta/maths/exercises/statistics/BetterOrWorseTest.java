package jquanta.maths.exercises.statistics;

import jquanta.maths.exercises.statistics.BetterOrWorse.Result;
import jquanta.maths.exercises.statistics.BetterOrWorse.Treatment;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.statistics.BetterOrWorse.*;
import static org.junit.jupiter.api.Assertions.*;

public class BetterOrWorseTest {

    private static void check(Treatment treatment, String small, String large, String all, String largeStones, String fair) {
        assertEquals(small, treatment.small().success().toString());
        assertEquals(large, treatment.large().success().toString());
        assertEquals(all, treatment.all().success().toString());
        assertEquals(largeStones, treatment.largeStones().toString());
        assertEquals(fair, treatment.successWith(largeStonesOfEverybody()).toString());
        assertEquals(treatment.all().success().value(), treatment.successWith(treatment.largeStones()).value(), 1e-12);
    }

    @Test
    public void testTreatments() {
        check(OPERATION, "93.1%", "73.0%", "78.0%", "75.1%", "83.3%");
        check(KEYHOLE, "86.7%", "68.8%", "82.6%", "22.9%", "77.9%");
        assertEquals("49.0%", largeStonesOfEverybody().toString());
        assertEquals(700, OPERATION.all().plus(KEYHOLE.all()).patients());
    }

    @Test
    public void testParadox() {
        assertTrue(isParadox(OPERATION, KEYHOLE));
        assertFalse(isParadox(KEYHOLE, OPERATION));
        // The answer of the extra challenge
        assertTrue(isParadox(new Treatment("Ann", new Result(1, 1), new Result(3, 9)),
                new Treatment("Ben", new Result(8, 9), new Result(0, 1))));
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Result(2, 1));
        assertThrows(IllegalArgumentException.class, () -> new Result(0, 0));
    }

    /** The answer of the extra challenge: a coin makes the comparison fair. */
    @Test
    public void testChanceDecides() {
        assertEquals(700, PATIENTS);
        assertEquals(343, LARGE_STONES);
        assertEquals(0.96, operationWins(new Random(2)).value(), 0.01);
    }
}
