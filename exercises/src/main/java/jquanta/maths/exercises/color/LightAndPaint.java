package jquanta.maths.exercises.color;

import jquanta.maths.color.SimplePicture;

/**
 * Solution: red and green light make yellow. So why does paint become brown?
 *
 * The assignment is in exercises/docs/color/1_light_and_paint.
 */
public class LightAndPaint {

    /** The light of a red, a green and a blue lamp. Each is between 0 (off) and 255. */
    record Rgb(int red, int green, int blue) {

        Rgb {
            for (int lamp : new int[] {red, green, blue}) {
                if (lamp < 0 || lamp > 255) {
                    throw new IllegalArgumentException("A lamp is between 0 and 255, not " + lamp);
                }
            }
        }

        /** Both lights on the same wall. A lamp can't be brighter than 255. */
        Rgb plus(Rgb other) {
            return new Rgb(Math.min(255, red + other.red), Math.min(255, green + other.green), Math.min(255, blue + other.blue));
        }

        /** The same color, but brighter or darker. */
        Rgb times(double factor) {
            return new Rgb(brightness(red * factor), brightness(green * factor), brightness(blue * factor));
        }

        private static int brightness(double lamp) {
            return (int) Math.min(255, Math.round(lamp));
        }
    }

    /** Ink on white paper: which part of the red, the green and the blue light it takes away. */
    record Ink(double cyan, double magenta, double yellow) {

        Ink {
            for (double ink : new double[] {cyan, magenta, yellow}) {
                if (!(ink >= 0 && ink <= 1)) {
                    throw new IllegalArgumentException("Ink is between 0 and 1, not " + ink);
                }
            }
        }

        /** Both inks on the same paper. More than a full layer isn't possible. */
        Ink plus(Ink other) {
            return new Ink(Math.min(1, cyan + other.cyan), Math.min(1, magenta + other.magenta), Math.min(1, yellow + other.yellow));
        }

        /** The light that is left, if white light falls on it. */
        Rgb onPaper() {
            return new Rgb(left(cyan), left(magenta), left(yellow));
        }

        private static int left(double ink) {
            return (int) Math.round(255 * (1 - ink));
        }

        /** How much black ink can do the work of the three others: as much as there is of each of them. */
        double black() {
            return Math.min(cyan, Math.min(magenta, yellow));
        }

        /** All the ink, in full layers. */
        double layers() {
            return cyan + magenta + yellow;
        }

        /** All the ink, if one layer of black does the work of three layers. */
        double layersWithBlack() {
            return layers() - 2 * black();
        }
    }

    /** Paint: which part of the red, the green and the blue light comes back from it. */
    record Paint(double red, double green, double blue) {

        /** Half of this, and half of the other one. The light meets both, so you multiply. */
        Paint mix(Paint other) {
            return new Paint(Math.sqrt(red * other.red), Math.sqrt(green * other.green), Math.sqrt(blue * other.blue));
        }

        /** How it looks in the light of a lamp. */
        Rgb in(Rgb light) {
            return new Rgb((int) Math.round(red * light.red), (int) Math.round(green * light.green), (int) Math.round(blue * light.blue));
        }
    }

    static final Rgb RED = new Rgb(255, 0, 0);
    static final Rgb GREEN = new Rgb(0, 255, 0);
    static final Rgb BLUE = new Rgb(0, 0, 255);
    static final Rgb WHITE = new Rgb(255, 255, 255);

    static final Ink CYAN = new Ink(1, 0, 0);
    static final Ink MAGENTA = new Ink(0, 1, 0);
    static final Ink YELLOW = new Ink(0, 0, 1);

    static final Paint RED_PAINT = new Paint(0.8, 0.1, 0.1);
    static final Paint GREEN_PAINT = new Paint(0.1, 0.5, 0.2);
    static final Paint BLUE_PAINT = new Paint(0.1, 0.2, 0.8);

    static final Rgb ORANGE = new Rgb(255, 140, 0);

    public static void main(String[] args) {
        System.out.println("Red and green light: " + RED.plus(GREEN));
        System.out.println("All three lights: " + RED.plus(GREEN).plus(BLUE));

        Ink three = CYAN.plus(MAGENTA).plus(YELLOW);
        System.out.println("Cyan and yellow ink: " + CYAN.plus(YELLOW).onPaper());
        System.out.println("All three inks: " + three.onPaper());

        Rgb brown = RED_PAINT.mix(GREEN_PAINT).in(WHITE);
        System.out.println("Red and green paint: " + brown);
        System.out.println("Dark orange: " + ORANGE.times(0.4));
        System.out.println("The paint, three times as bright: " + brown.times(3));

        Ink ink = inkFor(brown);
        System.out.printf("The ink for that brown: %.2f, %.2f and %.2f%n", ink.cyan(), ink.magenta(), ink.yellow());
        System.out.printf("Layers of ink: %.2f. With black: %.2f%n", ink.layers(), ink.layersWithBlack());

        System.out.println("A blue car in yellow light: " + BLUE_PAINT.in(RED.plus(GREEN)));

        drawLight().show();
        drawInk().show();
        drawPaint().show();
    }

    /** The ink that takes away everything that you don't want. */
    static Ink inkFor(Rgb color) {
        return new Ink(1 - color.red() / 255.0, 1 - color.green() / 255.0, 1 - color.blue() / 255.0);
    }

    private static void add(SimplePicture picture, String name, Rgb color) {
        picture.addColor(name, color.red(), color.green(), color.blue());
    }

    static SimplePicture drawLight() {
        SimplePicture picture = new SimplePicture("Light: every lamp adds something");
        add(picture, "Red", RED);
        add(picture, "Green", GREEN);
        add(picture, "Blue", BLUE);
        add(picture, "Red + green", RED.plus(GREEN));
        add(picture, "Green + blue", GREEN.plus(BLUE));
        add(picture, "Blue + red", BLUE.plus(RED));
        return picture;
    }

    static SimplePicture drawInk() {
        SimplePicture picture = new SimplePicture("Ink: every layer takes something away");
        add(picture, "Cyan", CYAN.onPaper());
        add(picture, "Magenta", MAGENTA.onPaper());
        add(picture, "Yellow", YELLOW.onPaper());
        add(picture, "Cyan + yellow", CYAN.plus(YELLOW).onPaper());
        add(picture, "Magenta + yellow", MAGENTA.plus(YELLOW).onPaper());
        add(picture, "Cyan + magenta", CYAN.plus(MAGENTA).onPaper());
        return picture;
    }

    static SimplePicture drawPaint() {
        SimplePicture picture = new SimplePicture("Paint: red and green make brown");
        add(picture, "Red paint", RED_PAINT.in(WHITE));
        add(picture, "Green paint", GREEN_PAINT.in(WHITE));
        add(picture, "Mixed", RED_PAINT.mix(GREEN_PAINT).in(WHITE));
        add(picture, "Orange", ORANGE);
        add(picture, "The same orange, but darker", ORANGE.times(0.4));
        add(picture, "The mix, but brighter", RED_PAINT.mix(GREEN_PAINT).in(WHITE).times(3));
        return picture;
    }
}
