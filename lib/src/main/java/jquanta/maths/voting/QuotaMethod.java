package jquanta.maths.voting;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// The method of the largest remainder. First, it calculates the quota: the price of a seat, in votes. Every party gets a seat
/// for every full quota. Then the parties with the most votes left over get the last seats, at most one each.
///
/// It is easy to explain. But it has a strange side: with one seat more in the parliament, a party can *lose* a seat. This is
/// the Alabama paradox. A [DivisorMethod] can't do that.
public enum QuotaMethod implements Apportionment {

    /// The price of a seat is all votes ÷ all seats. Thomas Hare, 1859. In the United States, it is the method of Hamilton.
    HARE {
        @Override
        BigInteger[] quota(long votes, int seats) {
            return new BigInteger[] {BigInteger.valueOf(votes), BigInteger.valueOf(seats)};
        }
    },
    /// The lowest whole price for which you can never sell too many seats: all votes ÷ (all seats + 1), and then the next
    /// whole number. Henry Droop, 1868. South Africa uses it, and so does the [SingleTransferableVote].
    DROOP {
        @Override
        BigInteger[] quota(long votes, int seats) {
            return new BigInteger[] {BigInteger.valueOf(votes / (seats + 1L) + 1), BigInteger.ONE};
        }
    };

    /// The price of a seat, as a fraction: the number above the line, and the one below it.
    abstract BigInteger[] quota(long votes, int seats);

    /// The price of a seat, in votes.
    ///
    /// @throws IllegalArgumentException if there is no seat
    public double quota(Tally<?> votes, int seats) {
        if (seats < 1) {
            throw new IllegalArgumentException("Without a seat, there is no price of a seat");
        }
        BigInteger[] quota = quota(votes.total(), seats);
        return quota[0].doubleValue() / quota[1].doubleValue();
    }

    @Override
    public <P> Seats<P> divide(Tally<P> votes, int seats) {
        checkSeats(seats);
        Map<P, Integer> result = new LinkedHashMap<>();
        votes.votes().keySet().forEach(party -> result.put(party, 0));
        if (seats == 0) {
            return new Seats<>(result);
        }
        BigInteger[] quota = quota(votes.total(), seats);
        Map<P, BigInteger> remainders = new LinkedHashMap<>();
        int left = seats;
        for (P party : votes.votes().keySet()) {
            BigInteger[] parts = BigInteger.valueOf(votes.of(party)).multiply(quota[1]).divideAndRemainder(quota[0]);
            result.put(party, parts[0].intValueExact());
            remainders.put(party, parts[1]);
            left -= parts[0].intValueExact();
        }
        if (left > 0) {
            lastSeats(remainders, left).forEach(party -> result.merge(party, 1, Integer::sum));
        }
        return new Seats<>(result);
    }

    private static <P> List<P> lastSeats(Map<P, BigInteger> remainders, int left) {
        List<P> sorted = new ArrayList<>(remainders.keySet());
        sorted.sort((a, b) -> remainders.get(b).compareTo(remainders.get(a)));
        if (left > sorted.size()) {
            // Only with Droop, and only if there are very few votes for so many seats
            throw new IllegalArgumentException("There are too few votes to divide so many seats in this way");
        }
        if (left < sorted.size() && remainders.get(sorted.get(left)).equals(remainders.get(sorted.get(left - 1)))) {
            BigInteger last = remainders.get(sorted.get(left));
            throw new TieException("The last seat", sorted.stream().filter(party -> remainders.get(party).equals(last)).toList());
        }
        return sorted.subList(0, left);
    }

    static void checkSeats(int seats) {
        if (seats < 0) {
            throw new IllegalArgumentException("You can't divide " + seats + " seats");
        }
    }
}
