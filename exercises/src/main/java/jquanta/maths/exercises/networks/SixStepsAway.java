package jquanta.maths.exercises.networks;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.common.charts.SimpleDrawing;
import jquanta.maths.graphs.Graph;
import jquanta.maths.graphs.Link;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Solution: how can everybody on Earth be only a few steps away from you?
 *
 * The assignment is in exercises/docs/networks/2_six_steps_away.
 */
public class SixStepsAway {

    static final int PEOPLE = 100;

    static final int TRIES = 100;

    /** How likely you catch the flu from an ill friend, each day. */
    static final Probability CATCH = new Probability(0.3);

    public static void main(String[] args) {
        Graph<Integer> ring = ring(PEOPLE);
        System.out.println("The ring: " + ring + ", from 0 to 50 in " + ring.stepsFrom(0).get(50) + " steps");
        System.out.printf("On average: %.2f steps%n", ring.averageSteps());

        Random random = new Random(1);
        for (int moved : new int[] {1, 2, 5, 10, 20, 40, 200}) {
            System.out.printf("%d of 200 friendships moved: %.2f steps%n", moved, meanSteps(PEOPLE, moved, random));
        }
        System.out.printf("Friends of friends who know each other: %.0f%% in the ring, %.0f%% after 10, %.0f%% after 200%n",
                100 * friendsKnowEachOther(ring), 100 * meanKnowing(10, random), 100 * meanKnowing(200, random));
        for (int people : new int[] {100, 1000}) {
            System.out.printf("%d people: %.1f steps in the ring, %.1f after moving 5%%%n",
                    people, ring(people).averageSteps(), connected(people, people / 10, random).averageSteps());
        }
        System.out.printf("Nobody moves, but 10 people make an extra friend: %.1f steps%n", meanStepsWithExtra(10, random));
        System.out.printf("Half of the people have been ill after %.0f days in the ring, and %.0f days after 10 moves%n",
                daysUntilHalfIsIll(0, random), daysUntilHalfIsIll(10, random));
        draw(ring, "The ring").show();
        draw(connected(PEOPLE, 10, random), "Ten friendships moved").show();
        drawCollapse(random).show();
    }

    /** Everybody knows two neighbors on the left and two on the right. */
    static List<Link<Integer>> neighbors(int people) {
        List<Link<Integer>> links = new ArrayList<>();
        for (int person = 0; person < people; person++) {
            links.add(new Link<>(person, (person + 1) % people));
            links.add(new Link<>(person, (person + 2) % people));
        }
        return links;
    }

    static Graph<Integer> ring(int people) {
        return Graph.undirected(neighbors(people));
    }

    /** So many different people stop seeing one neighbor, and make a friend at a random place instead. */
    static Graph<Integer> moved(int people, int moved, Random random) {
        Graph<Integer> graph = ring(people);
        List<Link<Integer>> old = new ArrayList<>(neighbors(people));
        Collections.shuffle(old, random);
        for (Link<Integer> link : old.subList(0, moved)) {
            int friend = random.nextInt(people);
            while (friend == link.from() || graph.hasLink(link.from(), friend)) {
                friend = random.nextInt(people);
            }
            graph = graph.without(link).with(new Link<>(link.from(), friend));
        }
        return graph;
    }

    /** Very rarely, a group loses everybody else. Then it tries again. */
    static Graph<Integer> connected(int people, int moved, Random random) {
        Graph<Integer> graph = moved(people, moved, random);
        while (!graph.isConnected()) {
            graph = moved(people, moved, random);
        }
        return graph;
    }

    static double meanSteps(int people, int moved, Random random) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            sum += connected(people, moved, random).averageSteps();
        }
        return sum / TRIES;
    }

    /** Nobody moves away. So many extra friendships come, between two random people. */
    static Graph<Integer> withExtra(int extra, Random random) {
        Graph<Integer> graph = ring(PEOPLE);
        while (graph.links().size() < 2 * PEOPLE + extra) {
            int one = random.nextInt(PEOPLE);
            int other = random.nextInt(PEOPLE);
            if (one != other && !graph.hasLink(one, other)) {
                graph = graph.with(new Link<>(one, other));
            }
        }
        return graph;
    }

    static double meanStepsWithExtra(int extra, Random random) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            sum += withExtra(extra, random).averageSteps();
        }
        return sum / TRIES;
    }

    /** The flu of the first exercise, but easier to catch. Counts only the outbreaks that reach half of the people. */
    static double daysUntilHalfIsIll(int moved, Random random) {
        double sum = 0;
        int outbreaks = 0;
        while (outbreaks < 5 * TRIES) {
            List<Set<Integer>> days = MoreFriendsThanYou.outbreak(connected(PEOPLE, moved, random), Set.of(), CATCH, random);
            int ill = 0;
            for (int day = 0; day < days.size(); day++) {
                ill += days.get(day).size();
                if (2 * ill >= PEOPLE) {
                    sum += day;
                    outbreaks++;
                    break;
                }
            }
        }
        return sum / outbreaks;
    }

    /** Take two friends of the same person. How often do they know each other too? */
    static double friendsKnowEachOther(Graph<Integer> graph) {
        int pairs = 0;
        int know = 0;
        for (int person : graph.nodes()) {
            List<Integer> friends = List.copyOf(graph.neighbors(person));
            for (int i = 0; i < friends.size(); i++) {
                for (int j = 0; j < i; j++) {
                    pairs++;
                    know += graph.hasLink(friends.get(i), friends.get(j)) ? 1 : 0;
                }
            }
        }
        return (double) know / pairs;
    }

    static double meanKnowing(int moved, Random random) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            sum += friendsKnowEachOther(connected(PEOPLE, moved, random));
        }
        return sum / TRIES;
    }

    static SimpleDrawing draw(Graph<Integer> graph, String title) {
        SimpleDrawing drawing = new SimpleDrawing(title);
        int size = graph.nodes().size();
        for (Link<Integer> link : graph.links()) {
            for (int person : List.of(link.from(), link.to())) {
                double angle = 2 * Math.PI * person / size;
                drawing.addPoint(link.toString(), Math.sin(angle), Math.cos(angle));
            }
        }
        return drawing;
    }

    static SimpleChart drawCollapse(Random random) {
        SimpleChart chart = new SimpleChart("A few shortcuts are enough");
        chart.setXAxis("Friendships that moved (%)");
        chart.setYAxis("Average number of steps");
        for (int moved = 0; moved <= 60; moved += moved < 10 ? 1 : 5) {
            chart.addPoint("100 people", moved / 2.0, meanSteps(PEOPLE, moved, random));
        }
        return chart;
    }
}
