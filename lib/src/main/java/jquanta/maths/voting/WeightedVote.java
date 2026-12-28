package jquanta.maths.voting;

import jquanta.common.Fraction;
import jquanta.common.Probability;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/// A vote in which some members count for more than others, such as shareholders, or the countries of the European Union. A
/// proposal passes if the members in favor have enough votes together.
///
/// Somebody with twice as many votes doesn't always have twice as much power. In 1958, Luxembourg had 1 vote in the council of
/// what is now the European Union, and it could never change anything. So this class counts how often a member *decides*: with
/// this member, a proposal passes, and without this member, it doesn't.
///
/// ```
/// WeightedVote<String> council = WeightedVote.of(Tally.of(votes), 12);
/// council.banzhaf().get("Luxembourg");
/// ```
///
/// @param <M> the members, such as a `String`, or your own `enum`
public final class WeightedVote<M> {

    /// More than this takes too long: every extra member doubles the number of groups.
    private static final int MOST_MEMBERS = 36;

    private final Tally<M> votes;
    private final long quota;
    private final int fewestMembers;
    private final int alwaysEnough;
    private final List<M> members;

    private WeightedVote(Tally<M> votes, long quota, int fewestMembers, int alwaysEnough) {
        if (quota < 1 || quota > votes.total()) {
            throw new IllegalArgumentException("The quota is between 1 and " + votes.total() + ", not " + quota);
        }
        members = List.copyOf(votes.votes().keySet());
        if (members.size() > MOST_MEMBERS) {
            throw new IllegalArgumentException("This works for at most " + MOST_MEMBERS + " members, not " + members.size());
        }
        if (fewestMembers < 0 || fewestMembers > alwaysEnough || fewestMembers > members.size()) {
            throw new IllegalArgumentException("With " + members.size() + " members, you can't ask for at least "
                    + fewestMembers + " while " + alwaysEnough + " are always enough");
        }
        this.votes = votes;
        this.quota = quota;
        this.fewestMembers = fewestMembers;
        this.alwaysEnough = alwaysEnough;
    }

    /// A vote in which a proposal needs at least this many votes.
    ///
    /// @param votes the votes of every member
    /// @param quota how many votes are enough
    /// @throws IllegalArgumentException if the quota is not between 1 and all votes, or there are more than 36 members
    public static <M> WeightedVote<M> of(Tally<M> votes, long quota) {
        return new WeightedVote<>(votes, quota, 0, Integer.MAX_VALUE);
    }

    /// A vote in which a proposal needs at least this part of all votes, such as `new Fraction(65, 100)`.
    ///
    /// @throws IllegalArgumentException if the part is not between 0 and 1, or there are more than 36 members
    public static <M> WeightedVote<M> of(Tally<M> votes, Fraction part) {
        // Rounded up
        BigInteger[] whole = BigInteger.valueOf(votes.total()).multiply(BigInteger.valueOf(part.numerator()))
                .divideAndRemainder(BigInteger.valueOf(part.denominator()));
        return of(votes, whole[0].longValueExact() + whole[1].signum());
    }

    /// The same vote, but a proposal also needs enough members, however many votes they have. The European Union asks for 15 of
    /// its 27 countries.
    ///
    /// @throws IllegalArgumentException if there are not so many members
    public WeightedVote<M> withMembersAtLeast(int members) {
        return new WeightedVote<>(votes, quota, members, alwaysEnough);
    }

    /// The same vote, but with so many members in favor, a proposal always passes. In the European Union, it takes at least 4
    /// countries to block something, so 24 of the 27 are always enough.
    ///
    /// @throws IllegalArgumentException if this is less than the members that a proposal needs
    public WeightedVote<M> alwaysWith(int members) {
        return new WeightedVote<>(votes, quota, fewestMembers, members);
    }

    /// Does a proposal pass, if only these members are in favor?
    ///
    /// @throws IllegalArgumentException if one of them is not a member
    public boolean passes(Set<M> inFavor) {
        return inFavor.stream().mapToLong(votes::of).sum() >= needed(inFavor.size());
    }

    /// How often this member decides, if everybody else tosses a coin. This is the absolute index of Banzhaf.
    ///
    /// @throws IllegalArgumentException if this is not a member
    public Probability decides(M member) {
        votes.of(member);
        return new Probability(Arrays.stream(decisions().get(member)).sum() / Math.pow(2, members.size() - 1));
    }

