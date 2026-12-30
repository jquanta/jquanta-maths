package jquanta.maths.exercises.color;

import jquanta.maths.color.ContrastRatio;
import jquanta.maths.color.Rgb;
import jquanta.maths.exercises.color.CanYouReadThis.Contrast;
import jquanta.maths.exercises.color.CanYouReadThis.LinearRgb;
import jquanta.maths.exercises.color.CanYouReadThis.Repaired;
import jquanta.maths.exercises.color.CanYouReadThis.Sign;
import org.junit.jupiter.api.Test;

import static jquanta.maths.exercises.color.CanYouReadThis.*;
import static org.junit.jupiter.api.Assertions.*;

public class CanYouReadThisTest {

    private static final Rgb RED = new Rgb(255, 0, 0);
    private static final Rgb GREEN = new Rgb(0, 255, 0);

    @Test
    public void testHalfOfTheLight() {
        assertEquals(0.216, toLight(128), 0.0005);
        assertEquals(188, toStep(0.5));
    }

    @Test
    public void testBackAgain() {
        for (int step = 0; step <= 255; step++) {
            assertEquals(step, toStep(toLight(step)));
        }
    }

    @Test
    public void testMix() {
        assertEquals(new Rgb(128, 128, 0), mixSteps(RED, GREEN, 0.5));
        assertEquals(new Rgb(188, 188, 0), mixLight(RED, GREEN, 0.5));
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new LinearRgb(128, 128, 0));
        assertThrows(IllegalArgumentException.class, () -> new Contrast(0.5));
    }

    @Test
    public void testSigns() {
        double[] expected = {4.81, 8.24, 2.33, 9.00, 2.85, 2.44};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], SIGNS.get(i).contrast().value(), 0.005, SIGNS.get(i).text());
        }
        assertEquals(3, SIGNS.stream().filter(sign -> sign.contrast().isEnoughForText()).count());
        assertEquals(3, SIGNS.stream().filter(sign -> sign.contrast().isEnoughForLargeText()).count());
    }

    @Test
    public void testContrast() {
        assertEquals(21, Contrast.between(Rgb.BLACK, Rgb.WHITE).value(), 1e-9);
        assertEquals(1, Contrast.between(RED, RED).value(), 1e-9);
        assertEquals(Contrast.between(RED, GREEN), Contrast.between(GREEN, RED));
    }

    /** The library calculates it in the same way. */
    @Test
    public void testSameAsLibrary() {
        for (Sign sign : SIGNS) {
            assertEquals(ContrastRatio.of(sign.letters(), sign.background()).value(), sign.contrast().value(), 1e-9);
        }
    }

    @Test
    public void testGrays() {
        assertEquals("#767676", lightestGray().hex());
        assertEquals(4.54, Contrast.between(lightestGray(), Rgb.WHITE).value(), 0.005);
        assertEquals(118, countWhiteWins());
        assertEquals(Rgb.WHITE, bestLetters(new Rgb(117, 117, 117)));
        assertEquals(Rgb.BLACK, bestLetters(new Rgb(118, 118, 118)));
    }

    /** The sun adds 0.5 to both sides, instead of 0.05. */
    @Test
    public void testBrightDay() {
        double black = LinearRgb.of(Rgb.BLACK).luminance();
        double white = LinearRgb.of(Rgb.WHITE).luminance();
        assertEquals(21, (white + 0.05) / (black + 0.05), 1e-9);
        assertEquals(3, (white + 0.5) / (black + 0.5), 1e-9);
    }

    @Test
    public void testRepair() {
        Sign closed = SIGNS.get(4);
        assertEquals("#999999", closed.letters().hex());
        Repaired darker = repair(closed, Rgb.BLACK).orElseThrow();
        assertEquals("#767676", darker.letters().hex());
        assertEquals(11, darker.steps());
        assertTrue(repair(closed, Rgb.WHITE).isEmpty());
    }

    /** On black, darker letters never work. So there you go to white. */
    @Test
    public void testRepairOnBlack() {
        Sign noEntry = SIGNS.get(5);
        assertEquals("#0000ff", noEntry.letters().hex());
        assertTrue(repair(noEntry, Rgb.BLACK).isEmpty());
        Repaired lighter = repair(noEntry, Rgb.WHITE).orElseThrow();
        assertEquals("#6969ff", lighter.letters().hex());
        assertEquals(3, lighter.steps());
    }
}
