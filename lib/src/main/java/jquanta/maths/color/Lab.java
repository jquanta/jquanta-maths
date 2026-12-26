package jquanta.maths.color;

/// A color as factories write it down. The full name is CIELAB, from 1976, and it's a space that is made for your eyes, like
/// [Oklab], but older. The scale is another one: here, white has a lightness of 100.
///
/// How different two of these colors look is a [DeltaE].
///
/// @param lightness from 0 (black) to 100 (white)
/// @param a         from green (less than 0) to red (more than 0)
/// @param b         from blue (less than 0) to yellow (more than 0)
public record Lab(double lightness, double a, double b) {

    /// The white of a screen, in the numbers X, Y and Z. It's daylight, and its name is D65.
    private static final double WHITE_X = 0.95047;
    private static final double WHITE_Z = 1.08883;

    /// Checks the numbers.
    ///
    /// @throws IllegalArgumentException if the lightness isn't between 0 and 100, or one of the others isn't a normal number
    public Lab {
        if (!(lightness >= 0 && lightness <= 100)) {
            throw new IllegalArgumentException("A lightness is between 0 and 100, not " + lightness);
        }
        Checks.number("a", a);
        Checks.number("b", b);
    }

    /// The place of a color of the screen.
    public static Lab of(Rgb color) {
        LinearRgb light = color.toLinear();
        double x = root((0.4124564 * light.red() + 0.3575761 * light.green() + 0.1804375 * light.blue()) / WHITE_X);
        double y = root(0.2126729 * light.red() + 0.7151522 * light.green() + 0.0721750 * light.blue());
        double z = root((0.0193339 * light.red() + 0.1191920 * light.green() + 0.9503041 * light.blue()) / WHITE_Z);
        return new Lab(Math.clamp(116 * y - 16, 0, 100), 500 * (x - y), 200 * (y - z));
    }

    /// The color for the screen, or the closest one that a screen can show.
    public Rgb toRgb() {
        double middle = (lightness + 16) / 116;
        double x = WHITE_X * unroot(middle + a / 500);
        double y = unroot(middle);
        double z = WHITE_Z * unroot(middle - b / 200);
        return LinearRgb.closest(3.2404542 * x - 1.5371385 * y - 0.4985314 * z,
                -0.9692660 * x + 1.8760108 * y + 0.0415560 * z,
                0.0556434 * x - 0.2040259 * y + 1.0572252 * z).toRgb();
    }

    /// Where the root changes into a straight line, because it would be too steep for very dark colors.
    private static final double DARK = 6.0 / 29;

    private static double root(double light) {
        return light > DARK * DARK * DARK ? Math.cbrt(light) : light / (3 * DARK * DARK) + 4.0 / 29;
    }

    private static double unroot(double root) {
        return root > DARK ? root * root * root : 3 * DARK * DARK * (root - 4.0 / 29);
    }
}
