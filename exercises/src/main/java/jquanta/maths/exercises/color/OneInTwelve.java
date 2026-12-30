package jquanta.maths.exercises.color;

import jquanta.maths.color.ContrastRatio;
import jquanta.maths.color.LinearRgb;
import jquanta.maths.color.Oklab;
import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Solution: why is this chart clear to you, but unreadable for 1 in 12 men?
 *
 * The assignment is in exercises/docs/color/3_one_in_twelve.
 */
public class OneInTwelve {

    /** One new light, made of parts of the red, the green and the blue light. */
    record Mix(double red, double green, double blue) {

        double of(LinearRgb light) {
            return red * light.red() + green * light.green() + blue * light.blue();
        }
    }

    /** How somebody sees: the new red, green and blue light. Together, these nine numbers are called a matrix. */
    record Eyes(Mix red, Mix green, Mix blue) {

        LinearRgb see(LinearRgb light) {
            return LinearRgb.closest(red.of(light), green.of(light), blue.of(light));
        }

        Rgb see(Rgb color) {
            return see(color.toLinear()).toRgb();
        }
    }

    static final Eyes ALL_CONES = new Eyes(new Mix(1, 0, 0), new Mix(0, 1, 0), new Mix(0, 0, 1));

    /** Without the cones for long waves. This is called protanopia. */
    static final Eyes NO_LONG_CONES = new Eyes(
            new Mix(0.11238, 0.88762, 0),
            new Mix(0.11238, 0.88762, 0),
            new Mix(0.00401, -0.00401, 1));

    /** Without the cones for middle waves. This is called deuteranopia. */
    static final Eyes NO_MIDDLE_CONES = new Eyes(
            new Mix(0.29275, 0.70725, 0),
            new Mix(0.29275, 0.70725, 0),
            new Mix(-0.02234, 0.02234, 1));

    /** The colors of a traffic light, as many charts use them. */
    static final Map<String, Rgb> TRAFFIC_LIGHT = palette(
            "Red", "#d62728", "Orange", "#ff7f0e", "Green", "#2ca02c");

    /** The colors of our own charts, from SimpleChart. */
    static final Map<String, Rgb> OUR_CHARTS = palette(
            "Red", "#c8452f", "Blue", "#1f5fa8", "Green", "#2f8f4e", "Purple", "#8e44ad", "Orange", "#d98200", "Gray", "#404040");

    /** The palette of Masataka Okabe and Kei Ito, who made it for everybody. */
    static final Map<String, Rgb> OKABE_ITO = palette(
            "Black", "#000000", "Orange", "#e69f00", "Sky blue", "#56b4e9", "Bluish green", "#009e73",
            "Yellow", "#f0e442", "Blue", "#0072b2", "Vermilion", "#d55e00", "Reddish purple", "#cc79a7");

    /** Two names from a palette, and how different their colors look. */
    record Pair(String one, String other, double difference) {
    }

    private static Map<String, Rgb> palette(String... namesAndColors) {
        Map<String, Rgb> palette = new LinkedHashMap<>();
        for (int i = 0; i < namesAndColors.length; i += 2) {
            palette.put(namesAndColors[i], Rgb.of(namesAndColors[i + 1]));
        }
        return palette;
    }

    public static void main(String[] args) {
        System.out.println("Red, without middle cones: " + NO_MIDDLE_CONES.see(new Rgb(255, 0, 0)));
        System.out.println("Green, without middle cones: " + NO_MIDDLE_CONES.see(new Rgb(0, 255, 0)));
        System.out.println("The green that looks like red (200, 0, 0): " + twin(new Rgb(200, 0, 0), NO_MIDDLE_CONES));

        for (Map<String, Rgb> palette : List.of(TRAFFIC_LIGHT, OUR_CHARTS, OKABE_ITO)) {
            System.out.println(palette.keySet());
            System.out.println("  All cones:       " + closest(palette, ALL_CONES));
            System.out.println("  No long cones:   " + closest(palette, NO_LONG_CONES));
            System.out.println("  No middle cones: " + closest(palette, NO_MIDDLE_CONES));
        }
        OKABE_ITO.forEach((name, color) ->
                System.out.printf("%s on white: %.1f%n", name, ContrastRatio.of(color, Rgb.WHITE).value()));

        Map<String, Rgb> best = bestOfRandom(5, 20_000, new Random(1));
        System.out.printf("Our best five colors: %s. The worst pair is %.2f apart%n",
                best.values().stream().map(Rgb::hex).toList(), worstPair(best));

        drawTrafficLight().show();
        drawOkabeIto().show();
        drawHiddenDigit(new Random(1)).show();
    }

