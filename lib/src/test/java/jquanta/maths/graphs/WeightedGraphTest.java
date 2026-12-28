package jquanta.maths.graphs;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Power;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** How far, how long, and how much cable? */
public class WeightedGraphTest {

    private static final WeightedGraph<String, Length> ROADS = WeightedGraph.undirected(List.of(
            km("a", "b", 4), km("a", "c", 1), km("c", "b", 2), km("b", "d", 5), km("c", "d", 8)));

    @Test
    public void testShortestPath() {
        Path<String, Length> path = ROADS.shortestPath("a", "d").orElseThrow();
        assertEquals(List.of("a", "c", "b", "d"), path.nodes());
        assertEquals(3, path.steps());
        assertEquals(8000, path.weight().si(), 1e-9);
        assertEquals(Length.Unit.km, path.weight().getDisplayUnit());
        assertEquals(0, ROADS.shortestPath("a", "a").orElseThrow().weight().si());
    }

    /** The one with the fewest links isn't the fastest one, and one way is not the way back. */
    @Test
    public void testOneWay() {
        WeightedGraph<String, Duration> streets = WeightedGraph.directed(List.of(
                new WeightedLink<>("a", "b", new Duration(10, Duration.Unit.min)),
                new WeightedLink<>("a", "c", new Duration(120, Duration.Unit.s)),
                new WeightedLink<>("c", "b", new Duration(3, Duration.Unit.min))));
        assertEquals(300, streets.shortestPath("a", "b").orElseThrow().weight().si(), 1e-9);
        assertEquals(Optional.empty(), streets.shortestPath("b", "a"));
        assertThrows(IllegalStateException.class, streets::minimumSpanningTree);
    }

    @Test
    public void testSpanningTree() {
        WeightedGraph<String, Length> tree = ROADS.minimumSpanningTree();
        assertEquals(List.of(km("a", "c", 1), km("c", "b", 2), km("b", "d", 5)), tree.links());
        assertEquals(8000, tree.total().si(), 1e-9);
        assertEquals(3, tree.graph().bridges().size());
        assertEquals(0, tree.with(km("a", "d", 9)).graph().bridges().size());
    }

    /** Compare with all ways, and with all possible trees, in small random networks. */
    @Test
    public void testSameAsTryingAll() {
        Random random = new Random(1);
        for (int i = 0; i < 100; i++) {
            List<WeightedLink<Integer, Power>> links = new ArrayList<>();
            for (int one = 0; one < 5; one++) {
                for (int other = one + 1; other < 5; other++) {
                    if (random.nextInt(4) > 0) {
                        links.add(new WeightedLink<>(one, other, new Power(random.nextInt(20), Power.Unit.kW)));
                    }
                }
            }
            WeightedGraph<Integer, Power> graph = WeightedGraph.undirected(links);
            for (int from : graph.graph().nodes()) {
                for (int to : graph.graph().nodes()) {
                    double best = bestWay(graph, to, List.of(from), 0);
                    assertEquals(best, graph.shortestPath(from, to).map(path -> path.weight().si())
                            .orElse(Double.POSITIVE_INFINITY), 1e-6);
                }
            }
            if (graph.graph().isConnected()) {
                assertEquals(bestTree(graph), graph.minimumSpanningTree().total().si(), 1e-6);
            }
        }
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> km("a", "b", -1));
        assertThrows(IllegalArgumentException.class, () -> km("a", "b", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> km("a", "a", 1));
        assertThrows(IllegalArgumentException.class, () -> ROADS.with(km("b", "a", 3)));
        assertThrows(IllegalArgumentException.class, () -> ROADS.weight("a", "d"));
        assertThrows(IllegalArgumentException.class, () -> WeightedGraph.undirected(List.<WeightedLink<String, Length>>of()));
        assertThrows(IllegalStateException.class, WeightedGraph.undirected(List.of(km("a", "b", 1), km("c", "d", 1)))::minimumSpanningTree);
    }

    private static WeightedLink<String, Length> km(String from, String to, double km) {
        return new WeightedLink<>(from, to, new Length(km, Length.Unit.km));
    }

    private static double bestWay(WeightedGraph<Integer, Power> graph, int to, List<Integer> way, double weight) {
        int here = way.getLast();
        if (here == to) {
            return weight;
        }
        double best = Double.POSITIVE_INFINITY;
        for (int next : graph.graph().neighbors(here)) {
            if (!way.contains(next)) {
                List<Integer> more = new ArrayList<>(way);
                more.add(next);
                best = Math.min(best, bestWay(graph, to, more, weight + graph.weight(here, next).si()));
            }
        }
        return best;
    }

    private static double bestTree(WeightedGraph<Integer, Power> graph) {
        double best = Double.POSITIVE_INFINITY;
        int nodes = graph.graph().nodes().size();
        for (int choice = 1; choice < 1 << graph.links().size(); choice++) {
            if (Integer.bitCount(choice) == nodes - 1) {
                int chosen = choice;
                List<WeightedLink<Integer, Power>> links = IntStream.range(0, graph.links().size())
                        .filter(link -> (chosen >> link & 1) == 1).mapToObj(graph.links()::get).toList();
                WeightedGraph<Integer, Power> tree = WeightedGraph.undirected(links);
                if (tree.graph().nodes().size() == nodes && tree.graph().isConnected()) {
                    best = Math.min(best, tree.total().si());
                }
            }
        }
        return best;
    }
}
