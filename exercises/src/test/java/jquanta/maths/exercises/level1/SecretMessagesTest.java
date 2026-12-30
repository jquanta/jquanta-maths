package jquanta.maths.exercises.level1;

import java.util.Random;

import org.junit.jupiter.api.Test;

import static jquanta.maths.exercises.level1.SecretMessages.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class SecretMessagesTest {

    @Test
    public void testMove() {
        assertEquals('D', move('A', new Key(3)));
        assertEquals('A', move('X', new Key(3)));
        assertEquals('Y', move('Z', new Key(25)));
        assertEquals('!', move('!', new Key(3)));
        // Only capital letters move: small letters stay as they are
        assertEquals('a', move('a', new Key(3)));
    }

    @Test
    public void testEveryKeyBringsTheMessageBack() {
        String message = "THE QUICK BROWN FOX JUMPS OVER THE LAZY DOG. 123!";
        for (int places = 1; places < LETTERS; places++) {
            Key key = new Key(places);
            assertNotEquals(message, encrypt(message, key).text());
            assertEquals(message, decrypt(encrypt(message, key), key));
        }
        assertEquals("HELLO", decrypt(encrypt("Hello", new Key(5)), new Key(5)));
    }

    @Test
    public void testImpossibleKeysAreRefused() {
        for (int places : new int[] {-1, 0, 26}) {
            assertThrows(IllegalArgumentException.class, () -> new Key(places));
        }
    }

    @Test
    public void testSecretsOfTheAssignment() {
        // The word that occurs in nearly every English text
        assertTrue(decrypt(FIRST, new Key(19)).contains(" THE "));
        assertEquals('P', mostCommonLetter(SECOND));
        assertEquals(new Key(11), guessKey(SECOND));
        assertTrue(decrypt(SECOND, guessKey(SECOND)).contains(" THE "));
    }

    @Test
    public void testGuessGoesWrongWithoutE() {
        assertEquals(new Key(17), guessKey(encrypt("A ZOO IN TOKYO HAS SIX LIONS", new Key(7))));
    }

    @Test
    public void testMixedAlphabets() {
        double keys = 1;
        for (int letters = 2; letters <= LETTERS; letters++) {
            keys = keys * letters;
        }
        double secondsPerYear = 365.25 * 24 * 3600;
        assertEquals(12.8e9, keys / 1e9 / secondsPerYear, 0.05e9);
    }

    @Test
    public void testLongText() {
        assertEquals(8675, LONG_TEXT.length());
        long numberOfE = LONG_TEXT.chars().filter(letter -> letter == 'E').count();
        long numberOfZ = LONG_TEXT.chars().filter(letter -> letter == 'Z').count();
        assertEquals(0.12, (double) numberOfE / LONG_TEXT.length(), 0.005);
        assertTrue(numberOfE > 1000 && numberOfZ < 20, numberOfE + " and " + numberOfZ);
    }

    @Test
    public void testHowLongASecretMustBe() {
        Random random = new Random(26);
        int[] lengths = {10, 20, 50, 100, 200, 500};
        double[] withE = {25, 32, 47, 59, 71.5, 88};
        double[] withAllLetters = {81, 98, 100, 100, 100, 100};
        for (int i = 0; i < lengths.length; i++) {
            double e = 100 * luckWithE(lengths[i], 20_000, random).value();
            double all = 100 * luckWithAllLetters(lengths[i], 5_000, random).value();

            assertEquals(withE[i], e, 1.5);
            assertEquals(withAllLetters[i], all, 2);
        }
    }

    @Test
    public void testAllLettersReadTheSecretWithoutE() {
        // The message where counting only the E gives the wrong key
        assertEquals(new Key(7), guessWithAllLetters(encrypt("A ZOO IN TOKYO HAS SIX LIONS", new Key(7))));
        assertEquals(new Key(11), guessWithAllLetters(SECOND));
    }
}
