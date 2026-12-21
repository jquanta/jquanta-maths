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
}
