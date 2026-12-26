package jquanta.maths.color;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The two spaces that are made for your eyes, and the difference between two colors. */
public class DifferenceTest {

    /**
     * The 34 pairs that Sharma, Wu and Dalal published in 2005 to test a program for the formula of 2000: two colors, and
     * the difference. See https://hajim.rochester.edu/ece/sites/gsharma/ciede2000/.
     */
    private static final double[] PAIRS = {
            50.0000, 2.6772, -79.7751, 50.0000, 0.0000, -82.7485, 2.0425,
            50.0000, 3.1571, -77.2803, 50.0000, 0.0000, -82.7485, 2.8615,
            50.0000, 2.8361, -74.0200, 50.0000, 0.0000, -82.7485, 3.4412,
            50.0000, -1.3802, -84.2814, 50.0000, 0.0000, -82.7485, 1.0000,
            50.0000, -1.1848, -84.8006, 50.0000, 0.0000, -82.7485, 1.0000,
            50.0000, -0.9009, -85.5211, 50.0000, 0.0000, -82.7485, 1.0000,
            50.0000, 0.0000, 0.0000, 50.0000, -1.0000, 2.0000, 2.3669,
            50.0000, -1.0000, 2.0000, 50.0000, 0.0000, 0.0000, 2.3669,
            50.0000, 2.4900, -0.0010, 50.0000, -2.4900, 0.0009, 7.1792,
            50.0000, 2.4900, -0.0010, 50.0000, -2.4900, 0.0010, 7.1792,
            50.0000, 2.4900, -0.0010, 50.0000, -2.4900, 0.0011, 7.2195,
            50.0000, 2.4900, -0.0010, 50.0000, -2.4900, 0.0012, 7.2195,
            50.0000, -0.0010, 2.4900, 50.0000, 0.0009, -2.4900, 4.8045,
            50.0000, -0.0010, 2.4900, 50.0000, 0.0010, -2.4900, 4.8045,
            50.0000, -0.0010, 2.4900, 50.0000, 0.0011, -2.4900, 4.7461,
            50.0000, 2.5000, 0.0000, 50.0000, 0.0000, -2.5000, 4.3065,
            50.0000, 2.5000, 0.0000, 73.0000, 25.0000, -18.0000, 27.1492,
            50.0000, 2.5000, 0.0000, 61.0000, -5.0000, 29.0000, 22.8977,
            50.0000, 2.5000, 0.0000, 56.0000, -27.0000, -3.0000, 31.9030,
            50.0000, 2.5000, 0.0000, 58.0000, 24.0000, 15.0000, 19.4535,
            50.0000, 2.5000, 0.0000, 50.0000, 3.1736, 0.5854, 1.0000,
            50.0000, 2.5000, 0.0000, 50.0000, 3.2972, 0.0000, 1.0000,
            50.0000, 2.5000, 0.0000, 50.0000, 1.8634, 0.5757, 1.0000,
            50.0000, 2.5000, 0.0000, 50.0000, 3.2592, 0.3350, 1.0000,
            60.2574, -34.0099, 36.2677, 60.4626, -34.1751, 39.4387, 1.2644,
            63.0109, -31.0961, -5.8663, 62.8187, -29.7946, -4.0864, 1.2630,
            61.2901, 3.7196, -5.3901, 61.4292, 2.2480, -4.9620, 1.8731,
            35.0831, -44.1164, 3.7933, 35.0232, -40.0716, 1.5901, 1.8645,
            22.7233, 20.0904, -46.6940, 23.0331, 14.9730, -42.5619, 2.0373,
            36.4612, 47.8580, 18.3852, 36.2715, 50.5065, 21.2231, 1.4146,
            90.8027, -2.0831, 1.4410, 91.1528, -1.6435, 0.0447, 1.4441,
            90.9257, -0.5406, -0.9208, 88.6381, -0.8985, -0.7239, 1.5381,
            6.7747, -0.2908, -2.4247, 5.8714, -0.0985, -2.2286, 0.6377,
            2.0776, 0.0795, -1.1350, 0.9033, -0.0636, -0.5514, 0.9082
    };

