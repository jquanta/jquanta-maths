package jquanta.maths.color;

/// How well a text stands out from its background. 1 means that you can't see it at all, and 21 is black on white.
///
/// The formula and the limits come from WCAG 2.2, the rules for websites that everybody can use.
///
/// @param value from 1 to 21
public record ContrastRatio(double value) implements Comparable<ContrastRatio> {

    /// What a normal text needs: 4.5.
    public static final ContrastRatio TEXT = new ContrastRatio(4.5);

    /// What a large text needs: 3. Large is at least 18 points, or 14 points and bold.
    public static final ContrastRatio LARGE_TEXT = new ContrastRatio(3);

    /// Checks that the value is between 1 and 21.
    ///
    /// @throws IllegalArgumentException if it isn't
    public ContrastRatio {
        if (!(value >= 1 && value <= 21.000001)) {
            throw new IllegalArgumentException("A contrast is between 1 and 21, not " + value);
        }
    }

    /// The contrast between the colors of a text and its background. You may swap them.
    public static ContrastRatio of(Rgb text, Rgb background) {
        return text.luminance().contrastWith(background.luminance());
    }

    /// Is it at least as large as this one? For example: `contrast.isAtLeast(ContrastRatio.TEXT)`.
    public boolean isAtLeast(ContrastRatio other) {
        return value >= other.value;
    }

    /// Compares two contrasts, so you can sort them. The largest comes last.
    @Override
    public int compareTo(ContrastRatio other) {
        return Double.compare(value, other.value);
    }
}
