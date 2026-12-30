package jquanta.maths.exercises.level1;

import jquanta.maths.exercises.level1.DrawAStar.Turtle;
import org.djunits.quantity.Angle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DrawAStarTest {

    private static final double DELTA = 1e-9;

    @Test
    public void testLeftIsLeft() {
        Turtle turtle = DrawAStar.START.turnLeft(DrawAStar.degrees(90)).forward(2);
        assertEquals(0, turtle.x(), DELTA);
        assertEquals(2, turtle.y(), DELTA);
    }

    @Test
    public void testTurnOfAStar() {
        assertEquals(144, DrawAStar.turn(5, 2).getInUnit(Angle.Unit.deg), DELTA);
        assertEquals(90, DrawAStar.turn(4, 1).getInUnit(Angle.Unit.deg), DELTA);
    }

    @Test
    public void testEveryStarEndsWhereItStarted() {
        for (int points = 5; points <= 12; points++) {
            for (int rounds = 2; rounds < points / 2.0; rounds++) {
                Turtle turtle = DrawAStar.START;
                int steps = 0;
                do {
                    turtle = turtle.forward(1).turnLeft(DrawAStar.turn(points, rounds));
                    steps++;
                } while (Math.hypot(turtle.x(), turtle.y()) > DELTA);
                assertEquals(DrawAStar.realPoints(points, rounds), steps, points + " points, " + rounds + " rounds");
            }
        }
    }

    @Test
    public void testDifferentStars() {
        assertEquals(1, DrawAStar.differentStars(5));
        assertEquals(0, DrawAStar.differentStars(6));
        assertEquals(2, DrawAStar.differentStars(7));
        assertEquals(4, DrawAStar.differentStars(11));
        assertEquals(1, DrawAStar.differentStars(12));
    }

    @Test
    public void testOneDegreeTooMuch() {
        assertEquals(0, DrawAStar.distanceFromStart(5, DrawAStar.degrees(144)), DELTA);
        assertEquals(0.046, DrawAStar.distanceFromStart(5, DrawAStar.degrees(145)), 0.0005);
        // 145/360 is 29/72, so it is a star with 72 points
        assertEquals(145, DrawAStar.turn(72, 29).getInUnit(Angle.Unit.deg), DELTA);
        assertEquals(72, DrawAStar.realPoints(72, 29));
        for (int lines = 1; lines < 72; lines++) {
            assertTrue(DrawAStar.distanceFromStart(lines, DrawAStar.degrees(145)) > 0.01);
        }
        assertEquals(0, DrawAStar.distanceFromStart(72, DrawAStar.degrees(145)), DELTA);
    }

    @Test
    public void testJavaUsesRadians() {
        assertEquals(0.894, Math.sin(90), 0.0005);
    }
}