    /** The green without any red or blue that somebody with these eyes can't tell from this red. */
    static Rgb twin(Rgb red, Eyes eyes) {
        double light = eyes.red().of(red.toLinear()) / eyes.red().green();
        return new LinearRgb(0, light, 0).toRgb();
    }

    /** How different two colors look. In exercise 4, you find out how this works. */
    static double difference(Rgb one, Rgb other) {
        return Oklab.of(one).distanceTo(Oklab.of(other));
    }

    /** The two colors of a palette that look most alike, for these eyes. */
    static Pair closest(Map<String, Rgb> palette, Eyes eyes) {
        List<String> names = new ArrayList<>(palette.keySet());
        Pair closest = null;
        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                double difference = difference(eyes.see(palette.get(names.get(i))), eyes.see(palette.get(names.get(j))));
                if (closest == null || difference < closest.difference()) {
                    closest = new Pair(names.get(i), names.get(j), difference);
                }
            }
        }
        return closest;
    }

    /** The two colors that look most alike, for the eyes that have the most trouble with this palette. */
    static double worstPair(Map<String, Rgb> palette) {
        return Math.min(closest(palette, ALL_CONES).difference(),
                Math.min(closest(palette, NO_LONG_CONES).difference(), closest(palette, NO_MIDDLE_CONES).difference()));
    }

    /** Makes many random palettes, and keeps the one with the best worst pair. */
    static Map<String, Rgb> bestOfRandom(int colors, int tries, Random random) {
        Map<String, Rgb> best = null;
        for (int i = 0; i < tries; i++) {
            Map<String, Rgb> palette = new LinkedHashMap<>();
            for (int color = 1; color <= colors; color++) {
                palette.put("Color " + color, new Rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256)));
            }
            if (best == null || worstPair(palette) > worstPair(best)) {
                best = palette;
            }
        }
        return best;
    }

    static SimplePicture drawTrafficLight() {
        return drawPalette("A traffic light", TRAFFIC_LIGHT);
    }

    static SimplePicture drawOkabeIto() {
        return drawPalette("The palette of Okabe and Ito", OKABE_ITO);
    }

    /** Every color in a column, and the three kinds of eyes in rows. */
    static SimplePicture drawPalette(String title, Map<String, Rgb> palette) {
        SimplePicture picture = new SimplePicture(title);
        List<Rgb> colors = List.copyOf(palette.values());
        int width = 480 / colors.size();
        add(picture, "All cones", colors, width, ALL_CONES);
        add(picture, "No long cones", colors, width, NO_LONG_CONES);
        add(picture, "No middle cones", colors, width, NO_MIDDLE_CONES);
        return picture;
    }

    private static void add(SimplePicture picture, String name, List<Rgb> colors, int width, Eyes eyes) {
        picture.addPixels(name, colors.size() * width, 200, (x, _) -> eyes.see(colors.get(x / width)));
    }

    /** The digit 5, in 5 by 7 dots. */
    static final List<String> FIVE = List.of("#####", "#....", "####.", "....#", "....#", "#...#", ".###.");

    static boolean isInDigit(int column, int row) {
        return row >= 0 && row < 7 && column >= 0 && column < 5 && FIVE.get(row).charAt(column) == '#';
    }

    /** Red or green dots, with a random brightness, so only the color tells you where the digit is. */
    static Rgb[][] hiddenDigit(Random random) {
        Rgb red = new Rgb(200, 0, 0);
        Rgb green = twin(red, NO_MIDDLE_CONES);
        Rgb[][] dots = new Rgb[22][18];
        for (int row = 0; row < 22; row++) {
            for (int column = 0; column < 18; column++) {
                Rgb color = isInDigit((column - 4) / 2 - (column < 4 ? 1 : 0), (row - 4) / 2 - (row < 4 ? 1 : 0)) ? red : green;
                dots[row][column] = color.toLinear().times(0.6 + 0.4 * random.nextDouble()).toRgb();
            }
        }
        return dots;
    }

    static SimplePicture drawHiddenDigit(Random random) {
        Rgb[][] dots = hiddenDigit(random);
        SimplePicture picture = new SimplePicture("Which digit is hidden here?");
        addDots(picture, "All cones", dots, ALL_CONES);
        addDots(picture, "No middle cones", dots, NO_MIDDLE_CONES);
        return picture;
    }

    private static void addDots(SimplePicture picture, String name, Rgb[][] dots, Eyes eyes) {
        int size = 20;
        picture.addPixels(name, dots[0].length * size, dots.length * size, (x, y) -> {
            boolean inside = Math.hypot(x % size - 9.5, y % size - 9.5) < 9;
            return inside ? eyes.see(dots[y / size][x / size]) : Rgb.WHITE;
        });
    }
}
