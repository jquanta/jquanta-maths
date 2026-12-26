package jquanta.maths.exercises.color;

import jquanta.maths.color.Rgb;
import jquanta.maths.exercises.color.TheMapThatLies.Oklab;
import org.junit.jupiter.api.Test;

import static jquanta.maths.exercises.color.TheMapThatLies.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheMapThatLiesTest {

    private static void checkPair(double expected, String one, String other) {
        assertEquals(55, screenDistance(Rgb.of(one), Rgb.of(other)), 1e-9);
        assertEquals(expected, Oklab.of(Rgb.of(one)).distanceTo(Oklab.of(Rgb.of(other))), 0.0005);
    }

    @Test
    public void testPairs() {
        checkPair(0.153, "#00c800", "#00ff00");
        checkPair(0.185, "#000000", "#000037");
        checkPair(0.013, "#00c800", "#37c800");
        checkPair(0.062, "#0000c8", "#0037c8");
    }

    @Test
    public void testBlackWhiteAndBack() {
        assertEquals(0, Oklab.of(Rgb.BLACK).lightness(), 1e-9);
        assertEquals(1, Oklab.of(Rgb.WHITE).lightness(), 1e-3);
        for (int red = 0; red <= 255; red += 51) {
            for (int green = 0; green <= 255; green += 51) {
                for (int blue = 0; blue <= 255; blue += 51) {
                    Rgb color = new Rgb(red, green, blue);
                    assertEquals(color, Oklab.of(color).toRgb());
                    assertEquals(jquanta.maths.color.Oklab.of(color).lightness(), Oklab.of(color).lightness(), 1e-9);
                }
            }
        }
    }

    @Test
    public void testRainbow() {
        assertEquals(0.006, smallestStep(RAINBOW), 0.0005);
        assertEquals(0.120, largestStep(RAINBOW), 0.0005);
        assertEquals(21, largestStep(RAINBOW) / smallestStep(RAINBOW), 0.5);
    }

    @Test
    public void testFairMap() {
        assertEquals(0.025, smallestStep(FAIR), 0.0005);
        assertEquals(0.030, largestStep(FAIR), 0.0005);
        assertEquals("#0a2a66", FAIR.at(0).hex());
        assertEquals("#ffe680", FAIR.at(1).hex());
    }

    /** On the fair map, higher is always lighter. On the rainbow, it isn't. */
    @Test
    public void testLightness() {
        assertEquals(0.45, lightness(RAINBOW, 0), 0.005);
        assertEquals(0.91, lightness(RAINBOW, 0.25), 0.005);
        assertEquals(0.87, lightness(RAINBOW, 0.5), 0.005);
        assertEquals(0.97, lightness(RAINBOW, 0.75), 0.005);
        assertEquals(0.63, lightness(RAINBOW, 1), 0.005);
        for (int step = 0; step < STEPS; step++) {
            assertTrue(lightness(FAIR, step / 24.0) < lightness(FAIR, (step + 1) / 24.0));
        }
    }

    @Test
    public void testWithoutColor() {
        Rgb gray = withoutColor(RAINBOW).at(0.3);
        assertEquals(gray.red(), gray.green(), 1);
        assertEquals(gray.red(), gray.blue(), 1);
        assertEquals(1, height(0, 0));
    }
}
