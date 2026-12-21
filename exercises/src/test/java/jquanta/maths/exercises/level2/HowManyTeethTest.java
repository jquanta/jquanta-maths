package jquanta.maths.exercises.level2;

import jquanta.maths.exercises.level2.HowManyTeeth.GearTrain;
import jquanta.maths.exercises.level2.HowManyTeeth.Gears;
import jquanta.maths.numbers.Fraction;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.maths.exercises.level2.HowManyTeeth.*;
import static org.junit.jupiter.api.Assertions.*;

public class HowManyTeethTest {

    @Test
    public void testImpossibleWheels() {
        assertThrows(IllegalArgumentException.class, () -> new Gears(6, 100));
        assertThrows(IllegalArgumentException.class, () -> new Gears(7, 221));
        assertDoesNotThrow(() -> new Gears(7, 220));
    }

    @Test
    public void testDifferentWheelsCanTurnTheSame() {
        Gears small = new Gears(7, 83);
        Gears large = new Gears(14, 166);
        assertNotEquals(small, large);
        assertEquals(small.yearsPerRound(), large.yearsPerRound());
    }

    @Test
    public void testBestWheels() {
        check(MERCURY, 191, 46, 7.57);
        check(VENUS, 13, 8, 6.60);
        check(MARS, 109, 205, 0.15);
        check(JUPITER, 7, 83, 0.48);
        check(SATURN, 7, 206, 0.13);
    }

    private static void check(Fraction planet, int driver, int ring, double mistake) {
        Gears best = best(planet);
        assertEquals(new Gears(driver, ring), best);
        assertEquals(mistake, mistake(best.yearsPerRound(), planet), 0.005);
    }

    @Test
    public void testParts() {
        assertEquals(List.of(29L, 2L, 2L, 1L, 5L, 1L, 4L, 1L, 1L, 2L, 1L, 6L, 1L, 10L, 2L, 2L, 3L), parts(SATURN));
        assertEquals(List.of(0L, 1L, 1L, 1L, 1L, 2L, 84L, 1L, 3L, 1L, 3L), parts(VENUS));
        for (Fraction planet : List.of(MERCURY, VENUS, MARS, JUPITER, SATURN)) {
            assertEquals(planet, combine(parts(planet)), "all parts together give the number back");
        }
    }

    @Test
    public void testStopEarly() {
        Fraction[] fractions = {new Fraction(29, 1), new Fraction(59, 2), new Fraction(147, 5), new Fraction(206, 7),
                new Fraction(1177, 40)};
        double[] mistakes = {17.95, 3.09, 1.06, 0.13, 0.02};
        for (int i = 0; i < fractions.length; i++) {
            Fraction fraction = combine(parts(SATURN).subList(0, i + 1));
            assertEquals(fractions[i], fraction);
            assertEquals(mistakes[i], mistake(fraction, SATURN), 0.005);
            assertNothingSmallerIsCloser(fraction);
        }
        assertEquals(new Fraction(8, 13), combine(parts(VENUS).subList(0, 6)), "before the 84");
    }

    private static void assertNothingSmallerIsCloser(Fraction fraction) {
        double difference = Math.abs(fraction.value() - SATURN.value());
        for (int denominator = 1; denominator < fraction.denominator(); denominator++) {
            double closest = Math.round(SATURN.value() * denominator) / (double) denominator;
            assertTrue(Math.abs(closest - SATURN.value()) > difference, fraction + " and " + closest);
        }
    }

    @Test
    public void testTwoPairsForMercury() {
        GearTrain huygens = new GearTrain(new Gears(121, 12), new Gears(7, 17));
        assertEquals(new Fraction(204, 847), huygens.yearsPerRound());
        assertEquals(0.10, mistake(huygens.yearsPerRound(), MERCURY), 0.005);

        GearTrain best = bestTrain(MERCURY, 121);
        assertEquals(new Fraction(37 * 53, 69 * 118), best.yearsPerRound());
        assertEquals(0.014, mistake(best.yearsPerRound(), MERCURY), 0.0005);
    }

    @Test
    public void testOtherNumbers() {
        List<Long> pi = parts(new Fraction(3_141_592_653_589_793L, 1_000_000_000_000_000L));
        assertEquals(List.of(3L, 7L, 15L, 1L, 292L), pi.subList(0, 5));
        assertEquals(new Fraction(355, 113), combine(pi.subList(0, 4)));

        List<Long> year = parts(new Fraction(3_652_422, 10_000));
        assertEquals(new Fraction(365 * 33 + 8, 33), combine(year.subList(0, 4)), "8 leap days in 33 years");
    }
}
