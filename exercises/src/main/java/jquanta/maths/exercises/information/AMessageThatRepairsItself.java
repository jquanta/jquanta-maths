package jquanta.maths.exercises.information;

import jquanta.common.Probability;
import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;
import jquanta.maths.information.Bits;
import jquanta.maths.information.NoisyChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.UnaryOperator;

/**
 * Solution: how can a computer repair a message, if it doesn't know what the message was?
 *
 * The assignment is in exercises/docs/information/5_a_message_that_repairs_itself.
 */
public class AMessageThatRepairsItself {

    static final int SIDE = 64;

    /** Four bits of the message in every block of seven. */
    static final int MESSAGE = 4;
    static final int BLOCK = 7;

    static final int TRIES = 200;

    static final Rgb INK = new Rgb(20, 40, 90);
    static final Rgb PAPER = new Rgb(255, 255, 255);

    public static void main(String[] args) {
        System.out.println("1011 becomes " + encodeBlock(Bits.parse("1011")));
        Bits face = face();
        System.out.println("The picture has " + face.size() + " bits, and takes " + encode(face).size() + " with the code");

        Random random = new Random(1);
        for (double flip : new double[] {0.01, 0.02, 0.05, 0.1, 0.15}) {
            NoisyChannel channel = new NoisyChannel(new Probability(flip));
            System.out.printf("%2.0f%%: %.2f%% wrong without the code, %.2f%% with it%n", 100 * flip,
                    100 * wrong(face, sent -> channel.send(sent, random)),
                    100 * wrong(face, sent -> decode(channel.send(encode(sent), random))));
        }
        int longest = encode(face).size() / BLOCK;
        System.out.println("A scratch of " + longest + " bits: " + scratched(face, longest).differences(face)
                + " wrong in order, " + scratchedAndSpread(face, longest).differences(face) + " if you spread the bits");
        draw(random).show();
    }

    /** A drawing of ink on paper: 1 is ink. */
    static Bits face() {
        return Bits.generate(SIDE * SIDE, i -> {
            double x = i % SIDE - 31.5;
            double y = i / SIDE - 31.5;
            boolean edge = Math.hypot(x, y) > 26 && Math.hypot(x, y) < 30;
            boolean eyes = Math.hypot(Math.abs(x) - 10, y + 8) < 4;
            boolean mouth = Math.hypot(x, y) > 14 && Math.hypot(x, y) < 18 && y > 5;
            return edge || eyes || mouth;
        });
    }

    /** The places have the numbers 1 to 7. Is the number of ones odd at these places? */
    static boolean odd(Bits block, int... places) {
        int ones = 0;
        for (int place : places) {
            ones += block.get(place - 1) ? 1 : 0;
        }
        return ones % 2 == 1;
    }

    /** The message goes to the places 3, 5, 6 and 7. The places 1, 2 and 4 make every circle even. */
    static Bits encodeBlock(Bits message) {
        boolean a = message.get(0);
        boolean b = message.get(1);
        boolean c = message.get(2);
        boolean d = message.get(3);
        return Bits.of(a ^ b ^ d, a ^ c ^ d, a, b ^ c ^ d, b, c, d);
    }

    /** The numbers of the circles that are wrong, together. That is the place of the wrong bit, or 0 if all is well. */
    static int wrongPlace(Bits block) {
        return (odd(block, 1, 3, 5, 7) ? 1 : 0) + (odd(block, 2, 3, 6, 7) ? 2 : 0) + (odd(block, 4, 5, 6, 7) ? 4 : 0);
    }

    static Bits decodeBlock(Bits received) {
        int wrong = wrongPlace(received);
        Bits block = wrong == 0 ? received : received.flip(wrong - 1);
        return Bits.of(block.get(2), block.get(4), block.get(5), block.get(6));
    }

    /** An eighth bit, that makes the number of ones in the whole block even. */
    static Bits encodeEight(Bits message) {
        Bits block = encodeBlock(message);
        return block.plus(Bits.of(block.ones() % 2 == 1));
    }

    /** Repairs one mistake. If there are two, it is empty: then you know that you can't trust the block. */
    static Optional<Bits> decodeEight(Bits received) {
        Bits block = received.part(0, BLOCK);
        boolean even = received.ones() % 2 == 0;
        if (even && wrongPlace(block) != 0) {
            return Optional.empty();
        }
        return Optional.of(decodeBlock(block));
    }

