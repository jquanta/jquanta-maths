package jquanta.maths.exercises.information;

import jquanta.maths.information.Bits;
import jquanta.maths.information.Distribution;
import jquanta.maths.information.HuffmanCode;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static jquanta.maths.exercises.information.OneDotForE.*;
import static org.junit.jupiter.api.Assertions.*;

public class OneDotForETest {

    @Test
    public void testTrees() {
        assertEquals(19, TREES.length());
        assertEquals(Map.of('E', 7, 'T', 3, ' ', 3, 'S', 2, 'H', 2, 'R', 2), count(TREES));
        Tree tree = grow(TREES);
        Map<Character, Bits> codes = codes(tree);
        assertEquals(1, codes.get('E').size());
        Bits sent = encode(TREES, codes);
        assertEquals(47, sent.size());
        assertEquals(TREES, decode(sent, tree));
        assertEquals(72, table(codes));
    }

    @Test
    public void testReadable() {
        assertFalse(isReadable(Map.of('E', Bits.parse("0"), 'T', Bits.parse("1"), 'A', Bits.parse("01"))));
        assertTrue(isReadable(codes(grow(TREES))));
        assertTrue(isReadable(codes(grow(Text.ENGLISH.read()))));
    }

    /** Ours is as short as the one of the library, and almost as short as the entropy. */
    @Test
    public void testDeclaration() {
        for (Text text : Text.values()) {
            String all = text.read();
            Tree tree = grow(all);
            Bits sent = encode(all, codes(tree));
            assertEquals(all, decode(sent, tree));
            assertEquals(HuffmanCode.of(Distribution.ofText(all)).averageLength(), (double) sent.size() / all.length(), 1e-9);
        }
        String english = Text.ENGLISH.read();
        Map<Character, Bits> codes = codes(grow(english));
        assertEquals(10_638, english.length());
        assertEquals(5775, wholeBytes(encode(english, codes).size()));
        assertEquals(5862, wholeBytes(encode(english, codes).size() + table(codes)));
        assertEquals(4.34, (double) encode(english, codes).size() / english.length(), 0.005);
        assertEquals(4.32, Distribution.ofText(english).entropy().bits(), 0.005);
        assertEquals(3, codes.get('e').size());
        assertEquals(9, codes.get('q').size());
    }

    @Test
    public void testZip() {
        byte[] english = Text.ENGLISH.read().getBytes(StandardCharsets.UTF_8);
        byte[] once = TwentyQuestions.zip(english);
        assertEquals(0.36, (double) once.length / english.length, 0.01);
        assertTrue(TwentyQuestions.zip(once).length >= once.length);
    }

    /** With the code for English, seven or nine kinds of characters have no code. If they get one, the text is 5% or 6% longer. */
    @Test
    public void testAnotherLanguage() {
        String english = Text.ENGLISH.read();
        String dutch = Text.DUTCH.read();
        String danish = Text.DANISH.read();
        Map<Character, Bits> onlyEnglish = codes(grow(english));
        assertEquals(7, count(dutch).keySet().stream().filter(letter -> !onlyEnglish.containsKey(letter)).count());
        assertEquals(9, count(danish).keySet().stream().filter(letter -> !onlyEnglish.containsKey(letter)).count());
        assertFalse(onlyEnglish.containsKey('ø'));
        assertFalse(onlyEnglish.containsKey('å'));

        Map<Character, Bits> forAll = codes(growForAll(english, english + dutch + danish));
        assertEquals(7181, wholeBytes(encode(dutch, forAll).size()));
        assertEquals(6853, wholeBytes(encode(dutch, codes(grow(dutch))).size()));
        assertEquals(6330, wholeBytes(encode(danish, forAll).size()));
        assertEquals(5987, wholeBytes(encode(danish, codes(grow(danish))).size()));
    }

    /** 256 different characters that all occur once: every code has 8 bits. */
    @Test
    public void testWorstText() {
        StringBuilder text = new StringBuilder();
        for (char letter = 0; letter < 256; letter++) {
            text.append(letter);
        }
        assertTrue(codes(grow(text.toString())).values().stream().allMatch(code -> code.size() == 8));
    }
}
