package jquanta.maths.exercises.level2;

import jquanta.common.charts.SimpleDrawing;
import jquanta.maths.chance.Probability;

import java.util.Random;

/**
 * Solution: can you find pi by throwing dots on a square?
 *
 * The assignment is in exercises/docs/level-2/4_find_pi.
 */
public class FindPi {

    record Point(double x, double y) {

        /** A random point in a square around the middle. With side 2, it goes from -1 to 1. */
        static Point random(double side, Random random) {
            return new Point(side * (random.nextDouble() - 0.5), side * (random.nextDouble() - 0.5));
        }
    }

    /** Everything that can tell if a point is inside. */
    interface Shape {
        boolean contains(Point point);
    }

    static final Shape CIRCLE = point -> point.x() * point.x() + point.y() * point.y() <= 1;

    static final Shape HEART = point -> {
        double x = point.x();
        double y = point.y();
        return Math.pow(x * x + y * y - 1, 3) <= x * x * y * y * y;
    };

    /** Two shapes with this number of equal sides: one that just fits in the circle, and one that just fits around it. */
    record Polygons(int sides, double inside, double outside) {

        static final Polygons HEXAGONS = new Polygons(6, 3, 2 * Math.sqrt(3));

        /** The rule of Archimedes: from 6 to 12 sides, from 12 to 24, and so on. */
        Polygons doubled() {
            double newOutside = 2 * inside * outside / (inside + outside);
            return new Polygons(2 * sides, Math.sqrt(inside * newOutside), newOutside);
        }

        /** The inside one gets closer twice as fast, so it counts for two. */
        double mix() {
            return (2 * inside + outside) / 3;
        }
    }

    public static void main(String[] args) {
        Random random = new Random();
        for (int dots = 100; dots <= 1_000_000; dots *= 100) {
            System.out.println(dots + " dots: " + area(CIRCLE, 2, dots, random) + ", usual mistake " + usualMistake(dots, random));
        }
        System.out.println("The heart: " + area(HEART, 3, 1_000_000, random));

        Polygons polygons = Polygons.HEXAGONS;
        while (polygons.sides() <= 96) {
            System.out.println(polygons + ", mixed " + polygons.mix());
            polygons = polygons.doubled();
        }

        draw("Circle", CIRCLE, 2, 5000, random).show();
        draw("Heart", HEART, 3, 5000, random).show();
    }

    static double area(Shape shape, double side, int dots, Random random) {
        int inside = 0;
        for (int i = 0; i < dots; i++) {
            if (shape.contains(Point.random(side, random))) {
                inside++;
            }
        }
        return Probability.of(inside, dots).value() * side * side;
    }

    /** How far the answer is from the real pi, on average over 20 times. */
    static double usualMistake(int dots, Random random) {
        double sum = 0;
        for (int i = 0; i < 20; i++) {
            sum += Math.abs(area(CIRCLE, 2, dots, random) - Math.PI);
        }
        return sum / 20;
    }

    static SimpleDrawing draw(String title, Shape shape, double side, int dots, Random random) {
        SimpleDrawing drawing = new SimpleDrawing(title);
        for (int i = 0; i < dots; i++) {
            Point point = Point.random(side, random);
            drawing.addDot(shape.contains(point) ? "Inside" : "Outside", point.x(), point.y());
        }
        return drawing;
    }
}
