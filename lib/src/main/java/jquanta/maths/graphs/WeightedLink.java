package jquanta.maths.graphs;

import org.djunits.quantity.def.Quantity;

import java.util.Objects;

/// A connection between two nodes, with how long, how heavy or how expensive it is.
///
/// @param from   the first node
/// @param to     the second node
/// @param weight what the link costs you, such as a `Length` or a `Duration`. It can't be less than zero
/// @param <N>    the nodes, such as a `String`, or your own type
/// @param <Q>    the kind of weight
public record WeightedLink<N, Q extends Quantity<Q>>(N from, N to, Q weight) {

    /// Makes the link.
    ///
    /// @throws IllegalArgumentException if both ends are the same node, or the weight is less than zero, infinite or not a number
    public WeightedLink {
        new Link<>(from, to);
        Objects.requireNonNull(weight, "A weighted link needs a weight");
        if (!(weight.si() >= 0) || Double.isInfinite(weight.si())) {
            throw new IllegalArgumentException("A weight is zero or more, not " + weight);
        }
    }

    /// Only the connection, without the weight.
    public Link<N> link() {
        return new Link<>(from, to);
    }
}
