package jquanta.maths.exercises.level2;

import jquanta.common.Probability;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Solution: which of these three dice is the best?
 *
 * The assignment is in exercises/docs/level-2/1_dice_that_beat_each_other.
 */
public class DiceThatBeatEachOther {

    /** A die with six sides, which can have any numbers. */
    record Die(String color, List<Integer> sides) {

        Die {
            if (sides.size() != 6) {
                throw new IllegalArgumentException("A die has 6 sides");
            }
            // A copy that nobody can change anymore
            sides = List.copyOf(sides);
        }

        int roll(Random random) {
            return sides.get(random.nextInt(6));
        }

        /** The chance that this die rolls a higher number than the other one. */
        Probability beats(Die other) {
            int wins = 0;
            for (int mine : sides) {
                for (int theirs : other.sides) {
                    if (mine > theirs) {
                        wins++;
                    }
                }
            }
            return Probability.of(wins, 36);
        }

        @Override
        public String toString() {
            return color;
        }
    }

    static final Die RED = new Die("red", List.of(2, 2, 4, 4, 9, 9));
    static final Die BLUE = new Die("blue", List.of(1, 1, 6, 6, 8, 8));
    static final Die GREEN = new Die("green", List.of(3, 3, 5, 5, 7, 7));

    static final List<Die> EFRON = List.of(
            new Die("A", List.of(4, 4, 4, 4, 0, 0)),
            new Die("B", List.of(3, 3, 3, 3, 3, 3)),
            new Die("C", List.of(6, 6, 2, 2, 2, 2)),
            new Die("D", List.of(5, 5, 5, 1, 1, 1)));

    static final List<Die> NORMAL_NUMBERS = List.of(
            new Die("A", List.of(1, 4, 4, 4, 4, 4)),
            new Die("B", List.of(3, 3, 3, 3, 3, 6)),
            new Die("C", List.of(2, 2, 2, 5, 5, 5)));

    public static void main(String[] args) {
        Random random = new Random();

        System.out.println("Red beats blue, 100,000 times: " + simulate(RED, BLUE, 100_000, random));
        System.out.println("Red beats blue: " + RED.beats(BLUE));
        System.out.println("Blue beats green: " + BLUE.beats(GREEN));
        System.out.println("Green beats red: " + GREEN.beats(RED));

        for (List<Die> dice : List.of(List.of(RED, BLUE, GREEN), List.of(BLUE, GREEN, RED), List.of(GREEN, RED, BLUE))) {
            System.out.println("The best of " + dice + ": " + best(dice));
        }

        for (Die die : List.of(RED, BLUE, GREEN)) {
            System.out.println("They take " + die + ", you take " + answerTo(die, List.of(RED, BLUE, GREEN)));
        }
        for (int rolls : new int[] {1, 5, 25, 101}) {
            System.out.println("Red wins most of " + rolls + " rolls: " + winsMost(RED, BLUE, rolls, 100_000, random));
        }

        System.out.println("Exactly, of 25 rolls: " + exactWinsMost(RED, BLUE, 25));
        System.out.println("To win most of them with a chance of 95%, you need " + rollsNeeded(0.95) + " rolls");

        System.out.println("Two dice each. Red beats blue: " + beatsWithTwo(RED, BLUE) + ", and blue beats red: " + beatsWithTwo(BLUE, RED));
        System.out.println("Blue beats green: " + beatsWithTwo(BLUE, GREEN) + ", and green beats blue: " + beatsWithTwo(GREEN, BLUE));
        System.out.println("Green beats red: " + beatsWithTwo(GREEN, RED) + ", and red beats green: " + beatsWithTwo(RED, GREEN));

        for (List<Die> dice : List.of(EFRON, NORMAL_NUMBERS)) {
            for (int i = 0; i < dice.size(); i++) {
                Die next = dice.get((i + 1) % dice.size());
                System.out.println(dice.get(i) + " beats " + next + ": " + dice.get(i).beats(next));
            }
        }
    }

    static Probability simulate(Die mine, Die theirs, int rolls, Random random) {
        int wins = 0;
        for (int i = 0; i < rolls; i++) {
            if (mine.roll(random) > theirs.roll(random)) {
                wins++;
            }
        }
        return Probability.of(wins, rolls);
    }

    /** Lets Java sort the dice from weak to strong, and takes the last one. With these dice, that makes no sense! */
    static Die best(List<Die> dice) {
        Comparator<Die> weakToStrong = (a, b) -> Double.compare(a.beats(b).value(), b.beats(a).value());
        List<Die> sorted = new ArrayList<>(dice);
        sorted.sort(weakToStrong);
        return sorted.getLast();
    }

    /** The die with the best chance against the die that somebody else took. */
    static Die answerTo(Die theirs, List<Die> dice) {
        Die best = theirs;
        for (Die die : dice) {
            if (die.beats(theirs).value() > best.beats(theirs).value()) {
                best = die;
            }
        }
        return best;
    }

    /** The chance to win more than half of all rolls. */
    static Probability winsMost(Die mine, Die theirs, int rolls, int games, Random random) {
        int won = 0;
        for (int i = 0; i < games; i++) {
            if (simulate(mine, theirs, rolls, random).value() > 0.5) {
                won++;
            }
        }
        return Probability.of(won, games);
    }

    /** Both roll two dice of the same color, and add them up. */
    static Probability beatsWithTwo(Die mine, Die theirs) {
        int wins = 0;
        for (int a : mine.sides()) {
            for (int b : mine.sides()) {
                for (int c : theirs.sides()) {
                    for (int d : theirs.sides()) {
                        if (a + b > c + d) {
                            wins++;
                        }
                    }
                }
            }
        }
        return Probability.of(wins, 36 * 36);
    }

    /** The same as winsMost, without random numbers. chances[n] is the chance that you have won n of the rolls until now. */
    static Probability exactWinsMost(Die mine, Die theirs, int rolls) {
        double win = mine.beats(theirs).value();
        double[] chances = new double[rolls + 1];
        chances[0] = 1;
        for (int roll = 1; roll <= rolls; roll++) {
            for (int won = roll; won > 0; won--) {
                chances[won] = chances[won] * (1 - win) + chances[won - 1] * win;
            }
            chances[0] = chances[0] * (1 - win);
        }
        double most = 0;
        for (int won = rolls / 2 + 1; won <= rolls; won++) {
            most += chances[won];
        }
        return new Probability(most);
    }

    /** How many rolls, always an odd number, until red wins most of them against blue with this chance? */
    static int rollsNeeded(double chance) {
        int rolls = 1;
        while (exactWinsMost(RED, BLUE, rolls).value() < chance) {
            rolls += 2;
        }
        return rolls;
    }
}