    /** The places 1, 2, 4 and 8 are for the extra bits, and the other 11 are for the message. */
    static Bits encodeFifteen(Bits message) {
        Bits block = Bits.generate(15, _ -> false);
        int next = 0;
        for (int place = 1; place <= 15; place++) {
            if (Integer.bitCount(place) > 1 && message.get(next++)) {
                block = block.flip(place - 1);
            }
        }
        int sum = wrongPlaceOfFifteen(block);
        for (int extra = 1; extra <= 8; extra *= 2) {
            if ((sum & extra) != 0) {
                block = block.flip(extra - 1);
            }
        }
        return block;
    }

    /** Each place is a sum of 1, 2, 4 and 8. A number that you see an even number of times disappears: that is what ^ does. */
    static int wrongPlaceOfFifteen(Bits block) {
        int wrong = 0;
        for (int place = 1; place <= 15; place++) {
            wrong ^= block.get(place - 1) ? place : 0;
        }
        return wrong;
    }

    static Bits decodeFifteen(Bits received) {
        int wrong = wrongPlaceOfFifteen(received);
        Bits block = wrong == 0 ? received : received.flip(wrong - 1);
        List<Bits> message = new ArrayList<>();
        for (int place = 1; place <= 15; place++) {
            if (Integer.bitCount(place) > 1) {
                message.add(Bits.of(block.get(place - 1)));
            }
        }
        return Bits.join(message);
    }

    static Bits inBlocks(Bits bits, int size, UnaryOperator<Bits> change) {
        List<Bits> blocks = new ArrayList<>();
        for (int start = 0; start < bits.size(); start += size) {
            blocks.add(change.apply(bits.part(start, start + size)));
        }
        return Bits.join(blocks);
    }

    static Bits encode(Bits message) {
        return inBlocks(message, MESSAGE, AMessageThatRepairsItself::encodeBlock);
    }

    static Bits decode(Bits received) {
        return inBlocks(received, BLOCK, AMessageThatRepairsItself::decodeBlock);
    }

    /** Which part of the message is wrong in the end, on average? */
    static double wrong(Bits message, UnaryOperator<Bits> way) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            sum += way.apply(message).differences(message);
        }
        return sum / TRIES / message.size();
    }

    /** All bits under the scratch become the opposite. That is the worst that a scratch can do. */
    static Bits scratch(Bits bits, int from, int length) {
        return Bits.generate(bits.size(), i -> bits.get(i) != (i >= from && i < from + length));
    }

    /** First all bits at place 1 of a block, then all bits at place 2, and so on. */
    static Bits spread(Bits bits) {
        int blocks = bits.size() / BLOCK;
        return Bits.generate(bits.size(), i -> bits.get(i % blocks * BLOCK + i / blocks));
    }

    static Bits gather(Bits bits) {
        int blocks = bits.size() / BLOCK;
        return Bits.generate(bits.size(), i -> bits.get(i % BLOCK * blocks + i / BLOCK));
    }

    /** A scratch in the middle, if the bits are sent in order. */
    static Bits scratched(Bits message, int length) {
        Bits sent = encode(message);
        return decode(scratch(sent, (sent.size() - length) / 2, length));
    }

    /** The same scratch, but now every block has at most one bit under it. */
    static Bits scratchedAndSpread(Bits message, int length) {
        Bits sent = spread(encode(message));
        return decode(gather(scratch(sent, (sent.size() - length) / 2, length)));
    }

    static SimplePicture draw(Random random) {
        Bits face = face();
        NoisyChannel channel = new NoisyChannel(new Probability(0.02));
        SimplePicture picture = new SimplePicture("The same noise, and the same scratch");
        add(picture, "2% wrong", channel.send(face, random));
        add(picture, "2% wrong, repaired", decode(channel.send(encode(face), random)));
        add(picture, "A scratch", scratched(face, 1024));
        add(picture, "A scratch, spread out", scratchedAndSpread(face, 1024));
        return picture;
    }

    static void add(SimplePicture picture, String name, Bits bits) {
        picture.addPixels(name, SIDE, SIDE, (x, y) -> bits.get(y * SIDE + x) ? INK : PAPER);
    }
}
