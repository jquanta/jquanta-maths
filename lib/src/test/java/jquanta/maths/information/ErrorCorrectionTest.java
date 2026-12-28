package jquanta.maths.information;

import jquanta.common.Probability;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Bits, noise, and how to repair them. */
public class ErrorCorrectionTest {

    private static final Random RANDOM = new Random(1);

    private static Bits random(int size) {
        return Bits.generate(size, _ -> RANDOM.nextBoolean());
    }

    @Test
    public void testBits() {
        Bits bits = Bits.ofText("Hi");
        assertEquals("0100100001101001", bits.toString());
        assertEquals("Hh", bits.flip(15).toText());
        assertEquals(1, bits.differences(bits.flip(3)));
        assertEquals(6, bits.ones());
        assertEquals(bits, Bits.parse("0100 1000").plus(Bits.parse("0110 1001")));
        assertEquals(bits, Bits.join(List.of(bits.part(0, 5), bits.part(5, 16))));
        assertEquals(bits.hashCode(), Bits.ofText("Hi").hashCode());
        assertEquals("Zoë 🙂", Bits.ofText("Zoë 🙂").toText());
        assertTrue(Bits.of(true, false).get(0));
    }

    /** The array that you give and the row of bits are never the same thing. */
    @Test
    public void testBitsNeverChange() {
        boolean[] array = {true, true};
        Bits bits = Bits.of(array);
        array[0] = false;
        assertEquals(Bits.parse("11"), bits);
        bits.flip(0);
        assertEquals(Bits.parse("11"), bits);
    }

    @Test
    public void testBitsRefuse() {
        assertThrows(IllegalArgumentException.class, () -> Bits.parse("012"));
        assertThrows(IllegalArgumentException.class, () -> Bits.generate(-1, _ -> true));
        assertThrows(IllegalArgumentException.class, () -> Bits.parse("1").differences(Bits.parse("10")));
        assertThrows(IllegalStateException.class, () -> Bits.parse("1010101").toBytes());
        assertThrows(IndexOutOfBoundsException.class, () -> Bits.parse("10").part(1, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> Bits.parse("10").flip(2));
    }

    @Test
    public void testRepetition() {
        RepetitionCode three = new RepetitionCode(3);
        assertEquals(Bits.parse("111000111"), three.encode(Bits.parse("101")));
        assertEquals(Bits.parse("101"), three.decode(Bits.parse("110 001 111")));
        assertEquals(3, three.bandwidth());
        assertThrows(IllegalArgumentException.class, () -> new RepetitionCode(2));
        assertThrows(IllegalArgumentException.class, () -> three.decode(Bits.parse("1111")));
    }

    /** The example of Wikipedia: 1011 becomes 0110011. */
    @Test
    public void testHammingExample() {
        assertEquals("Hamming(7,4)", HammingCode.SEVEN_FOUR.toString());
        assertEquals(Bits.parse("0110011"), HammingCode.SEVEN_FOUR.encode(Bits.parse("1011")));
        assertEquals(1.75, HammingCode.SEVEN_FOUR.bandwidth());
        assertThrows(IllegalArgumentException.class, () -> HammingCode.SEVEN_FOUR.encode(Bits.parse("101")));
        assertThrows(IllegalArgumentException.class, () -> HammingCode.SEVEN_FOUR.decode(Bits.parse("101")));
        assertThrows(IllegalArgumentException.class, () -> new HammingCode(1));
    }

    /** Whatever the message is, and whichever bit is wrong, one mistake in a block is always repaired. */
    @Test
    public void testHammingRepairsOneMistake() {
        for (int extra = 2; extra <= 5; extra++) {
            HammingCode code = new HammingCode(extra);
            for (int i = 0; i < 50; i++) {
                Bits message = random(3 * code.messageBits());
                Bits sent = code.encode(message);
                assertEquals(message, code.decode(sent));
                for (int wrong = 0; wrong < code.sentBits(); wrong++) {
                    Bits received = sent.flip(wrong).flip(code.sentBits() + (wrong + 2) % code.sentBits());
                    assertEquals(message, code.decode(received));
                }
            }
        }
    }

    /** Two mistakes in one block are never repaired: the result is a message, but not yours. */
    @Test
    public void testHammingCannotRepairTwo() {
        HammingCode code = HammingCode.SEVEN_FOUR;
        Bits message = Bits.parse("1011");
        for (int first = 0; first < 7; first++) {
            for (int second = first + 1; second < 7; second++) {
                assertNotEquals(message, code.decode(code.encode(message).flip(first).flip(second)));
            }
        }
    }

    @Test
    public void testNoise() {
        Bits message = random(100_000);
        assertEquals(message, new NoisyChannel(new Probability(0)).send(message, RANDOM));
        assertEquals(100_000, new NoisyChannel(new Probability(1)).send(message, RANDOM).differences(message));
        assertEquals(10_000, new NoisyChannel(new Probability(0.1)).send(message, RANDOM).differences(message), 500);
    }

    @Test
    public void testCapacity() {
        assertEquals(1, new NoisyChannel(new Probability(0)).capacity().bits());
        assertEquals(1, new NoisyChannel(new Probability(1)).capacity().bits());
        assertEquals(0, new NoisyChannel(new Probability(0.5)).capacity().bits());
        assertEquals(0.5, new NoisyChannel(new Probability(0.110028)).capacity().bits(), 1e-5);
    }
}
