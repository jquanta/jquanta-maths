package jquanta.maths.voting;

import jquanta.common.Fraction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Two people divide some things, such as an inheritance. Each of them divides the same number of points over the things,
/// often 100, to say how much they want them. Both get the same number of points, and nobody wants to change. At most one
/// thing has to be shared: for example, they sell it, or use it in turns.
///
/// Steven Brams and Alan Taylor thought of this method in the 1990s. It only works if both tell the truth.
///
/// @param <T> the things
/// @param firstGets which part of every thing is for the first person: 1, 0, or something between them for the one that
///                  they share. The rest is for the second person
/// @param points how many points each of them gets
public record AdjustedWinner<T>(Map<T, Fraction> firstGets, Fraction points) {

    /// Divides the things.
    ///
    /// @param first the points that the first person gives to every thing
    /// @param second the points that the second person gives to the same things
    /// @throws IllegalArgumentException if they don't have the same things or the same number of points, or nobody wants
    ///                                  one of the things
    public static <T> AdjustedWinner<T> of(Map<T, Integer> first, Map<T, Integer> second) {
        if (first.isEmpty() || !first.keySet().equals(second.keySet())) {
            throw new IllegalArgumentException("Both give points to the same things");
        }
        long all = 0;
        long allOfSecond = 0;
        for (T thing : first.keySet()) {
            int one = first.get(thing);
            int other = second.get(thing);
            if (one < 0 || other < 0 || one + (long) other == 0) {
                throw new IllegalArgumentException("Points can't be below 0, and somebody must want the " + thing);
            }
            all += one;
            allOfSecond += other;
        }
        if (all != allOfSecond) {
            throw new IllegalArgumentException("Both have the same number of points, not " + all + " and " + allOfSecond);
        }
        // The things that the first person wants the most, compared with the second one, come first. Nothing is divided here:
        // a/b is larger than c/d if a·d is larger than c·b
        List<T> things = new ArrayList<>(first.keySet());
        things.sort((a, b) -> Long.compare((long) first.get(b) * second.get(a), (long) first.get(a) * second.get(b)));

        Map<T, Fraction> firstGets = new LinkedHashMap<>();
        long own = 0;
        long left = all;
        Fraction points = Fraction.ZERO;
        for (T thing : things) {
            long one = first.get(thing);
            long other = second.get(thing);
            if (own + one <= left - other) {
                // Even with all of it, the first person doesn't have more than the second one
                firstGets.put(thing, Fraction.ONE);
                own += one;
                left -= other;
                points = new Fraction(own, 1);
            } else if (own < left) {
                // Somewhere in this thing, they are equal
                Fraction part = new Fraction(left - own, one + other);
                firstGets.put(thing, part);
                points = new Fraction(own, 1).plus(part.times(new Fraction(one, 1)));
                own = left;
            } else {
                firstGets.put(thing, Fraction.ZERO);
            }
        }
        return new AdjustedWinner<>(Collections.unmodifiableMap(firstGets), points);
    }
}
