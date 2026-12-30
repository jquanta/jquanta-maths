package jquanta.maths.exercises.level2;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.voting.Ballots;
import jquanta.maths.voting.Condorcet;
import jquanta.maths.voting.SingleWinner;
import jquanta.maths.voting.Tally;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static jquanta.maths.exercises.level2.WhoWonTheVote.Trip.*;

/**
 * Solution: 55 students vote about the school trip. Who won?
 *
 * The assignment is in exercises/docs/level-2/8_who_won_the_vote.
 */
public class WhoWonTheVote {

    enum Trip {
        AQUARIUM, BEACH, CASTLE, DANCING, ESCAPE_ROOM
    }

    static final Ballots<Trip> SCHOOL = Ballots.of(Map.of(
            List.of(AQUARIUM, DANCING, ESCAPE_ROOM, CASTLE, BEACH), 18,
            List.of(BEACH, ESCAPE_ROOM, DANCING, CASTLE, AQUARIUM), 12,
            List.of(CASTLE, BEACH, ESCAPE_ROOM, DANCING, AQUARIUM), 10,
            List.of(DANCING, CASTLE, ESCAPE_ROOM, BEACH, AQUARIUM), 9,
            List.of(ESCAPE_ROOM, BEACH, DANCING, CASTLE, AQUARIUM), 4,
            List.of(ESCAPE_ROOM, CASTLE, DANCING, BEACH, AQUARIUM), 2));

    static final Ballots<Trip> FRIENDS = Ballots.of(List.of(
            List.of(AQUARIUM, BEACH, CASTLE), List.of(BEACH, CASTLE, AQUARIUM), List.of(CASTLE, AQUARIUM, BEACH)));

    /** Three of the five voters like the Aquarium best. */
    static final Ballots<Trip> MORE_THAN_HALF = Ballots.of(Map.of(
            List.of(AQUARIUM, BEACH, CASTLE), 3, List.of(BEACH, CASTLE, AQUARIUM), 2));

    static final int CLASSES = 5_000;

    public static void main(String[] args) {
        System.out.println("First choices: " + SCHOOL.firstChoices().votes());
        System.out.println("Most first choices: " + mostVotes(SCHOOL));
        System.out.println("Two rounds: " + twoRounds(SCHOOL));
        System.out.println("One leaves every time: " + lastOneLeaves(SCHOOL));
        System.out.println("Points: " + points(SCHOOL).votes());
        System.out.println("Two by two: " + beatsEverybody(SCHOOL));
        for (Trip other : Trip.values()) {
            if (other != ESCAPE_ROOM) {
                System.out.println("  against " + other + ": " + SCHOOL.prefer(ESCAPE_ROOM, other)
                        + " to " + SCHOOL.prefer(other, ESCAPE_ROOM));
            }
        }
        for (SingleWinner method : SingleWinner.values()) {
            System.out.println("The library, " + method + ": " + method.winner(SCHOOL));
        }

        System.out.println("Three friends: " + beatsEverybody(FRIENDS) + ", in a circle: " + Condorcet.topGroup(FRIENDS));
        Random random = new Random(1);
        for (int trips = 3; trips <= 7; trips++) {
            System.out.println(trips + " trips, no winner: " + noWinner(trips, 101, random));
        }

        System.out.println("The fans of the beach put dancing last: " + points(tactical()).votes());
        for (Trip closed : Trip.values()) {
            System.out.println("Without " + closed + ", points: " + points(SCHOOL.only(trip -> trip != closed)).votes());
        }
        System.out.println("More than half likes the Aquarium best, points: " + points(MORE_THAN_HALF).votes());
        System.out.println("Everybody approves the first two: " + approvals(SCHOOL, 2));
        drawCircles(random).show();
    }

    /** Extra challenge: every voter approves the first few trips of the ballot. */
    static Map<Trip, Integer> approvals(Ballots<Trip> ballots, int approved) {
        Map<Trip, Integer> votes = new LinkedHashMap<>();
        ballots.orders().forEach((order, voters) ->
                order.stream().limit(approved).forEach(trip -> votes.merge(trip, voters, Integer::sum)));
        return votes;
    }

