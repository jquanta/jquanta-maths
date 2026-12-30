package jquanta.maths.exercises.color;

import jquanta.maths.color.ContrastRatio;
import jquanta.maths.color.Rgb;
import jquanta.maths.exercises.color.OneInTwelve.Eyes;
import jquanta.maths.exercises.color.OneInTwelve.Pair;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static jquanta.maths.exercises.color.OneInTwelve.*;
import static org.junit.jupiter.api.Assertions.*;

public class OneInTwelveTest {

    @Test
    public void testRedAndGreen() {
        assertEquals(new Rgb(147, 147, 0), NO_MIDDLE_CONES.see(new Rgb(255, 0, 0)));
        assertEquals(new Rgb(219, 219, 41), NO_MIDDLE_CONES.see(new Rgb(0, 255, 0)));
    }

    /** Gray, black and white look the same for everybody. */
    @Test
    public void testGrayStaysGray() {
        for (Eyes eyes : List.of(ALL_CONES, NO_LONG_CONES, NO_MIDDLE_CONES)) {
            for (int step = 0; step <= 255; step += 5) {
                assertEquals(new Rgb(step, step, step), eyes.see(new Rgb(step, step, step)));
            }
        }
    }

    @Test
    public void testTwin() {
        Rgb red = new Rgb(200, 0, 0);
        Rgb green = twin(red, NO_MIDDLE_CONES);
        assertEquals(new Rgb(0, 134, 0), green);
        assertTrue(difference(red, green) > 0.3);
        assertTrue(difference(NO_MIDDLE_CONES.see(red), NO_MIDDLE_CONES.see(green)) < 0.03);
    }

    private static void check(String one, String other, double difference, Map<String, Rgb> palette, Eyes eyes) {
        Pair pair = closest(palette, eyes);
        assertEquals(one, pair.one());
        assertEquals(other, pair.other());
        assertEquals(difference, pair.difference(), 0.0005);
    }

    @Test
    public void testTrafficLight() {
        check("Red", "Orange", 0.186, TRAFFIC_LIGHT, ALL_CONES);
        check("Orange", "Green", 0.014, TRAFFIC_LIGHT, NO_LONG_CONES);
        check("Red", "Green", 0.039, TRAFFIC_LIGHT, NO_MIDDLE_CONES);
    }

    @Test
    public void testOurCharts() {
        check("Red", "Orange", 0.147, OUR_CHARTS, ALL_CONES);
        check("Blue", "Purple", 0.031, OUR_CHARTS, NO_LONG_CONES);
        check("Blue", "Purple", 0.048, OUR_CHARTS, NO_MIDDLE_CONES);
    }

    @Test
    public void testOkabeAndIto() {
        check("Orange", "Vermilion", 0.156, OKABE_ITO, ALL_CONES);
        check("Blue", "Reddish purple", 0.091, OKABE_ITO, NO_LONG_CONES);
        check("Bluish green", "Reddish purple", 0.080, OKABE_ITO, NO_MIDDLE_CONES);
    }

    @Test
    public void testContrastOnWhite() {
        assertEquals(1.3, ContrastRatio.of(OKABE_ITO.get("Yellow"), Rgb.WHITE).value(), 0.05);
        assertEquals(2.3, ContrastRatio.of(OKABE_ITO.get("Orange"), Rgb.WHITE).value(), 0.05);
        assertEquals(2.3, ContrastRatio.of(OKABE_ITO.get("Sky blue"), Rgb.WHITE).value(), 0.05);
        assertEquals(5, OKABE_ITO.values().stream().filter(color -> ContrastRatio.of(color, Rgb.WHITE).value() >= 3).count());
    }

    /** The digit is red, and everything around it is green. So the brightness tells you nothing. */
    @Test
    public void testHiddenDigit() {
        Rgb[][] dots = hiddenDigit(new Random(1));
        assertEquals(0, dots[0][0].red());
        assertEquals(0, dots[4][4].green());
        assertTrue(dots[4][4].red() > 0);
    }

    /** Eight colors, and still the worst pair is at least twice as far apart as in the traffic light. */
    @Test
    public void testEightIsBetterThanThree() {
        assertEquals(0.080, worstPair(OKABE_ITO), 0.0005);
        assertEquals(0.014, worstPair(TRAFFIC_LIGHT), 0.0005);
        for (Eyes eyes : List.of(NO_LONG_CONES, NO_MIDDLE_CONES)) {
            assertTrue(closest(OKABE_ITO, eyes).difference() > 2 * closest(TRAFFIC_LIGHT, eyes).difference());
        }
    }

    @Test
    public void testBestOfRandom() {
        for (int seed = 1; seed <= 3; seed++) {
            Map<String, Rgb> best = bestOfRandom(5, 20_000, new Random(seed));
            assertEquals(5, best.size());
            assertEquals(0.25, worstPair(best), 0.03);
        }
    }
}
