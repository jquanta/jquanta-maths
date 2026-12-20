package huygens.maths.numbers;

/**
 * An exact number, always written in the simplest way: 2/4 becomes 1/2. It stops with an {@link ArithmeticException} if a
 * number gets too large, so it never gives a wrong answer.
 */
public record Fraction(long top, long bottom) {

    public static final Fraction ZERO = new Fraction(0, 1);
    public static final Fraction ONE = new Fraction(1, 1);

    public Fraction {
        if (bottom == 0) {
            throw new IllegalArgumentException("You can't divide by 0");
        }
        if (top == Long.MIN_VALUE || bottom == Long.MIN_VALUE) {
            // Java has no long that is the opposite of this one
            throw new ArithmeticException("long overflow");
        }
        long divisor = greatestDivisor(top, bottom);
        // A minus always goes to the top
        if (bottom / divisor < 0) {
            divisor = -divisor;
        }
        top = top / divisor;
        bottom = bottom / divisor;
    }

    public Fraction plus(Fraction other) {
        // With the smallest bottom that fits both, the numbers stay as small as possible
        long otherPart = other.bottom / greatestDivisor(bottom, other.bottom);
        long newBottom = Math.multiplyExact(bottom, otherPart);
        long mine = Math.multiplyExact(top, otherPart);
        long theirs = Math.multiplyExact(other.top, newBottom / other.bottom);
        return new Fraction(Math.addExact(mine, theirs), newBottom);
    }

    public Fraction times(Fraction other) {
        return new Fraction(Math.multiplyExact(top, other.top), Math.multiplyExact(bottom, other.bottom));
    }

    /** As a decimal number, which is almost the same. */
    public double value() {
        return (double) top / bottom;
    }

    /** For example 3/4, or only 3 for a whole number. */
    @Override
    public String toString() {
        return bottom == 1 ? "" + top : top + "/" + bottom;
    }

    /** The largest number that divides both, found in the way of Euclid. */
    private static long greatestDivisor(long a, long b) {
        while (b != 0) {
            long rest = a % b;
            a = b;
            b = rest;
        }
        return a;
    }
}
