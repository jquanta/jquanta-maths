package jquanta.maths.exercises.color;

import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Solution: can everybody read this sign?
 *
 * The assignment is in exercises/docs/color/2_can_you_read_this.
 */
public class CanYouReadThis {

    /** Light, so not the steps of a screen: 0 is off, and 1 is as bright as possible. */
    record LinearRgb(double red, double green, double blue) {

        LinearRgb {
            for (double lamp : new double[] {red, green, blue}) {
                if (!(lamp >= 0 && lamp <= 1)) {
                    throw new IllegalArgumentException("Light is between 0 and 1, not " + lamp);
                }
            }
        }

        static LinearRgb of(Rgb color) {
            return new LinearRgb(toLight(color.red()), toLight(color.green()), toLight(color.blue()));
        }

        Rgb toRgb() {
            return new Rgb(toStep(red), toStep(green), toStep(blue));
        }

        LinearRgb mix(LinearRgb other, double part) {
            return new LinearRgb(red + part * (other.red - red), green + part * (other.green - green), blue + part * (other.blue - blue));
        }

        /** How bright it looks, compared to white. Your eyes see green best, and blue worst. */
        double luminance() {
            return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
        }
    }

    /** From 1, which is invisible, to 21, which is black on white. */
    record Contrast(double value) {

        Contrast {
            if (!(value >= 1 && value <= 21.0001)) {
                throw new IllegalArgumentException("A contrast is between 1 and 21, not " + value);
            }
        }

        static Contrast between(Rgb one, Rgb other) {
            double a = LinearRgb.of(one).luminance();
            double b = LinearRgb.of(other).luminance();
            return new Contrast((Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05));
        }

        boolean isEnoughForText() {
            return value >= 4.5;
        }

        boolean isEnoughForLargeText() {
            return value >= 3;
        }
    }

    record Sign(String text, Rgb letters, Rgb background) {

        Contrast contrast() {
            return Contrast.between(letters, background);
        }
    }

    static final List<Sign> SIGNS = List.of(
            new Sign("Exit", Rgb.WHITE, Rgb.of("#00843d")),
            new Sign("Platform 3", Rgb.of("#ffd100"), Rgb.of("#003082")),
            new Sign("Pay now", Rgb.WHITE, Rgb.of("#ff8c00")),
            new Sign("Pay now", Rgb.BLACK, Rgb.of("#ff8c00")),
            new Sign("Closed today", Rgb.of("#999999"), Rgb.WHITE),
            new Sign("No entry", Rgb.of("#0000ff"), Rgb.BLACK));

    public static void main(String[] args) {
        System.out.printf("Step 128 gives %.3f of the light%n", toLight(128));
        System.out.println("Half of the light is step " + toStep(0.5));

        Rgb red = new Rgb(255, 0, 0);
        Rgb green = new Rgb(0, 255, 0);
        System.out.println("Halfway from red to green, with the steps: " + mixSteps(red, green, 0.5));
        System.out.println("Halfway from red to green, with the light: " + mixLight(red, green, 0.5));

        for (Sign sign : SIGNS) {
            System.out.printf("%s, %s on %s: %.2f%n", sign.text(), sign.letters().hex(), sign.background().hex(),
                    sign.contrast().value());
        }

        Rgb gray = lightestGray();
        System.out.printf("The lightest gray that you can read on white: %s, with %.2f%n", gray.hex(),
                Contrast.between(gray, Rgb.WHITE).value());
        System.out.println("White is better than black on " + countWhiteWins() + " of the 256 grays");
        for (Sign sign : SIGNS) {
            System.out.println(sign.text() + ", " + sign.letters().hex() + ": darker letters " + repair(sign, Rgb.BLACK)
                    + ", lighter letters " + repair(sign, Rgb.WHITE));
        }

        drawHalf().show();
        drawGradients().show();
        drawSigns().show();
    }

