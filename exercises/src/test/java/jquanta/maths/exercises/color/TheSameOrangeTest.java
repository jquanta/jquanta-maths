package jquanta.maths.exercises.color;

import jquanta.maths.color.DeltaE;
import jquanta.maths.color.Lab;
import jquanta.maths.exercises.color.TheSameOrange.Difference;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static jquanta.maths.exercises.color.TheSameOrange.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheSameOrangeTest {

    @Test
    public void testStandard() {
        assertEquals("#fe7626", STANDARD.toRgb().hex());
    }

    private static void check(int sample, double in1976, double in2000) {
        Lab color = SAMPLES.get(sample).color();
        assertEquals(in1976, Difference.between(STANDARD, color).value(), 0.005);
        assertEquals(in1976, DeltaE.cie76(STANDARD, color).value(), 0.005);
        assertEquals(in2000, DeltaE.ciede2000(STANDARD, color).value(), 0.005);
    }

    @Test
    public void testTwoFormulas() {
        check(0, 3.00, 0.64);
        check(1, 2.50, 1.42);
        check(2, 1.90, 1.54);
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Difference(-1));
        assertThrows(IllegalArgumentException.class, () -> new Difference(Double.NaN));
    }

    @Test
    public void testStrengthAngleAndWashing() {
        assertEquals(80, strength(STANDARD), 1e-9);
        assertEquals(53.1, angle(STANDARD), 0.05);
        assertEquals(14, washesUntilTooPale());
    }

    @Test
    public void testChain() {
        List<Lab> chain = chain();
        for (int i = 1; i < chain.size(); i++) {
            assertEquals(1.96, Difference.between(chain.get(i - 1), chain.get(i)).value(), 0.005);
            assertTrue(Difference.between(chain.get(i - 1), chain.get(i)).isWithin(TOLERANCE));
        }
        assertEquals(17.64, Difference.between(chain.getFirst(), chain.getLast()).value(), 0.005);
    }

    @Test
    public void testCopies() {
        Random random = new Random(1);
        List<Lab> copies = copyThePrevious(random);
        List<Lab> good = copyTheStandard(random);
        assertEquals(0, differentFromPrevious(copies));
        assertEquals(92, differentFromStandard(copies));
        assertEquals(0, differentFromStandard(good));
    }

    /** After n batches, a copy of a copy is the square root of n times as far away. In three directions, the average is 1.6 mistakes. */
    @Test
    public void testDrift() {
        assertEquals(MISTAKE * Math.sqrt(BATCHES) * Math.sqrt(8 / Math.PI), usualDrift(5000, new Random(1)), 0.1);
    }

    @Test
    public void testRefused() {
        Random random = new Random(1);
        assertEquals(0, refused(0.4, 200_000, random), 0.001);
        assertEquals(0.011, refused(0.6, 200_000, random), 0.002);
        assertEquals(0.10, refused(0.8, 200_000, random), 0.004);
        assertEquals(0.26, refused(1, 200_000, random), 0.005);
    }
}
