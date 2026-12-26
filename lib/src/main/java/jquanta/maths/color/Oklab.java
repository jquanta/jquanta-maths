package jquanta.maths.color;

/// A color as a place in a space that is made for your eyes. Colors that look almost the same are close together, and equal
/// distances look about equally large.
///
/// Björn Ottosson made it in 2020. See https://bottosson.github.io/posts/oklab/.
///
/// @param lightness how light it looks, from 0 (black) to 1 (white)
/// @param a         from green (less than 0) to red (more than 0)
/// @param b         from blue (less than 0) to yellow (more than 0)
public record Oklab(double lightness, double a, double b) {

    /// Checks the numbers.
    ///
    /// @throws IllegalArgumentException if the lightness isn't between 0 and 1, or one of the others isn't a normal number
    public Oklab {
        Checks.part("A lightness", lightness);
        Checks.number("a", a);
        Checks.number("b", b);
    }

    /// The place of a color of the screen.
    public static Oklab of(Rgb color) {
        return of(color.toLinear());
    }

    /// The place of this light.
    public static Oklab of(LinearRgb light) {
        double l = Math.cbrt(0.4122214708 * light.red() + 0.5363325363 * light.green() + 0.0514459929 * light.blue());
        double m = Math.cbrt(0.2119034982 * light.red() + 0.6806995451 * light.green() + 0.1073969566 * light.blue());
        double s = Math.cbrt(0.0883024619 * light.red() + 0.2817188376 * light.green() + 0.6299787005 * light.blue());
        return new Oklab(Math.clamp(0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s, 0, 1),
                1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
                0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s);
    }

    /// How different two colors look. Black and white are 1 apart.
    public double distanceTo(Oklab other) {
        return Math.hypot(lightness - other.lightness, Math.hypot(a - other.a, b - other.b));
    }

    /// The color on the straight line between this one and another one.
    ///
    /// @param part how far along the line: 0 gives this color, and 1 the other one
    public Oklab mix(Oklab other, double part) {
        Checks.part("A part", part);
        return new Oklab(lightness + part * (other.lightness - lightness), a + part * (other.a - a), b + part * (other.b - b));
    }

    /// The light for this color. Not every place has one: then you get the closest light that a screen can make.
    public LinearRgb toLinear() {
        double[] light = light();
        return LinearRgb.closest(light[0], light[1], light[2]);
    }

    /// The color for the screen, or the closest one.
    public Rgb toRgb() {
        return toLinear().toRgb();
    }

    /// Can a screen show this color? If not, [#toRgb()] gives another color than you asked for.
    public boolean fitsOnScreen() {
        for (double light : light()) {
            if (light < -0.0005 || light > 1.0005) {
                return false;
            }
        }
        return true;
    }

    private double[] light() {
        double l = cube(lightness + 0.3963377774 * a + 0.2158037573 * b);
        double m = cube(lightness - 0.1055613458 * a - 0.0638541728 * b);
        double s = cube(lightness - 0.0894841775 * a - 1.2914855480 * b);
        return new double[] {
                4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
                -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
                -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
        };
    }

    private static double cube(double x) {
        return x * x * x;
    }
}
