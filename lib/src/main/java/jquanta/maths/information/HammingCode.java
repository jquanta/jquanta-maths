package jquanta.maths.information;

/// The code of Richard Hamming, from 1950. It repairs one wrong bit in every block, and it needs only a few extra bits.
///
/// The places in a block have the numbers 1, 2, 3 and so on. The places 1, 2, 4, 8 are for the extra bits. Extra bit 4 looks at
/// all places with a 4 in them, if you write them as a sum of 1, 2, 4 and 8: so at 4, 5, 6 and 7. It makes the number of ones
/// there even. If one bit flips, some of these numbers become odd. Add up their extra places, and you know which bit it was.
///
/// If two bits in a block are wrong, it repairs the wrong one, and then there are three.
///
/// @param extraBits how many extra bits are in a block: 3 for the famous Hamming(7,4), with 4 bits of your message in 7
public record HammingCode(int extraBits) implements ErrorCorrection {

    /// Four bits of the message in every block of seven.
    public static final HammingCode SEVEN_FOUR = new HammingCode(3);

    /// Longer blocks have more than a million bits.
    private static final int MOST = 20;

    /// Makes the code.
    ///
    /// @throws IllegalArgumentException if there are less than 2 or more than 20 extra bits
    public HammingCode {
        if (extraBits < 2 || extraBits > MOST) {
            throw new IllegalArgumentException("Use 2 to " + MOST + " extra bits, not " + extraBits);
        }
    }

    @Override
    public int messageBits() {
        return sentBits() - extraBits;
    }

    @Override
    public int sentBits() {
        return (1 << extraBits) - 1;
    }

    @Override
    public Bits encode(Bits message) {
        Blocks.check(message, messageBits());
        int blocks = message.size() / messageBits();
        boolean[] sent = new boolean[blocks * sentBits()];
        int next = 0;
        for (int block = 0; block < blocks; block++) {
            int start = block * sentBits();
            int odd = 0;
            for (int place = 1; place <= sentBits(); place++) {
                if (!isExtra(place)) {
                    sent[start + place - 1] = message.get(next++);
                    odd ^= sent[start + place - 1] ? place : 0;
                }
            }
            for (int i = 0; i < extraBits; i++) {
                sent[start + (1 << i) - 1] = (odd >> i & 1) == 1;
            }
        }
        return Bits.of(sent);
    }

    @Override
    public Bits decode(Bits received) {
        Blocks.check(received, sentBits());
        int blocks = received.size() / sentBits();
        boolean[] message = new boolean[blocks * messageBits()];
        int next = 0;
        for (int block = 0; block < blocks; block++) {
            int start = block * sentBits();
            int wrong = 0;
            for (int place = 1; place <= sentBits(); place++) {
                wrong ^= received.get(start + place - 1) ? place : 0;
            }
            for (int place = 1; place <= sentBits(); place++) {
                if (!isExtra(place)) {
                    message[next++] = received.get(start + place - 1) != (place == wrong);
                }
            }
        }
        return Bits.of(message);
    }

    /// 1, 2, 4, 8 and so on.
    private static boolean isExtra(int place) {
        return Integer.bitCount(place) == 1;
    }

    /// For example `Hamming(7,4)`.
    @Override
    public String toString() {
        return "Hamming(" + sentBits() + "," + messageBits() + ")";
    }
}
