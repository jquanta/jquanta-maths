package jquanta.maths.exercises.information;

import jquanta.maths.information.Information;
import org.junit.jupiter.api.Test;

import static jquanta.maths.exercises.information.HowStrongIsAPassword.*;
import static org.junit.jupiter.api.Assertions.*;

public class HowStrongIsAPasswordTest {

    private static String time(Information strength) {
        return readable(timeToTryAll(strength, FAST));
    }

    @Test
    public void testDoublings() {
        assertEquals(14, doublings(10_000));
        assertEquals("13.3 bits", PIN.toString());
        assertEquals(10, doublings(1024));
        assertEquals(94, CHARACTERS);
        assertEquals(7776, WORDS);
    }

    @Test
    public void testRandomCharacters() {
        assertEquals("37.6 bits", passwords().get("8 small letters").toString());
        assertEquals(1.3, timeToTryAll(passwords().get("8 small letters"), FAST).si(), 0.05);
        assertEquals("52.4 bits", random(8).toString());
        assertEquals("10.3 hours", time(random(8)));
        assertEquals("78.7 bits", random(12).toString());
        assertEquals("91,901 years", time(random(12)));
    }

    @Test
    public void testWords() {
        assertEquals("51.7 bits", words(4).toString());
        assertEquals("6.2 hours", time(words(4)));
        assertEquals("5 years", time(words(5)));
        assertEquals("77.5 bits", words(6).toString());
        assertEquals("42,690 years", time(words(6)));
    }

    /** It looks like 11 random characters, but it isn't. */
    @Test
    public void testSummer() {
        assertEquals("22.9 bits", SUMMER.toString());
        assertEquals(7_776_000, SUMMER.choices(), 1e-3);
        assertEquals(0.00005, timeToTryAll(SUMMER, FAST).si(), 0.000005);
        assertEquals("72.1 bits", random(11).toString());
        assertEquals("978 years", time(random(11)));
    }

    @Test
    public void testPopularPin() {
        assertEquals("3.2 bits", Information.of(MOST_POPULAR).toString());
    }

    @Test
    public void testSlowWebsite() {
        assertEquals("1,050 years", readable(timeToTryAll(random(8), SLOW)));
        assertEquals(42, timeToTryAll(SUMMER, SLOW).si(), 0.5);
        assertEquals(892_000, FAST.si() / SLOW.si(), 500);
    }

    /** The method in the library gives the same time. */
    @Test
    public void testLibrary() {
        assertEquals(random(8).timeToTryAll(FAST).si(), timeToTryAll(random(8), FAST).si(), 1e-6);
    }

    /** Ten doublings are 1024, so a thousand cards cost you a little less than 10 bits. One word is more than that. */
    @Test
    public void testThousandCards() {
        assertEquals(9.97, Information.ofChoices(1000).bits(), 0.005);
        assertEquals(12.9, words(1).bits(), 0.05);
        assertTrue(timeToTryAll(words(6), FAST).si() < timeToTryAll(words(7), FAST).si() / 1000);
    }
}
