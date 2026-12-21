package jquanta.maths.exercises.level3;

import jquanta.maths.exercises.level3.APublicSecret.Keys;
import jquanta.maths.exercises.level3.APublicSecret.PrivateKey;
import jquanta.maths.exercises.level3.APublicSecret.Secret;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.security.SecureRandom;

import static org.junit.jupiter.api.Assertions.*;

public class APublicSecretTest {

    private static final Keys SMALL = Keys.of(number(5), number(11), number(3));

    private static BigInteger number(long value) {
        return BigInteger.valueOf(value);
    }

    @Test
    public void testSmallKeys() {
        assertEquals(number(55), SMALL.forEverybody().product());
        assertEquals(number(27), SMALL.forYou().power());
        assertEquals(new Secret(number(17)), SMALL.forEverybody().lock(number(8)));
    }

    @Test
    public void testEveryMessageComesBack() {
        for (int message = 0; message < 55; message++) {
            assertEquals(number(message), SMALL.forYou().open(SMALL.forEverybody().lock(number(message))));
        }
    }

    @Test
    public void testRefusesWhatCannotWork() {
        assertThrows(IllegalArgumentException.class, () -> SMALL.forEverybody().lock(number(55)));
        assertThrows(IllegalArgumentException.class, () -> SMALL.forEverybody().lock(number(-1)));
        assertThrows(IllegalArgumentException.class, () -> Keys.of(number(5), number(5), number(3)));
        // 5 x 11 doesn't work with the power 5, because 4 x 10 = 40 can be divided by 5
        assertThrows(ArithmeticException.class, () -> Keys.of(number(5), number(11), number(5)));
    }

    @Test
    public void testMathPowIsWrongHere() {
        assertEquals(8, APublicSecret.powerModulo(17, 27, 55));
        assertNotEquals(8, Math.pow(17, 27) % 55);
    }

    @Test
    public void testText() {
        Keys keys = Keys.random(1024, new SecureRandom());
        for (String text : new String[] {"Meet me at the windmill", "één", " spaces ", "漢字"}) {
            Secret secret = keys.forEverybody().lock(APublicSecret.toNumber(text));
            assertEquals(text, APublicSecret.toText(keys.forYou().open(secret)));
        }
    }

    @Test
    public void testPrivateKeyIsNotPrinted() {
        assertFalse(SMALL.forYou().toString().contains("27"));
        assertFalse(SMALL.toString().contains("27"));
    }

    @Test
    public void testCrack() {
        Keys keys = Keys.random(40, new SecureRandom());
        PrivateKey stolen = APublicSecret.crack(keys.forEverybody());
        assertEquals(keys.forYou(), stolen);
    }
}
