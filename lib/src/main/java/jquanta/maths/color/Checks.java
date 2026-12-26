package jquanta.maths.color;

/// The checks that several colors share.
final class Checks {

    private Checks() {
    }

    static void part(String name, double value) {
        if (!(value >= 0 && value <= 1)) {
            throw new IllegalArgumentException(name + " is between 0 and 1, not " + value);
        }
    }

    static void number(String name, double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be a normal number, not " + value);
        }
    }
}
