package jquanta.maths.information;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** Short codes for what occurs often. */
public class HuffmanCodeTest {

    @Test
    public void testBanana() {
        HuffmanCode<Character> code = HuffmanCode.of(Distribution.ofText("BANANA"));
        assertEquals("{A=1, N=00, B=01}", code.toString());
        assertEquals(1.5, code.averageLength(), 1e-12);
        Bits bits = code.encode(Distribution.characters("BANANA"));
        assertEquals(Bits.parse("01 1 00 1 00 1"), bits);
        assertEquals(Distribution.characters("BANANA"), code.decode(bits));
    }

    @Test
    public void testOnlyOneSymbol() {
        HuffmanCode<String> code = HuffmanCode.of(Distribution.count(List.of("x", "x")));
        assertEquals(Bits.parse("000"), code.encode(List.of("x", "x", "x")));
        assertEquals(List.of("x", "x", "x"), code.decode(Bits.parse("000")));
        assertThrows(IllegalArgumentException.class, () -> code.decode(Bits.parse("01")));
    }

    @Test
    public void testRefuses() {
        HuffmanCode<Character> code = HuffmanCode.of(Distribution.ofText("BANANA"));
        assertThrows(IllegalArgumentException.class, () -> code.codeOf('X'));
        assertThrows(IllegalArgumentException.class, () -> code.decode(Bits.parse("010")));
        assertEquals(List.of(), code.decode(Bits.of()));
    }

    /** For random messages: you get them back, no code begins with another one, and the length is close to the entropy. */
    @Test
    public void testRandomMessages() {
        Random random = new Random(1);
        for (int i = 0; i < 200; i++) {
            int kinds = 2 + random.nextInt(40);
            List<Integer> message = IntStream.range(0, 300).mapToObj(_ -> (int) (kinds * Math.pow(random.nextDouble(), 3))).toList();
            Distribution<Integer> distribution = Distribution.count(message);
            HuffmanCode<Integer> code = HuffmanCode.of(distribution);
            Bits bits = code.encode(message);
            assertEquals(message, code.decode(bits));
            assertEquals(code.averageLength(), (double) bits.size() / message.size(), 1e-9);
            if (distribution.symbols().size() > 1) {
                assertTrue(code.averageLength() >= distribution.entropy().bits() - 1e-9);
                assertTrue(code.averageLength() < distribution.entropy().bits() + 1);
            }
            for (Bits one : code.codes().values()) {
                assertEquals(1, code.codes().values().stream().filter(other -> other.toString().startsWith(one.toString())).count());
            }
        }
    }

    /** The best code for four symbols, compared with every other possible set of lengths. */
    @Test
    public void testNothingIsShorter() {
        Random random = new Random(2);
        for (int i = 0; i < 200; i++) {
            List<Integer> message = IntStream.range(0, 50).mapToObj(_ -> (int) (4 * random.nextDouble() * random.nextDouble())).toList();
            Distribution<Integer> distribution = Distribution.count(message);
            if (distribution.symbols().size() < 4) {
                continue;
            }
            double[] chances = distribution.symbols().stream().mapToDouble(s -> distribution.probability(s).value()).toArray();
            double balanced = 2;
            double long1 = chances[0] + 2 * chances[1] + 3 * chances[2] + 3 * chances[3];
            assertEquals(Math.min(balanced, long1), HuffmanCode.of(distribution).averageLength(), 1e-9);
        }
    }
}