    /// The index of Banzhaf: of all times that somebody decides, which part is for each member? Together, they have 1.
    public Map<M, Probability> banzhaf() {
        Map<M, long[]> decisions = decisions();
        double all = decisions.values().stream().flatMapToLong(Arrays::stream).asDoubleStream().sum();
        Map<M, Probability> power = new LinkedHashMap<>();
        decisions.forEach((member, own) -> power.put(member, new Probability(Arrays.stream(own).sum() / all)));
        return power;
    }

    /// The index of Shapley and Shubik. The members come in one by one, in every possible order. How often is each of them the
    /// one who makes the proposal pass? Together, they have 1.
    public Map<M, Probability> shapleyShubik() {
        Map<M, Probability> power = new LinkedHashMap<>();
        int size = members.size();
        decisions().forEach((member, own) -> {
            double part = 0;
            // The number of ways to choose who came before
            double ways = 1;
            for (int before = 0; before < size; before++) {
                part += own[before] / ways / size;
                ways = ways * (size - 1 - before) / (before + 1);
            }
            power.put(member, new Probability(Math.min(1, part)));
        });
        return power;
    }

    /// How many votes a group of this size needs.
    private long needed(int size) {
        return size >= alwaysEnough ? 0 : size < fewestMembers ? Long.MAX_VALUE : quota;
    }

    /// For every member: the number of groups of the others that need exactly this member. The place in the row is how many
    /// others there are.
    ///
    /// More members never make a group weaker. So a member decides in all groups that win with this member, minus those that
    /// also win without.
    private Map<M, long[]> decisions() {
        int size = members.size();
        List<M> one = members.subList(0, size / 2);
        List<M> other = members.subList(size / 2, size);
        Map<M, long[]> winsWith = new LinkedHashMap<>();
        members.forEach(member -> winsWith.put(member, new long[size + 1]));
        long[] wins = new long[size + 1];
        countWins(one, other, winsWith, wins);
        countWins(other, one, winsWith, new long[size + 1]);
        Map<M, long[]> decisions = new LinkedHashMap<>();
        for (M member : members) {
            long[] with = winsWith.get(member);
            long[] own = new long[size];
            for (int others = 0; others < size; others++) {
                own[others] = with[others + 1] - (wins[others] - with[others]);
            }
            decisions.put(member, own);
        }
        return decisions;
    }

    /// Goes through all groups of one half of the members, and looks up how many groups of the other half complete them. That is
    /// much faster than all groups of everybody: for 27 countries, there are 134 million.
    private void countWins(List<M> half, List<M> rest, Map<M, long[]> winsWith, long[] wins) {
        long[][] completing = sortedVotesBySize(rest);
        long[] weights = half.stream().mapToLong(votes::of).toArray();
        long[][] with = half.stream().map(winsWith::get).toArray(long[][]::new);
        long[] sums = sums(weights);
        for (int group = 0; group < sums.length; group++) {
            for (int extra = 0; extra < completing.length; extra++) {
                int size = Integer.bitCount(group) + extra;
                long needed = needed(size);
                if (needed == Long.MAX_VALUE) {
                    continue;
                }
                long count = completing[extra].length - firstAtLeast(completing[extra], needed - sums[group]);
                wins[size] += count;
                for (int bits = group; bits != 0; bits &= bits - 1) {
                    with[Integer.numberOfTrailingZeros(bits)][size] += count;
                }
            }
        }
    }

    /// The votes of every possible group. Bit 0 of its number says if the first member is in it, and so on.
    private static long[] sums(long[] weights) {
        long[] sums = new long[1 << weights.length];
        for (int group = 1; group < sums.length; group++) {
            sums[group] = sums[group & (group - 1)] + weights[Integer.numberOfTrailingZeros(group)];
        }
        return sums;
    }

    private long[][] sortedVotesBySize(List<M> part) {
        long[] sums = sums(part.stream().mapToLong(votes::of).toArray());
        List<List<Long>> bySize = new ArrayList<>();
        for (int size = 0; size <= part.size(); size++) {
            bySize.add(new ArrayList<>());
        }
        for (int group = 0; group < sums.length; group++) {
            bySize.get(Integer.bitCount(group)).add(sums[group]);
        }
        return bySize.stream().map(list -> list.stream().mapToLong(Long::longValue).sorted().toArray()).toArray(long[][]::new);
    }

    /// The place of the first number that is large enough, or the length if there is none.
    private static int firstAtLeast(long[] sorted, long needed) {
        int low = 0;
        int high = sorted.length;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (sorted[middle] >= needed) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }
        return low;
    }
}
