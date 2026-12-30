package jquanta.maths.exercises.color;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.color.Hsl;
import jquanta.maths.color.LinearRgb;
import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;

/**
 * Solution: how can a map with the colors of the rainbow show borders that don't exist?
 *
 * The assignment is in exercises/docs/color/4_the_map_that_lies.
 */
public class TheMapThatLies {

    /** A color as your eyes see it. Lightness goes from 0 to 1, a from green to red, and b from blue to yellow. */
    record Oklab(double lightness, double a, double b) {

        static Oklab of(Rgb color) {
            LinearRgb light = color.toLinear();
            double l = Math.cbrt(0.4122214708 * light.red() + 0.5363325363 * light.green() + 0.0514459929 * light.blue());
            double m = Math.cbrt(0.2119034982 * light.red() + 0.6806995451 * light.green() + 0.1073969566 * light.blue());
            double s = Math.cbrt(0.0883024619 * light.red() + 0.2817188376 * light.green() + 0.6299787005 * light.blue());
            return new Oklab(0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
                    1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
                    0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s);
        }

        Rgb toRgb() {
            double l = Math.pow(lightness + 0.3963377774 * a + 0.2158037573 * b, 3);
            double m = Math.pow(lightness - 0.1055613458 * a - 0.0638541728 * b, 3);
            double s = Math.pow(lightness - 0.0894841775 * a - 1.2914855480 * b, 3);
            return LinearRgb.closest(4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
                    -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
                    -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s).toRgb();
        }

        /** Pythagoras, but with three numbers. */
        double distanceTo(Oklab other) {
            return Math.sqrt(Math.pow(lightness - other.lightness, 2) + Math.pow(a - other.a, 2) + Math.pow(b - other.b, 2));
        }

        /** A place on the straight line between two colors. */
        Oklab mix(Oklab other, double part) {
            return new Oklab(lightness + part * (other.lightness - lightness), a + part * (other.a - a), b + part * (other.b - b));
        }
    }

    /** Gives every height, from 0 to 1, its own color. */
    interface ColorMap {
        Rgb at(double height);
    }

    static final ColorMap RAINBOW = height -> new Hsl(240 * (1 - height), 1, 0.5).toRgb();

    static final Oklab LOW = Oklab.of(Rgb.of("#0a2a66"));
    static final Oklab HIGH = Oklab.of(Rgb.of("#ffe680"));

    static final ColorMap FAIR = height -> LOW.mix(HIGH, height).toRgb();

    /** From red to green: a bad idea, because one is hardly lighter than the other. */
    static final Oklab RED = Oklab.of(Rgb.of("#d62728"));
    static final Oklab GREEN = Oklab.of(Rgb.of("#2ca02c"));
    static final ColorMap RED_TO_GREEN = height -> RED.mix(GREEN, height).toRgb();

    /** For the temperature: blue is cold, white is the middle, and red is warm. */
    static final ColorMap COLD_TO_WARM = twoSides(Oklab.of(Rgb.of("#1f5fa8")), Oklab.of(Rgb.WHITE), Oklab.of(Rgb.of("#c8452f")));

    static final int STEPS = 24;

    public static void main(String[] args) {
        printPair(new Rgb(0, 200, 0), new Rgb(0, 255, 0));
        printPair(new Rgb(0, 0, 0), new Rgb(0, 0, 55));
        printPair(new Rgb(0, 200, 0), new Rgb(55, 200, 0));
        printPair(new Rgb(0, 0, 200), new Rgb(0, 55, 200));

        System.out.printf("The rainbow: from %.3f to %.3f, so %.1f times as large%n",
                smallestStep(RAINBOW), largestStep(RAINBOW), largestStep(RAINBOW) / smallestStep(RAINBOW));
        System.out.printf("The fair map: from %.3f to %.3f%n", smallestStep(FAIR), largestStep(FAIR));
        for (int step = 0; step < STEPS; step++) {
            System.out.printf("Step %d: rainbow %.3f, fair %.3f%n", step + 1, difference(RAINBOW, step), difference(FAIR, step));
        }
        System.out.printf("Lightness of blue %.2f, cyan %.2f, green %.2f, yellow %.2f and red %.2f%n",
                lightness(RAINBOW, 0), lightness(RAINBOW, 0.25), lightness(RAINBOW, 0.5), lightness(RAINBOW, 0.75), lightness(RAINBOW, 1));

        System.out.printf("Red has a lightness of %.2f and green of %.2f, and halfway is %s%n", RED.lightness(), GREEN.lightness(),
                RED_TO_GREEN.at(0.5).hex());
        System.out.printf("From cold to warm: from %s to %s, with steps from %.3f to %.3f%n",
                COLD_TO_WARM.at(0).hex(), COLD_TO_WARM.at(1).hex(), smallestStep(COLD_TO_WARM), largestStep(COLD_TO_WARM));

        drawHill().show();
        drawSteps().show();
        drawLightness().show();
    }

