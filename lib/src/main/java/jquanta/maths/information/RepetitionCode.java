package jquanta.maths.information;

/// Says everything several times. The receiver takes the bit that it hears most often.
///
/// @param times how often every bit is sent: 1, 3, 5 and so on. With an even number, there could be a tie
public record RepetitionCode(int times) implements ErrorCorrection {

    /// Makes the code.
    ///
    /// @throws IllegalArgumentException if the number is even, or less than 1
    public RepetitionCode {
        if (times < 1 || times % 2 == 0) {
            throw new IllegalArgumentException("Repeat it an odd number of times, not " + times);
        }
    }

    @Override
    public int messageBits() {
        return 1;
    }

    @Override
    public int sentBits() {
        return times;
    }

    /// Sends 101 as 111000111, if you repeat it three times.
    @Override
    public Bits encode(Bits message) {
        return Bits.generate(message.size() * times, i -> message.get(i / times));
    }

    @Override
    public Bits decode(Bits received) {
        Blocks.check(received, times);
        return Bits.generate(received.size() / times, i -> received.part(i * times, (i + 1) * times).ones() > times / 2);
    }
}
