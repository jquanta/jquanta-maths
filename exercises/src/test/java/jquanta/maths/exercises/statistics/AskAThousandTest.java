package jquanta.maths.exercises.statistics;

import jquanta.common.Probability;
import jquanta.maths.exercises.statistics.AskAThousand.Poll;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.statistics.AskAThousand.*;
import static org.junit.jupiter.api.Assertions.*;

public class AskAThousandTest {

    @Test
    public void testTheSizeOfTheCountryDoesNotMatter() {
        assertEquals(0.95, closeEnough(1000, DENMARK, 0.03, new Random(1)).value(), 0.01);
        assertEquals(0.95, closeEnough(1000, UNITED_STATES, 0.03, new Random(1)).value(), 0.01);
        assertEquals(0.995, closeEnough(1000, VILLAGE, 0.03, new Random(1)).value(), 0.004);
    }

    @Test
    public void testMargin() {
        assertEquals(0.096, new Poll(40, 100).margin(), 0.0005);
        assertEquals(0.030, new Poll(400, 1000).margin(), 0.0005);
        assertEquals(0.0096, new Poll(4000, 10_000).margin(), 0.0005);
    }

    /** The answers of the extra challenge about a small party. */
    @Test
    public void testSmallParty() {
        assertEquals(0.014, new Poll(50, 1000).margin(), 0.0005);
    }

    @Test
    public void testLibraryFindsTheSame() {
        var interval = answers(new Poll(400, 1000)).meanInterval(new Probability(0.95));
        assertEquals(0.370, interval.low().si(), 0.0005);
        assertEquals(0.430, interval.high().si(), 0.0005);
    }

    @Test
    public void testLeadOfNothing() {
        assertEquals(0.55, falseLead(0.02, new Random(1)).value(), 0.015);
        assertEquals(0.02, new Poll(510, 1000).lead(), 1e-9);
        assertEquals(-0.02, new Poll(490, 1000).lead(), 1e-9);
    }

    /** 0.4 x 0.8 is 0.32, of the 0.92 who answer. */
    @Test
    public void testShyVoters() {
        assertEquals(0.32 / 0.92, shyVoters(1_000_000, new Random(1)).share().value(), 0.002);
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Poll(2, 1));
        assertThrows(IllegalArgumentException.class, () -> new Poll(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Poll(0, 0));
    }

    /** The answers of the extra challenges about a school, and about ten polls together. */
    @Test
    public void testHowManyAreEnough() {
        assertEquals(260, enough(800, 0.05));
        assertEquals(385, enough(340_000_000, 0.05));
        assertEquals(0.01, new Poll(4000, 10 * 1000).margin(), 0.0005);
    }
}
