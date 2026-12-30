package jquanta.maths.exercises.information;

import jquanta.common.Probability;
import jquanta.maths.information.Bits;
import jquanta.maths.information.HammingCode;
import jquanta.maths.information.NoisyChannel;
import jquanta.maths.information.RepetitionCode;
import org.djunits.quantity.Duration;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static jquanta.maths.exercises.information.WhispersFromVoyager.*;
import static org.junit.jupiter.api.Assertions.*;

public class WhispersFromVoyagerTest {

    @Test
    public void testTimes() {
        assertEquals(5_120_000, PICTURE);
        assertEquals(8.9, timeToSend(PICTURE, 1).getInUnit(Duration.Unit.h), 0.05);
        assertEquals(26.7, timeToSend(PICTURE, 3).getInUnit(Duration.Unit.h), 0.05);
        assertEquals(24.0, FAR_AWAY.divide(LIGHT).getInUnit(Duration.Unit.h), 0.05);
    }

    /** The numbers on the page, for each million bits of the message. */
    @Test
    public void testMistakes() {
        Map<String, Double> expected = Map.of("1 times", 50_000.0, "3 times", 7200.0, "5 times", 1160.0, "7 times", 190.0,
                "Hamming(7,4)", 19_500.0, "Hamming(15,11)", 37_000.0, "Hamming(31,26)", 53_500.0, "Hamming(7,4) + 3 times", 450.0);
        // Each code starts with its own Random, because Map.of has another order in every run.
        expected.forEach((name, wrong) -> assertEquals(wrong, 1e6 * wrong(codes().get(name), new NoisyChannel(NOISE), new Random(1)), 0.15 * wrong, name));
    }

    /** With three times, it is wrong if two or three of the three are wrong: 3p²(1 - p) + p³. */
    @Test
    public void testFormula() {
        double p = NOISE.value();
        assertEquals(0.00725, 3 * p * p * (1 - p) + p * p * p, 1e-12);
    }

    /** Too rare to count in a simulation, so these are calculated. */
    @Test
    public void testExactly() {
        Map<String, Double> littleNoise = Map.of("3 times", 300.0, "5 times", 10.0, "Hamming(7,4)", 870.0, "Hamming(15,11)", 2000.0,
                "Hamming(15,11) + 3 times", 2.0);
        littleNoise.forEach((name, wrong) -> assertEquals(wrong, 1e6 * wrongExactly(codes().get(name), 0.01), 0.08 * wrong, name));
        Map<String, Double> noise = Map.of("3 times", 7250.0, "5 times", 1158.0, "7 times", 194.0, "Hamming(7,4)", 19_500.0,
                "Hamming(15,11)", 37_000.0, "Hamming(7,4) + 3 times", 450.0);
        noise.forEach((name, wrong) -> assertEquals(wrong, 1e6 * wrongExactly(codes().get(name), 0.05), 0.04 * wrong, name));
        assertEquals(3700, 1e6 * wrong(codes().get("Hamming(31,26)"), new NoisyChannel(new Probability(0.01)), new Random(1)), 250);
        assertEquals(44, timeToSend(PICTURE, 5).getInUnit(Duration.Unit.h), 0.5);
        assertEquals(36, timeToSend(PICTURE, 45.0 / 11).getInUnit(Duration.Unit.h), 0.5);
    }

    @Test
    public void testLimit() {
        assertEquals(1.09, limit(new NoisyChannel(new Probability(0.01))), 0.005);
        assertEquals(1.40, limit(new NoisyChannel(NOISE)), 0.005);
        assertEquals(1.88, limit(new NoisyChannel(new Probability(0.1))), 0.005);
    }

    @Test
    public void testBoth() {
        Both both = new Both(HammingCode.SEVEN_FOUR, new RepetitionCode(3));
        assertEquals(5.25, both.bandwidth());
        Bits message = Bits.parse("1011 0010");
        assertEquals(message, both.decode(both.encode(message)));
        assertThrows(IllegalArgumentException.class, () -> new Both(HammingCode.SEVEN_FOUR, HammingCode.SEVEN_FOUR));
    }

    /** Three times inside three times costs as much as nine times, and is worse. */
    @Test
    public void testNested() {
        Both both = new Both(new RepetitionCode(3), new RepetitionCode(3));
        assertEquals(9, both.bandwidth());
        assertEquals(157, 1e6 * wrongExactly(both, 0.05), 0.5);
        assertEquals(33, 1e6 * wrongExactly(new RepetitionCode(9), 0.05), 0.5);
        // three groups of three: two groups are wrong, and each of them needs only two wrong bits
        assertEquals(Bits.parse("1"), both.decode(Bits.parse("110 110 000")));
        assertEquals(Bits.parse("0"), new RepetitionCode(9).decode(Bits.parse("110 110 000")));
    }

    @Test
    public void testNestedInHamming() {
        Both both = new Both(HammingCode.SEVEN_FOUR, new Both(new RepetitionCode(3), new RepetitionCode(3)));
        assertEquals(15.75, both.bandwidth());
        Bits message = Bits.parse("1011 0010");
        assertEquals(message, both.decode(both.encode(message)));
        assertEquals(0.2, 1e6 * wrongExactly(both, 0.05), 0.05);
    }

    @Test
    public void testCapacity() {
        assertEquals(0, new NoisyChannel(new Probability(0.5)).capacity().bits(), 1e-9);
        NoisyChannel tenth = new NoisyChannel(new Probability(0.1));
        NoisyChannel nineTenths = new NoisyChannel(new Probability(0.9));
        assertEquals(tenth.capacity().bits(), nineTenths.capacity().bits(), 1e-9);
        assertEquals(34, limit(new NoisyChannel(new Probability(0.4))), 0.5);
        assertEquals(138, limit(new NoisyChannel(new Probability(0.45))), 0.5);
    }
}