    @Test
    public void testCiede2000() {
        for (int i = 0; i < PAIRS.length; i += 7) {
            Lab one = new Lab(PAIRS[i], PAIRS[i + 1], PAIRS[i + 2]);
            Lab other = new Lab(PAIRS[i + 3], PAIRS[i + 4], PAIRS[i + 5]);
            assertEquals(PAIRS[i + 6], DeltaE.ciede2000(one, other).value(), 0.0001, one + " and " + other);
            assertEquals(PAIRS[i + 6], DeltaE.ciede2000(other, one).value(), 0.0001, "It must not matter which is first");
        }
    }

    @Test
    public void testCie76() {
        DeltaE difference = DeltaE.cie76(new Lab(50, 0, 0), new Lab(52, 3, -6));
        assertEquals(new DeltaE(7), difference);
        assertTrue(difference.isWithin(new DeltaE(7)));
        assertFalse(difference.isWithin(new DeltaE(6.9)));
        assertTrue(difference.compareTo(new DeltaE(6.9)) > 0);
        assertThrows(IllegalArgumentException.class, () -> new DeltaE(-1));
        assertThrows(IllegalArgumentException.class, () -> new DeltaE(Double.NaN));
    }

    /** The strongest red and blue of a screen, as other programs give them. */
    @Test
    public void testLab() {
        assertLab(100, 0, 0, Rgb.WHITE);
        assertLab(0, 0, 0, Rgb.BLACK);
        assertLab(53.24, 80.09, 67.20, new Rgb(255, 0, 0));
        assertLab(32.30, 79.19, -107.86, new Rgb(0, 0, 255));
        assertThrows(IllegalArgumentException.class, () -> new Lab(101, 0, 0));
        ScreenColorsTest.manyColors().forEach(color -> assertEquals(color, Lab.of(color).toRgb()));
    }

    private static void assertLab(double lightness, double a, double b, Rgb color) {
        Lab lab = Lab.of(color);
        assertEquals(lightness, lab.lightness(), 0.01);
        assertEquals(a, lab.a(), 0.02);
        assertEquals(b, lab.b(), 0.02);
    }

    @Test
    public void testOklab() {
        assertEquals(1, Oklab.of(Rgb.WHITE).lightness(), 1e-6);
        assertEquals(0, Oklab.of(Rgb.BLACK).lightness());
        assertEquals(1, Oklab.of(Rgb.WHITE).distanceTo(Oklab.of(Rgb.BLACK)), 1e-6);
        Oklab red = Oklab.of(new Rgb(255, 0, 0));
        assertEquals(0.628, red.lightness(), 0.001);
        assertEquals(0.225, red.a(), 0.001);
        assertEquals(0.126, red.b(), 0.001);
        assertThrows(IllegalArgumentException.class, () -> new Oklab(2, 0, 0));
        ScreenColorsTest.manyColors().forEach(color -> {
            assertEquals(color, Oklab.of(color).toRgb());
            assertTrue(Oklab.of(color).fitsOnScreen(), color.hex());
        });
    }

    @Test
    public void testOklabMix() {
        Oklab black = Oklab.of(Rgb.BLACK);
        Oklab white = Oklab.of(Rgb.WHITE);
        assertEquals(new Rgb(99, 99, 99), black.mix(white, 0.5).toRgb(), "Half as light gives an eighth of the light");
        assertEquals(black, black.mix(white, 0));
        assertThrows(IllegalArgumentException.class, () -> black.mix(white, 1.1));
    }

    @Test
    public void testNotEveryColorFitsOnAScreen() {
        assertFalse(new Oklab(0.5, 0, 0.4).fitsOnScreen());
        assertFalse(new Oklab(0.9, -0.4, 0).fitsOnScreen());
    }
}
