package jquanta.maths.exercises.information;

import jquanta.common.Probability;
import jquanta.maths.information.Bits;
import jquanta.maths.information.HammingCode;
import jquanta.maths.information.NoisyChannel;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.information.AMessageThatRepairsItself.*;
import static org.junit.jupiter.api.Assertions.*;

public class AMessageThatRepairsItselfTest {

    @Test
    public void testBlock() {
        assertEquals(Bits.parse("0110011"), encodeBlock(Bits.parse("1011")));
        assertEquals(5, wrongPlace(Bits.parse("0110111")));
    }

    /** All 16 messages, with every possible mistake: 128 cases. */
    @Test
    public void testEveryMistake() {
        for (int number = 0; number < 16; number++) {
            int message = number;
            Bits bits = Bits.generate(4, i -> (message >> i & 1) == 1);
            Bits sent = encodeBlock(bits);
            assertEquals(HammingCode.SEVEN_FOUR.encode(bits), sent);
            assertEquals(0, wrongPlace(sent));
            assertEquals(bits, decodeBlock(sent));
            for (int wrong = 1; wrong <= BLOCK; wrong++) {
                assertEquals(wrong, wrongPlace(sent.flip(wrong - 1)));
                assertEquals(bits, decodeBlock(sent.flip(wrong - 1)));
            }
        }
    }

    @Test
    public void testPicture() {
        assertEquals(4096, face().size());
        assertEquals(7168, encode(face()).size());
    }

    @Test
    public void testNoise() {
        Random random = new Random(1);
        assertEquals(0.001, repaired(0.01, random), 0.0003);
        assertEquals(0.003, repaired(0.02, random), 0.0006);
        assertEquals(0.019, repaired(0.05, random), 0.002);
        assertEquals(0.067, repaired(0.10, random), 0.003);
        assertEquals(0.13, repaired(0.15, random), 0.005);
    }

    private static double repaired(double flip, Random random) {
        NoisyChannel channel = new NoisyChannel(new Probability(flip));
        return wrong(face(), sent -> decode(channel.send(encode(sent), random)));
    }

    /** One seventh of all bits is under the scratch, and still nothing is lost. */
    @Test
    public void testScratch() {
        Bits face = face();
        assertEquals(584, scratched(face, 1024).differences(face));
        assertEquals(0, scratchedAndSpread(face, 1024).differences(face));
        assertTrue(scratchedAndSpread(face, 1025).differences(face) > 0);
        assertEquals(encode(face), gather(spread(encode(face))));
    }
}
