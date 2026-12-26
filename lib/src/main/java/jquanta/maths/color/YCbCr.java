package jquanta.maths.color;

/// A color as a photo or a video stores it: first the brightness, and then the color apart from it.
///
/// Your eyes see small details in the brightness, but hardly in the color. So a computer can throw away a lot of cb and cr,
/// and you don't notice it. This is the version of JPEG photos.
///
/// @param y  the brightness, from 0 (black) to 255 (white)
/// @param cb how much bluer than gray, from 0 to 255. Gray is 128
/// @param cr how much redder than gray, from 0 to 255. Gray is 128
public record YCbCr(double y, double cb, double cr) {

    /// Checks that every number is between 0 and 255.
    ///
    /// @throws IllegalArgumentException if one of them isn't
    public YCbCr {
        check("The brightness", y);
        check("cb", cb);
        check("cr", cr);
    }

    private static void check(String name, double value) {
        if (!(value >= 0 && value <= 255.5)) {
            throw new IllegalArgumentException(name + " is between 0 and 255, not " + value);
        }
    }

    /// Takes a color of the screen apart.
    public static YCbCr of(Rgb color) {
        double red = color.red();
        double green = color.green();
        double blue = color.blue();
        return new YCbCr(0.299 * red + 0.587 * green + 0.114 * blue,
                128 - 0.168736 * red - 0.331264 * green + 0.5 * blue,
                128 + 0.5 * red - 0.418688 * green - 0.081312 * blue);
    }

    /// The color for the screen, or the closest one that a screen can show.
    public Rgb toRgb() {
        return new Rgb(step(y + 1.402 * (cr - 128)),
                step(y - 0.344136 * (cb - 128) - 0.714136 * (cr - 128)),
                step(y + 1.772 * (cb - 128)));
    }

    private static int step(double value) {
        return Math.clamp(Math.round(value), 0, 255);
    }
}
