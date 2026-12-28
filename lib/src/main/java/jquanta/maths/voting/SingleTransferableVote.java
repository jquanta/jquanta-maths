package jquanta.maths.voting;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Chooses a few people in one district, with one ballot on which every voter puts them in order. Whoever reaches the quota
/// is elected. If somebody has more votes than needed, the extra ones aren't lost: a part of every ballot goes on to the next
/// choice. If nobody has too many, the last one leaves, and those ballots go on as well.
///
/// Ireland and Malta choose their parliament in this way, and Australia its Senate. Every country has its own small rules for
/// the extra votes. This class follows those of the towns in Scotland: every ballot of the winner goes on, with a smaller
/// value, cut off after five digits.
public final class SingleTransferableVote {

    /// A whole vote. Smaller parts than 1/100,000 don't count.
    private static final long WHOLE = 100_000;

    private SingleTransferableVote() {
    }

    /// One round of the count.
    ///
    /// @param <C> the candidates
    /// @param votes the votes of everybody who still takes part or is elected
    /// @param elected who is elected in this round
    /// @param left who leaves the election after this round
    public record Round<C>(Map<C, BigDecimal> votes, List<C> elected, List<C> left) {
    }

    /// The whole count.
    ///
    /// @param <C> the candidates
    /// @param quota how many votes are enough for a seat
    /// @param rounds everything that happened
    /// @param elected the winners, in the order in which they were elected
    public record Count<C>(long quota, List<Round<C>> rounds, List<C> elected) {
    }

    /// Ballots that are together with one candidate, and count for the same part.
    private record Pile<C>(List<C> order, int voters, long value) {
    }

    /// Counts the votes.
    ///
    /// @param seats how many people are chosen
    /// @throws IllegalArgumentException if there is no seat, or there are fewer candidates than seats
    /// @throws TieException if two candidates are equal, and it matters who goes first
    public static <C> Count<C> count(Ballots<C> ballots, int seats) {
        if (seats < 1 || seats > ballots.candidates().size()) {
            throw new IllegalArgumentException("You can't choose " + seats + " of " + ballots.candidates().size() + " candidates");
        }
        return new Counting<>(ballots, seats).count();
    }

    private static final class Counting<C> {

        private final int seats;
        private final long quota;
        private final Map<C, List<Pile<C>>> piles = new LinkedHashMap<>();
        /// The ones who can still get votes
        private final List<C> hopeful;
        private final List<C> elected = new ArrayList<>();
        /// The winners whose extra votes went on already
        private final List<C> shared = new ArrayList<>();
        private final List<Round<C>> rounds = new ArrayList<>();

        Counting(Ballots<C> ballots, int seats) {
            this.seats = seats;
            quota = QuotaMethod.DROOP.quota(ballots.voters(), seats)[0].longValueExact();
            hopeful = new ArrayList<>(ballots.candidates());
            hopeful.forEach(candidate -> piles.put(candidate, new ArrayList<>()));
            ballots.orders().forEach((order, voters) -> piles.get(order.getFirst()).add(new Pile<>(order, voters, WHOLE)));
        }

        Count<C> count() {
            while (true) {
                Map<C, Long> votes = votes();
                List<C> now = hopeful.stream().filter(candidate -> votes.get(candidate) >= quota * WHOLE)
                        .sorted((a, b) -> Long.compare(votes.get(b), votes.get(a))).toList();
                elect(now);
                if (elected.size() == seats) {
                    return finish(votes, now);
                }
                if (elected.size() + hopeful.size() == seats) {
                    List<C> rest = List.copyOf(hopeful);
                    elect(rest);
                    List<C> all = new ArrayList<>(now);
                    all.addAll(rest);
                    return finish(votes, all);
                }
                Map<C, Long> extra = new LinkedHashMap<>();
                elected.stream().filter(candidate -> votes.get(candidate) > quota * WHOLE)
                        .forEach(candidate -> extra.put(candidate, votes.get(candidate) - quota * WHOLE));
                if (extra.isEmpty()) {
                    Map<C, Long> own = new LinkedHashMap<>();
                    hopeful.forEach(candidate -> own.put(candidate, votes.get(candidate)));
                    List<C> last = Ballots.last(own);
                    if (elected.size() + hopeful.size() - last.size() < seats) {
                        throw new TieException("Who leaves the election", last);
                    }
                    rounds.add(round(votes, now, last));
                    hopeful.removeAll(last);
                    last.forEach(this::moveOn);
                } else {
                    rounds.add(round(votes, now, List.of()));
                    share(extra, votes);
                }
            }
        }

        private void elect(List<C> now) {
            elected.addAll(now);
            hopeful.removeAll(now);
        }

        private Map<C, Long> votes() {
            Map<C, Long> votes = new LinkedHashMap<>();
            piles.forEach((candidate, own) -> votes.put(candidate,
                    own.stream().mapToLong(pile -> pile.voters * pile.value).sum()));
            // They keep exactly the quota, also after the cut-off
            shared.forEach(candidate -> votes.put(candidate, quota * WHOLE));
            return votes;
        }

        /// The extra votes of the winner with the most of them go on.
        private void share(Map<C, Long> extra, Map<C, Long> votes) {
            long most = Collections.max(extra.values());
            List<C> first = extra.keySet().stream().filter(candidate -> extra.get(candidate) == most).toList();
            if (first.size() > 1) {
                throw new TieException("Whose extra votes go first", first);
            }
            C winner = first.getFirst();
            shared.add(winner);
            List<Pile<C>> own = piles.put(winner, new ArrayList<>());
            for (Pile<C> pile : own) {
                long value = BigInteger.valueOf(most).multiply(BigInteger.valueOf(pile.value))
                        .divide(BigInteger.valueOf(votes.get(winner))).longValueExact();
                give(new Pile<>(pile.order, pile.voters, value));
            }
        }

        private void moveOn(C candidate) {
            piles.remove(candidate).forEach(this::give);
        }

        /// To the highest choice who can still use it. If there is none, the ballot is used up.
        private void give(Pile<C> pile) {
            pile.order.stream().filter(hopeful::contains).findFirst().ifPresent(next -> piles.get(next).add(pile));
        }

        private Round<C> round(Map<C, Long> votes, List<C> now, List<C> last) {
            Map<C, BigDecimal> shown = new LinkedHashMap<>();
            votes.forEach((candidate, own) -> shown.put(candidate, BigDecimal.valueOf(own, 5)));
            return new Round<>(Collections.unmodifiableMap(shown), List.copyOf(now), List.copyOf(last));
        }

        private Count<C> finish(Map<C, Long> votes, List<C> now) {
            rounds.add(round(votes, now, List.of()));
            return new Count<>(quota, List.copyOf(rounds), List.copyOf(elected));
        }
    }
}
