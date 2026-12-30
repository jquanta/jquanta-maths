package jquanta.maths.exercises.level1;

import jquanta.common.Probability;
import jquanta.maths.exercises.information.Text;

import java.util.Random;

/**
 * Solution: write a secret message, and then break the code of somebody else.
 *
 * The assignment is in exercises/docs/level-1/4_secret_messages.
 */
public class SecretMessages {

    static final int LETTERS = 26;
    static final int TRIES = 10_000;

    /** A long English text, only the letters. */
    static final String LONG_TEXT = Text.ENGLISH.letters().replace(" ", "");

    /** How many places every letter moves. */
    record Key(int places) {

        Key {
            if (places < 1 || places >= LETTERS) {
                throw new IllegalArgumentException("Not a useful key: " + places);
            }
        }

        /** The key that brings every letter back. */
        Key opposite() {
            return new Key(LETTERS - places);
        }
    }

    /** A text that is safe to send. */
    record Secret(String text) {
    }

    static final Secret FIRST = new Secret("FXXM FX TM MAX HEW PBGWFBEE TM GHHG. UKBGZ T MHKVA TGW LHFX VAXXLX.");
    static final Secret SECOND = new Secret("HPWW OZYP! ESP NZXAFEPC YPGPC CPLO ESTD XPDDLRP, LYO DETWW TE QZFYO ESP VPJ. "
            + "PGPCJ WLYRFLRP SLD WPEEPCD ESLE APZAWP FDP XZCP ZQEPY ESLY ZESPCD. "
            + "TQ JZF ZYWJ XZGP ESP WPEEPCD, ESPJ LCP DETWW PLDJ EZ CPNZRYTKP.");

    public static void main(String[] args) {
        Secret secret = encrypt("Hello, how are you?", new Key(3));
        System.out.println(secret.text());
        System.out.println(decrypt(secret, new Key(3)));

        for (int places = 1; places < LETTERS; places++) {
            System.out.println(places + ": " + decrypt(FIRST, new Key(places)));
        }

        printLetters(SECOND);
        System.out.println(guessKey(SECOND) + ": " + decrypt(SECOND, guessKey(SECOND)));

        Random random = new Random();
        for (int length : new int[] {10, 20, 50, 100, 200, 500}) {
            System.out.println(length + " letters: the most common one is the E in " + luckWithE(length, TRIES, random)
                    + ", and all letters together find the key in " + luckWithAllLetters(length, TRIES, random));
        }
    }

    /** Moves a letter from A to Z. After Z, it starts again at A. Other characters stay as they are. */
    static char move(char letter, Key key) {
        if (letter < 'A' || letter > 'Z') {
            return letter;
        }
        return (char) ('A' + (letter - 'A' + key.places()) % LETTERS);
    }

    static String moveAll(String text, Key key) {
        StringBuilder moved = new StringBuilder();
        for (char letter : text.toCharArray()) {
            moved.append(move(letter, key));
        }
        return moved.toString();
    }

    static Secret encrypt(String message, Key key) {
        return new Secret(moveAll(message.toUpperCase(), key));
    }

    static String decrypt(Secret secret, Key key) {
        return moveAll(secret.text(), key.opposite());
    }

    static int count(char letter, Secret secret) {
        int found = 0;
        for (char other : secret.text().toCharArray()) {
            if (other == letter) {
                found++;
            }
        }
        return found;
    }

    static void printLetters(Secret secret) {
        for (char letter = 'A'; letter <= 'Z'; letter++) {
            System.out.println(letter + " " + "#".repeat(count(letter, secret)));
        }
    }

    static char mostCommonLetter(Secret secret) {
        char best = 'A';
        for (char letter = 'A'; letter <= 'Z'; letter++) {
            if (count(letter, secret) > count(best, secret)) {
                best = letter;
            }
        }
        return best;
    }

    /** In a long English text, the most common letter was probably an E. */
    static Key guessKey(Secret secret) {
        return new Key(Math.floorMod(mostCommonLetter(secret) - 'E', LETTERS));
    }

    static String randomPiece(int length, Random random) {
        int start = random.nextInt(LONG_TEXT.length() - length + 1);
        return LONG_TEXT.substring(start, start + length);
    }

    /** Step 6: how often do you find the key if you only look for the E? */
    static Probability luckWithE(int length, int tries, Random random) {
        int found = 0;
        for (int i = 0; i < tries; i++) {
            Key key = new Key(1 + random.nextInt(LETTERS - 1));
            Secret secret = encrypt(randomPiece(length, random), key);
            if (mostCommonLetter(secret) == move('E', key)) {
                found++;
            }
        }
        return Probability.of(found, tries);
    }

    /** How often each letter is in the long text: these are the points that it gets in guessWithAllLetters. */
    private static final int[] POINTS = points();

    private static int[] points() {
        int[] points = new int[LETTERS];
        for (char letter : LONG_TEXT.toCharArray()) {
            points[letter - 'A']++;
        }
        return points;
    }

    /** Extra challenge: tries all keys. A common letter gives many points, and a rare one only a few. The most points win. */
    static Key guessWithAllLetters(Secret secret) {
        Key best = null;
        long most = -1;
        for (int places = 1; places < LETTERS; places++) {
            Key key = new Key(places);
            long sum = 0;
            for (char letter : decrypt(secret, key).toCharArray()) {
                if (letter >= 'A' && letter <= 'Z') {
                    sum += POINTS[letter - 'A'];
                }
            }
            if (sum > most) {
                most = sum;
                best = key;
            }
        }
        return best;
    }

    static Probability luckWithAllLetters(int length, int tries, Random random) {
        int found = 0;
        for (int i = 0; i < tries; i++) {
            Key key = new Key(1 + random.nextInt(LETTERS - 1));
            if (guessWithAllLetters(encrypt(randomPiece(length, random), key)).equals(key)) {
                found++;
            }
        }
        return Probability.of(found, tries);
    }
}
