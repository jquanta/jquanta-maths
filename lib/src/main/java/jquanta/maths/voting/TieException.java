package jquanta.maths.voting;

import java.util.Collection;
import java.util.List;

/// Some parties or candidates have exactly the same right to a place, and there is not enough for all of them. The votes
/// can't decide this. In a real election, the law says what happens then: often, somebody draws lots.
public final class TieException extends IllegalStateException {

    private final transient List<?> tied;

    TieException(String what, Collection<?> tied) {
        super(what + ": a tie between " + String.join(" and ", tied.stream().map(String::valueOf).toList()));
        this.tied = List.copyOf(tied);
    }

    /// The parties or candidates that are equal.
    public List<?> tied() {
        return tied;
    }
}
