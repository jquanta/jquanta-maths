package jquanta.maths.information;

/// What all codes that work in blocks have in common.
final class Blocks {

    private Blocks() {
    }

    static void check(Bits bits, int size) {
        if (bits.size() % size != 0) {
            throw new IllegalArgumentException(bits.size() + " bits don't fit in blocks of " + size);
        }
    }
}
