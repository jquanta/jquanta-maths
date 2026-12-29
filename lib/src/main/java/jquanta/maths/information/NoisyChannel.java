package jquanta.maths.information;

import jquanta.common.Probability;

import java.util.random.RandomGenerator;

/// A connection that makes mistakes, such as a weak radio signal. Every bit has the same chance to arrive as the opposite, and
/// one mistake tells you nothing about the next one. Real noise often comes in groups, such as a scratch or a flash of
/// lightning, so there it is only an approximation.
///
/// @param flip the chance that a bit arrives wrong
public record NoisyChannel(Probability flip) {

    /// Sends the bits, and gives you what arrives at the other side.
    public Bits send(Bits bits, RandomGenerator random) {
        return Bits.generate(bits.size(), i -> bits.get(i) != random.nextDouble() < flip.value());
    }

    /// The most information that one bit can carry over this channel, if you want to make almost no mistakes. Claude Shannon
    /// proved in 1948 that a code can come as close to this as you like, and that no code can do better.
    ///
    /// It is 1 bit without noise, and 0 bits if every bit is wrong half of the time.
    public Information capacity() {
        double p = flip.value();
        if (p == 0 || p == 1) {
            return new Information(1);
        }
        double lost = p * Information.of(flip).bits() + (1 - p) * Information.of(flip.not()).bits();
        return new Information(Math.max(0, 1 - lost));
    }
}
