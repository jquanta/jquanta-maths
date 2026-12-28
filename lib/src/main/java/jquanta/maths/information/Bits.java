package jquanta.maths.information;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.function.IntPredicate;

/// A row of bits, such as a message on its way to somebody else. It never changes: [#flip] and [#plus] give you a new one.
///
/// ```
/// Bits bits = Bits.ofText("Hi");       // 0100100001101001
/// Bits wrong = bits.flip(15);          // 0100100001101000
/// wrong.toText();                      // "Hh"
/// bits.differences(wrong);             // 1
/// ```
///
/// The first bit has number 0, just like in a list.
public final class Bits {

    /// Eight bits are a byte.
    private static final int BYTE = Byte.SIZE;

    private final boolean[] bits;

    /// Keeps the array itself, so only for an array that nobody else has.
    private Bits(boolean[] bits) {
        this.bits = bits;
    }

    /// The bits that you give, in this order.
    public static Bits of(boolean... bits) {
        return new Bits(bits.clone());
    }

    /// Reads zeros and ones, such as `"1011"`. You may use spaces to keep it readable: `"1011 0001"`.
    ///
    /// @throws IllegalArgumentException if there is anything else in the text
    public static Bits parse(String zerosAndOnes) {
        String text = zerosAndOnes.replace(" ", "");
        return generate(text.length(), i -> switch (text.charAt(i)) {
            case '0' -> false;
            case '1' -> true;
            default -> throw new IllegalArgumentException("Only 0, 1 and spaces, not " + text.charAt(i));
        });
    }

    /// Asks for every place if the bit is a 1.
    ///
    /// @throws IllegalArgumentException if the size is negative
    public static Bits generate(int size, IntPredicate one) {
        if (size < 0) {
            throw new IllegalArgumentException("You can't have " + size + " bits");
        }
        boolean[] bits = new boolean[size];
        for (int i = 0; i < size; i++) {
            bits[i] = one.test(i);
        }
        return new Bits(bits);
    }

    /// All these rows after each other.
    public static Bits join(Collection<Bits> parts) {
        boolean[] all = new boolean[parts.stream().mapToInt(Bits::size).sum()];
        int place = 0;
        for (Bits part : parts) {
            System.arraycopy(part.bits, 0, all, place, part.size());
            place += part.size();
        }
        return new Bits(all);
    }

    /// Eight bits for every byte, the largest one first.
    public static Bits ofBytes(byte[] bytes) {
        return generate(BYTE * bytes.length, i -> (bytes[i / BYTE] >> (BYTE - 1 - i % BYTE) & 1) == 1);
    }

    /// A text, the way your computer stores it: in UTF-8. A letter from A to Z takes 8 bits, and an é or a 🙂 takes more.
    public static Bits ofText(String text) {
        return ofBytes(text.getBytes(StandardCharsets.UTF_8));
    }

    /// How many bits there are.
    public int size() {
        return bits.length;
    }

    /// Is this bit a 1?
    ///
    /// @throws IndexOutOfBoundsException if there is no bit with this number
    public boolean get(int place) {
        return bits[place];
    }

    /// How many of them are a 1.
    public int ones() {
        int ones = 0;
        for (boolean bit : bits) {
            ones += bit ? 1 : 0;
        }
        return ones;
    }

    /// The same row, but with one bit changed: a 0 becomes a 1, or a 1 becomes a 0.
    ///
    /// @throws IndexOutOfBoundsException if there is no bit with this number
    public Bits flip(int place) {
        boolean[] changed = bits.clone();
        changed[place] = !changed[place];
        return new Bits(changed);
    }

    /// These bits, and then the other ones.
    public Bits plus(Bits next) {
        boolean[] both = Arrays.copyOf(bits, size() + next.size());
        System.arraycopy(next.bits, 0, both, size(), next.size());
        return new Bits(both);
    }

    /// A piece of the row, from this place until just before the other one, like `substring`.
    ///
    /// @throws IndexOutOfBoundsException if a part of the piece doesn't exist
    public Bits part(int from, int to) {
        if (from < 0 || to < from || to > size()) {
            throw new IndexOutOfBoundsException("There is no piece from " + from + " to " + to + " in " + size() + " bits");
        }
        return new Bits(Arrays.copyOfRange(bits, from, to));
    }

    /// In how many places the two rows are different. This is called the *Hamming distance*.
    ///
    /// @throws IllegalArgumentException if they don't have the same size
    public int differences(Bits other) {
        if (size() != other.size()) {
            throw new IllegalArgumentException("You can't compare " + size() + " bits with " + other.size());
        }
        int differences = 0;
        for (int i = 0; i < bits.length; i++) {
            differences += bits[i] != other.bits[i] ? 1 : 0;
        }
        return differences;
    }

    /// One byte for every eight bits.
    ///
    /// @throws IllegalStateException if some bits are left over
    public byte[] toBytes() {
        if (size() % BYTE != 0) {
            throw new IllegalStateException(size() + " bits don't fit in whole bytes");
        }
        byte[] bytes = new byte[size() / BYTE];
        for (int i = 0; i < size(); i++) {
            bytes[i / BYTE] |= (byte) (bits[i] ? 1 << (BYTE - 1 - i % BYTE) : 0);
        }
        return bytes;
    }

    /// Back to a text. After a mistake on the way, some bytes may not be a letter anymore. You see a � for those.
    ///
    /// @throws IllegalStateException if some bits are left over
    public String toText() {
        return new String(toBytes(), StandardCharsets.UTF_8);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Bits that && Arrays.equals(bits, that.bits);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(bits);
    }

    /// The zeros and ones, without spaces.
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder(size());
        for (boolean bit : bits) {
            text.append(bit ? '1' : '0');
        }
        return text.toString();
    }
}
