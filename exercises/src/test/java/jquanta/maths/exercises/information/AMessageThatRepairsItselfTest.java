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

    /** All 16 messages, with every mistake and every two mistakes in the eight bits. */
    @Test
    public void testEighthBit() {
        for (int number = 0; number < 16; number++) {
            int value = number;
            Bits message = Bits.generate(4, i -> (value >> i & 1) == 1);
            Bits block = encodeEight(message);
            assertEquals(0, block.ones() % 2);
            assertEquals(message, decodeEight(block).orElseThrow());
            for (int one = 0; one < 8; one++) {
                assertEquals(message, decodeEight(block.flip(one)).orElseThrow());
                for (int other = 0; other < one; other++) {
                    assertTrue(decodeEight(block.flip(one).flip(other)).isEmpty());
                }
            }
        }
    }

    /** All 2048 messages, with a mistake at every place. The library makes the same blocks. */
    @Test
    public void testFifteen() {
        HammingCode library = new HammingCode(4);
        for (int number = 0; number < 2048; number++) {
            int value = number;
            Bits message = Bits.generate(11, i -> (value >> i & 1) == 1);
            Bits block = encodeFifteen(message);
            assertEquals(library.encode(message), block);
            assertEquals(message, decodeFifteen(block));
            for (int place = 0; place < 15; place++) {
                assertEquals(message, decodeFifteen(block.flip(place)));
            }
        }
    }

    /** A longer block costs less, but more bits are still wrong after the repair. */
    @Test
    public void testLongerIsCheaperNotBetter() {
        HammingCode seven = HammingCode.SEVEN_FOUR;
        HammingCode fifteen = new HammingCode(4);
        assertEquals(1.75, seven.bandwidth());
        assertEquals(1.36, fifteen.bandwidth(), 0.005);
        assertEquals(870, 1e6 * WhispersFromVoyager.wrongExactly(seven, 0.01), 5);
        assertEquals(1950, 1e6 * WhispersFromVoyager.wrongExactly(fifteen, 0.01), 5);
        assertEquals(19_400, 1e6 * WhispersFromVoyager.wrongExactly(seven, 0.05), 50);
        assertEquals(36_600, 1e6 * WhispersFromVoyager.wrongExactly(fifteen, 0.05), 50);
    }
}
