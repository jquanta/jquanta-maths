package jquanta.maths.information;

import jquanta.common.Probability;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** How much information is in something? */
public class InformationTest {

    @Test
    public void testSurprise() {
        assertEquals(new Information(1), Information.of(new Probability(0.5)));
        assertEquals(new Information(3), Information.of(new Probability(0.125)));
        assertEquals(Information.NONE, Information.of(new Probability(1)));
        assertEquals(4.3219, Information.of(new Probability(0.05)).bits(), 1e-4);
        assertThrows(IllegalArgumentException.class, () -> Information.of(new Probability(0)));
        assertEquals(1074, Information.of(new Probability(Double.MIN_VALUE)).bits(), 1e-9);
    }

    /** Powers of two must be exact: otherwise 2^29 choices are a little more than 29 bits. */
    @Test
    public void testChoices() {
        for (int bits = 0; bits <= 200; bits++) {
            assertEquals(new Information(bits), Information.ofChoices(Math.pow(2, bits)));
            assertEquals(Math.pow(2, bits), new Information(bits).choices());
        }
        assertEquals("2.6 bits", Information.ofChoices(6).toString());
        assertEquals("37.6 bits", Information.ofChoices(26).times(8).toString());
        assertThrows(IllegalArgumentException.class, () -> Information.ofChoices(0.5));
        assertThrows(IllegalArgumentException.class, () -> Information.ofChoices(Double.NaN));
    }

    @Test
    public void testCalculating() {
        assertEquals(new Information(5), new Information(2).plus(new Information(3)));
        assertEquals(new Information(0.0), new Information(-0.0));
        assertTrue(new Information(2).compareTo(new Information(3)) < 0);
        assertThrows(IllegalArgumentException.class, () -> new Information(-1));
        assertThrows(IllegalArgumentException.class, () -> new Information(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Information(Double.POSITIVE_INFINITY));
    }

    @Test
    public void testTimeToTryAll() {
        Duration time = new Information(10).timeToTryAll(new Frequency(2, Frequency.Unit.Hz));
        assertEquals(512, time.si(), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> new Information(10).timeToTryAll(new Frequency(0, Frequency.Unit.Hz)));
    }

    @Test
    public void testDistribution() {
        Distribution<Character> banana = Distribution.ofText("BANANA");
        assertEquals(List.of('A', 'N', 'B'), List.copyOf(banana.symbols()));
        assertEquals(Probability.of(1, 2), banana.probability('A'));
        assertEquals(new Probability(0), banana.probability('X'));
        assertEquals(1, banana.surprise('A').bits(), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> banana.surprise('X'));
        assertEquals(0.5 + Math.log(3) / Math.log(2) / 3 + Math.log(6) / Math.log(2) / 6, banana.entropy().bits(), 1e-12);
        assertEquals(banana, Distribution.count(List.of('N', 'A', 'B', 'A', 'N', 'A')));
        assertThrows(IllegalArgumentException.class, () -> Distribution.ofText(""));
    }

    @Test
    public void testKnownChances() {
        Map<String, Probability> weather = new LinkedHashMap<>();
        weather.put("snow", new Probability(0));
        weather.put("rain", new Probability(0.25));
        weather.put("sun", new Probability(0.75));
        Distribution<String> distribution = Distribution.of(weather);
        assertEquals(Set.of("sun", "rain"), distribution.symbols());
        assertEquals(0.8113, distribution.entropy().bits(), 1e-4);
        assertThrows(IllegalArgumentException.class, () -> Distribution.of(Map.of("sun", new Probability(0.5))));
    }

    /** Nothing gives more information than symbols that are all equally likely, and something certain gives none. */
    @Test
    public void testEntropyLimits() {
        assertEquals(new Information(2), Distribution.ofText("ACGT").entropy());
        assertEquals(Information.NONE, Distribution.ofText("AAAA").entropy());
        assertTrue(Distribution.ofText("AACGT").entropy().compareTo(new Information(2)) < 0);
    }
}
