package jquanta.maths.graphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/// A network: nodes, and the links between them.
///
/// ```
/// Graph<String> friends = Graph.undirected(List.of(
///         new Link<>("Ann", "Bob"), new Link<>("Bob", "Cas")));
/// friends.neighbors("Bob");             // Ann and Cas
/// friends.shortestPath("Ann", "Cas");   // Ann, Bob, Cas
/// ```
///
/// There is at most one link from one node to another. If you give the same one twice, it counts once. The nodes and links stay
/// in the order in which you gave them.
///
/// Do the links have a length, or another weight? Then use a [WeightedGraph].
///
/// @param <N> the nodes, such as a `String`, or your own type. It needs a good `equals`, so a `record` or an `enum` is fine
public final class Graph<N> {

    private final boolean directed;

    /// Where you can go from every node
    private final Map<N, Set<N>> next = new LinkedHashMap<>();

    /// From where you can come to every node. In an undirected graph, it is the same map
    private final Map<N, Set<N>> previous;

    private final Set<Link<N>> links;

    private Graph(boolean directed, Collection<? extends N> nodes, Collection<Link<N>> links) {
        this.directed = directed;
        previous = directed ? new LinkedHashMap<>() : next;
        nodes.forEach(this::addNode);
        Set<Link<N>> all = new LinkedHashSet<>();
        for (Link<N> link : links) {
            addNode(link.from());
            addNode(link.to());
            if (next.get(link.from()).add(link.to())) {
                all.add(link);
            }
            previous.get(link.to()).add(link.from());
        }
        this.links = Collections.unmodifiableSet(all);
    }

    private void addNode(N node) {
        next.computeIfAbsent(node, _ -> new LinkedHashSet<>());
        previous.computeIfAbsent(node, _ -> new LinkedHashSet<>());
    }

    /// A network in which every link works both ways, such as friends, or roads for bicycles.
    public static <N> Graph<N> undirected(Collection<Link<N>> links) {
        return new Graph<>(false, List.of(), links);
    }

    /// The same, but with nodes that may have no link at all.
    ///
    /// @param nodes the nodes. Those that are only in the links are added too
    /// @param links the links
    public static <N> Graph<N> undirected(Collection<? extends N> nodes, Collection<Link<N>> links) {
        return new Graph<>(false, nodes, links);
    }

    /// A network in which every link works one way, such as pages on the web, or who follows whom.
    public static <N> Graph<N> directed(Collection<Link<N>> links) {
        return new Graph<>(true, List.of(), links);
    }

    /// The same, but with nodes that may have no link at all.
    ///
    /// @param nodes the nodes. Those that are only in the links are added too
    /// @param links the links
    public static <N> Graph<N> directed(Collection<? extends N> nodes, Collection<Link<N>> links) {
        return new Graph<>(true, nodes, links);
    }

    /// Does every link work one way only?
    public boolean isDirected() {
        return directed;
    }

    /// All nodes.
    public Set<N> nodes() {
        return Collections.unmodifiableSet(next.keySet());
    }

    /// All links. In an undirected graph, each one is in here once.
    public Set<Link<N>> links() {
        return links;
    }

    /// Where you can go from this node, in one step.
    ///
    /// @throws IllegalArgumentException if this node is not in the graph
    public Set<N> neighbors(N node) {
        return Collections.unmodifiableSet(next.get(known(node)));
    }

    /// From where you can come to this node, in one step. In an undirected graph, these are the [#neighbors].
    ///
    /// @throws IllegalArgumentException if this node is not in the graph
    public Set<N> comingFrom(N node) {
        return Collections.unmodifiableSet(previous.get(known(node)));
    }

    /// How many neighbors this node has. In a directed graph, that is how many links leave from here.
    ///
    /// @throws IllegalArgumentException if this node is not in the graph
    public int degree(N node) {
        return next.get(known(node)).size();
    }

    /// Can you go from the first node to the second one in one step?
    ///
    /// @throws IllegalArgumentException if one of them is not in the graph
    public boolean hasLink(N from, N to) {
        return next.get(known(from)).contains(known(to));
    }

    /// How many steps it takes to every node, starting here. It is 0 for the start. Nodes that you can't reach are not in it.
    ///
    /// @throws IllegalArgumentException if the start is not in the graph
    public Map<N, Integer> stepsFrom(N start) {
        Map<N, Integer> steps = new LinkedHashMap<>();
        steps.put(known(start), 0);
        Deque<N> toDo = new ArrayDeque<>(List.of(start));
        while (!toDo.isEmpty()) {
            N node = toDo.remove();
            for (N neighbor : next.get(node)) {
                if (steps.putIfAbsent(neighbor, steps.get(node) + 1) == null) {
                    toDo.add(neighbor);
                }
            }
        }
        return Collections.unmodifiableMap(steps);
    }

    /// A way with the fewest steps, with the start and the end in it. If there are more of them, you get one. It is empty if you
    /// can't get there.
    ///
    /// @throws IllegalArgumentException if one of them is not in the graph
    public Optional<List<N>> shortestPath(N from, N to) {
        Map<N, Integer> steps = stepsFrom(from);
        if (!steps.containsKey(known(to))) {
            return Optional.empty();
        }
        // Back from the end: every time to somebody who is one step closer to the start
        List<N> path = new ArrayList<>(List.of(to));
        for (int step = steps.get(to) - 1; step >= 0; step--) {
            for (N node : previous.get(path.getLast())) {
                if (steps.getOrDefault(node, -1) == step) {
                    path.add(node);
                    break;
                }
            }
        }
        return Optional.of(List.copyOf(path.reversed()));
    }

