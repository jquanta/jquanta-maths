package jquanta.maths.exercises.level2;

import jquanta.maths.exercises.level2.FindPi.Point;
import jquanta.maths.exercises.level2.FindPi.Polygons;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class FindPiTest {

    @Test
    public void testInsideTheCircle() {
        assertTrue(FindPi.CIRCLE.contains(new Point(0, 1)));
        assertTrue(FindPi.CIRCLE.contains(new Point(0.7, 0.7)));
        assertFalse(FindPi.CIRCLE.contains(new Point(0.8, 0.8)));
    }

    @Test
    public void testHeart() {
        assertTrue(FindPi.HEART.contains(new Point(0, 0)));
        assertTrue(FindPi.HEART.contains(new Point(0, -0.9)));
        assertFalse(FindPi.HEART.contains(new Point(0, 1.1)));
        assertEquals(3.66, FindPi.area(FindPi.HEART, 3, 1_000_000, new Random(1)), 0.02);
    }

    @Test
    public void testHeartFitsInTheSquare() {
        for (double along = -1.5; along <= 1.5; along += 0.001) {
            assertFalse(FindPi.HEART.contains(new Point(along, 1.5)));
            assertFalse(FindPi.HEART.contains(new Point(1.5, along)));
            assertFalse(FindPi.HEART.contains(new Point(-1.5, along)));
            assertFalse(FindPi.HEART.contains(new Point(along, -1.5)));
        }
    }

    @Test
    public void testPi() {
        assertEquals(Math.PI, FindPi.area(FindPi.CIRCLE, 2, 1_000_000, new Random(1)), 0.01);
    }

    @Test
    public void testHundredTimesMoreDotsIsTenTimesBetter() {
        Random random = new Random(1);
        double improvement = FindPi.usualMistake(1000, random) / FindPi.usualMistake(100_000, random);
        assertTrue(improvement > 5 && improvement < 20, "Was " + improvement);
    }

    @Test
    public void testArchimedes() {
        Polygons polygons = Polygons.HEXAGONS;
        while (polygons.sides() < 96) {
            polygons = polygons.doubled();
            assertTrue(polygons.inside() < Math.PI && Math.PI < polygons.outside());
        }
        assertEquals(96, polygons.sides());
        // The borders that Archimedes found
        assertTrue(223.0 / 71 < polygons.inside() && polygons.outside() < 22.0 / 7);
        assertEquals(Math.PI, polygons.mix(), 2e-7);
    }

    @Test
    public void testHowSureIsThis() {
        // The usual mistake with one dot is about 1.3, and it gets smaller with the root of the number of dots
        double one = 4 * Math.sqrt(Math.PI / 4 * (1 - Math.PI / 4)) * Math.sqrt(2 / Math.PI);
        assertEquals(0.0131, one / Math.sqrt(10_000), 0.0001);
        assertEquals(one / Math.sqrt(10_000), FindPi.usualMistake(10_000, new Random(1)), 0.005);
        // Ten digits, with 100 million dots in every second
        double dots = Math.pow(one / 1e-10, 2);
        assertEquals(54_000, dots / 1e8 / (365.25 * 24 * 3600), 1000);
    }

    @Test
    public void testMixOnThePage() {
        assertEquals(3.1415928, (2 * 3.14103195 + 3.14271460) / 3, 1e-7);
        Polygons polygons = Polygons.HEXAGONS;
        while (polygons.sides() < 96) {
            polygons = polygons.doubled();
        }
        assertEquals(3.14103195, polygons.inside(), 5e-9);
        assertEquals(3.14271460, polygons.outside(), 5e-9);
    }
}
