package jquanta.maths.graphs;

import org.djunits.quantity.def.Quantity;

import java.util.List;

/// A way through a [WeightedGraph], from one node to another.
///
/// @param nodes  where you come, from the start to the end
/// @param weight the weights of all links on the way together, such as the total length
/// @param <N>    the nodes
/// @param <Q>    the kind of weight
public record Path<N, Q extends Quantity<Q>>(List<N> nodes, Q weight) {

    /// Makes the path.
    public Path {
        nodes = List.copyOf(nodes);
        if (nodes.isEmpty()) {
            throw new IllegalArgumentException("A path has at least one node");
        }
    }

    /// How many links you use.
    public int steps() {
        return nodes.size() - 1;
    }
}
