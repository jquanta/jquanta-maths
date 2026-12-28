package jquanta.maths.voting;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Gives the seats away one by one. For every seat, each party divides its votes by a number that grows with the seats that
/// it has already. The highest answer gets the seat.
///
/// The only difference between the methods is the row of numbers. If it starts low and grows slowly, large parties win a bit.
/// If it starts high or grows fast, small parties do.
public enum DivisorMethod implements Apportionment {

    /// Divide by 1, 2, 3, 4... Victor D'Hondt, 1878. In the United States, it is the method of Jefferson. It is good for
    /// large parties. The Netherlands and Spain use it, among many others.
    D_HONDT {
        @Override
        BigInteger squaredDivisor(long seats) {
            return square(seats + 1);
        }
    },
    /// Divide by 1, 3, 5, 7... André Sainte-Laguë, 1910. In the United States, it is the method of Webster. It favors
    /// nobody. Germany and New Zealand use it.
    SAINTE_LAGUE {
        @Override
        BigInteger squaredDivisor(long seats) {
            return square(2 * seats + 1);
        }
    },
    /// Divide by 1, 4, 7, 10... It is good for small parties. Denmark uses it to choose in which part of the country a party
    /// gets its extra seats.
    DANISH {
        @Override
        BigInteger squaredDivisor(long seats) {
            return square(3 * seats + 1);
        }
    },
    /// Divide by √(0 · 1), √(1 · 2), √(2 · 3)... The first one is 0, so everybody gets a seat before somebody gets a second
    /// one. Since 1941, the United States uses it to divide the House of Representatives over the states.
    HUNTINGTON_HILL {
        @Override
        BigInteger squaredDivisor(long seats) {
            return BigInteger.valueOf(seats).multiply(BigInteger.valueOf(seats + 1));
        }
    };

    /// The square of the number to divide by. With squares, the root of Huntington and Hill disappears, and all numbers are
    /// whole.
    abstract BigInteger squaredDivisor(long seats);

    private static BigInteger square(long number) {
        return BigInteger.valueOf(number).pow(2);
    }

    @Override
    public <P> Seats<P> divide(Tally<P> votes, int seats) {
        return addTo(new Seats<>(Map.of()), votes, seats);
    }

    /// Goes on with parties that have some seats already. In Scotland, a party with many seats from the districts gets fewer
    /// of the extra seats in this way. The seats that they have are never taken away.
    ///
    /// @param already the seats from before
    /// @param votes the votes that count for the extra seats
    /// @param extra how many seats are added
    /// @return all seats: the ones from before and the extra ones
    /// @throws IllegalArgumentException if the number of extra seats is below 0
    /// @throws TieException if two parties have exactly the same right to the last seat
    public <P> Seats<P> addTo(Seats<P> already, Tally<P> votes, int extra) {
        QuotaMethod.checkSeats(extra);
        Map<P, Integer> result = new LinkedHashMap<>();
        votes.votes().keySet().forEach(party -> result.put(party, 0));
        result.putAll(already.seats());
        int left = extra;
        while (left > 0) {
            List<P> best = best(votes, result);
            if (best.size() > left) {
                throw new TieException("The last seat", best);
            }
            // If they are equal and there is a seat for each of them, the order doesn't matter
            best.forEach(party -> result.merge(party, 1, Integer::sum));
            left -= best.size();
        }
        return new Seats<>(result);
    }

    /// Everybody with the highest answer. Usually, that's only one.
    private <P> List<P> best(Tally<P> votes, Map<P, Integer> seats) {
        List<P> best = new ArrayList<>();
        for (P party : votes.votes().keySet()) {
            if (votes.of(party) == 0) {
                continue;
            }
            int order = best.isEmpty() ? 1 : compare(votes, seats, party, best.getFirst());
            if (order > 0) {
                best.clear();
            }
            if (order >= 0) {
                best.add(party);
            }
        }
        return best;
    }

    /// Compares votes ÷ divisor of two parties, without dividing: a/b is larger than c/d if a·d is larger than c·b.
    private <P> int compare(Tally<P> votes, Map<P, Integer> seats, P one, P other) {
        BigInteger oneDivisor = squaredDivisor(seats.get(one));
        BigInteger otherDivisor = squaredDivisor(seats.get(other));
        if (oneDivisor.signum() == 0 && otherDivisor.signum() == 0) {
            // Both have no seat yet, and are sure of one. The one with more votes goes first
            return Long.compare(votes.of(one), votes.of(other));
        }
        return square(votes.of(one)).multiply(otherDivisor).compareTo(square(votes.of(other)).multiply(oneDivisor));
    }
}
