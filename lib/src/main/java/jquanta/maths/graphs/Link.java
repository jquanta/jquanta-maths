package jquanta.maths.graphs;

import java.util.Objects;

/// A connection between two nodes, such as two friends, or a page with a link to another page.
///
/// In a directed graph, it goes from the first one to the second one only. In an undirected graph, it works both ways.
///
/// @param from the first node
/// @param to   the second node
/// @param <N>  the nodes, such as a `String`, or your own type
public record Link<N>(N from, N to) {

    /// Makes the link.
    ///
    /// @throws IllegalArgumentException if both ends are the same node
    public Link {
        Objects.requireNonNull(from, "A link needs two nodes");
        Objects.requireNonNull(to, "A link needs two nodes");
        if (from.equals(to)) {
            throw new IllegalArgumentException("A link connects two different nodes, not " + from + " with itself");
        }
    }

    /// The same link, the other way around.
    public Link<N> reversed() {
        return new Link<>(to, from);
    }
}
