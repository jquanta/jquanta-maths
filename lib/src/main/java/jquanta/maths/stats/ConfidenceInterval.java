package jquanta.maths.stats;

import jquanta.common.Probability;
import org.djunits.quantity.def.Quantity;

/// Two values, with the real answer probably between them.
///
/// Take care: 95% doesn't say how likely it is that *this* interval is right. It says that the method is right for 95 out of
/// 100 samples. You don't know if yours is one of the other five.
///
/// @param low the lowest value
/// @param high the highest value
/// @param confidence how often the method is right
/// @param <Q> what you measured, such as `Length`
public record ConfidenceInterval<Q extends Quantity<Q>>(Q low, Q high, Probability confidence) {

    /// Makes the interval.
    ///
    /// @throws IllegalArgumentException if the lowest value is above the highest, or the confidence is 0 or 1
    public ConfidenceInterval {
        checkConfidence(confidence);
        if (!low.le(high)) {
            throw new IllegalArgumentException("The lowest value, " + low + ", is above the highest, " + high);
        }
    }

    /// Is this value in the interval? The ends count as well.
    public boolean contains(Q value) {
        return low.le(value) && value.le(high);
    }

    /// How far the ends are from the middle. In the news, this is the margin of error.
    public Q margin() {
        return high.subtract(low).scaleBy(0.5);
    }

    static void checkConfidence(Probability confidence) {
        if (confidence.value() == 0 || confidence.value() == 1) {
            throw new IllegalArgumentException("Choose a confidence between 0 and 1, such as 0.95. You can never be completely sure");
        }
    }
}
