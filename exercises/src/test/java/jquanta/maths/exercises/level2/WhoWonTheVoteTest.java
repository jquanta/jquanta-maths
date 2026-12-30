package jquanta.maths.exercises.level2;

import jquanta.maths.voting.Ballots;
import jquanta.maths.voting.Condorcet;
import jquanta.maths.voting.SingleWinner;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static jquanta.maths.exercises.level2.WhoWonTheVote.*;
import static jquanta.maths.exercises.level2.WhoWonTheVote.Trip.*;
import static org.junit.jupiter.api.Assertions.*;

public class WhoWonTheVoteTest {

    @Test
    public void testFiveWinners() {
        assertEquals(55, SCHOOL.voters());
        assertEquals(Map.of(AQUARIUM, 18L, BEACH, 12L, CASTLE, 10L, DANCING, 9L, ESCAPE_ROOM, 6L), SCHOOL.firstChoices().votes());
        assertEquals(AQUARIUM, mostVotes(SCHOOL));
        assertEquals(BEACH, twoRounds(SCHOOL));
        assertEquals(CASTLE, lastOneLeaves(SCHOOL));
        assertEquals(DANCING, points(SCHOOL).winner());
        assertEquals(Optional.of(ESCAPE_ROOM), beatsEverybody(SCHOOL));
    }

    /** The numbers in the answers of steps 1 to 5. */
    @Test
    public void testNumbersOnThePage() {
        for (Trip other : Set.of(BEACH, CASTLE, DANCING, ESCAPE_ROOM)) {
            assertEquals(37, SCHOOL.prefer(other, AQUARIUM));
        }
        assertEquals(Map.of(AQUARIUM, 18L, BEACH, 16L, CASTLE, 12L, DANCING, 9L),
                SCHOOL.only(trip -> trip != ESCAPE_ROOM).firstChoices().votes());
        assertEquals(Map.of(AQUARIUM, 18L, BEACH, 16L, CASTLE, 21L),
                SCHOOL.only(Set.of(AQUARIUM, BEACH, CASTLE)::contains).firstChoices().votes());
        assertEquals(37, SCHOOL.prefer(CASTLE, AQUARIUM));
        assertEquals(Map.of(AQUARIUM, 72L, BEACH, 101L, CASTLE, 107L, DANCING, 136L, ESCAPE_ROOM, 134L), points(SCHOOL).votes());
        assertEquals(33, SCHOOL.prefer(ESCAPE_ROOM, BEACH));
        assertEquals(36, SCHOOL.prefer(ESCAPE_ROOM, CASTLE));
        assertEquals(28, SCHOOL.prefer(ESCAPE_ROOM, DANCING));
    }

    @Test
    public void testLibraryFindsTheSame() {
        assertEquals(mostVotes(SCHOOL), SingleWinner.PLURALITY.winner(SCHOOL));
        assertEquals(twoRounds(SCHOOL), SingleWinner.TWO_ROUNDS.winner(SCHOOL));
        assertEquals(lastOneLeaves(SCHOOL), SingleWinner.INSTANT_RUNOFF.winner(SCHOOL));
        assertEquals(points(SCHOOL), SingleWinner.points(SCHOOL));
        assertEquals(beatsEverybody(SCHOOL), Condorcet.winner(SCHOOL));
        assertEquals(Set.of(AQUARIUM, BEACH, CASTLE), Condorcet.topGroup(FRIENDS));
    }

    @Test
    public void testNobodyWins() {
        assertEquals(Optional.empty(), beatsEverybody(FRIENDS));
        assertEquals(0.087, noWinner(3, 101, new Random(1)).value(), 0.015);
        assertEquals(0.25, noWinner(5, 101, new Random(1)).value(), 0.02);
        assertEquals(0.49, noWinner(10, 101, new Random(1)).value(), 0.02);
        assertEquals(0, noWinner(2, 101, new Random(1)).value());
    }

    @Test
    public void testTactics() {
        Ballots<Trip> ballots = tactical();
        assertEquals(55, ballots.voters());
        assertEquals(ESCAPE_ROOM, points(ballots).winner());
        assertEquals(112, points(ballots).of(DANCING));
        assertEquals(134, points(ballots).of(ESCAPE_ROOM));
    }

    /** Three of the five voters like the Aquarium best, and still it loses with points. */
    @Test
    public void testMoreThanHalfCanLose() {
        assertEquals(Map.of(AQUARIUM, 6L, BEACH, 7L, CASTLE, 2L), points(MORE_THAN_HALF).votes());
        assertEquals(AQUARIUM, mostVotes(MORE_THAN_HALF));
        assertEquals(AQUARIUM, twoRounds(MORE_THAN_HALF));
        assertEquals(AQUARIUM, lastOneLeaves(MORE_THAN_HALF));
        assertEquals(Optional.of(AQUARIUM), beatsEverybody(MORE_THAN_HALF));
    }

    @Test
    public void testApproveTheFirstTwo() {
        assertEquals(Map.of(DANCING, 27, BEACH, 26, CASTLE, 21, AQUARIUM, 18, ESCAPE_ROOM, 18), approvals(SCHOOL, 2));
    }

    /** The castle can't win with points. But without the castle, somebody else wins. */
    @Test
    public void testTheCastleIsClosed() {
        for (Trip closed : Set.of(AQUARIUM, BEACH, ESCAPE_ROOM)) {
            assertEquals(DANCING, points(SCHOOL.only(trip -> trip != closed)).winner());
        }
        assertEquals(98, points(SCHOOL.only(trip -> trip != CASTLE)).of(ESCAPE_ROOM));
        assertEquals(93, points(SCHOOL.only(trip -> trip != CASTLE)).of(DANCING));
    }
}
