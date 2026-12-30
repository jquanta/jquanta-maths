package jquanta.maths.exercises.color;

import jquanta.maths.color.Rgb;
import jquanta.maths.exercises.color.CozyLamp.Eye;
import jquanta.maths.exercises.color.CozyLamp.Kelvin;
import jquanta.maths.exercises.color.CozyLamp.Light;
import jquanta.maths.exercises.color.CozyLamp.Xyz;
import org.junit.jupiter.api.Test;

import static jquanta.maths.exercises.color.CozyLamp.*;
import static org.junit.jupiter.api.Assertions.*;

public class CozyLampTest {

    @Test
    public void testKelvin() {
        assertThrows(IllegalArgumentException.class, () -> new Kelvin(0));
        assertThrows(IllegalArgumentException.class, () -> Kelvin.ofCelsius(-300));
        assertEquals(293.15, Kelvin.ofCelsius(20).value(), 1e-9);
    }

    private static double blueToRed(Kelvin lamp) {
        return glow(lamp).at(450) / glow(lamp).at(650);
    }

    @Test
    public void testBlueToRed() {
        assertEquals(0.03, blueToRed(CANDLE), 0.005);
        assertEquals(0.16, blueToRed(BULB), 0.005);
        assertEquals(0.54, blueToRed(OFFICE), 0.005);
        assertEquals(1.35, blueToRed(DAYLIGHT), 0.005);
    }

    @Test
    public void testTop() {
        assertEquals(1073, top(BULB));
        assertEquals(446, top(DAYLIGHT));
        // Wien's rule: the temperature times the top is always the same
        for (Kelvin lamp : new Kelvin[] {CANDLE, BULB, OFFICE, DAYLIGHT}) {
            assertEquals(2.898e6, top(lamp) * lamp.value(), 4000);
        }
    }

    /** The sum over all colors must follow the rule of Stefan and Boltzmann: twice as hot is 16 times as much energy. */
    @Test
    public void testVisiblePart() {
        assertEquals(16, sum(glow(new Kelvin(5400)), 100, 100_000) / sum(glow(BULB), 100, 100_000), 0.01);
        assertEquals(0.08, visiblePart(BULB), 0.005);
        assertEquals(0.49, visiblePart(DAYLIGHT), 0.005);
    }

    @Test
    public void testColors() {
        assertEquals(new Rgb(255, 132, 0), color(glow(CANDLE)));
        assertEquals(new Rgb(255, 174, 89), color(glow(BULB)));
        assertEquals(new Rgb(255, 212, 166), color(glow(OFFICE)));
        assertEquals(new Rgb(255, 249, 254), color(glow(DAYLIGHT)));
        assertEquals(jquanta.maths.exercises.color.CozyLamp.color(glow(BULB)), new jquanta.maths.color.Kelvin(2700).toRgb());
    }

    @Test
    public void testMireds() {
        assertEquals(37, BULB.mireds() - new Kelvin(3000).mireds(), 0.5);
        assertEquals(7, DAYLIGHT.mireds() - new Kelvin(6800).mireds(), 0.5);
        assertEquals(0.027, step(2700, 3000), 0.0005);
        assertEquals(0.014, step(6500, 6800), 0.0005);
    }

    @Test
    public void testTwoLampsLookTheSame() {
        Light bulb = glow(BULB);
        Light led = sameColor(bulb);
        Xyz one = see(bulb);
        Xyz other = see(led);
        assertEquals(one.x(), other.x(), 1e-6 * one.x());
        assertEquals(one.y(), other.y(), 1e-6 * one.y());
        assertEquals(one.z(), other.z(), 1e-6 * one.y());
        // A real lamp can't give less than no light
        for (int nanometers = 380; nanometers <= 780; nanometers++) {
            assertTrue(led.at(nanometers) >= 0);
        }
        assertEquals(0, difference(bulb, led, SHIRT), 1e-9);
        assertEquals(new Rgb(172, 11, 0), show(bulb, TOMATO));
        assertEquals(new Rgb(147, 38, 1), show(led, TOMATO));
        assertEquals(0.052, difference(bulb, led, TOMATO), 0.0005);
    }

    @Test
    public void testBodyClock() {
        assertEquals(0.41, forBodyClock(glow(BULB)) / forBodyClock(glow(DAYLIGHT)), 0.005);
        assertEquals(0.68, forBodyClock(glow(OFFICE)) / forBodyClock(glow(DAYLIGHT)), 0.005);
        assertEquals(0.69, forBodyClock(sameColor(glow(BULB))) / forBodyClock(glow(BULB)), 0.005);
    }

    @Test
    public void testEyeSeesGreenBest() {
        for (int nanometers = 380; nanometers <= 780; nanometers++) {
            assertTrue(Eye.y(nanometers) <= Eye.y(555) * 1.01);
        }
    }

    /** The lamp still looks the same, and the tomato is almost perfect. But you get less brightness. */
    @Test
    public void testFourthPeak() {
        Light bulb = glow(BULB);
        Light better = withDeepRed(bulb);
        assertEquals(0, difference(bulb, better, _ -> 1), 0.001);
        assertEquals(0.052, difference(bulb, sameColor(bulb), TOMATO), 0.0005);
        assertEquals(0.003, difference(bulb, better, TOMATO), 0.0005);
        assertEquals(0.72, brightnessForEnergy(better) / brightnessForEnergy(sameColor(bulb)), 0.01);
    }

    @Test
    public void testHottestBulb() {
        assertEquals(0.24, visiblePart(TUNGSTEN_MELTS), 0.005);
    }

    @Test
    public void testStars() {
        assertEquals(new Rgb(255, 203, 145), color(glow(BETELGEUSE)));
        assertEquals(new Rgb(206, 218, 255), color(glow(SIRIUS)));
    }
}
