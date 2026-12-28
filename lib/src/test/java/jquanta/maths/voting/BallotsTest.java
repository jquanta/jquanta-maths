package jquanta.maths.voting;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static jquanta.maths.voting.SingleWinner.*;
import static org.junit.jupiter.api.Assertions.*;

/** Every voter puts the candidates in order. */
public class BallotsTest {

    /** The capital of Tennessee, the example of Wikipedia: everybody wants it close to home. */
    private static final Ballots<String> TENNESSEE = Ballots.of(Map.of(
            List.of("Memphis", "Nashville", "Chattanooga", "Knoxville"), 42,
            List.of("Nashville", "Chattanooga", "Knoxville", "Memphis"), 26,
            List.of("Chattanooga", "Knoxville", "Nashville", "Memphis"), 15,
            List.of("Knoxville", "Chattanooga", "Nashville", "Memphis"), 17));

    private static final Ballots<String> CIRCLE = Ballots.of(Map.of(
            List.of("A", "B", "C", "D"), 3, List.of("B", "C", "A", "D"), 4, List.of("C", "A", "B", "D"), 2));

    @Test
    public void testTennessee() {
        assertEquals("Memphis", PLURALITY.winner(TENNESSEE));
        assertEquals("Nashville", TWO_ROUNDS.winner(TENNESSEE));
        assertEquals("Knoxville", INSTANT_RUNOFF.winner(TENNESSEE));
        assertEquals("Nashville", BORDA.winner(TENNESSEE));
        assertEquals(Optional.of("Nashville"), Condorcet.winner(TENNESSEE));
        assertEquals(Set.of("Nashville"), Condorcet.topGroup(TENNESSEE));
        assertEquals(Map.of("Memphis", 126L, "Nashville", 194L, "Chattanooga", 173L, "Knoxville", 107L), points(TENNESSEE).votes());
        assertEquals(List.of(4, 3, 2), rounds(TENNESSEE).stream().map(round -> round.votes().size()).toList());
        assertEquals(58, TENNESSEE.prefer("Nashville", "Memphis"));
    }

    @Test
    public void testParadoxOfCondorcet() {
        assertTrue(Condorcet.beats(CIRCLE, "A", "B"));
        assertTrue(Condorcet.beats(CIRCLE, "B", "C"));
        assertTrue(Condorcet.beats(CIRCLE, "C", "A"));
        assertEquals(Optional.empty(), Condorcet.winner(CIRCLE));
        assertEquals(Set.of("A", "B", "C"), Condorcet.topGroup(CIRCLE));
    }

    @Test
    public void testShortBallots() {
        Ballots<String> ballots = Ballots.of(List.of(List.of("A"), List.of("A"), List.of("B", "C"), List.of("C", "B", "A")));
        assertEquals(4, ballots.voters());
        assertEquals(3, ballots.candidates().size());
        // The two voters who only chose A like A better than B
        assertEquals(2, ballots.prefer("A", "B"));
        assertEquals(1, ballots.prefer("B", "C"));
        // Doubled: A gets 2 x 4. B and C share 1 point on those ballots, so 2 x 1, and have 4 + 2 on the others
        assertEquals(Map.of("A", 8L, "B", 8L, "C", 8L), points(ballots).votes());
        // Without A, two ballots are empty
        assertEquals(2, ballots.only(candidate -> !candidate.equals("A")).voters());
    }

    /** Somebody with a majority wins with every method except Borda, and a winner of Condorcet is alone in the top group. */
    @Test
    public void testRandomBallots() {
        Random random = new Random(1);
        int majorities = 0;
        for (int i = 0; i < 2000; i++) {
            List<List<String>> voters = new ArrayList<>();
            for (int voter = 0; voter < 15; voter++) {
                List<String> order = new ArrayList<>(List.of("A", "B", "C", "D"));
                Collections.shuffle(order, random);
                voters.add(order);
            }
            Ballots<String> ballots = Ballots.of(voters);
            Optional<String> winner = Condorcet.winner(ballots);
            winner.ifPresent(best -> assertEquals(Set.of(best), Condorcet.topGroup(ballots)));
            assertEquals(winner.isEmpty(), Condorcet.topGroup(ballots).size() > 1);
            for (String candidate : ballots.candidates()) {
                if (2 * ballots.firstChoices().of(candidate) > ballots.voters()) {
                    majorities++;
                    assertEquals(candidate, PLURALITY.winner(ballots));
                    assertEquals(candidate, TWO_ROUNDS.winner(ballots));
                    assertEquals(candidate, INSTANT_RUNOFF.winner(ballots));
                    assertEquals(candidate, winner.orElseThrow());
                }
            }
        }
        assertTrue(majorities > 20);
    }

