package huygens.exercises.level1;

import org.junit.jupiter.api.Test;

import static huygens.exercises.level1.SecretMessages.*;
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
        assertTrue(decrypt(FIRST, new Key(19)).startsWith("MEET ME"));
        assertEquals('P', mostCommonLetter(SECOND));
        assertEquals(new Key(11), guessKey(SECOND));
        assertTrue(decrypt(SECOND, guessKey(SECOND)).startsWith("WELL DONE"));
    }

    @Test
    public void testGuessGoesWrongWithoutE() {
        Key key = new Key(7);
        assertNotEquals(key, guessKey(encrypt("A ZOO IN TOKYO HAS SIX LIONS", key)));
    }
}
