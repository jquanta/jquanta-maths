package jquanta.maths.graphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Three ways to say who is in the middle of a network. They don't always agree: somebody with only two friends can be the only
/// way from one group to another.
///
/// The fourth way, [PageRank], is for links that work one way.
public enum Centrality {

    /// How many neighbors it has.
    DEGREE {
        @Override
        <N> Map<N, Double> compute(Graph<N> graph) {
            Map<N, Double> result = new LinkedHashMap<>();
            graph.nodes().forEach(node -> result.put(node, (double) graph.degree(node)));
            return result;
        }
    },

    /// How quickly it reaches everybody: 1 if everybody is a neighbor, and 0.5 if they are two steps away on average. If it can
    /// reach only a part of the graph, it counts for that part.
    CLOSENESS {
        @Override
        <N> Map<N, Double> compute(Graph<N> graph) {
            Map<N, Double> result = new LinkedHashMap<>();
            int others = graph.nodes().size() - 1;
            for (N node : graph.nodes()) {
                Map<N, Integer> steps = graph.stepsFrom(node);
                double reached = steps.size() - 1;
                double sum = steps.values().stream().mapToInt(Integer::intValue).sum();
                result.put(node, reached == 0 ? 0 : reached / sum * reached / others);
            }
            return result;
        }
    },

    /// How often others need it: the number of pairs with this node on their shortest way. If a pair has more than one shortest
    /// way, each of them counts for a part.
    BETWEENNESS {
        @Override
        <N> Map<N, Double> compute(Graph<N> graph) {
            Map<N, Double> result = new LinkedHashMap<>();
            graph.nodes().forEach(node -> result.put(node, 0.0));
            graph.nodes().forEach(start -> addPairsFrom(start, graph, result));
            if (!graph.isDirected()) {
                // Every pair was counted from both sides
                result.replaceAll((_, value) -> value / 2);
            }
            return result;
        }
    };

    /// The value of every node, in the order of the graph.
    public <N> Map<N, Double> of(Graph<N> graph) {
        return Collections.unmodifiableMap(compute(graph));
    }

    /// The nodes in order, the one that is most in the middle first. Equal ones stay in the order of the graph.
    public <N> List<N> order(Graph<N> graph) {
        Map<N, Double> values = compute(graph);
        return values.keySet().stream().sorted(Comparator.comparingDouble((N node) -> values.get(node)).reversed()).toList();
    }

    abstract <N> Map<N, Double> compute(Graph<N> graph);

    /// The method of Brandes: count the shortest ways from the start, and then walk back to divide the pairs.
    private static <N> void addPairsFrom(N start, Graph<N> graph, Map<N, Double> result) {
        Map<N, Integer> steps = new HashMap<>(Map.of(start, 0));
        Map<N, Double> ways = new HashMap<>(Map.of(start, 1.0));
        Deque<N> toDo = new ArrayDeque<>(List.of(start));
        List<N> order = new ArrayList<>();
        while (!toDo.isEmpty()) {
            N node = toDo.remove();
            order.add(node);
            for (N neighbor : graph.neighbors(node)) {
                if (steps.putIfAbsent(neighbor, steps.get(node) + 1) == null) {
                    toDo.add(neighbor);
                }
                if (steps.get(neighbor) == steps.get(node) + 1) {
                    ways.merge(neighbor, ways.get(node), Double::sum);
                }
            }
        }
        Map<N, Double> pairs = new HashMap<>();
        for (N node : order.reversed()) {
            double here = pairs.getOrDefault(node, 0.0);
            for (N before : graph.comingFrom(node)) {
                if (steps.containsKey(before) && steps.get(before) == steps.get(node) - 1) {
                    pairs.merge(before, ways.get(before) / ways.get(node) * (1 + here), Double::sum);
                }
            }
            if (!node.equals(start)) {
                result.merge(node, here, Double::sum);
            }
        }
    }
}
