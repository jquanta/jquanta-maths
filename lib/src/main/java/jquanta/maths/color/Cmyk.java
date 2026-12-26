package jquanta.maths.color;

/// A color as a printer makes it: how much cyan, magenta, yellow and black ink goes on white paper.
///
/// Ink takes light away. Cyan takes away red, magenta takes away green, and yellow takes away blue. Black takes away
/// everything.
///
/// This is the simplest rule, for perfect inks. Real inks are different for every printer and every paper, so a print shop
/// measures them, and writes that down in a color profile.
///
/// @param cyan    the part of the paper with cyan, from 0 to 1
/// @param magenta the part of the paper with magenta, from 0 to 1
/// @param yellow  the part of the paper with yellow, from 0 to 1
/// @param black   the part of the paper with black, from 0 to 1
public record Cmyk(double cyan, double magenta, double yellow, double black) {

    /// Checks that every number is between 0 and 1.
    ///
    /// @throws IllegalArgumentException if one of them isn't
    public Cmyk {
        Checks.part("Cyan", cyan);
        Checks.part("Magenta", magenta);
        Checks.part("Yellow", yellow);
        Checks.part("Black", black);
    }

    /// The ink for a color of the screen, with as much black as possible. That saves the expensive colors.
    public static Cmyk of(Rgb color) {
        double most = Math.max(color.red(), Math.max(color.green(), color.blue()));
        if (most == 0) {
            return new Cmyk(0, 0, 0, 1);
        }
        return new Cmyk(1 - color.red() / most, 1 - color.green() / most, 1 - color.blue() / most, 1 - most / 255);
    }

    /// The color on the paper, as a screen shows it.
    public Rgb toRgb() {
        return new Rgb(step(cyan), step(magenta), step(yellow));
    }

    private int step(double ink) {
        return (int) Math.round(255 * (1 - ink) * (1 - black));
    }

    /// All the ink together, compared to one full layer. So 2 means two full layers.
    public double ink() {
        return cyan + magenta + yellow + black;
    }
}
