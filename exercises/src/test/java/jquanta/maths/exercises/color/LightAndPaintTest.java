package jquanta.maths.exercises.color;

import jquanta.maths.color.Cmyk;
import jquanta.maths.exercises.color.LightAndPaint.Ink;
import jquanta.maths.exercises.color.LightAndPaint.Paint;
import jquanta.maths.exercises.color.LightAndPaint.Rgb;
import org.junit.jupiter.api.Test;

import static jquanta.maths.exercises.color.LightAndPaint.*;
import static org.junit.jupiter.api.Assertions.*;

public class LightAndPaintTest {

    private static final Rgb BROWN = RED_PAINT.mix(GREEN_PAINT).in(WHITE);

    @Test
    public void testLight() {
        assertEquals(new Rgb(255, 255, 0), RED.plus(GREEN));
        assertEquals(new Rgb(255, 255, 255), RED.plus(GREEN).plus(BLUE));
        assertEquals(new Rgb(255, 0, 0), new Rgb(200, 0, 0).plus(new Rgb(200, 0, 0)));
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Rgb(300, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Rgb(0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Ink(1.2, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Ink(Double.NaN, 0, 0));
    }

    @Test
    public void testInk() {
        assertEquals(GREEN, CYAN.plus(YELLOW).onPaper());
        assertEquals(RED, MAGENTA.plus(YELLOW).onPaper());
        assertEquals(BLUE, CYAN.plus(MAGENTA).onPaper());
        assertEquals(new Rgb(0, 0, 0), CYAN.plus(MAGENTA).plus(YELLOW).onPaper());
    }

    @Test
    public void testPaintIsBrown() {
        assertEquals(new Rgb(72, 57, 36), BROWN);
        assertEquals(new Rgb(102, 56, 0), ORANGE.times(0.4));
        assertEquals(new Rgb(216, 171, 108), BROWN.times(3));
    }

    @Test
    public void testBlueCar() {
        assertEquals(new Rgb(26, 51, 0), BLUE_PAINT.in(RED.plus(GREEN)));
        assertEquals(new Rgb(26, 51, 204), BLUE_PAINT.in(WHITE));
    }

    /** A paint that you mix with itself doesn't change. */
    @Test
    public void testSamePaint() {
        Paint mixed = RED_PAINT.mix(RED_PAINT);
        assertEquals(RED_PAINT.red(), mixed.red(), 1e-12);
        assertEquals(RED_PAINT.blue(), mixed.blue(), 1e-12);
    }

    @Test
    public void testInkForBrown() {
        Ink ink = inkFor(BROWN);
        assertEquals(BROWN, ink.onPaper());
        assertEquals(0.72, ink.cyan(), 0.005);
        assertEquals(0.78, ink.magenta(), 0.005);
        assertEquals(0.86, ink.yellow(), 0.005);
        assertEquals(2.35, ink.layers(), 0.005);
        assertEquals(0.92, ink.layersWithBlack(), 0.005);
        assertEquals(1, new Ink(1, 1, 1).layersWithBlack());
    }

    /** The library calculates the black ink in the same way. */
    @Test
    public void testSameAsLibrary() {
        Cmyk ink = Cmyk.of(new jquanta.maths.color.Rgb(BROWN.red(), BROWN.green(), BROWN.blue()));
        assertEquals(inkFor(BROWN).black(), ink.black(), 1e-9);
    }

    /** Two paints that both send back a lot of green. */
    @Test
    public void testLightPaintsStayGreen() {
        Paint mix = new Paint(0.9, 0.9, 0.1).mix(new Paint(0.1, 0.9, 0.9));
        assertEquals(new Rgb(77, 230, 77), mix.in(WHITE));
    }
}
