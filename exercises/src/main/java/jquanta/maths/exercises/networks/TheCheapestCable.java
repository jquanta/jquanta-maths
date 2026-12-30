package jquanta.maths.exercises.networks;

import jquanta.common.charts.SimpleDrawing;
import jquanta.common.maps.GeoPlace;
import jquanta.maths.graphs.Graph;
import jquanta.maths.graphs.Link;
import jquanta.maths.graphs.Path;
import jquanta.maths.graphs.WeightedGraph;
import jquanta.maths.graphs.WeightedLink;
import org.djunits.quantity.Length;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Solution: how do you connect eleven cities with as little cable as possible? And what if somebody cuts it?
 *
 * The assignment is in exercises/docs/networks/6_the_cheapest_cable.
 */
public class TheCheapestCable {

    /** The eleven cities of Friesland, in the order of the famous skating tour. */
    enum City {
        LEEUWARDEN(53.20, 5.80), SNEEK(53.03, 5.66), IJLST(53.01, 5.62), SLOTEN(52.89, 5.65), STAVOREN(52.88, 5.36),
        HINDELOOPEN(52.94, 5.40), WORKUM(52.98, 5.45), BOLSWARD(53.07, 5.53), HARLINGEN(53.17, 5.42), FRANEKER(53.19, 5.54),
        DOKKUM(53.33, 6.00);

        final GeoPlace place;

        City(double latitude, double longitude) {
            place = new GeoPlace(latitude, longitude);
        }
    }

    public static void main(String[] args) {
        System.out.println("Possible cables: " + allCables().size() + ", possible trees: " + possibleTrees(City.values().length));
        List<WeightedLink<City, Length>> cheapest = cheapest(allCables());
        cheapest.forEach(cable -> System.out.printf("  %s - %s: %.1f km%n", cable.from(), cable.to(), km(cable.weight())));
        WeightedGraph<City, Length> network = WeightedGraph.undirected(cheapest);
        System.out.printf("Together %.1f km. The library: %.1f km%n", km(network.total()),
                km(WeightedGraph.undirected(allCables()).minimumSpanningTree().total()));
        System.out.printf("Everything to Leeuwarden: %.1f km%n", km(star(City.LEEUWARDEN).total()));

        System.out.println("Cables that you can't miss: " + network.graph().bridges().size());
        for (Link<City> cable : network.graph().links()) {
            System.out.println("  Cut " + cable.from() + " - " + cable.to() + ": " + network.graph().without(cable).parts());
        }
        List<WeightedLink<City, Length>> backup = cheapestBackup(network);
        System.out.println("Cheapest backup:");
        backup.forEach(cable -> System.out.printf("  %s - %s: %.1f km%n", cable.from(), cable.to(), km(cable.weight())));
        WeightedGraph<City, Length> safe = with(network, backup);
        System.out.printf("Safe: %.1f km, cables that you can't miss: %d%n", km(safe.total()), safe.graph().bridges().size());
        WeightedGraph<City, Length> tour = tour();
        System.out.printf("The skating tour: %.1f km, cables that you can't miss: %d%n", km(tour.total()),
                tour.graph().bridges().size());
        System.out.printf("The shortest ring: %.1f km, %s%n", shortestRing().weight().si() / 1000, shortestRing().nodes());
        WeightedGraph<City, Length> best = shortestSafe();
        System.out.printf("The shortest safe network of all shapes: %.1f km. Is it the tour? %s%n", km(best.total()),
                Set.copyOf(best.graph().links()).equals(Set.copyOf(tour().graph().links())));
        System.out.printf("From Stavoren to Sloten: %.1f km through the tree, %.1f km in the safe network%n",
                km(network.shortestPath(City.STAVOREN, City.SLOTEN).orElseThrow().weight()),
                km(safe.shortestPath(City.STAVOREN, City.SLOTEN).orElseThrow().weight()));
        draw(network, backup).show();
    }

    static double km(Length length) {
        return length.si() / 1000;
    }

    static WeightedLink<City, Length> cable(City from, City to) {
        return new WeightedLink<>(from, to, from.place.distanceTo(to.place));
    }

