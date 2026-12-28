package jquanta.maths.voting;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Four ways to choose one winner. With the same ballots, they can give four different winners.
///
/// See also [Condorcet], which doesn't always have a winner.
public enum SingleWinner {

    /// The one with the most first choices wins, even without a majority. Also called first past the post. The United
    /// Kingdom, India and Canada use it in every district.
    PLURALITY {
        @Override
        public <C> C winner(Ballots<C> ballots) {
            return ballots.firstChoices().winner();
        }
    },
    /// If nobody has more than half, there is a second round between the best two. France chooses its president in this way.
    TWO_ROUNDS {
        @Override
        public <C> C winner(Ballots<C> ballots) {
            Tally<C> first = ballots.firstChoices();
            if (first.votes().size() == 1) {
                return first.winner();
            }
            for (C candidate : ballots.candidates()) {
                if (2 * first.of(candidate) > first.total()) {
                    return candidate;
                }
            }
            List<C> two = first.top(2);
            return ballots.only(two::contains).firstChoices().winner();
        }
    },
    /// As long as nobody has more than half, the last one leaves, and those ballots go to their next choice. Australia uses it
    /// for the House of Representatives. See [#rounds].
    INSTANT_RUNOFF {
        @Override
        public <C> C winner(Ballots<C> ballots) {
            return rounds(ballots).getLast().winner();
        }
    },
    /// With 4 candidates, your first choice gets 3 points, the second one 2, and so on. The most points win. Jean-Charles de
    /// Borda, 1784. See [#points].
    BORDA {
        @Override
        public <C> C winner(Ballots<C> ballots) {
            return points(ballots).winner();
        }
    };

    /// The winner of these ballots.
    ///
    /// @throws TieException if the votes can't decide it
    public abstract <C> C winner(Ballots<C> ballots);

    /// Every round of an instant runoff, until somebody has more than half of the ballots that are left. Candidates without any
    /// vote leave together.
    ///
    /// @throws TieException if two candidates are equal and one of them must leave
    public static <C> List<Tally<C>> rounds(Ballots<C> ballots) {
        List<Tally<C>> rounds = new ArrayList<>();
        Ballots<C> left = ballots;
        while (true) {
            Tally<C> now = left.firstChoices();
            rounds.add(now);
            if (now.votes().values().stream().anyMatch(votes -> 2 * votes > now.total())) {
                return List.copyOf(rounds);
            }
            List<C> last = Ballots.last(now.votes());
            left = left.only(candidate -> !last.contains(candidate));
        }
    }

    /// The points of Borda. Candidates who are not on a ballot share the points that are left. To keep everything whole, all
    /// points are doubled if somebody left out a candidate.
    public static <C> Tally<C> points(Ballots<C> ballots) {
        int size = ballots.candidates().size();
        // If one candidate is missing, we know the place. Only with two or more, they have to share
        boolean share = ballots.orders().keySet().stream().anyMatch(order -> order.size() < size - 1);
        Map<C, Long> points = new LinkedHashMap<>();
        for (C candidate : ballots.candidates()) {
            long own = 0;
            for (Map.Entry<List<C>, Integer> entry : ballots.orders().entrySet()) {
                int place = entry.getKey().indexOf(candidate);
                int missing = size - entry.getKey().size();
                // The missing ones have places with 0 to missing - 1 points, so (missing - 1) / 2 on average
                int twice = place >= 0 ? 2 * (size - 1 - place) : missing - 1;
                own += (long) entry.getValue() * twice;
            }
            points.put(candidate, share ? own : own / 2);
        }
        return new Tally<>(points);
    }
}
