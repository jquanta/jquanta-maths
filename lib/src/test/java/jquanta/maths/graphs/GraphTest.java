package jquanta.maths.graphs;

import jquanta.common.Probability;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** Who is connected to whom, how far, and who is in the middle? */
public class GraphTest {

    /** Two groups of friends: Cas and Dee are the only connection between them. */
    private static final Graph<String> FRIENDS = Graph.undirected(List.of(
            new Link<>("Ann", "Bob"), new Link<>("Bob", "Cas"), new Link<>("Cas", "Ann"), new Link<>("Cas", "Dee"),
            new Link<>("Dee", "Eva"), new Link<>("Eva", "Fay"), new Link<>("Fay", "Dee")));

    @Test
    public void testNeighbors() {
        assertEquals(Set.of("Ann", "Bob", "Dee"), FRIENDS.neighbors("Cas"));
        assertEquals(3, FRIENDS.degree("Cas"));
        assertTrue(FRIENDS.hasLink("Dee", "Cas"));
        assertFalse(FRIENDS.hasLink("Ann", "Eva"));
        assertEquals("an undirected graph with 6 nodes and 7 links", FRIENDS.toString());
    }

    /** There and back is the same link between friends, but not between pages. */
    @Test
    public void testDirection() {
        List<Link<String>> both = List.of(new Link<>("a", "b"), new Link<>("b", "a"), new Link<>("a", "b"));
        assertEquals(1, Graph.undirected(both).links().size());
        assertEquals(2, Graph.directed(both).links().size());
        Graph<String> oneWay = Graph.directed(List.of(new Link<>("a", "b")));
        assertEquals(Set.of(), oneWay.neighbors("b"));
        assertEquals(Set.of("a"), oneWay.comingFrom("b"));
        assertEquals(Optional.empty(), oneWay.shortestPath("b", "a"));
        assertTrue(oneWay.isConnected());
    }

    @Test
    public void testShortestPath() {
        assertEquals(List.of("Ann", "Cas", "Dee", "Eva"), FRIENDS.shortestPath("Ann", "Eva").orElseThrow());
        assertEquals(List.of("Ann"), FRIENDS.shortestPath("Ann", "Ann").orElseThrow());
        assertEquals(Map.of("Ann", 0, "Bob", 1, "Cas", 1, "Dee", 2, "Eva", 3, "Fay", 3), FRIENDS.stepsFrom("Ann"));
    }

    /** In a ring of 10, everybody is 1, 1, 2, 2, 3, 3, 4, 4 and 5 steps away. */
    @Test
    public void testAverageSteps() {
        Graph<Integer> ring = Graph.undirected(IntStream.range(0, 10).mapToObj(i -> new Link<>(i, (i + 1) % 10)).toList());
        assertEquals(25.0 / 9, ring.averageSteps(), 1e-12);
        assertThrows(IllegalStateException.class, () -> Graph.undirected(List.of(1, 2), List.of()).averageSteps());
        assertThrows(IllegalStateException.class, () -> Graph.undirected(List.of(1), List.of()).averageSteps());
    }

    @Test
    public void testParts() {
        Graph<String> apart = FRIENDS.without(new Link<>("Dee", "Cas"));
        assertFalse(apart.isConnected());
        assertEquals(List.of(Set.of("Ann", "Bob", "Cas"), Set.of("Dee", "Eva", "Fay")), apart.parts());
        assertEquals(List.of(3, 2), FRIENDS.withoutNodes(List.of("Cas")).parts().stream().map(Set::size).toList());
        assertTrue(apart.with(new Link<>("Ann", "Fay")).isConnected());
        assertTrue(FRIENDS.isConnected());
    }

    @Test
    public void testBridges() {
        assertEquals(Set.of(new Link<>("Cas", "Dee")), FRIENDS.bridges());
        assertEquals(Set.of(), Graph.directed(List.of(new Link<>("a", "b"), new Link<>("b", "a"))).bridges());
    }

    /** The fast way finds the same bridges as taking away every link once. */
    @Test
    public void testBridgesSameAsTryingAll() {
        Random random = new Random(1);
        for (int i = 0; i < 300; i++) {
            Graph<Integer> graph = random(8, 9, i % 2 == 0, random);
            int parts = graph.parts().size();
            Set<Link<Integer>> found = graph.bridges();
            for (Link<Integer> link : graph.links()) {
                assertEquals(graph.without(link).parts().size() > parts, found.contains(link));
            }
        }
    }

    @Test
    public void testLongLineIsNoProblem() {
        Graph<Integer> line = Graph.undirected(IntStream.range(0, 20_000).mapToObj(i -> new Link<>(i, i + 1)).toList());
        assertEquals(20_000, line.bridges().size());
        assertEquals(20_001, line.shortestPath(0, 20_000).orElseThrow().size());
    }

