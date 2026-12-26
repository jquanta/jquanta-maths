package jquanta.maths.color;

/// How strongly an average eye reacts to every color of the rainbow, in the three numbers X, Y and Z of 1931.
///
/// These are the simple formulas by Wyman, Sloan and Shirley (2013), which come close to the official table. See
/// https://jcgt.org/published/0002/02/01/.
final class Eye {

    private Eye() {
    }

    static double x(double nanometers) {
        return bump(nanometers, 0.362, 442.0, 0.0624, 0.0374) + bump(nanometers, 1.056, 599.8, 0.0264, 0.0323)
                + bump(nanometers, -0.065, 501.1, 0.0490, 0.0382);
    }

    static double y(double nanometers) {
        return bump(nanometers, 0.821, 568.8, 0.0213, 0.0247) + bump(nanometers, 0.286, 530.9, 0.0613, 0.0322);
    }

    static double z(double nanometers) {
        return bump(nanometers, 1.217, 437.0, 0.0845, 0.0278) + bump(nanometers, 0.681, 459.0, 0.0385, 0.0725);
    }

    /// A smooth hill, which is steeper on one side.
    private static double bump(double nanometers, double height, double top, double left, double right) {
        double t = (nanometers - top) * (nanometers < top ? left : right);
        return height * Math.exp(-0.5 * t * t);
    }
}
