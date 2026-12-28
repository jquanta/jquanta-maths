package jquanta.maths.voting;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/// Compares the candidates two by two, as the Marquis de Condorcet did in 1785. Whoever beats all others is the winner.
///
/// But sometimes there is no winner: A beats B, B beats C, and C beats A. This is the paradox of Condorcet. Every voter has a
/// clear order, and all voters together have none.
public final class Condorcet {

    private Condorcet() {
    }

    /// Do more voters like the first one better than the other one? If it is equal, nobody beats the other.
    public static <C> boolean beats(Ballots<C> ballots, C one, C other) {
        return ballots.prefer(one, other) > ballots.prefer(other, one);
    }

    /// The candidate who beats every other one, or nothing if there is no such candidate.
    public static <C> Optional<C> winner(Ballots<C> ballots) {
        return ballots.candidates().stream().filter(candidate -> ballots.candidates().stream()
                .allMatch(other -> other.equals(candidate) || beats(ballots, candidate, other))).findFirst();
    }

    /// The smallest group in which everybody beats everybody outside it. With a winner, that's only the winner. Else, these are
    /// the ones who go around in a circle, or are equal. It is also called the Smith set.
    public static <C> Set<C> topGroup(Ballots<C> ballots) {
        Set<C> smallest = ballots.candidates();
        for (C start : ballots.candidates()) {
            // Whoever isn't beaten by somebody in the group belongs in it too
            Set<C> group = new LinkedHashSet<>(Set.of(start));
            boolean grows = true;
            while (grows) {
                Set<C> now = Set.copyOf(group);
                grows = ballots.candidates().stream().filter(candidate -> !now.contains(candidate))
                        .filter(candidate -> now.stream().anyMatch(member -> !beats(ballots, member, candidate)))
                        .map(group::add).toList().contains(true);
            }
            if (group.size() < smallest.size()) {
                smallest = group;
            }
        }
        return Set.copyOf(smallest);
    }
}