    /** The part of the light that belongs to a step of the screen. */
    static double toLight(int step) {
        double part = step / 255.0;
        return part <= 0.04045 ? part / 12.92 : Math.pow((part + 0.055) / 1.055, 2.4);
    }

    /** The step of the screen that belongs to a part of the light. */
    static int toStep(double light) {
        double part = light <= 0.0031308 ? 12.92 * light : 1.055 * Math.pow(light, 1 / 2.4) - 0.055;
        return (int) Math.round(255 * part);
    }

    /** The wrong way: it calculates with the steps as if they were light. */
    static Rgb mixSteps(Rgb one, Rgb other, double part) {
        return new Rgb((int) Math.round(one.red() + part * (other.red() - one.red())),
                (int) Math.round(one.green() + part * (other.green() - one.green())),
                (int) Math.round(one.blue() + part * (other.blue() - one.blue())));
    }

    /** The right way: first to light, then mix, and then back. */
    static Rgb mixLight(Rgb one, Rgb other, double part) {
        return LinearRgb.of(one).mix(LinearRgb.of(other), part).toRgb();
    }

    /** The lightest gray that has enough contrast for a normal text on white. */
    static Rgb lightestGray() {
        int step = 255;
        while (!Contrast.between(new Rgb(step, step, step), Rgb.WHITE).isEnoughForText()) {
            step--;
        }
        return new Rgb(step, step, step);
    }

    /** The first letters that you can read, and how many small steps it took. */
    record Repaired(Rgb letters, int steps) {
    }

    /** Mixes the light of the letters with 5% black or white, again and again. It's empty if even black or white is not enough. */
    static Optional<Repaired> repair(Sign sign, Rgb blackOrWhite) {
        LinearRgb light = LinearRgb.of(sign.letters());
        for (int steps = 0; steps <= 200; steps++) {
            if (Contrast.between(light.toRgb(), sign.background()).isEnoughForText()) {
                return Optional.of(new Repaired(light.toRgb(), steps));
            }
            light = light.mix(LinearRgb.of(blackOrWhite), 0.05);
        }
        return Optional.empty();
    }

    /** Black or white: which one can you read best on this background? */
    static Rgb bestLetters(Rgb background) {
        double white = Contrast.between(Rgb.WHITE, background).value();
        double black = Contrast.between(Rgb.BLACK, background).value();
        return white > black ? Rgb.WHITE : Rgb.BLACK;
    }

    /** On how many of the grays, from black to white, are white letters the best? */
    static int countWhiteWins() {
        List<Integer> steps = new ArrayList<>();
        for (int step = 0; step <= 255; step++) {
            if (bestLetters(new Rgb(step, step, step)).equals(Rgb.WHITE)) {
                steps.add(step);
            }
        }
        return steps.size();
    }

    /** Three parts: step 128, a pattern of black and white pixels that gives exactly half of the light, and step 188. */
    static SimplePicture drawHalf() {
        SimplePicture picture = new SimplePicture("Which gray is half of the light?");
        picture.addPixels("Step 128, half black and half white, step 188", 900, 500, (x, y) -> switch (x / 300) {
            case 0 -> new Rgb(128, 128, 128);
            case 1 -> (x + y) % 2 == 0 ? Rgb.BLACK : Rgb.WHITE;
            default -> new Rgb(188, 188, 188);
        });
        return picture;
    }

    static SimplePicture drawGradients() {
        SimplePicture picture = new SimplePicture("From red to green");
        Rgb red = new Rgb(255, 0, 0);
        Rgb green = new Rgb(0, 255, 0);
        picture.addPixels("With the steps: too dark in the middle", 400, 250, (x, _) -> mixSteps(red, green, x / 399.0));
        picture.addPixels("With the light", 400, 250, (x, _) -> mixLight(red, green, x / 399.0));
        return picture;
    }

    static SimplePicture drawSigns() {
        SimplePicture picture = new SimplePicture("Can you read these signs?");
        for (Sign sign : SIGNS) {
            picture.addText(sign.text(), sign.letters(), sign.background());
        }
        return picture;
    }
}