    @Test
    public void testCentrality() {
        assertEquals(List.of("Cas", "Dee"), Centrality.DEGREE.order(FRIENDS).subList(0, 2));
        // 3 × 3 pairs from one side to the other. Cas is an end of three of them
        assertEquals(6, Centrality.BETWEENNESS.of(FRIENDS).get("Cas"), 1e-12);
        assertEquals(0, Centrality.BETWEENNESS.of(FRIENDS).get("Ann"), 1e-12);
        assertEquals(5.0 / 7, Centrality.CLOSENESS.of(FRIENDS).get("Cas"), 1e-12);
        assertEquals(0, Centrality.CLOSENESS.of(Graph.undirected(List.of("a", "b"), List.of())).get("a"));
    }

    /** Count for all pairs which part of the shortest ways goes through a node. */
    @Test
    public void testBetweennessSameAsAllPairs() {
        Random random = new Random(2);
        for (int i = 0; i < 100; i++) {
            Graph<Integer> graph = random(7, 11, i % 2 == 0, random);
            Map<Integer, Double> found = Centrality.BETWEENNESS.of(graph);
            for (int middle : graph.nodes()) {
                double expected = 0;
                for (int from : graph.nodes()) {
                    for (int to : graph.nodes()) {
                        if (from != to && middle != from && middle != to) {
                            List<List<Integer>> ways = allShortest(graph, from, to);
                            expected += ways.isEmpty() ? 0
                                    : (double) ways.stream().filter(way -> way.contains(middle)).count() / ways.size();
                        }
                    }
                }
                assertEquals(graph.isDirected() ? expected : expected / 2, found.get(middle), 1e-9);
            }
        }
    }

    /** Two pages with a link to each other share everything. And the example of three pages, solved by hand. */
    @Test
    public void testPageRank() {
        Graph<String> two = Graph.directed(List.of(new Link<>("a", "b"), new Link<>("b", "a")));
        assertEquals(0.5, PageRank.of(two).ranks().get("a").value(), 1e-12);
        // Both a and b go to c, and c goes nowhere. With x for a and b: x = (0.15 × 2x + c) / 3 and 2x + c = 1
        Graph<String> three = Graph.directed(List.of(new Link<>("a", "c"), new Link<>("b", "c")));
        double x = 1 / 4.7;
        assertEquals(x, PageRank.of(three).ranks().get("a").value(), 1e-12);
        assertEquals(1 - 2 * x, PageRank.of(three).ranks().get("c").value(), 1e-12);
    }

    @Test
    public void testWalkingGivesTheSameRanks() {
        Random random = new Random(3);
        Graph<Integer> web = random(6, 12, true, random);
        Map<Integer, Probability> ranks = PageRank.of(web).ranks();
        assertEquals(1, ranks.values().stream().mapToDouble(Probability::value).sum(), 1e-9);
        List<Integer> walk = PageRank.of(web).walk(0, 200_000, random);
        for (int page : web.nodes()) {
            assertEquals(ranks.get(page).value(), walk.stream().filter(at -> at == page).count() / 200_000.0, 0.01);
        }
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Link<>("Ann", "Ann"));
        assertThrows(IllegalArgumentException.class, () -> FRIENDS.neighbors("Zoe"));
        assertThrows(IllegalArgumentException.class, () -> FRIENDS.shortestPath("Ann", "Zoe"));
        assertThrows(IllegalArgumentException.class, () -> FRIENDS.without(new Link<>("Ann", "Eva")));
        assertThrows(IllegalArgumentException.class, () -> FRIENDS.withoutNodes(List.of("Zoe")));
        assertThrows(IllegalArgumentException.class, () -> PageRank.of(FRIENDS, new Probability(1)));
        assertThrows(IllegalArgumentException.class, () -> PageRank.of(Graph.directed(List.of())));
        assertThrows(IllegalArgumentException.class, () -> PageRank.of(FRIENDS).walk("Ann", -1, new Random()));
        assertThrows(UnsupportedOperationException.class, () -> FRIENDS.neighbors("Ann").clear());
        assertThrows(UnsupportedOperationException.class, () -> FRIENDS.nodes().clear());
    }

    private static Graph<Integer> random(int nodes, int links, boolean directed, Random random) {
        List<Link<Integer>> all = new ArrayList<>();
        while (all.size() < links) {
            int from = random.nextInt(nodes);
            int to = random.nextInt(nodes);
            if (from != to) {
                all.add(new Link<>(from, to));
            }
        }
        List<Integer> names = IntStream.range(0, nodes).boxed().toList();
        return directed ? Graph.directed(names, all) : Graph.undirected(names, all);
    }

    private static List<List<Integer>> allShortest(Graph<Integer> graph, int from, int to) {
        List<List<Integer>> ways = List.of(List.of(from));
        for (int step = 0; step < graph.nodes().size(); step++) {
            List<List<Integer>> there = ways.stream().filter(way -> way.getLast() == to).toList();
            if (!there.isEmpty()) {
                return there;
            }
            List<List<Integer>> longer = new ArrayList<>();
            for (List<Integer> way : ways) {
                for (int next : graph.neighbors(way.getLast())) {
                    List<Integer> more = new ArrayList<>(way);
                    more.add(next);
                    longer.add(more);
                }
            }
            ways = longer;
        }
        return List.of();
    }
}
