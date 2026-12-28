package jquanta.maths.graphs;

import jquanta.common.Probability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/// How important every node is, if a link counts as a vote: the idea with which Google began, in 1998.
///
/// Think of somebody who surfs without a plan. Usually, this surfer follows one of the links on the page. Sometimes, they jump
/// to a random page instead. A page without links always gives a jump. The rank of a page is the part of the time that the
/// surfer is there. So all ranks together are 1.
///
/// [#ranks] calculates it, and [#walk] really walks around.
///
/// @param <N> the nodes, such as pages on the web
public final class PageRank<N> {

    /// How often the surfer follows a link in the original article: in 85% of the steps.
    public static final Probability USUAL = new Probability(0.85);

    private static final double PRECISE_ENOUGH = 1e-13;

    private final Graph<N> graph;
    private final Probability follow;

    private PageRank(Graph<N> graph, Probability follow) {
        if (graph.nodes().isEmpty()) {
            throw new IllegalArgumentException("There are no nodes to rank");
        }
        if (follow.value() == 1) {
            throw new IllegalArgumentException("The surfer must jump sometimes. Otherwise, two pages that only have links to each"
                    + " other never let go");
        }
        this.graph = graph;
        this.follow = follow;
    }

    /// Follows a link in 85% of the steps, just like the original.
    ///
    /// @throws IllegalArgumentException if the graph is empty
    public static <N> PageRank<N> of(Graph<N> graph) {
        return of(graph, USUAL);
    }

    /// Follows a link this often, and jumps to a random node in all other steps.
    ///
    /// @throws IllegalArgumentException if the graph is empty, or the surfer never jumps
    public static <N> PageRank<N> of(Graph<N> graph, Probability follow) {
        return new PageRank<>(graph, follow);
    }

    /// The part of the time that the surfer is at each node, if the walk never stops. The nodes are in the order of the graph.
    public Map<N, Probability> ranks() {
        int size = graph.nodes().size();
        Map<N, Double> ranks = new LinkedHashMap<>();
        graph.nodes().forEach(node -> ranks.put(node, 1.0 / size));
        double change = 1;
        while (change > PRECISE_ENOUGH) {
            // Everybody who doesn't follow a link lands on a random node
            double jump = 0;
            for (N node : graph.nodes()) {
                jump += ranks.get(node) * (graph.degree(node) == 0 ? 1 : 1 - follow.value());
            }
            Map<N, Double> better = new LinkedHashMap<>();
            for (N node : graph.nodes()) {
                double rank = jump / size;
                for (N other : graph.comingFrom(node)) {
                    rank += follow.value() * ranks.get(other) / graph.degree(other);
                }
                better.put(node, rank);
            }
            change = 0;
            for (N node : graph.nodes()) {
                change += Math.abs(better.get(node) - ranks.get(node));
            }
            ranks.putAll(better);
        }
        Map<N, Probability> result = new LinkedHashMap<>();
        ranks.forEach((node, rank) -> result.put(node, new Probability(Math.min(1, rank))));
        return Collections.unmodifiableMap(result);
    }

    /// Walks around, and tells where the surfer was after every step. The start itself is not in the list.
    ///
    /// @throws IllegalArgumentException if the start is not in the graph, or the number of steps is negative
    public List<N> walk(N start, int steps, RandomGenerator random) {
        if (steps < 0) {
            throw new IllegalArgumentException("You can't take " + steps + " steps");
        }
        N here = graph.known(start);
        List<N> all = List.copyOf(graph.nodes());
        Map<N, List<N>> next = new LinkedHashMap<>();
        graph.nodes().forEach(node -> next.put(node, List.copyOf(graph.neighbors(node))));
        List<N> walk = new ArrayList<>(steps);
        for (int step = 0; step < steps; step++) {
            List<N> links = next.get(here);
            boolean follows = !links.isEmpty() && random.nextDouble() < follow.value();
            List<N> choices = follows ? links : all;
            here = choices.get(random.nextInt(choices.size()));
            walk.add(here);
        }
        return Collections.unmodifiableList(walk);
    }
}
