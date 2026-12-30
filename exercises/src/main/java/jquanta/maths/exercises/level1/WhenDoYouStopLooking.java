package jquanta.maths.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Solution: you see one room after the other, and you can't go back. When do you say yes?
 *
 * The assignment is in exercises/docs/level-1/6_when_do_you_stop_looking.
 */
public class WhenDoYouStopLooking {

    /** A room to rent. The best one has place 1, but you only know that when you have seen them all. */
    record Room(int place) {

        /** The only question that you may ask while you are looking. */
        boolean isBetterThan(Room other) {
            return place < other.place;
        }
    }

    static final int ROOMS = 20;
    static final int TRIES = 100_000;

    public static void main(String[] args) {
        Random random = new Random();
        System.out.println("One row of rooms: " + randomRow(ROOMS, random));

        for (int skip = 0; skip < ROOMS; skip++) {
            System.out.printf("Only look at %2d: the best room in %s, exactly %s, on average place %.1f%n", skip,
                    simulate(ROOMS, skip, TRIES, random), exact(ROOMS, skip), meanPlace(ROOMS, skip, TRIES, random));
        }
        for (int rooms : new int[]{5, 10, 20, 50, 100, 1000}) {
            int skip = bestSkip(rooms);
            System.out.printf("%d rooms: only look at %d (%.0f%%), and you get the best one in %s%n", rooms, skip,
                    100.0 * skip / rooms, exact(rooms, skip));
        }
        System.out.println("Two rooms: " + exact(2, 0) + " or " + exact(2, 1));
        System.out.println("You only want one of the best three of 20: only look at " + bestSkipForTopThree(random));
        for (int skip : new int[]{7, 12}) {
            System.out.printf("If you may go back, and only look at %d: %s, exactly %s%n", skip,
                    simulateGoingBack(ROOMS, skip, TRIES, random), exactGoingBack(ROOMS, skip));
        }
        for (int rooms : new int[]{10, 30, 40}) {
            System.out.printf("You skip 7, but there are %d rooms: %s. The best was %s%n", rooms, exact(rooms, 7),
                    exact(rooms, bestSkip(rooms)));
        }
        drawChances(random).show();
    }

    /** Step 1: all rooms, in a random order. */
    static List<Room> randomRow(int rooms, Random random) {
        List<Room> row = new ArrayList<>();
        for (int place = 1; place <= rooms; place++) {
            row.add(new Room(place));
        }
        Collections.shuffle(row, random);
        return row;
    }

    /** Step 2: only looks at the first rooms, and then takes the first one that is better than all of those. */
    static Room choose(List<Room> row, int skip) {
        Room best = null;
        for (int i = 0; i < row.size(); i++) {
            Room room = row.get(i);
            if (best == null || room.isBetterThan(best)) {
                best = room;
                if (i >= skip) {
                    return room;
                }
            }
        }
        // Nothing better came, so you must take the last one
        return row.getLast();
    }

    /** Step 3: how often do you get the best one? */
    static Probability simulate(int rooms, int skip, int tries, Random random) {
        int best = 0;
        for (int i = 0; i < tries; i++) {
            if (choose(randomRow(rooms, random), skip).place() == 1) {
                best++;
            }
        }
        return Probability.of(best, tries);
    }

    /**
     * Step 5: the same without random numbers. The best room is equally likely to be number 1, 2, 3 and so on. If it is number
     * k, you get it when the best one of all rooms before it is one of those that you only looked at.
     */
    static Probability exact(int rooms, int skip) {
        if (skip == 0) {
            return Probability.of(1, rooms);
        }
        double sum = 0;
        for (int number = skip + 1; number <= rooms; number++) {
            sum += (double) skip / (number - 1);
        }
        return new Probability(sum / rooms);
    }

    static int bestSkip(int rooms) {
        int best = 0;
        for (int skip = 1; skip < rooms; skip++) {
            if (exact(rooms, skip).value() > exact(rooms, best).value()) {
                best = skip;
            }
        }
        return best;
    }

    /** Step 6: the average place of the room that you get. */
    static double meanPlace(int rooms, int skip, int tries, Random random) {
        long sum = 0;
        for (int i = 0; i < tries; i++) {
            sum += choose(randomRow(rooms, random), skip).place();
        }
        return (double) sum / tries;
    }

    /** Extra challenge: how often do you get one of the best three? */
    static Probability topThree(int rooms, int skip, int tries, Random random) {
        int good = 0;
        for (int i = 0; i < tries; i++) {
            if (choose(randomRow(rooms, random), skip).place() <= 3) {
                good++;
            }
        }
        return Probability.of(good, tries);
    }

    static int bestSkipForTopThree(Random random) {
        int best = 0;
        double highest = 0;
        for (int skip = 0; skip < ROOMS; skip++) {
            double chance = topThree(ROOMS, skip, TRIES, random).value();
            if (chance > highest) {
                highest = chance;
                best = skip;
            }
        }
        return best;
    }

    static SimpleChart drawChances(Random random) {
        SimpleChart chart = new SimpleChart("How many rooms do you only look at?");
        chart.setXAxis("Rooms that you only look at");
        chart.setYAxis("Chance to get the best room (%)");
        for (int skip = 0; skip < ROOMS; skip++) {
            chart.addPoint("20 rooms", skip, 100 * simulate(ROOMS, skip, TRIES, random).value());
        }
        return chart;
    }

    /** Extra challenge: if nothing better came, you ask for the best room that you skipped. Half of the time, it is still free. */
    static Probability simulateGoingBack(int rooms, int skip, int tries, Random random) {
        int best = 0;
        for (int i = 0; i < tries; i++) {
            List<Room> row = randomRow(rooms, random);
            boolean skippedTheBest = row.indexOf(new Room(1)) < skip;
            if (skippedTheBest ? random.nextBoolean() : choose(row, skip).place() == 1) {
                best++;
            }
        }
        return Probability.of(best, tries);
    }

    static Probability exactGoingBack(int rooms, int skip) {
        return new Probability(exact(rooms, skip).value() + 0.5 * skip / rooms);
    }
}
