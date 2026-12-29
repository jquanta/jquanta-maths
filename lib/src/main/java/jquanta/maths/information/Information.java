package jquanta.maths.information;

import jquanta.common.Probability;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;

import java.util.Locale;

/// An amount of information, in bits. One bit is the answer to one question with yes or no, if both answers are equally likely.
///
/// Information measures surprise. If something was certain already, hearing it tells you nothing: 0 bits. And every time that
/// it is half as likely, it tells you one bit more.
///
/// ```
/// Information.of(new Probability(0.5));    // 1.0 bits: one toss of a coin
/// Information.ofChoices(6);                // 2.6 bits: one throw of a die
/// Information.ofChoices(26).times(8);      // 37.6 bits: 8 random letters
/// ```
///
/// @param bits the number of bits. It is almost never a whole number
public record Information(double bits) implements Comparable<Information> {

    public static final Information NONE = new Information(0);

    /// Makes the amount.
    ///
    /// @throws IllegalArgumentException if it is negative, infinite or not a number
    public Information {
        if (!(bits >= 0 && bits < Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("An amount of information is 0 bits or more, not " + bits);
        }
        // -0.0 is the same amount as 0.0, so it is also equal to it
        bits = bits + 0.0;
    }

    /// How much it tells you that this happened: the surprise.
    ///
    /// @throws IllegalArgumentException if the chance is 0, because then it can't happen
    public static Information of(Probability chance) {
        if (chance.value() == 0) {
            throw new IllegalArgumentException("Something with a chance of 0 never happens, so it can't surprise you");
        }
        return new Information(-log2(chance.value()));
    }

    /// How much one random choice tells you, if all choices are equally likely.
    ///
    /// @param choices how many there are. This is a `double`, because it is often much too large for a `long`
    /// @throws IllegalArgumentException if there is less than one choice
    public static Information ofChoices(double choices) {
        if (!(choices >= 1)) {
            throw new IllegalArgumentException("You need at least one choice, not " + choices);
        }
        return new Information(log2(choices));
    }

    /// Both together. This is only right if the first one tells you nothing about the second one.
    public Information plus(Information other) {
        return new Information(bits + other.bits);
    }

    /// The same amount, this many times, such as for a number of random letters.
    public Information times(double number) {
        return new Information(bits * number);
    }

    /// Between how many equally likely choices you can choose with this amount: 2 for one bit, 4 for two, 8 for three.
    public double choices() {
        return Math.pow(2, bits);
    }

    /// How long it takes to try all choices, one by one. On average, you find the right one after half of this time.
    ///
    /// @param tries how many choices you try, for example per second
    /// @throws IllegalArgumentException if you never try anything
    public Duration timeToTryAll(Frequency tries) {
        if (!(tries.si() > 0)) {
            throw new IllegalArgumentException("You must try something, so not " + tries);
        }
        return new Duration(choices() / tries.si(), Duration.Unit.s);
    }

    @Override
    public int compareTo(Information other) {
        return Double.compare(bits, other.bits);
    }

    /// With one decimal, for example `37.6 bits`, always with a dot, whatever language the computer uses.
    @Override
    public String toString() {
        return String.format(Locale.ENGLISH, "%.1f bits", bits);
    }

    /// Exact for 2, 4, 8 and so on. Dividing two logarithms sometimes isn't.
    private static double log2(double value) {
        int whole = Math.getExponent(value);
        if (whole < Double.MIN_EXPONENT || whole > Double.MAX_EXPONENT) {
            return Math.log(value) / Math.log(2);
        }
        return whole + Math.log(value / Math.scalb(1.0, whole)) / Math.log(2);
    }
}
