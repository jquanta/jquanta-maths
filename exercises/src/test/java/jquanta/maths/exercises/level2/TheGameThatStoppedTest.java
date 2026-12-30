package jquanta.maths.exercises.level2;

import jquanta.common.Fraction;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.level2.TheGameThatStopped.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class TheGameThatStoppedTest {

    @Test
    public void testShares() {
        assertShare(new Fraction(1, 2), new Game(3, 3));
        assertShare(new Fraction(11, 16), new Game(2, 3));
        assertShare(new Fraction(7, 8), new Game(1, 3));
        assertShare(new Fraction(3, 4), new Game(1, 2));
        assertEquals(new Fraction(44, 1), yourShare(new Game(2, 3)).times(COINS));
    }

    private static void assertShare(Fraction expected, Game game) {
        assertEquals(expected, yourShare(game));
        assertEquals(expected, yourShareWithMemory(game));
        assertEquals(expected.value(), simulate(game, 100_000, new Random(1657)).value(), 0.01);
    }

    @Test
    public void testBothPlayersTogetherGetEverything() {
        for (int you = 1; you <= 6; you++) {
            for (int they = 1; they <= 6; they++) {
                assertEquals(Fraction.ONE, yourShare(new Game(you, they)).plus(yourShare(new Game(they, you))));
            }
        }
    }

    @Test
    public void testLongGames() {
        assertEquals(0.593, yourShareWithMemory(new Game(9, 10)).value(), 0.0005);
        assertEquals(0.552, yourShareWithMemory(new Game(29, 30)).value(), 0.0005);
        assertEquals(new Fraction(1, 2), yourShareWithMemory(new Game(32, 32)));
        assertThrows(ArithmeticException.class, () -> yourShareWithMemory(new Game(33, 33)));
    }

    @Test
    public void testImpossibleGamesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Game(-1, 2));
        assertThrows(IllegalArgumentException.class, () -> new Game(2, -1));
        assertThrows(IllegalArgumentException.class, () -> new Game(0, 0));
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(new Fraction(5, 9), shareWithCoin(new Fraction(1, 3), 1, 2));
        assertEquals(new Fraction(17, 27), shareOfThree(1, 2, 2));
        assertEquals(new Fraction(5, 27), shareOfThree(2, 1, 2));
    }

    private static Fraction shareWithCoin(Fraction yourChance, int you, int they) {
        if (you == 0 || they == 0) {
            return you == 0 ? Fraction.ONE : Fraction.ZERO;
        }
        Fraction theirChance = Fraction.ONE.plus(yourChance.times(new Fraction(-1, 1)));
        return yourChance.times(shareWithCoin(yourChance, you - 1, they))
                .plus(theirChance.times(shareWithCoin(yourChance, you, they - 1)));
    }

    private static Fraction shareOfThree(int you, int second, int third) {
        if (you == 0 || second == 0 || third == 0) {
            return you == 0 ? Fraction.ONE : Fraction.ZERO;
        }
        return shareOfThree(you - 1, second, third).plus(shareOfThree(you, second - 1, third))
                .plus(shareOfThree(you, second, third - 1)).times(new Fraction(1, 3));
    }

    @Test
    public void testHowSureIsThis() {
        // Your share at 2-1, if one of you wins a bit more often: you win the next one, or the one after that
        assertEquals(0.70, atLeastOnce(0.45), 0.005);
        assertEquals(0.75, atLeastOnce(0.50), 1e-12);
        assertEquals(0.80, atLeastOnce(0.55), 0.005);
        assertEquals(0.84, atLeastOnce(0.60), 1e-12);
    }

    private static double atLeastOnce(double chance) {
        return new jquanta.common.Probability(chance).atLeastOnce(2).value();
    }
}
