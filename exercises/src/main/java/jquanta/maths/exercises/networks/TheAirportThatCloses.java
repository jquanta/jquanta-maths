package jquanta.maths.exercises.networks;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.graphs.Centrality;
import jquanta.maths.graphs.Graph;
import jquanta.maths.graphs.Link;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Solution: which network survives a storm, and which one survives an attack?
 *
 * The assignment is in exercises/docs/networks/5_the_airport_that_closes.
 */
public class TheAirportThatCloses {

    static final int SIDE = 20;
    static final int AIRPORTS = SIDE * SIDE;

    /** A small airport usually has one route, and sometimes two. */
    static final Probability SECOND_ROUTE = new Probability(0.3);

    /** 5% of all airports. */
    static final int CLOSED = AIRPORTS / 20;

    static final int TRIES = 200;

    public static void main(String[] args) {
        Random random = new Random(1);
        Graph<Integer> hubs = hubs(random);
        System.out.println("Grid: " + grid() + ", " + grid().averageSteps() + " steps on average");
        System.out.println("Hubs: " + hubs + ", " + hubs.averageSteps() + " steps on average");
        System.out.println("The largest hubs have " + Centrality.DEGREE.order(hubs).stream().limit(5).map(hubs::degree).toList()
                + " routes, and " + hubs.nodes().stream().filter(airport -> hubs.degree(airport) == 1).count()
                + " airports have one");

        for (int closed : new int[] {1, CLOSED, 2 * CLOSED}) {
            System.out.printf("%d closed: grid %.1f%% by accident, %.1f%% by attack, hubs %.1f%% by accident, %.1f%% by attack%n",
                    closed, 100 * accident(Kind.GRID, closed, random), 100 * attack(Kind.GRID, closed, random),
                    100 * accident(Kind.HUBS, closed, random), 100 * attack(Kind.HUBS, closed, random));
        }
        System.out.printf("With a second route everywhere: %.1f%% by attack, for %.0f routes more%n",
                100 * attack(Kind.BACKUP, CLOSED, random), moreRoutes(random));
        System.out.printf("Close one whole row of the grid: %.1f%%%n", 100 * together(grid().withoutNodes(row(SIDE / 2))));
        System.out.printf("A smarter attack on the hubs: %.1f%% if you count again each time, %.1f%% with the shortest ways%n",
                100 * smartAttack(random), 100 * betweennessAttack(random));
        System.out.printf("Guard the 5 largest hubs: %.1f%% after the attack%n", 100 * guarded(5, random));
        draw(random).show();
    }

