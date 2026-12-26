package jquanta.maths.color;

/// Light from a red, a green and a blue lamp. 0 is off, and 1 is as bright as the screen can be.
///
/// This is the light itself, so you may calculate with it: two lamps of 0.3 together give 0.6. For a color on the screen,
/// go to [Rgb] with [#toRgb()].
///
/// @param red   the part of the red light, from 0 to 1
/// @param green the part of the green light, from 0 to 1
/// @param blue  the part of the blue light, from 0 to 1
public record LinearRgb(double red, double green, double blue) {

    /// Checks that every number is between 0 and 1.
    ///
    /// @throws IllegalArgumentException if one of them isn't
    public LinearRgb {
        Checks.part("Red light", red);
        Checks.part("Green light", green);
        Checks.part("Blue light", blue);
    }

    /// The light that is closest to this, if a screen can't show it: less than 0 becomes 0, and more than 1 becomes 1.
    ///
    /// @throws IllegalArgumentException if one of them is not a number
    public static LinearRgb closest(double red, double green, double blue) {
        return new LinearRgb(Math.clamp(red, 0, 1), Math.clamp(green, 0, 1), Math.clamp(blue, 0, 1));
    }

    /// Both lights together. A lamp never gets brighter than 1.
    public LinearRgb plus(LinearRgb other) {
        return closest(red + other.red, green + other.green, blue + other.blue);
    }

    /// The same light, but brighter or darker. For example, 0.5 gives half of the light. A lamp never gets brighter than 1.
    ///
    /// @throws IllegalArgumentException if factor is less than 0
    public LinearRgb times(double factor) {
        if (!(factor >= 0)) {
            throw new IllegalArgumentException("There is no light below 0, so you can't multiply by " + factor);
        }
        return closest(red * factor, green * factor, blue * factor);
    }

    /// A mix of this light and another one.
    ///
    /// @param part how much of the other one: 0 gives this light, 1 the other one, and 0.5 half of both
    public LinearRgb mix(LinearRgb other, double part) {
        Checks.part("A part", part);
        return times(1 - part).plus(other.times(part));
    }

    /// How bright this light is, compared to white. Green counts most, and blue hardly counts.
    public Luminance luminance() {
        return new Luminance(Math.min(1, 0.2126 * red + 0.7152 * green + 0.0722 * blue));
    }

    /// The color on the screen for this light.
    public Rgb toRgb() {
        return new Rgb(step(red), step(green), step(blue));
    }

    /// The step from 0 to 255 that belongs to this part of the light.
    private static int step(double light) {
        double part = light <= 0.0031308 ? 12.92 * light : 1.055 * Math.pow(light, 1 / 2.4) - 0.055;
        return (int) Math.round(255 * part);
    }
}
