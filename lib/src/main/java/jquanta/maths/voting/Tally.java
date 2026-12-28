package jquanta.maths.voting;

import jquanta.common.Fraction;
import jquanta.common.Probability;

import java.math.BigInteger;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/// How many votes everybody got. It never changes after you made it, and it remembers the order in which you gave the
/// parties or candidates.
///
/// ```
/// Tally<String> votes = Tally.of(Map.of("Red", 53_000L, "Blue", 47_000L));
/// ```
///
/// @param <P> who gets the votes: a party, a candidate, or a state with its people. For example a `String`, or your own `enum`
/// @param votes the number of votes of everybody
public record Tally<P>(Map<P, Long> votes) {

    /// Makes the tally. Later changes of your map don't change it.
    ///
    /// @throws IllegalArgumentException if there is nobody in it, somebody has fewer than 0 votes, or nobody has a vote
    /// @throws ArithmeticException if all votes together are too many for a long
    public Tally {
        votes = Collections.unmodifiableMap(new LinkedHashMap<>(votes));
        long total = 0;
        for (Map.Entry<P, Long> entry : votes.entrySet()) {
            if (entry.getValue() < 0) {
                throw new IllegalArgumentException(entry.getKey() + " can't have " + entry.getValue() + " votes");
            }
            total = Math.addExact(total, entry.getValue());
        }
        if (total == 0) {
            throw new IllegalArgumentException("There are no votes");
        }
    }

    /// Makes the tally of a map.
    ///
    /// @throws IllegalArgumentException if there is nobody in it, somebody has fewer than 0 votes, or nobody has a vote
    public static <P> Tally<P> of(Map<P, Long> votes) {
        return new Tally<>(votes);
    }

    /// All votes together.
    public long total() {
        return votes.values().stream().mapToLong(Long::longValue).sum();
    }

    /// The votes of one of them.
    ///
    /// @throws IllegalArgumentException if this party or candidate is not in the tally
    public long of(P party) {
        Long own = votes.get(party);
        if (own == null) {
            throw new IllegalArgumentException(party + " is not in this election. There are: " + votes.keySet());
        }
        return own;
    }

    /// Which part of the votes one of them got.
    ///
    /// @throws IllegalArgumentException if this party or candidate is not in the tally
    public Probability share(P party) {
        return new Probability((double) of(party) / total());
    }

    /// Who has the most votes. In a district with one seat, this is first past the post.
    ///
    /// @throws TieException if more than one of them has the most votes
    public P winner() {
        return top(1).getFirst();
    }

    /// The ones with the most votes, the highest first. If every voter has one vote and there are more seats, this is the
    /// single non-transferable vote.
    ///
    /// @param places how many of them, such as the number of seats
    /// @throws IllegalArgumentException if there are fewer candidates than places
    /// @throws TieException if two of them are equal, and there is a place for only one
    public List<P> top(int places) {
        if (places < 1 || places > votes.size()) {
            throw new IllegalArgumentException("There are " + votes.size() + " candidates, so you can't choose " + places);
        }
        List<P> sorted = votes.keySet().stream().sorted((a, b) -> Long.compare(of(b), of(a))).toList();
        if (places < sorted.size()) {
            long last = of(sorted.get(places - 1));
            if (of(sorted.get(places)) == last) {
                throw new TieException("The last place", sorted.stream().filter(party -> of(party) == last).toList());
            }
        }
        return sorted.subList(0, places);
    }

    /// The same tally with only the ones that reach a threshold, such as 5% in Germany. The votes of the others are gone.
    ///
    /// @param threshold the smallest part of all votes that is enough, such as `new Fraction(5, 100)`
    /// @throws IllegalArgumentException if nobody reaches it
    public Tally<P> withAtLeast(Fraction threshold) {
        BigInteger needed = BigInteger.valueOf(total()).multiply(BigInteger.valueOf(threshold.numerator()));
        return only(party -> BigInteger.valueOf(of(party)).multiply(BigInteger.valueOf(threshold.denominator()))
                .compareTo(needed) >= 0);
    }

    /// The same tally with only some of the parties.
    ///
    /// @throws IllegalArgumentException if no votes are left
    public Tally<P> only(Predicate<P> chosen) {
        Map<P, Long> left = new LinkedHashMap<>(votes);
        left.keySet().removeIf(chosen.negate());
        return new Tally<>(left);
    }

    /// This tally and another one together, such as the votes of two districts.
    public Tally<P> plus(Tally<P> other) {
        Map<P, Long> sum = new LinkedHashMap<>(votes);
        other.votes.forEach((party, own) -> sum.merge(party, own, Math::addExact));
        return new Tally<>(sum);
    }
}
