package jquanta.maths.voting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/// The ballots of an election in which every voter puts the candidates in order, the best one first. Voters with the same
/// order are counted together.
///
/// ```
/// Ballots<String> ballots = Ballots.of(Map.of(
///         List.of("Ann", "Bob", "Cas"), 40,
///         List.of("Cas", "Bob", "Ann"), 35));
/// ```
///
/// A voter may leave out candidates at the end. Those are all equally low for this voter.
///
/// @param <C> the candidates, such as a `String`, or your own `enum`
public final class Ballots<C> {

    private final Map<List<C>, Integer> orders = new LinkedHashMap<>();
    private final Set<C> candidates;

    private Ballots(Map<List<C>, Integer> orders, Set<C> candidates) {
        orders.forEach((order, voters) -> {
            if (order.isEmpty() || new HashSet<>(order).size() != order.size()) {
                throw new IllegalArgumentException("A ballot has every candidate at most once, and at least one: " + order);
            }
            if (voters < 1) {
                throw new IllegalArgumentException(voters + " voters can't have the order " + order);
            }
            if (!candidates.containsAll(order)) {
                throw new IllegalArgumentException("Not all of " + order + " are candidates. There are: " + candidates);
            }
            this.orders.put(List.copyOf(order), voters);
        });
        if (this.orders.isEmpty()) {
            throw new IllegalArgumentException("There are no ballots");
        }
        this.candidates = Collections.unmodifiableSet(new LinkedHashSet<>(candidates));
    }

    /// Makes the ballots. Everybody who is on at least one ballot is a candidate.
    ///
    /// @param orders how many voters chose each order
    /// @throws IllegalArgumentException if there are no ballots, or one of them has a candidate twice
    public static <C> Ballots<C> of(Map<List<C>, Integer> orders) {
        Set<C> candidates = new LinkedHashSet<>();
        orders.keySet().forEach(candidates::addAll);
        return new Ballots<>(orders, candidates);
    }

    /// Makes the ballots of a list, with one order for every voter.
    ///
    /// @throws IllegalArgumentException if there are no ballots, or one of them has a candidate twice
    public static <C> Ballots<C> of(List<List<C>> voters) {
        Map<List<C>, Integer> orders = new LinkedHashMap<>();
        voters.forEach(order -> orders.merge(order, 1, Integer::sum));
        return of(orders);
    }

    /// How many voters chose each order.
    public Map<List<C>, Integer> orders() {
        return Collections.unmodifiableMap(orders);
    }

    /// Everybody who takes part.
    public Set<C> candidates() {
        return candidates;
    }

    /// How many voters there are.
    public int voters() {
        return orders.values().stream().mapToInt(Integer::intValue).sum();
    }

    /// How many voters have each candidate at the top. Candidates who are nobody's first choice have 0.
    public Tally<C> firstChoices() {
        Map<C, Long> first = new LinkedHashMap<>();
        candidates.forEach(candidate -> first.put(candidate, 0L));
        orders.forEach((order, voters) -> first.merge(order.getFirst(), (long) voters, Long::sum));
        return new Tally<>(first);
    }

    /// How many voters like the first one better than the other one.
    ///
    /// @throws IllegalArgumentException if one of the two doesn't take part, or they are the same
    public int prefer(C one, C other) {
        if (one.equals(other) || !candidates.contains(one) || !candidates.contains(other)) {
            throw new IllegalArgumentException("Choose two different candidates of " + candidates + ", not " + one + " and " + other);
        }
        int count = 0;
        for (Map.Entry<List<C>, Integer> entry : orders.entrySet()) {
            int first = entry.getKey().indexOf(one);
            int second = entry.getKey().indexOf(other);
            if (first >= 0 && (second < 0 || first < second)) {
                count += entry.getValue();
            }
        }
        return count;
    }

    /// The same voters, if only some of the candidates take part. Everybody below them on a ballot moves up. A ballot with
    /// nobody left on it is gone.
    ///
    /// @throws IllegalArgumentException if no ballots are left
    public Ballots<C> only(Predicate<C> chosen) {
        Map<List<C>, Integer> left = new LinkedHashMap<>();
        orders.forEach((order, voters) -> {
            List<C> shorter = order.stream().filter(chosen).toList();
            if (!shorter.isEmpty()) {
                left.merge(shorter, voters, Integer::sum);
            }
        });
        Set<C> stay = new LinkedHashSet<>(candidates);
        stay.removeIf(chosen.negate());
        return new Ballots<>(left, stay);
    }

    /// The ones with the fewest votes, who leave the election now. That's one, or everybody without any vote.
    ///
    /// @throws TieException if two of them are equal and have votes, because then it matters who leaves first
    static <C> List<C> last(Map<C, Long> votes) {
        long fewest = Collections.min(votes.values());
        List<C> last = new ArrayList<>(votes.keySet());
        last.removeIf(candidate -> votes.get(candidate) != fewest);
        if (last.size() > 1 && fewest > 0) {
            throw new TieException("Who leaves the election", last);
        }
        return last;
    }

    /// For example: 40 x Ann > Bob > Cas, 35 x Cas > Bob > Ann.
    @Override
    public String toString() {
        return String.join(", ", orders.entrySet().stream().map(entry -> entry.getValue() + " x "
                + String.join(" > ", entry.getKey().stream().map(String::valueOf).toList())).toList());
    }
}