    /** Step 1: the most first choices. */
    static Trip mostVotes(Ballots<Trip> ballots) {
        Tally<Trip> first = ballots.firstChoices();
        Trip best = null;
        for (Trip trip : ballots.candidates()) {
            if (best == null || first.of(trip) > first.of(best)) {
                best = trip;
            }
        }
        return best;
    }

    /** Step 2: a second round, for the best two. */
    static Trip twoRounds(Ballots<Trip> ballots) {
        List<Trip> two = ballots.firstChoices().top(2);
        return mostVotes(ballots.only(two::contains));
    }

    /** Step 3: the one with the fewest first choices leaves, until there is only one. */
    static Trip lastOneLeaves(Ballots<Trip> ballots) {
        Ballots<Trip> left = ballots;
        while (left.candidates().size() > 1) {
            Trip last = null;
            for (Trip trip : left.candidates()) {
                if (last == null || left.firstChoices().of(trip) < left.firstChoices().of(last)) {
                    last = trip;
                }
            }
            Trip leaves = last;
            left = left.only(trip -> trip != leaves);
        }
        return left.candidates().iterator().next();
    }

    /** Step 4: with five trips, 4 points for the first one, and 0 for the last one. */
    static Tally<Trip> points(Ballots<Trip> ballots) {
        Map<Trip, Long> points = new LinkedHashMap<>();
        ballots.orders().forEach((order, voters) -> {
            for (int place = 0; place < order.size(); place++) {
                points.merge(order.get(place), (long) voters * (order.size() - 1 - place), Long::sum);
            }
        });
        return Tally.of(points);
    }

    /** Step 5: who wins every match of two? Maybe nobody. */
    static <T> Optional<T> beatsEverybody(Ballots<T> ballots) {
        for (T trip : ballots.candidates()) {
            boolean all = true;
            for (T other : ballots.candidates()) {
                if (!trip.equals(other) && ballots.prefer(trip, other) <= ballots.prefer(other, trip)) {
                    all = false;
                }
            }
            if (all) {
                return Optional.of(trip);
            }
        }
        return Optional.empty();
    }

    /** Step 6: every voter has a random order. How often does nobody beat all others? */
    static Probability noWinner(int trips, int voters, Random random) {
        int none = 0;
        for (int i = 0; i < CLASSES; i++) {
            none += beatsEverybody(randomBallots(trips, voters, random)).isEmpty() ? 1 : 0;
        }
        return Probability.of(none, CLASSES);
    }

    static Ballots<Integer> randomBallots(int trips, int voters, Random random) {
        List<List<Integer>> all = new ArrayList<>();
        for (int voter = 0; voter < voters; voter++) {
            List<Integer> order = new ArrayList<>();
            for (int trip = 0; trip < trips; trip++) {
                order.add(trip);
            }
            Collections.shuffle(order, random);
            all.add(order);
        }
        return Ballots.of(all);
    }

    /** Step 7: the 12 fans of the beach put dancing last. They don't really think so. */
    static Ballots<Trip> tactical() {
        return Ballots.of(Map.of(
                List.of(AQUARIUM, DANCING, ESCAPE_ROOM, CASTLE, BEACH), 18,
                List.of(BEACH, ESCAPE_ROOM, CASTLE, AQUARIUM, DANCING), 12,
                List.of(CASTLE, BEACH, ESCAPE_ROOM, DANCING, AQUARIUM), 10,
                List.of(DANCING, CASTLE, ESCAPE_ROOM, BEACH, AQUARIUM), 9,
                List.of(ESCAPE_ROOM, BEACH, DANCING, CASTLE, AQUARIUM), 4,
                List.of(ESCAPE_ROOM, CASTLE, DANCING, BEACH, AQUARIUM), 2));
    }

    static SimpleChart drawCircles(Random random) {
        SimpleChart chart = new SimpleChart("More choices, more often no winner");
        chart.setXAxis("Number of trips");
        chart.setYAxis("No trip beats all others (%)");
        for (int trips = 2; trips <= 10; trips++) {
            chart.addPoint("101 voters", trips, 100 * noWinner(trips, 101, random).value());
        }
        return chart;
    }
}
