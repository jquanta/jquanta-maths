package jquanta.maths.color;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class KelvinTest {

    @Test
    public void testNothingIsColderThanZero() {
        assertThrows(IllegalArgumentException.class, () -> new Kelvin(0));
        assertThrows(IllegalArgumentException.class, () -> new Kelvin(-20));
        assertThrows(IllegalArgumentException.class, () -> new Kelvin(3000).brightnessAt(0));
    }

    /** Wien's law: the top of the curve, times the temperature, is always 2.898 million nanometers times kelvin. */
    @Test
    public void testTopOfTheCurve() {
        for (double temperature : new double[] {1850, 2700, 5000, 6500}) {
            Kelvin lamp = new Kelvin(temperature);
            double top = 0;
            for (double nanometers = 300; nanometers < 2000; nanometers += 0.1) {
                top = lamp.brightnessAt(nanometers) > lamp.brightnessAt(top == 0 ? 1 : top) ? nanometers : top;
            }
            assertEquals(2.897772e6 / temperature, top, 0.2);
        }
    }

    /** The law of Stefan and Boltzmann: all light together grows with the fourth power of the temperature. */
    @Test
    public void testAllLightTogether() {
        double sum = 0;
        for (double nanometers = 100; nanometers < 200_000; nanometers += 20) {
            sum += new Kelvin(3000).brightnessAt(nanometers) * 20e-9;
        }
        assertEquals(5.670374e-8 * Math.pow(3000, 4), Math.PI * sum, 0.001 * 4.6e6);
    }

    @Test
    public void testHotterIsBluer() {
        Rgb bulb = new Kelvin(2700).toRgb();
        Rgb daylight = new Kelvin(6500).toRgb();
        Rgb sky = new Kelvin(12_000).toRgb();
        assertEquals(255, bulb.red());
        assertTrue(bulb.blue() < 120, bulb.hex());
        assertTrue(daylight.red() >= 250 && daylight.green() > 240 && daylight.blue() > 240, daylight.hex());
        assertEquals(255, sky.blue());
        assertTrue(sky.red() < 210, sky.hex());
    }

    @Test
    public void testMireds() {
        assertEquals(400, new Kelvin(2500).mireds());
    }

    /** The eye must see the same white in a flat spectrum in all three numbers. */
    @Test
    public void testEye() {
        double x = 0;
        double y = 0;
        double z = 0;
        double top = 0;
        for (int nanometers = 360; nanometers <= 830; nanometers++) {
            x += Eye.x(nanometers);
            y += Eye.y(nanometers);
            z += Eye.z(nanometers);
            top = Math.max(top, Eye.y(nanometers));
        }
        // 106.86 is the sum of the official table
        assertEquals(106.86, x, 1);
        assertEquals(106.86, y, 1);
        assertEquals(106.86, z, 1);
        assertEquals(1, top, 0.02);
    }
}
