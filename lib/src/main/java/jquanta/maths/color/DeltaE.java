package jquanta.maths.color;

/// How different two colors look. 0 means exactly the same. Around 1, most people hardly see it.
///
/// There is more than one formula, and they don't always agree. So always tell which one you used.
///
/// @param value 0 or more
public record DeltaE(double value) implements Comparable<DeltaE> {

    /// Checks that the value is 0 or more.
    ///
    /// @throws IllegalArgumentException if it isn't
    public DeltaE {
        if (!(value >= 0 && value < Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("A difference is 0 or more, not " + value);
        }
    }

    /// The first formula, from 1976: the distance in a straight line. It's simple, but it's too strict for strong colors.
    public static DeltaE cie76(Lab one, Lab other) {
        double lightness = one.lightness() - other.lightness();
        double a = one.a() - other.a();
        double b = one.b() - other.b();
        return new DeltaE(Math.sqrt(lightness * lightness + a * a + b * b));
    }

    /// The formula from 2000, which is closer to what people see. It has corrections for strong colors, for the color itself
    /// and for blue.
    public static DeltaE ciede2000(Lab one, Lab other) {
        double strength = (Math.hypot(one.a(), one.b()) + Math.hypot(other.a(), other.b())) / 2;
        // Colors that are almost gray get more red or green
        double stretch = 1.5 - 0.5 * Math.sqrt(power7(strength));
        double a1 = stretch * one.a();
        double a2 = stretch * other.a();
        double strong1 = Math.hypot(a1, one.b());
        double strong2 = Math.hypot(a2, other.b());
        boolean gray = strong1 * strong2 == 0;
        double hue1 = degrees(a1, one.b());
        double hue2 = degrees(a2, other.b());

        // The shortest way around the wheel
        double turn = gray ? 0 : hue2 - hue1;
        if (turn > 180) {
            turn -= 360;
        } else if (turn < -180) {
            turn += 360;
        }
        double middleHue = gray ? hue1 + hue2 : (hue1 + hue2) / 2;
        if (!gray && Math.abs(hue1 - hue2) > 180) {
            middleHue += middleHue < 180 ? 180 : -180;
        }

        double lightness = other.lightness() - one.lightness();
        double strong = strong2 - strong1;
        double hue = 2 * Math.sqrt(strong1 * strong2) * sin(turn / 2);
        double middleStrong = (strong1 + strong2) / 2;

        // How much each of the three counts
        double fromMiddle = Math.pow((one.lightness() + other.lightness()) / 2 - 50, 2);
        double t = 1 - 0.17 * cos(middleHue - 30) + 0.24 * cos(2 * middleHue) + 0.32 * cos(3 * middleHue + 6)
                - 0.20 * cos(4 * middleHue - 63);
        double l = lightness / (1 + 0.015 * fromMiddle / Math.sqrt(20 + fromMiddle));
        double c = strong / (1 + 0.045 * middleStrong);
        double h = hue / (1 + 0.015 * middleStrong * t);
        double blue = -2 * Math.sqrt(power7(middleStrong)) * sin(60 * Math.exp(-Math.pow((middleHue - 275) / 25, 2)));
        return new DeltaE(Math.sqrt(Math.max(0, l * l + c * c + h * h + blue * c * h)));
    }

    /// Is the difference small enough? For example: `difference.isWithin(new DeltaE(2))`.
    public boolean isWithin(DeltaE tolerance) {
        return value <= tolerance.value;
    }

    /// Compares two differences, so you can sort them. The largest comes last.
    @Override
    public int compareTo(DeltaE other) {
        return Double.compare(value, other.value);
    }

    /// Almost 0 for a gray, and almost 1 for a strong color.
    private static double power7(double strength) {
        double power = Math.pow(strength, 7);
        return power / (power + Math.pow(25, 7));
    }

    private static double degrees(double a, double b) {
        double degrees = Math.toDegrees(Math.atan2(b, a));
        return degrees < 0 ? degrees + 360 : degrees;
    }

    private static double sin(double degrees) {
        return Math.sin(Math.toRadians(degrees));
    }

    private static double cos(double degrees) {
        return Math.cos(Math.toRadians(degrees));
    }
}
