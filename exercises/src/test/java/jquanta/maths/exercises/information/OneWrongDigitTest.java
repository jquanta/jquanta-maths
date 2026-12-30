package jquanta.maths.exercises.information;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Random;
import java.util.Set;

import static jquanta.maths.exercises.information.OneWrongDigit.*;
import static org.junit.jupiter.api.Assertions.*;

public class OneWrongDigitTest {

    @Test
    public void testGoodNumbers() {
        assertTrue(isIsbn(BOOK));
        assertTrue(isCard(CARD));
        assertTrue(isIban(BANK));
        assertFalse(isIsbn("978030640615"));
        assertFalse(isIsbn("978030640615X"));
        assertFalse(isCard("4x"));
        assertFalse(isIban("GB82"));
        assertFalse(isIban("GB82WEST12345698765423"));
        assertThrows(IllegalArgumentException.class, () -> new Isbn("9780306406158"));
        assertEquals(BOOK, new Isbn(BOOK).digits());
    }

    /** The long division gives the same as Java does with the whole number at once. */
    @Test
    public void testRemainder() {
        assertEquals(new BigInteger("3214282912345698765432161182").mod(BigInteger.valueOf(97)).intValue(),
                remainder("WEST12345698765432GB82"));
        assertEquals(1, remainder("WEST12345698765432GB82"));
    }

    @Test
    public void testNoTypoIsMissed() {
        assertEquals(117, typos(BOOK));
        assertEquals(0, missedTypos(BOOK, OneWrongDigit::isIsbn));
        assertEquals(0, missedTypos(CARD, OneWrongDigit::isCard));
        String bank = randomGood(12, OneWrongDigit::isDutchBank, new Random(1));
        assertEquals(0, missedTypos(bank, OneWrongDigit::isDutchBank));
    }

    @Test
    public void testSwaps() {
        Random random = new Random(1);
        assertEquals(Set.of("05", "50", "16", "61", "27", "72", "38", "83", "49", "94"), missedSwaps(13, OneWrongDigit::isIsbn, random));
        assertEquals(Set.of("09", "90"), missedSwaps(16, OneWrongDigit::isCard, random));
        assertEquals(Set.of(), missedSwaps(12, OneWrongDigit::isDutchBank, random));
    }

    @Test
    public void testLuck() {
        Random random = new Random(1);
        assertEquals(0.1, accepted(13, OneWrongDigit::isIsbn, random), 0.005);
        assertEquals(0.1, accepted(16, OneWrongDigit::isCard, random), 0.005);
        assertEquals(0.01, accepted(12, OneWrongDigit::isDutchBank, random), 0.002);
    }

    /** The only swap that an IBAN misses is one of a digit and a letter: 1B, 2M and 3X. */
    @Test
    public void testDigitAndLetter() {
        for (char digit = '0'; digit <= '9'; digit++) {
            for (char letter = 'A'; letter <= 'Z'; letter++) {
                String pair = "" + digit + letter;
                assertEquals(Set.of("1B", "2M", "3X").contains(pair), remainder(pair) == remainder("" + letter + digit), pair);
            }
        }
    }

    @Test
    public void testLastDigit() {
        assertEquals(7, lastDigit("978030640615"));
        assertThrows(IllegalArgumentException.class, () -> lastDigit("12"));
    }

    /** 11 is a prime number, so an old ISBN notices every typing mistake and every swap. */
    @Test
    public void testOldIsbn() {
        assertTrue(isOldIsbn("0306406152"));
        assertFalse(isOldIsbn("0306406125"));
        Random random = new Random(1);
        assertEquals(Set.of(), missedSwaps(10, OneWrongDigit::isOldIsbn, random));
        assertEquals(1 / 11.0, partWithX(random), 0.003);
    }
}
