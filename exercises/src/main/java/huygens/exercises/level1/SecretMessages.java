package huygens.exercises.level1;

/**
 * Solution: write a secret message, and then break the code of somebody else.
 *
 * The assignment is in exercises/docs/level-1/4_secret_messages.
 */
public class SecretMessages {

    static final int LETTERS = 26;

    /** How many places every letter moves. */
    record Key(int places) {

        Key {
            if (places < 1 || places >= LETTERS) {
                throw new IllegalArgumentException("A key is between 1 and 25, not " + places);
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
}
