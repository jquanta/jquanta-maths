package jquanta.maths.color;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The colors of a screen, its light, and how well you can read a text. */
public class ScreenColorsTest {

    /** Every color with steps of 17, so 4096 colors from black to white. */
    static java.util.stream.Stream<Rgb> manyColors() {
        return java.util.stream.IntStream.range(0, 4096)
                .mapToObj(i -> new Rgb(17 * (i >> 8), 17 * (i >> 4 & 15), 17 * (i & 15)));
    }

    @Test
    public void testColorsThatDoNotExist() {
        assertThrows(IllegalArgumentException.class, () -> new Rgb(256, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Rgb(0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new LinearRgb(0, 0, 1.01));
        assertThrows(IllegalArgumentException.class, () -> new LinearRgb(Double.NaN, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> LinearRgb.closest(Double.NaN, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new LinearRgb(1, 1, 1).times(-1));
        assertThrows(IllegalArgumentException.class, () -> new Luminance(-0.1));
        assertThrows(IllegalArgumentException.class, () -> new ContrastRatio(0.9));
        assertThrows(IllegalArgumentException.class, () -> new ContrastRatio(22));
    }

    @Test
    public void testHex() {
        assertEquals(new Rgb(255, 153, 0), Rgb.of("#ff9900"));
        assertEquals("#ff9900", new Rgb(255, 153, 0).hex());
        assertEquals("#00000a", new Rgb(0, 0, 10).hex());
        assertThrows(IllegalArgumentException.class, () -> Rgb.of("ff9900"));
        assertThrows(IllegalArgumentException.class, () -> Rgb.of("#f90"));
    }

    @Test
    public void testStepsAreNotLight() {
        assertEquals(0.2159, new Rgb(128, 0, 0).toLinear().red(), 0.0001);
        assertEquals(new Rgb(188, 188, 188), new LinearRgb(0.5, 0.5, 0.5).toRgb());
        assertEquals(new LinearRgb(1, 1, 1), Rgb.WHITE.toLinear());
        assertEquals(new LinearRgb(0, 0, 0), Rgb.BLACK.toLinear());
    }

    @Test
    public void testToLightAndBack() {
        for (int step = 0; step <= 255; step++) {
            Rgb color = new Rgb(step, 255 - step, step / 2);
            assertEquals(color, color.toLinear().toRgb());
        }
    }

    @Test
    public void testCalculateWithLight() {
        LinearRgb red = new LinearRgb(1, 0, 0);
        LinearRgb green = new LinearRgb(0, 1, 0);
        assertEquals(new Rgb(255, 255, 0), red.plus(green).toRgb());
        assertEquals(new LinearRgb(0.5, 0.5, 0), red.mix(green, 0.5));
        assertEquals(new LinearRgb(1, 0, 0), red.plus(red), "A lamp can't be brighter than 1");
        assertEquals(new LinearRgb(0.25, 0, 0), red.times(0.25));
        assertThrows(IllegalArgumentException.class, () -> red.mix(green, 1.5));
    }

    @Test
    public void testLuminance() {
        assertEquals(1, Rgb.WHITE.luminance().value(), 1e-9);
        assertEquals(0, Rgb.BLACK.luminance().value());
        assertEquals(0.7152, new Rgb(0, 255, 0).luminance().value(), 1e-9);
        assertEquals(0.0722, new Rgb(0, 0, 255).luminance().value(), 1e-9);
    }

    /** 4.54 and 4.48 are the values that WebAIM gives for these two grays. */
    @Test
    public void testContrast() {
        assertEquals(21, ContrastRatio.of(Rgb.BLACK, Rgb.WHITE).value(), 1e-6);
        assertEquals(1, ContrastRatio.of(Rgb.WHITE, Rgb.WHITE).value());
        ContrastRatio good = ContrastRatio.of(Rgb.of("#767676"), Rgb.WHITE);
        ContrastRatio bad = ContrastRatio.of(Rgb.WHITE, Rgb.of("#777777"));
        assertEquals(4.54, good.value(), 0.005);
        assertEquals(4.48, bad.value(), 0.005);
        assertTrue(good.isAtLeast(ContrastRatio.TEXT));
        assertFalse(bad.isAtLeast(ContrastRatio.TEXT));
        assertTrue(bad.isAtLeast(ContrastRatio.LARGE_TEXT));
        assertTrue(good.compareTo(bad) > 0);
    }

    @Test
    public void testHsl() {
        Hsl orange = Hsl.of(Rgb.of("#ff9900"));
        assertEquals(36, orange.hue(), 1e-9);
        assertEquals(1, orange.saturation(), 1e-9);
        assertEquals(0.5, orange.lightness(), 1e-9);
        assertEquals(new Rgb(255, 0, 0), new Hsl(0, 1, 0.5).toRgb());
        assertEquals(new Rgb(255, 255, 0), new Hsl(60, 1, 0.5).toRgb());
        assertEquals(new Rgb(0, 255, 0), new Hsl(120, 1, 0.5).toRgb());
        assertEquals(new Rgb(0, 0, 255), new Hsl(240, 1, 0.5).toRgb());
        assertEquals(new Hsl(0, 1, 0.5), new Hsl(360, 1, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new Hsl(361, 1, 0.5));
        manyColors().forEach(color -> assertEquals(color, Hsl.of(color).toRgb()));
    }

    @Test
    public void testCmyk() {
        assertEquals(new Cmyk(0, 0, 0, 1), Cmyk.of(Rgb.BLACK));
        assertEquals(new Cmyk(0, 0, 0, 0), Cmyk.of(Rgb.WHITE));
        assertEquals(new Cmyk(1, 0, 1, 0), Cmyk.of(new Rgb(0, 255, 0)));
        assertEquals(new Rgb(255, 0, 0), new Cmyk(0, 1, 1, 0).toRgb());
        assertEquals(2, new Cmyk(0, 1, 1, 0).ink());
        assertThrows(IllegalArgumentException.class, () -> new Cmyk(0, 0, 0, 1.2));
        manyColors().forEach(color -> assertEquals(color, Cmyk.of(color).toRgb()));
    }

    /** The colors of a photo, with the numbers of the JPEG rule. */
    @Test
    public void testYCbCr() {
        YCbCr red = YCbCr.of(new Rgb(255, 0, 0));
        assertEquals(76.245, red.y(), 1e-6);
        assertEquals(84.972, red.cb(), 0.001);
        assertEquals(255.5, red.cr(), 1e-6);
        YCbCr gray = YCbCr.of(new Rgb(90, 90, 90));
        assertEquals(90, gray.y(), 1e-9);
        assertEquals(128, gray.cb(), 1e-9);
        assertEquals(128, gray.cr(), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new YCbCr(-1, 128, 128));
        manyColors().forEach(color -> assertEquals(color, YCbCr.of(color).toRgb()));
    }
}
