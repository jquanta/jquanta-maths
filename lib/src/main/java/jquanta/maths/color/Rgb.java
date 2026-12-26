package jquanta.maths.color;

/// A color as a screen gets it: how strong red, green and blue are, in steps from 0 to 255.
///
/// The steps are made for your eyes, not for calculating: step 128 gives only 22% of the light of step 255. That's why you
/// can't add these colors. First go to the light itself, with [#toLinear()].
///
/// The rule behind the steps is called sRGB. Almost every screen, photo and website uses it.
///
/// @param red   how strong red is, from 0 to 255
/// @param green how strong green is, from 0 to 255
/// @param blue  how strong blue is, from 0 to 255
public record Rgb(int red, int green, int blue) {

    /// No light at all.
    public static final Rgb BLACK = new Rgb(0, 0, 0);

    /// All the light that a screen has.
    public static final Rgb WHITE = new Rgb(255, 255, 255);

    /// Checks that every number is between 0 and 255.
    ///
    /// @throws IllegalArgumentException if one of them isn't
    public Rgb {
        check("Red", red);
        check("Green", green);
        check("Blue", blue);
    }

    private static void check(String name, int value) {
        if (value < 0 || value > 255) {
            throw new IllegalArgumentException(name + " is between 0 and 255, not " + value);
        }
    }

    /// Reads a color as you write it on a website, such as `#ff9900`.
    ///
    /// @throws IllegalArgumentException if it isn't a # with six digits from 0 to f after it
    public static Rgb of(String hex) {
        if (!hex.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("A color looks like #ff9900, not like " + hex);
        }
        int all = Integer.parseInt(hex.substring(1), 16);
        return new Rgb(all >> 16, all >> 8 & 255, all & 255);
    }

    /// The color as you write it on a website, such as `#ff9900`.
    public String hex() {
        return String.format("#%02x%02x%02x", red, green, blue);
    }

    /// The light that a screen gives for this color.
    public LinearRgb toLinear() {
        return new LinearRgb(light(red), light(green), light(blue));
    }

    /// How bright this color is, compared to white.
    public Luminance luminance() {
        return toLinear().luminance();
    }

    /// The part of the light, from 0 to 1, that belongs to a step from 0 to 255.
    private static double light(int step) {
        double part = step / 255.0;
        return part <= 0.04045 ? part / 12.92 : Math.pow((part + 0.055) / 1.055, 2.4);
    }
}
