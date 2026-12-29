package jquanta.maths.information;

/// A way to send more bits than the message has, so that the receiver can repair mistakes. The message goes in blocks: every
/// [#messageBits] bits become [#sentBits] bits.
///
/// No code can repair everything. If there are too many mistakes in one block, the result is wrong, and nobody tells you.
public interface ErrorCorrection {

    /// How many bits of the message are in one block.
    int messageBits();

    /// How many bits you send for one block.
    int sentBits();

    /// Adds the extra bits.
    ///
    /// @throws IllegalArgumentException if the last block is not full
    Bits encode(Bits message);

    /// Repairs what it can, and gives back the message without the extra bits.
    ///
    /// @throws IllegalArgumentException if the last block is not full
    Bits decode(Bits received);

    /// How many bits you send for every bit of the message. With 3, everything takes three times as long.
    default double bandwidth() {
        return (double) sentBits() / messageBits();
    }
}
