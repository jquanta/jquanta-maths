package jquanta.maths.exercises.level1;

import jquanta.common.Fraction;
import jquanta.common.charts.SimpleDrawing;
import org.djunits.quantity.Angle;

/**
 * Solution: draw a star, without lifting your pen.
 *
 * The assignment is in exercises/docs/level-1/5_draw_a_star.
 */
public class DrawAStar {

    /** A turtle that walks over the paper, with a pen. It looks in the direction of its heading. */
    record Turtle(double x, double y, Angle heading) {

        Turtle forward(double distance) {
            double newX = x + distance * Math.cos(heading.si);
            double newY = y + distance * Math.sin(heading.si);
            return new Turtle(newX, newY, heading);
        }

        Turtle turnLeft(Angle angle) {
            return new Turtle(x, y, heading.add(angle));
        }
    }

    static final Turtle START = new Turtle(0, 0, Angle.ZERO);

    public static void main(String[] args) {
        System.out.println("Math.sin(90) = " + Math.sin(90));
        System.out.println("Sine of 90 degrees = " + Math.sin(degrees(90).si) + ", because it is " + degrees(90).si);

        System.out.println("Turn for a star with 5 points: " + turn(5, 2).getInUnit(Angle.Unit.deg));
        for (int points = 5; points <= 12; points++) {
            System.out.println(points + " points: " + differentStars(points) + " different stars");
        }
        System.out.println("6 points, 2 rounds, is really a shape with " + realPoints(6, 2) + " points");

        for (int lines : new int[] {5, 72}) {
            System.out.printf("1 degree too much, after %d lines: %.3f m from the start%n",
                    lines, distanceFromStart(lines, degrees(145)));
        }

        star(5, 2).show();
        star(7, 3).show();
        spiral(100, degrees(91)).show();
        star(72, 29).show();
    }

    static Angle degrees(double value) {
        return new Angle(value, Angle.Unit.deg);
    }

    /** At the end, the turtle has turned around completely, once or more often. Every point gets an equal part of that. */
    static Angle turn(int points, int rounds) {
        return degrees(360.0 * rounds / points);
    }

    static SimpleDrawing star(int points, int rounds) {
        String title = points + " points, " + rounds + " rounds";
        SimpleDrawing drawing = new SimpleDrawing(title);
        Turtle turtle = START;
        drawing.addPoint("Star", turtle.x(), turtle.y());
        for (int i = 0; i < points; i++) {
            turtle = turtle.forward(1).turnLeft(turn(points, rounds));
            drawing.addPoint("Star", turtle.x(), turtle.y());
        }
        return drawing;
    }

    /** 2 rounds for 6 points is the same as 1 round for 3 points: a triangle. */
    static long realPoints(int points, int rounds) {
        return new Fraction(rounds, points).denominator();
    }

    /** With half of the points or more, the turtle makes the same stars again, but in the other direction. */
    static int differentStars(int points) {
        int stars = 0;
        for (int rounds = 2; rounds < points / 2.0; rounds++) {
            if (realPoints(points, rounds) == points) {
                stars++;
            }
        }
        return stars;
    }

    static SimpleDrawing spiral(int lines, Angle turn) {
        SimpleDrawing drawing = new SimpleDrawing("Spiral");
        Turtle turtle = START;
        for (int i = 0; i < lines; i++) {
            drawing.addPoint("Spiral", turtle.x(), turtle.y());
            turtle = turtle.forward(i).turnLeft(turn);
        }
        return drawing;
    }

    /** Extra challenge: how far is the turtle from the start, after some lines of 1 meter? */
    static double distanceFromStart(int lines, Angle turn) {
        Turtle turtle = START;
        for (int i = 0; i < lines; i++) {
            turtle = turtle.forward(1).turnLeft(turn);
        }
        return Math.hypot(turtle.x(), turtle.y());
    }
}
