package jquanta.maths.graphs;

import org.djunits.quantity.def.Quantity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;

/// A network in which every link has a weight, such as the length of a road or the time that it takes. All weights are of the
/// same kind, so you can't add a time to a length by accident. And the answers are of that kind too: the shortest way has a
/// `Length`, and the fastest way has a `Duration`.
///
/// ```
/// WeightedGraph<String, Length> roads = WeightedGraph.undirected(List.of(
///         new WeightedLink<>("Delft", "The Hague", new Length(10, Length.Unit.km)),
///         new WeightedLink<>("Delft", "Rotterdam", new Length(14, Length.Unit.km))));
/// roads.shortestPath("The Hague", "Rotterdam");   // 24 km, through Delft
/// ```
///
/// There is at most one link from one node to another. A second one is refused, because the graph can't know which of the two
/// you mean.
///
/// @param <N> the nodes, such as a `String`, or your own type
/// @param <Q> the kind of weight, such as `Length`, `Duration` or `Power`
public final class WeightedGraph<N, Q extends Quantity<Q>> {

    private final Graph<N> graph;
    private final List<WeightedLink<N, Q>> links;
    private final Map<Link<N>, Q> weights = new HashMap<>();

    private WeightedGraph(boolean directed, Collection<WeightedLink<N, Q>> links) {
        this.links = List.copyOf(links);
        if (this.links.isEmpty()) {
            throw new IllegalArgumentException("A weighted graph needs at least one link");
        }
        for (WeightedLink<N, Q> link : this.links) {
            Q old = weights.put(link.link(), link.weight());
            Q other = directed ? null : weights.put(link.link().reversed(), link.weight());
            if (old != null || other != null) {
                throw new IllegalArgumentException("There are two links from " + link.from() + " to " + link.to());
            }
        }
        List<Link<N>> plain = this.links.stream().map(WeightedLink::link).toList();
        graph = directed ? Graph.directed(plain) : Graph.undirected(plain);
    }

    /// A network in which every link works both ways, such as roads or cables.
    ///
    /// @throws IllegalArgumentException if there are no links, or two between the same nodes
    public static <N, Q extends Quantity<Q>> WeightedGraph<N, Q> undirected(Collection<WeightedLink<N, Q>> links) {
        return new WeightedGraph<>(false, links);
    }

    /// A network in which every link works one way, such as one-way streets.
    ///
    /// @throws IllegalArgumentException if there are no links, or two from the same node to the same other one
    public static <N, Q extends Quantity<Q>> WeightedGraph<N, Q> directed(Collection<WeightedLink<N, Q>> links) {
        return new WeightedGraph<>(true, links);
    }

    /// The same network, without the weights. It answers all questions that are not about how far or how much.
    public Graph<N> graph() {
        return graph;
    }

    /// All links, in the order in which you gave them.
    public List<WeightedLink<N, Q>> links() {
        return links;
    }

    /// The weight of the link between these two.
    ///
    /// @throws IllegalArgumentException if there is no such link
    public Q weight(N from, N to) {
        Q weight = weights.get(new Link<>(from, to));
        if (weight == null) {
            throw new IllegalArgumentException("There is no link from " + from + " to " + to);
        }
        return weight;
    }

    /// All weights together, such as the length of all cables.
    public Q total() {
        return inUnit(links.stream().mapToDouble(link -> link.weight().si()).sum());
    }

    /// The way with the smallest total weight: the shortest one, or the fastest one. If there are more of them, you get one. It is
    /// empty if you can't get there.
    ///
    /// @throws IllegalArgumentException if one of them is not in the graph
    public Optional<Path<N, Q>> shortestPath(N from, N to) {
        graph.known(to);
        // The method of Dijkstra: always go on from the nearest node that you have not finished yet
        record Reached<N>(N node, double distance) {
        }
        Map<N, Double> nearest = new HashMap<>(Map.of(graph.known(from), 0.0));
        Map<N, N> cameFrom = new HashMap<>();
        Set<N> finished = new HashSet<>();
        PriorityQueue<Reached<N>> toDo = new PriorityQueue<>(Comparator.comparingDouble((Reached<N> reached) -> reached.distance()));
        toDo.add(new Reached<>(from, 0));
        while (!toDo.isEmpty() && !finished.contains(to)) {
            N node = toDo.remove().node();
            if (!finished.add(node)) {
                continue;
            }
            for (N neighbor : graph.neighbors(node)) {
                double distance = nearest.get(node) + weight(node, neighbor).si();
                if (distance < nearest.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    nearest.put(neighbor, distance);
                    cameFrom.put(neighbor, node);
                    toDo.add(new Reached<>(neighbor, distance));
                }
            }
        }
        if (!finished.contains(to)) {
            return Optional.empty();
        }
        List<N> path = new ArrayList<>(List.of(to));
        while (!path.getLast().equals(from)) {
            path.add(cameFrom.get(path.getLast()));
        }
        return Optional.of(new Path<>(path.reversed(), inUnit(nearest.get(to))));
    }

    /// The cheapest way to connect everything: only the links that you need, with the smallest total weight. There is exactly one
    /// way between every two nodes left. In maths, it is called a *minimum spanning tree*.
    ///
    /// Sometimes there are more trees with the same total. Then you get one of them.
    ///
    /// @throws IllegalStateException if the links work one way, or if they don't connect everything
    public WeightedGraph<N, Q> minimumSpanningTree() {
        if (graph.isDirected()) {
            throw new IllegalStateException("A spanning tree needs links that work both ways");
        }
        if (!graph.isConnected()) {
            throw new IllegalStateException("These links can't connect everything: there are " + graph.parts().size() + " separate parts");
        }
        // The method of Kruskal: the lightest link first, and skip a link if you can get there already
        Map<N, N> leader = new HashMap<>();
        graph.nodes().forEach(node -> leader.put(node, node));
        List<WeightedLink<N, Q>> tree = new ArrayList<>();
        for (WeightedLink<N, Q> link : links.stream()
                .sorted(Comparator.comparingDouble((WeightedLink<N, Q> each) -> each.weight().si())).toList()) {
            N one = leader(link.from(), leader);
            N other = leader(link.to(), leader);
            if (!one.equals(other)) {
                leader.put(one, other);
                tree.add(link);
            }
        }
        return new WeightedGraph<>(false, tree);
    }

    /// Every part has one leader. Two nodes with the same leader are connected already.
    private static <N> N leader(N node, Map<N, N> leader) {
        while (!leader.get(node).equals(node)) {
            // Next time, it's a shorter way
            leader.put(node, leader.get(leader.get(node)));
            node = leader.get(node);
        }
        return node;
    }

    /// The same graph, with one more link.
    ///
    /// @throws IllegalArgumentException if there is a link between these two already
    public WeightedGraph<N, Q> with(WeightedLink<N, Q> link) {
        List<WeightedLink<N, Q>> more = new ArrayList<>(links);
        more.add(link);
        return new WeightedGraph<>(graph.isDirected(), more);
    }

    /// For example: an undirected graph with 4 nodes and 3 links, 24 km together.
    @Override
    public String toString() {
        return graph + ", " + total() + " together";
    }

    /// Back from the SI unit to a quantity, in the unit of the first link.
    private Q inUnit(double si) {
        Q first = links.getFirst().weight();
        return first.instantiateSi(si, first.getDisplayUnit());
    }
}
