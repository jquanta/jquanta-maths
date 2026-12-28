package jquanta.maths.voting;

import jquanta.common.Probability;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/// How many seats everybody got. This is another type than [Tally], so you can't mix up votes and seats.
///
/// @param <P> who gets the seats, such as a party or a state
/// @param seats the number of seats of everybody, also of those with 0
public record Seats<P>(Map<P, Integer> seats) {

    /// Makes the seats. Later changes of your map don't change them.
    ///
    /// @throws IllegalArgumentException if somebody has fewer than 0 seats
    public Seats {
        seats = Collections.unmodifiableMap(new LinkedHashMap<>(seats));
        seats.forEach((party, own) -> {
            if (own < 0) {
                throw new IllegalArgumentException(party + " can't have " + own + " seats");
            }
        });
    }

    /// All seats together.
    public int total() {
        return seats.values().stream().mapToInt(Integer::intValue).sum();
    }

    /// The seats of one of them. Somebody who is not in the list has 0.
    public int of(P party) {
        return seats.getOrDefault(party, 0);
    }

    /// Which part of the seats one of them got.
    ///
    /// @throws IllegalStateException if there are no seats at all
    public Probability share(P party) {
        if (total() == 0) {
            throw new IllegalStateException("There are no seats");
        }
        return new Probability((double) of(party) / total());
    }

    /// These seats and other ones together, such as those of two districts.
    public Seats<P> plus(Seats<P> other) {
        Map<P, Integer> sum = new LinkedHashMap<>(seats);
        other.seats.forEach((party, own) -> sum.merge(party, own, Math::addExact));
        return new Seats<>(sum);
    }

    /// The index of Gallagher: how far the seats are from the votes, in percentage points. 0 is perfect. The Netherlands
    /// usually has about 1, and the United Kingdom more than 10.
    ///
    /// It is the square root of half of all squared differences, so one large difference counts more than many small ones.
    /// Give it all votes, also those of the parties without a seat.
    ///
    /// @throws IllegalStateException if there are no seats at all
    public double gallagherIndex(Tally<P> votes) {
        Map<P, Integer> everybody = new LinkedHashMap<>(seats);
        votes.votes().keySet().forEach(party -> everybody.putIfAbsent(party, 0));
        double squares = 0;
        for (P party : everybody.keySet()) {
            double votesPart = votes.votes().containsKey(party) ? votes.share(party).value() : 0;
            double difference = 100 * (share(party).value() - votesPart);
            squares += difference * difference;
        }
        return Math.sqrt(squares / 2);
    }
}
