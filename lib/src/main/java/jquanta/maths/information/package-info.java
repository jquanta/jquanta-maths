/// Information: how much there is in a message, how to make it smaller, and how to protect it against mistakes.
///
/// - **How much:** [jquanta.maths.information.Information] is an amount of information, in bits. A
///   [jquanta.maths.information.Distribution] tells how often every symbol occurs, and how much information it gives you.
/// - **Smaller:** a [jquanta.maths.information.HuffmanCode] gives short codes to symbols that occur often.
/// - **Safer:** a [jquanta.maths.information.NoisyChannel] flips bits by accident. An
///   [jquanta.maths.information.ErrorCorrection] sends more bits, so that the receiver can repair them.
///
/// The messages themselves are [jquanta.maths.information.Bits]. Bits that you send and the information in them are different
/// things, so they have different types: a thousand zeros are 1000 bits long, and tell you nothing.
package jquanta.maths.information;
