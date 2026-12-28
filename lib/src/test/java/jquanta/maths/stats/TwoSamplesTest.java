package jquanta.maths.stats;

import org.djunits.quantity.Dimensionless;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Two samples: do they go together, which line fits, and can the difference be luck? */
public class TwoSamplesTest {

    /** The first set of Anscombe: the correlation is 0.816, and the line is y = 3.00 + 0.500 x. */
    private static final Sample<Dimensionless> X = Sample.ofNumbers(10, 8, 13, 9, 11, 14, 6, 4, 12, 7, 5);
    private static final Sample<Dimensionless> Y =
            Sample.ofNumbers(8.04, 6.95, 7.58, 8.81, 8.33, 9.96, 7.24, 4.26, 10.84, 4.82, 5.68);

    /** Sleep of Student, 1908: hours of extra sleep with two medicines. In R: t.test(extra ~ group, data = sleep). */
    private static final Sample<Dimensionless> ONE = Sample.ofNumbers(0.7, -1.6, -0.2, -1.2, -0.1, 3.4, 3.7, 0.8, 0.0, 2.0);
    private static final Sample<Dimensionless> TWO = Sample.ofNumbers(1.9, 0.8, 1.1, 0.1, -0.1, 4.4, 5.5, 1.6, 4.6, 3.4);

    @Test
    public void testAnscombe() {
        LinearFit<Dimensionless, Dimensionless> line = LinearFit.of(X, Y);
        assertEquals(0.8164, Correlation.of(X, Y).value(), 0.00005);
        assertEquals(Correlation.of(X, Y), line.correlation());
        assertEquals(3.0001, line.start().si(), 0.00005);
        assertEquals(0.5001, line.rise(Dimensionless.ONE).si(), 0.00005);
    }

    @Test
    public void testLineKeepsBothUnits() {
        Sample<Length> lengths = Sample.of(Stream.of(10, 20, 30).map(cm -> new Length(cm, Length.Unit.cm)).toList());
        Sample<Mass> masses = Sample.of(Stream.of(150, 250, 350).map(g -> new Mass(g, Mass.Unit.g)).toList());
        LinearFit<Length, Mass> line = LinearFit.of(lengths, masses);
        Mass mass = line.predict(new Length(0.25, Length.Unit.m));
        assertEquals(300, mass.getInUnit(), 1e-9);
        assertEquals(Mass.Unit.g, mass.getDisplayUnit());
        assertEquals(50, line.start().getInUnit(), 1e-9);
        assertEquals(10, line.rise(new Length(1, Length.Unit.cm)).getInUnit(), 1e-9);
        assertEquals(1, line.correlation().value(), 1e-12);
    }

    @Test
    public void testSleepOfStudent() {
        assertEquals(0.07939, WelchTest.pValue(ONE, TWO).value(), 0.000005);
        assertEquals(WelchTest.pValue(ONE, TWO).value(), WelchTest.pValue(TWO, ONE).value(), 1e-12);
    }

    /** If there is no difference, 5% of the tests must give a p-value below 0.05. */
    @Test
    public void testLuckIsAsRareAsItSays() {
        Random random = new Random(1);
        int lucky = 0;
        for (int i = 0; i < 4000; i++) {
            Sample<Dimensionless> one = Sample.ofNumbers(random.doubles(15).map(_ -> random.nextGaussian()).toArray());
            Sample<Dimensionless> other = Sample.ofNumbers(random.doubles(15).map(_ -> random.nextGaussian()).toArray());
            lucky += WelchTest.pValue(one, other).value() < 0.05 ? 1 : 0;
        }
        assertEquals(0.05, lucky / 4000.0, 0.012);
    }

    @Test
    public void testImpossible() {
        Sample<Dimensionless> flat = Sample.ofNumbers(1, 1, 1);
        Sample<Dimensionless> three = Sample.ofNumbers(1, 2, 3);
        Sample<Dimensionless> one = Sample.ofNumbers(1);
        assertThrows(IllegalArgumentException.class, () -> new Correlation(1.1));
        assertThrows(IllegalArgumentException.class, () -> new Correlation(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> Correlation.of(three, flat));
        for (Sample<Dimensionless> wrong : List.of(X, one)) {
            assertThrows(IllegalArgumentException.class, () -> LinearFit.of(three, wrong));
        }
        assertThrows(IllegalArgumentException.class, () -> LinearFit.of(flat, three));
        assertThrows(IllegalArgumentException.class, () -> LinearFit.of(one, one));
        assertThrows(IllegalArgumentException.class, () -> WelchTest.pValue(flat, flat));
        assertThrows(IllegalArgumentException.class, () -> WelchTest.pValue(one, three));
        assertTrue(WelchTest.pValue(flat, three).value() < 1);
    }
}
