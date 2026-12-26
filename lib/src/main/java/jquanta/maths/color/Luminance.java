package jquanta.maths.color;

/// How bright something is, compared to white. Black is 0, and white is 1.
///
/// It counts the light, so not what you think you see: a gray that looks halfway between black and white has a luminance of
/// about 0.2.
///
/// @param value from 0 to 1
public record Luminance(double value) {

    /// Checks that the value is between 0 and 1.
    ///
    /// @throws IllegalArgumentException if it isn't
    public Luminance {
        Checks.part("A luminance", value);
    }

    /// The contrast between this and something else. It doesn't matter which of the two is the brightest.
    public ContrastRatio contrastWith(Luminance other) {
        double brightest = Math.max(value, other.value);
        double darkest = Math.min(value, other.value);
        return new ContrastRatio((brightest + 0.05) / (darkest + 0.05));
    }
}