    /** Between every two cities, in a straight line. */
    static List<WeightedLink<City, Length>> allCables() {
        List<WeightedLink<City, Length>> cables = new ArrayList<>();
        for (City from : City.values()) {
            for (City to : City.values()) {
                if (from.ordinal() < to.ordinal()) {
                    cables.add(cable(from, to));
                }
            }
        }
        return cables;
    }

    /** Cayley's formula: n to the power n - 2. */
    static BigInteger possibleTrees(int cities) {
        return BigInteger.valueOf(cities).pow(cities - 2);
    }

    /** Always the shortest cable that is left, unless the two cities are connected already. */
    static List<WeightedLink<City, Length>> cheapest(List<WeightedLink<City, Length>> cables) {
        Map<City, Integer> group = new EnumMap<>(City.class);
        for (City city : City.values()) {
            group.put(city, city.ordinal());
        }
        List<WeightedLink<City, Length>> chosen = new ArrayList<>();
        for (WeightedLink<City, Length> cable : cables.stream()
                .sorted(Comparator.comparingDouble((WeightedLink<City, Length> each) -> each.weight().si())).toList()) {
            int one = group.get(cable.from());
            int other = group.get(cable.to());
            if (one != other) {
                chosen.add(cable);
                // Two groups become one
                group.replaceAll((_, number) -> number == other ? one : number);
            }
        }
        return chosen;
    }

    /** One cable from the capital to every other city. */
    static WeightedGraph<City, Length> star(City middle) {
        return WeightedGraph.undirected(Arrays.stream(City.values()).filter(city -> city != middle)
                .map(city -> cable(middle, city)).toList());
    }

    /** A ring, in the order of the skating tour. */
    static WeightedGraph<City, Length> tour() {
        List<WeightedLink<City, Length>> cables = new ArrayList<>();
        for (City city : City.values()) {
            cables.add(cable(city, City.values()[(city.ordinal() + 1) % City.values().length]));
        }
        return WeightedGraph.undirected(cables);
    }

    /** Tries all rings, but stops as soon as one is longer than the best one so far. */
    static Path<City, Length> shortestRing() {
        return shortestRing(List.of(City.LEEUWARDEN), new Length(0, Length.Unit.km), null);
    }

    private static Path<City, Length> shortestRing(List<City> soFar, Length length, Path<City, Length> best) {
        if (best != null && length.ge(best.weight())) {
            return best;
        }
        City here = soFar.getLast();
        if (soFar.size() == City.values().length) {
            Length ring = length.add(here.place.distanceTo(soFar.getFirst().place));
            return best == null || ring.lt(best.weight()) ? new Path<>(soFar, ring) : best;
        }
        Path<City, Length> shortest = best;
        for (City next : City.values()) {
            if (!soFar.contains(next)) {
                List<City> longer = new ArrayList<>(soFar);
                longer.add(next);
                shortest = shortestRing(longer, length.add(here.place.distanceTo(next.place)), shortest);
            }
        }
        return shortest;
    }

    /** The shortest network of any shape that one cut never splits. Begins with the skating tour, and looks for a better one. */
    static WeightedGraph<City, Length> shortestSafe() {
        AnyShape search = new AnyShape();
        search.go();
        return WeightedGraph.undirected(search.best);
    }

    /** Takes every cable or leaves it out. But it stops as soon as the network can't get shorter than the best one so far. */
    private static final class AnyShape {

        /** The shortest cable first. */
        private final List<WeightedLink<City, Length>> cables = allCables().stream()
                .sorted(Comparator.comparingDouble((WeightedLink<City, Length> cable) -> cable.weight().si())).toList();

        /** For every cable: take it, leave it out, or null if we didn't decide yet. */
        private final Boolean[] take = new Boolean[cables.size()];

        private List<WeightedLink<City, Length>> best = tour().links();
        private double bestLength = tour().total().si();

        void go() {
            if (atLeast() >= bestLength - 1e-6) {
                return;
            }
            List<WeightedLink<City, Length>> taken = IntStream.range(0, take.length).filter(i -> take[i] == Boolean.TRUE)
                    .mapToObj(cables::get).toList();
            City alone = Arrays.stream(City.values()).filter(city -> cablesOf(city, taken) < 2).findFirst().orElse(null);
            if (alone == null && isSafe(taken)) {
                best = taken;
                bestLength = taken.stream().mapToDouble(cable -> cable.weight().si()).sum();
                return;
            }
            for (int i = 0; i < take.length; i++) {
                if (take[i] == null && (alone == null || touches(cables.get(i), alone))) {
                    take[i] = true;
                    go();
                    take[i] = false;
                    go();
                    take[i] = null;
                    return;
                }
            }
        }

