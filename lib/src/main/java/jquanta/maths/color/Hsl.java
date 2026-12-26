package jquanta.maths.color;

/// A color as a place on a wheel: which color it is, how strong, and how light.
///
/// It's easy to choose a color with it. But don't trust its lightness: yellow and blue both have 0.5, and yellow looks much
/// lighter. For what your eyes see, use [Oklab].
///
/// @param hue        the place on the wheel in degrees, from 0 to 360: 0 is red, 120 is green and 240 is blue
/// @param saturation how strong the color is, from 0 (gray) to 1
/// @param lightness  from 0 (black) to 1 (white). The strongest colors are in the middle, at 0.5
public record Hsl(double hue, double saturation, double lightness) {

    /// Checks the numbers. A hue of 360 is the same place as 0, so it becomes 0.
    ///
    /// @throws IllegalArgumentException if the hue isn't between 0 and 360, or one of the others isn't between 0 and 1
    public Hsl {
        if (!(hue >= 0 && hue <= 360)) {
            throw new IllegalArgumentException("A hue is between 0 and 360 degrees, not " + hue);
        }
        Checks.part("A saturation", saturation);
        Checks.part("A lightness", lightness);
        hue = hue == 360 ? 0 : hue;
    }

    /// The place of this screen color on the wheel. A gray has no place, so it gets hue 0.
    public static Hsl of(Rgb color) {
        double red = color.red() / 255.0;
        double green = color.green() / 255.0;
        double blue = color.blue() / 255.0;
        double most = Math.max(red, Math.max(green, blue));
        double least = Math.min(red, Math.min(green, blue));
        double between = most - least;
        double lightness = (most + least) / 2;
        if (between == 0) {
            return new Hsl(0, 0, lightness);
        }
        double sixth;
        if (most == red) {
            sixth = (green - blue) / between;
        } else if (most == green) {
            sixth = 2 + (blue - red) / between;
        } else {
            sixth = 4 + (red - green) / between;
        }
        double hue = 60 * (sixth < 0 ? sixth + 6 : sixth);
        return new Hsl(hue, Math.min(1, between / (1 - Math.abs(2 * lightness - 1))), lightness);
    }

    /// The same color for the screen.
    public Rgb toRgb() {
        return new Rgb(step(0), step(8), step(4));
    }

    /// One of the three colors of the screen. Each is the same mountain on the wheel, but at another place.
    private int step(int place) {
        double k = (place + hue / 30) % 12;
        double height = Math.clamp(Math.min(k - 3, 9 - k), -1, 1);
        return (int) Math.round(255 * (lightness - saturation * Math.min(lightness, 1 - lightness) * height));
    }
}
