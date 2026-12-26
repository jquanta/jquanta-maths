package jquanta.maths.color;

/// The color of a lamp, as the box tells you: 2700 K is yellowish, and 6500 K is like daylight.
///
/// It's the temperature of something that glows with that color, such as the wire in an old light bulb. A hot thing gives
/// more blue light than a cooler one. So the "warm" lamps have the *low* temperatures!
///
/// An LED isn't that hot. Its box only says that it looks like something that is.
///
/// @param value the temperature in kelvin, so counted from the coldest that is possible
public record Kelvin(double value) {

    /// The speed of light, in meters per second.
    private static final double LIGHT = 299_792_458;

    /// Planck's constant, in joule seconds.
    private static final double PLANCK = 6.62607015e-34;

    /// Boltzmann's constant, in joules per kelvin.
    private static final double BOLTZMANN = 1.380649e-23;

    /// Checks that it is above the absolute zero.
    ///
    /// @throws IllegalArgumentException if the value isn't more than 0
    public Kelvin {
        if (!(value > 0 && value < Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("A lamp is hotter than 0 K, so not " + value);
        }
    }

    /// How much light it gives at one color of the rainbow, compared to other colors and temperatures. This is Planck's law,
    /// in watts per steradian per cubic meter.
    ///
    /// @param nanometers the wavelength: about 450 is blue, 550 is green and 650 is red
    public double brightnessAt(double nanometers) {
        if (!(nanometers > 0)) {
            throw new IllegalArgumentException("A wavelength is more than 0, not " + nanometers);
        }
        double meters = nanometers * 1e-9;
        return 2 * PLANCK * LIGHT * LIGHT / Math.pow(meters, 5)
                / Math.expm1(PLANCK * LIGHT / (meters * BOLTZMANN * value));
    }

    /// The same temperature in mireds: a million divided by the kelvins. Equal steps in mireds look about equally large, and
    /// equal steps in kelvins don't.
    public double mireds() {
        return 1_000_000 / value;
    }

    /// The color of the glow, as bright as the screen can show it. Below about 1900 K, a screen can't show it exactly.
    public LinearRgb toLinear() {
        double x = 0;
        double y = 0;
        double z = 0;
        for (int nanometers = 380; nanometers <= 780; nanometers += 5) {
            double brightness = brightnessAt(nanometers);
            x += brightness * Eye.x(nanometers);
            y += brightness * Eye.y(nanometers);
            z += brightness * Eye.z(nanometers);
        }
        double red = Math.max(0, 3.2404542 * x - 1.5371385 * y - 0.4985314 * z);
        double green = Math.max(0, -0.9692660 * x + 1.8760108 * y + 0.0415560 * z);
        double blue = Math.max(0, 0.0556434 * x - 0.2040259 * y + 1.0572252 * z);
        double most = Math.max(red, Math.max(green, blue));
        return new LinearRgb(red / most, green / most, blue / most);
    }

    /// The color of the glow on the screen, as bright as possible.
    public Rgb toRgb() {
        return toLinear().toRgb();
    }
}