        /**
         * Every city needs two cables. So add up all that a city has, or else the two shortest that it can still get. Every cable
         * has two ends, so half of that is less than any network from here.
         */
        private double atLeast() {
            double sum = 0;
            for (City city : City.values()) {
                int ends = 0;
                for (int i = 0; i < take.length; i++) {
                    if (take[i] == Boolean.TRUE && touches(cables.get(i), city)) {
                        sum += cables.get(i).weight().si();
                        ends++;
                    }
                }
                for (int i = 0; i < take.length && ends < 2; i++) {
                    if (take[i] == null && touches(cables.get(i), city)) {
                        sum += cables.get(i).weight().si();
                        ends++;
                    }
                }
                if (ends < 2) {
                    return Double.POSITIVE_INFINITY;
                }
            }
            return sum / 2;
        }

        private static boolean touches(WeightedLink<City, Length> cable, City city) {
            return cable.from() == city || cable.to() == city;
        }

        private static long cablesOf(City city, List<WeightedLink<City, Length>> cables) {
            return cables.stream().filter(cable -> touches(cable, city)).count();
        }

        private static boolean isSafe(List<WeightedLink<City, Length>> cables) {
            Graph<City> graph = WeightedGraph.undirected(cables).graph();
            return graph.nodes().size() == City.values().length && graph.isConnected() && graph.bridges().isEmpty();
        }
    }

    static WeightedGraph<City, Length> with(WeightedGraph<City, Length> network, List<WeightedLink<City, Length>> more) {
        List<WeightedLink<City, Length>> all = new ArrayList<>(network.links());
        all.addAll(more);
        return WeightedGraph.undirected(all);
    }

    /** Tries all groups of extra cables, until one cut never splits the network. Which group is the shortest? */
    static List<WeightedLink<City, Length>> cheapestBackup(WeightedGraph<City, Length> network) {
        List<WeightedLink<City, Length>> left = allCables().stream()
                .filter(cable -> !network.graph().hasLink(cable.from(), cable.to()))
                .sorted(Comparator.comparingDouble((WeightedLink<City, Length> cable) -> cable.weight().si())).toList();
        Search search = new Search(network.graph(), left);
        search.go(0, new ArrayList<>(), 0);
        return search.best;
    }

    private static final class Search {

        private final Graph<City> tree;
        private final List<WeightedLink<City, Length>> cables;
        private List<WeightedLink<City, Length>> best = List.of();
        private double bestLength = Double.POSITIVE_INFINITY;

        Search(Graph<City> tree, List<WeightedLink<City, Length>> cables) {
            this.tree = tree;
            this.cables = cables;
        }

        /** The cables are sorted. So if this one makes it too long, all later ones do too. */
        void go(int next, List<WeightedLink<City, Length>> chosen, double length) {
            if (isSafe(chosen)) {
                best = List.copyOf(chosen);
                bestLength = length;
                return;
            }
            for (int i = next; i < cables.size() && length + cables.get(i).weight().si() < bestLength; i++) {
                chosen.add(cables.get(i));
                go(i + 1, chosen, length + cables.get(i).weight().si());
                chosen.removeLast();
            }
        }

        private boolean isSafe(List<WeightedLink<City, Length>> chosen) {
            List<Link<City>> all = new ArrayList<>(tree.links());
            chosen.forEach(cable -> all.add(cable.link()));
            return Graph.undirected(all).bridges().isEmpty();
        }
    }

    static SimpleDrawing draw(WeightedGraph<City, Length> network, List<WeightedLink<City, Length>> backup) {
        SimpleDrawing drawing = new SimpleDrawing("The cheapest cable, with backup");
        for (WeightedLink<City, Length> cable : with(network, backup).links()) {
            String name = (backup.contains(cable) ? "Backup " : "Cable ") + cable.link();
            for (City city : List.of(cable.from(), cable.to())) {
                // This far north, a degree to the east is only 0.6 times as long as one to the north
                drawing.addPoint(name, 0.6 * city.place.longitude(), city.place.latitude());
            }
        }
        return drawing;
    }
}