    /// The mean number of steps between two different nodes, over all pairs.
    ///
    /// @throws IllegalStateException if you can't get from every node to every other node, or there is only one
    public double averageSteps() {
        int size = next.size();
        if (size < 2) {
            throw new IllegalStateException("You need at least two nodes for a distance");
        }
        long sum = 0;
        for (N node : next.keySet()) {
            Map<N, Integer> steps = stepsFrom(node);
            if (steps.size() < size) {
                throw new IllegalStateException("You can't get from " + node + " to every other node");
            }
            sum += steps.values().stream().mapToLong(Integer::longValue).sum();
        }
        return (double) sum / size / (size - 1);
    }

    /// The separate parts, the largest one first. Between two parts, there is no link at all. For this, the direction of a link
    /// doesn't matter.
    public List<Set<N>> parts() {
        List<Set<N>> parts = new ArrayList<>();
        Set<N> seen = new HashSet<>();
        for (N start : next.keySet()) {
            if (!seen.add(start)) {
                continue;
            }
            Set<N> part = new LinkedHashSet<>();
            Deque<N> toDo = new ArrayDeque<>(List.of(start));
            while (!toDo.isEmpty()) {
                N node = toDo.remove();
                part.add(node);
                for (Set<N> others : List.of(next.get(node), previous.get(node))) {
                    others.stream().filter(seen::add).forEach(toDo::add);
                }
            }
            parts.add(Collections.unmodifiableSet(part));
        }
        parts.sort(Comparator.comparingInt((Set<N> part) -> part.size()).reversed());
        return List.copyOf(parts);
    }

    /// Is everything in one part? For this, the direction of a link doesn't matter.
    public boolean isConnected() {
        return parts().size() <= 1;
    }

    /// The links that you can't miss: without one of them, a part of the graph falls apart into two. For this, the direction of a
    /// link doesn't matter. In maths, they are called *bridges*.
    public Set<Link<N>> bridges() {
        // The method of Tarjan: number the nodes in the order in which you find them, and remember how far back you can get
        // from every node without the link that you came from. If that is not before the link, the link is a bridge
        Map<N, Integer> number = new HashMap<>();
        Map<N, Integer> back = new HashMap<>();
        Set<Link<N>> bridges = new HashSet<>();
        for (N start : next.keySet()) {
            if (number.containsKey(start)) {
                continue;
            }
            Deque<Visit<N>> visits = new ArrayDeque<>();
            visits.push(visit(start, null, number, back));
            while (!visits.isEmpty()) {
                Visit<N> visit = visits.peek();
                if (visit.toDo().hasNext()) {
                    N other = visit.toDo().next();
                    if (other.equals(visit.from())) {
                        continue;
                    }
                    if (number.containsKey(other)) {
                        back.merge(visit.node(), number.get(other), Math::min);
                    } else {
                        visits.push(visit(other, visit.node(), number, back));
                    }
                } else {
                    visits.pop();
                    if (visit.from() != null) {
                        back.merge(visit.from(), back.get(visit.node()), Math::min);
                        if (back.get(visit.node()) > number.get(visit.from())) {
                            bridges.add(new Link<>(visit.from(), visit.node()));
                        }
                    }
                }
            }
        }
        Set<Link<N>> result = new LinkedHashSet<>();
        for (Link<N> link : links) {
            // In a directed graph, a link there and one back are two ways, so neither of them is a bridge
            boolean both = directed && links.contains(link.reversed());
            if (!both && (bridges.contains(link) || bridges.contains(link.reversed()))) {
                result.add(link);
            }
        }
        return Collections.unmodifiableSet(result);
    }

    /// Where the search is now, where it came from, and the neighbors that it still has to look at.
    private record Visit<N>(N node, N from, Iterator<N> toDo) {
    }

    private Visit<N> visit(N node, N from, Map<N, Integer> number, Map<N, Integer> back) {
        number.put(node, number.size());
        back.put(node, number.get(node));
        Set<N> around = new LinkedHashSet<>(next.get(node));
        around.addAll(previous.get(node));
        return new Visit<>(node, from, around.iterator());
    }

    /// The same graph, with one more link. If a node is new, it is added too.
    public Graph<N> with(Link<N> link) {
        List<Link<N>> more = new ArrayList<>(links);
        more.add(link);
        return new Graph<>(directed, next.keySet(), more);
    }

    /// The same graph, without this link. The nodes stay.
    ///
    /// @throws IllegalArgumentException if this link is not in the graph
    public Graph<N> without(Link<N> link) {
        if (!hasLink(link.from(), link.to())) {
            throw new IllegalArgumentException("There is no link from " + link.from() + " to " + link.to());
        }
        List<Link<N>> less = links.stream()
                .filter(other -> !other.equals(link) && (directed || !other.equals(link.reversed()))).toList();
        return new Graph<>(directed, next.keySet(), less);
    }

    /// The same graph, without these nodes and all of their links.
    ///
    /// @throws IllegalArgumentException if one of them is not in the graph
    public Graph<N> withoutNodes(Collection<? extends N> nodes) {
        nodes.forEach(this::known);
        Set<N> gone = new HashSet<>(nodes);
        return new Graph<>(directed, next.keySet().stream().filter(node -> !gone.contains(node)).toList(),
                links.stream().filter(link -> !gone.contains(link.from()) && !gone.contains(link.to())).toList());
    }

    /// For example: an undirected graph with 4 nodes and 3 links.
    @Override
    public String toString() {
        return (directed ? "a directed" : "an undirected") + " graph with " + next.size() + (next.size() == 1 ? " node" : " nodes")
                + " and " + links.size() + (links.size() == 1 ? " link" : " links");
    }

    N known(N node) {
        if (!next.containsKey(node)) {
            throw new IllegalArgumentException(node + " is not in this graph");
        }
        return node;
    }
}