    /**
     * By hand: 100 voters and 3 seats, so the quota is 26. Ann has 14 too many, and every ballot of hers goes on for 0.35.
     * Then Bob has 28, and is elected as well. His extra votes stop, because all his voters are done. Dan leaves, and Cas
     * wins the last seat.
     */
    @Test
    public void testTransferableVote() {
        Ballots<String> ballots = Ballots.of(Map.of(List.of("Ann", "Bob"), 40, List.of("Bob"), 14,
                List.of("Cas"), 24, List.of("Dan", "Cas"), 22));
        SingleTransferableVote.Count<String> count = SingleTransferableVote.count(ballots, 3);
        assertEquals(26, count.quota());
        assertEquals(List.of("Ann", "Bob", "Cas"), count.elected());
        assertEquals(4, count.rounds().size());
        assertEquals(0, new BigDecimal("28").compareTo(count.rounds().get(1).votes().get("Bob")));
        assertEquals(0, new BigDecimal("26").compareTo(count.rounds().get(1).votes().get("Ann")));
        assertEquals(List.of("Dan"), count.rounds().get(2).left());
        assertEquals(0, new BigDecimal("46").compareTo(count.rounds().get(3).votes().get("Cas")));
    }

    /** With one seat, it is the same as an instant runoff, and nobody without votes stands in the way. */
    @Test
    public void testOneSeat() {
        assertEquals(List.of("Knoxville"), SingleTransferableVote.count(TENNESSEE, 1).elected());
        assertEquals(List.of("A"), SingleTransferableVote.count(CIRCLE, 1).elected());
        assertEquals("A", INSTANT_RUNOFF.winner(CIRCLE));
    }

    /** Every seat is filled, and a group with more than a quota of the voters gets at least one of them. */
    @Test
    public void testRandomTransfers() {
        Random random = new Random(2);
        int counted = 0;
        for (int i = 0; i < 500; i++) {
            List<List<Integer>> voters = new ArrayList<>();
            for (int voter = 0; voter < 200; voter++) {
                List<Integer> order = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7));
                Collections.shuffle(order, random);
                if (voter < 60) {
                    order.sort((a, b) -> Boolean.compare(a > 2, b > 2));
                }
                voters.add(order);
            }
            try {
                List<Integer> elected = SingleTransferableVote.count(Ballots.of(voters), 3).elected();
                assertEquals(3, Set.copyOf(elected).size());
                assertTrue(elected.contains(1) || elected.contains(2));
                counted++;
            } catch (TieException _) {
                // It happens, with so few voters
            }
        }
        assertTrue(counted > 200);
    }

    @Test
    public void testTies() {
        Ballots<String> equal = Ballots.of(Map.of(List.of("A", "B"), 1, List.of("B", "A"), 1));
        for (SingleWinner method : SingleWinner.values()) {
            assertEquals(Set.of("A", "B"), Set.copyOf(assertThrows(TieException.class, () -> method.winner(equal)).tied()));
        }
        assertEquals(Optional.empty(), Condorcet.winner(equal));
        assertThrows(TieException.class, () -> SingleTransferableVote.count(equal, 1));
        assertEquals(2, SingleTransferableVote.count(equal, 2).elected().size());
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> Ballots.of(List.<List<String>>of()));
        assertThrows(IllegalArgumentException.class, () -> Ballots.of(List.of(List.of("A", "A"))));
        assertThrows(IllegalArgumentException.class, () -> Ballots.of(List.of(List.<String>of())));
        assertThrows(IllegalArgumentException.class, () -> Ballots.of(Map.of(List.of("A"), 0)));
        assertThrows(IllegalArgumentException.class, () -> CIRCLE.prefer("A", "A"));
        assertThrows(IllegalArgumentException.class, () -> CIRCLE.prefer("A", "Z"));
        assertThrows(IllegalArgumentException.class, () -> SingleTransferableVote.count(CIRCLE, 5));
    }
}