    /** Two straight lines that meet in the middle. The longest one becomes shorter, so both sides have the same distance. */
    static ColorMap twoSides(Oklab cold, Oklab middle, Oklab warm) {
        double distance = Math.min(middle.distanceTo(cold), middle.distanceTo(warm));
        Oklab coldest = middle.mix(cold, distance / middle.distanceTo(cold));
        Oklab warmest = middle.mix(warm, distance / middle.distanceTo(warm));
        return height -> (height < 0.5 ? middle.mix(coldest, 1 - 2 * height) : middle.mix(warmest, 2 * height - 1)).toRgb();
    }

    private static void printPair(Rgb one, Rgb other) {
        System.out.printf("%s and %s: %.0f steps of the screen, and %.3f for your eyes%n", one.hex(), other.hex(),
                screenDistance(one, other), Oklab.of(one).distanceTo(Oklab.of(other)));
    }

    /** The distance if you forget your eyes, and only look at the numbers of the screen. */
    static double screenDistance(Rgb one, Rgb other) {
        return Math.sqrt(Math.pow(one.red() - other.red(), 2) + Math.pow(one.green() - other.green(), 2)
                + Math.pow(one.blue() - other.blue(), 2));
    }

    /** A smooth hill without any borders. x and y go from -1 to 1, and the height from almost 0 to 1. */
    static double height(double x, double y) {
        return Math.exp(-2.5 * (x * x + y * y));
    }

    /** How different the colors look at both ends of one step. */
    static double difference(ColorMap map, int step) {
        return Oklab.of(map.at(step / (double) STEPS)).distanceTo(Oklab.of(map.at((step + 1) / (double) STEPS)));
    }

    static double largestStep(ColorMap map) {
        double largest = 0;
        for (int step = 0; step < STEPS; step++) {
            largest = Math.max(largest, difference(map, step));
        }
        return largest;
    }

    static double smallestStep(ColorMap map) {
        double smallest = Double.MAX_VALUE;
        for (int step = 0; step < STEPS; step++) {
            smallest = Math.min(smallest, difference(map, step));
        }
        return smallest;
    }

    static double lightness(ColorMap map, double height) {
        return Oklab.of(map.at(height)).lightness();
    }

    /** What is left if you print the map without colors: only how light it is. */
    static ColorMap withoutColor(ColorMap map) {
        return height -> new Oklab(lightness(map, height), 0, 0).toRgb();
    }

    static SimplePicture drawHill() {
        SimplePicture picture = new SimplePicture("Four times the same smooth hill");
        addHill(picture, "The rainbow", RAINBOW);
        addHill(picture, "The fair map", FAIR);
        addHill(picture, "The rainbow, without color", withoutColor(RAINBOW));
        addHill(picture, "The fair map, without color", withoutColor(FAIR));
        return picture;
    }

    private static void addHill(SimplePicture picture, String name, ColorMap map) {
        int size = 280;
        picture.addPixels(name, size, size, (x, y) -> map.at(height(2.0 * x / size - 1, 2.0 * y / size - 1)));
    }

    static SimpleChart drawSteps() {
        SimpleChart chart = new SimpleChart("How large does each step look?");
        chart.setXAxis("Height");
        chart.setYAxis("Difference for your eyes");
        for (int step = 0; step < STEPS; step++) {
            chart.addPoint("The rainbow", (step + 0.5) / STEPS, difference(RAINBOW, step));
            chart.addPoint("The fair map", (step + 0.5) / STEPS, difference(FAIR, step));
        }
        return chart;
    }

    static SimpleChart drawLightness() {
        SimpleChart chart = new SimpleChart("How light is each height?");
        chart.setXAxis("Height");
        chart.setYAxis("Lightness");
        for (int i = 0; i <= 200; i++) {
            chart.addPoint("The rainbow", i / 200.0, lightness(RAINBOW, i / 200.0));
            chart.addPoint("The fair map", i / 200.0, lightness(FAIR, i / 200.0));
        }
        return chart;
    }
}
