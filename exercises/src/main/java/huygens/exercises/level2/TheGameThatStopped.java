package huygens.exercises.level2;

import huygens.maths.chance.Probability;
import huygens.maths.numbers.Fraction;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Solution: you stop in the middle of a game. How do you share the money?
 *
 * The assignment is in exercises/docs/level-2/2_the_game_that_stopped.
 */
public class TheGameThatStopped {

    static final Fraction HALF = new Fraction(1, 2);
    static final Fraction COINS = new Fraction(64, 1);

    /** How many points both players still need to win. */
    record Game(int youNeed, int theyNeed) {

        Game {
            if (youNeed < 0 || theyNeed < 0 || youNeed + theyNeed == 0) {
                throw new IllegalArgumentException("This can't happen: " + youNeed + " and " + theyNeed);
            }
        }

        boolean youWon() {
            return youNeed == 0;
        }

        boolean theyWon() {
            return theyNeed == 0;
        }

        Game yourPoint() {
            return new Game(youNeed - 1, theyNeed);
        }

        Game theirPoint() {
            return new Game(youNeed, theyNeed - 1);
        }
    }

    private static final Map<Game, Fraction> KNOWN = new HashMap<>();

    public static void main(String[] args) {
        Game stopped = new Game(1, 2);
        System.out.println("If you play on: " + simulate(stopped, 100_000, new Random()));
        System.out.println("Your share: " + yourShare(stopped));

        for (Game game : new Game[] {new Game(3, 3), new Game(2, 3), new Game(1, 3), new Game(1, 2), new Game(2, 2)}) {
            System.out.println(game + ": " + yourShare(game) + ", so " + yourShare(game).times(COINS) + " coins");
        }

        System.out.println("1-0, first to 10: " + yourShareWithMemory(new Game(9, 10)).value());
        System.out.println("1-0, first to 30: " + yourShareWithMemory(new Game(29, 30)).value());

        for (int points : new int[] {3, 10, 14}) {
            long start = System.nanoTime();
            yourShare(new Game(points, points));
            System.out.println("First to " + points + " takes " + (System.nanoTime() - start) / 1_000_000 + " ms");
        }
        System.out.println("First to 30, with memory: " + yourShareWithMemory(new Game(30, 30)) + ", and now we know " + KNOWN.size());
        for (int points = 31; points < 40; points++) {
            try {
                yourShareWithMemory(new Game(points, points));
            } catch (ArithmeticException e) {
                System.out.println("First to " + points + ": " + e.getMessage());
                break;
            }
        }
    }

    /** Plays on until somebody wins, many times. */
    static Probability simulate(Game stopped, int times, Random random) {
        int wins = 0;
        for (int i = 0; i < times; i++) {
            Game game = stopped;
            while (!game.youWon() && !game.theyWon()) {
                game = random.nextBoolean() ? game.yourPoint() : game.theirPoint();
            }
            if (game.youWon()) {
                wins++;
            }
        }
        return Probability.of(wins, times);
    }

    /** Looks one point ahead: your share is exactly between what you get if you win it, and if you lose it. */
    static Fraction yourShare(Game game) {
        if (game.youWon()) {
            return Fraction.ONE;
        }
        if (game.theyWon()) {
            return Fraction.ZERO;
        }
        Fraction win = yourShare(game.yourPoint());
        Fraction lose = yourShare(game.theirPoint());
        return win.plus(lose).times(HALF);
    }

    /** The same, but it calculates every game only once. */
    static Fraction yourShareWithMemory(Game game) {
        if (game.youWon()) {
            return Fraction.ONE;
        }
        if (game.theyWon()) {
            return Fraction.ZERO;
        }
        if (!KNOWN.containsKey(game)) {
            Fraction win = yourShareWithMemory(game.yourPoint());
            Fraction lose = yourShareWithMemory(game.theirPoint());
            KNOWN.put(game, win.plus(lose).times(HALF));
        }
        return KNOWN.get(game);
    }
}