    /** Close one airport, count the routes of all others again, and then choose the next one. */
    static double smartAttack(Random random) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            Graph<Integer> graph = hubs(random);
            for (int closed = 0; closed < CLOSED; closed++) {
                graph = graph.withoutNodes(Centrality.DEGREE.order(graph).subList(0, 1));
            }
            sum += together(graph);
        }
        return sum / TRIES;
    }

    /** Close the airports that are most often on the shortest way between two others. */
    static double betweennessAttack(Random random) {
        double sum = 0;
        // Finding all shortest ways takes long, so fewer tries
        int tries = TRIES / 4;
        for (int i = 0; i < tries; i++) {
            Graph<Integer> graph = hubs(random);
            sum += together(graph.withoutNodes(Centrality.BETWEENNESS.order(graph).subList(0, CLOSED)));
        }
        return sum / tries;
    }

    /** Nobody can close the largest ones, because there is a guard. So the attack takes the 20 after those. */
    static double guarded(int guards, Random random) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            Graph<Integer> graph = hubs(random);
            sum += together(graph.withoutNodes(Centrality.DEGREE.order(graph).subList(guards, guards + CLOSED)));
        }
        return sum / TRIES;
    }

    /** Every airport has routes to the nearest ones: north, east, south and west. */
    static Graph<Integer> grid() {
        List<Link<Integer>> routes = new ArrayList<>();
        for (int airport = 0; airport < AIRPORTS; airport++) {
            if (airport % SIDE < SIDE - 1) {
                routes.add(new Link<>(airport, airport + 1));
            }
            if (airport + SIDE < AIRPORTS) {
                routes.add(new Link<>(airport, airport + SIDE));
            }
        }
        return Graph.undirected(routes);
    }

    /** The airports open one by one. The more routes an airport has, the more often a new one chooses it. */
    static Graph<Integer> hubs(Random random) {
        List<Link<Integer>> routes = new ArrayList<>(List.of(new Link<>(0, 1), new Link<>(1, 2), new Link<>(2, 0)));
        for (int airport = 3; airport < AIRPORTS; airport++) {
            int wanted = random.nextDouble() < SECOND_ROUTE.value() ? 2 : 1;
            Set<Integer> to = new LinkedHashSet<>();
            while (to.size() < wanted) {
                Link<Integer> route = routes.get(random.nextInt(routes.size()));
                to.add(random.nextBoolean() ? route.from() : route.to());
            }
            for (int other : to) {
                routes.add(new Link<>(airport, other));
            }
        }
        return Graph.undirected(routes);
    }

    /** Every airport with only one route gets a second one, to a random other airport. */
    static Graph<Integer> withBackup(Graph<Integer> graph, Random random) {
        List<Link<Integer>> routes = new ArrayList<>(graph.links());
        for (int airport : graph.nodes()) {
            if (graph.degree(airport) == 1) {
                int other = random.nextInt(AIRPORTS);
                while (other == airport || graph.hasLink(airport, other)) {
                    other = random.nextInt(AIRPORTS);
                }
                routes.add(new Link<>(airport, other));
            }
        }
        return Graph.undirected(routes);
    }

    static double moreRoutes(Random random) {
        return IntStream.range(0, TRIES).mapToObj(_ -> hubs(random))
                .mapToLong(graph -> graph.nodes().stream().filter(airport -> graph.degree(airport) == 1).count())
                .average().orElseThrow();
    }

    enum Kind {
        GRID, HUBS, BACKUP;

        Graph<Integer> make(Random random) {
            return switch (this) {
                case GRID -> grid();
                case HUBS -> hubs(random);
                case BACKUP -> withBackup(hubs(random), random);
            };
        }
    }

    /** Of the airports that are still open, which part is in the largest group? In a group, you can travel everywhere. */
    static double together(Graph<Integer> graph) {
        return (double) graph.parts().getFirst().size() / graph.nodes().size();
    }

    /** Random airports close, because of a storm or a power cut. */
    static double accident(Kind kind, int closed, Random random) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            Graph<Integer> graph = kind.make(random);
            List<Integer> airports = new ArrayList<>(graph.nodes());
            Collections.shuffle(airports, random);
            sum += together(graph.withoutNodes(airports.subList(0, closed)));
        }
        return sum / TRIES;
    }

    /** The airports with the most routes close. */
    static double attack(Kind kind, int closed, Random random) {
        double sum = 0;
        for (int i = 0; i < TRIES; i++) {
            Graph<Integer> graph = kind.make(random);
            sum += together(graph.withoutNodes(Centrality.DEGREE.order(graph).subList(0, closed)));
        }
        return sum / TRIES;
    }

    static List<Integer> row(int row) {
        return IntStream.range(row * SIDE, (row + 1) * SIDE).boxed().toList();
    }

    static SimpleChart draw(Random random) {
        SimpleChart chart = new SimpleChart("Bad luck, or an attack?");
        chart.setXAxis("Airports that close (%)");
        chart.setYAxis("Still connected (%)");
        for (int closed = 0; closed <= 60; closed += 4) {
            double part = 100.0 * closed / AIRPORTS;
            chart.addPoint("Hubs, attack", part, 100 * attack(Kind.HUBS, closed, random));
            chart.addPoint("Hubs, bad luck", part, 100 * accident(Kind.HUBS, closed, random));
            chart.addPoint("Grid, bad luck", part, 100 * accident(Kind.GRID, closed, random));
        }
        return chart;
    }
}
