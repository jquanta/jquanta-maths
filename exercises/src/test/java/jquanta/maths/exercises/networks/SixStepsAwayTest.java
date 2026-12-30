package jquanta.maths.exercises.networks;

import jquanta.maths.graphs.Graph;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;
import java.util.Set;

import static jquanta.maths.exercises.networks.SixStepsAway.*;
import static org.junit.jupiter.api.Assertions.*;

public class SixStepsAwayTest {

    @Test
    public void testRing() {
        Graph<Integer> ring = ring(PEOPLE);
        assertEquals(200, ring.links().size());
        assertEquals(Set.of(1, 2, 98, 99), ring.neighbors(0));
        assertEquals(25, ring.shortestPath(0, 50).orElseThrow().size() - 1);
        assertEquals(12.9, ring.averageSteps(), 0.05);
        assertEquals(125, ring(1000).averageSteps(), 0.5);
        assertEquals(0.5, friendsKnowEachOther(ring), 1e-12);
    }

    @Test
    public void testMovingKeepsTheNumberOfFriendships() {
        Graph<Integer> graph = moved(PEOPLE, 10, new Random(1));
        assertEquals(200, graph.links().size());
        assertEquals(190, graph.links().stream().filter(link -> ring(PEOPLE).hasLink(link.from(), link.to())).count(), 2);
    }

    @Test
    public void testCollapse() {
        Random random = new Random(2);
        Map.of(1, 11.0, 2, 10.0, 5, 7.8, 10, 6.2, 20, 5.0, 40, 4.2)
                .forEach((moved, steps) -> assertEquals(steps, meanSteps(PEOPLE, moved, random), 0.35, moved + " moved"));
        assertEquals(12, connected(1000, 100, random).averageSteps(), 1.5);
    }

    @Test
    public void testStillAVillage() {
        Random random = new Random(3);
        assertEquals(0.42, meanKnowing(10, random), 0.02);
        assertEquals(0.03, meanKnowing(200, random), 0.01);
    }

    /** The answers of the extra challenges. */
    @Test
    public void testExtraFriendsAndTheFlu() {
        Random random = new Random(4);
        assertEquals(5.9, meanStepsWithExtra(10, random), 0.3);
        assertEquals(210, withExtra(10, random).links().size());
        assertEquals(32, daysUntilHalfIsIll(0, random), 2);
        assertEquals(16, daysUntilHalfIsIll(10, random), 1.5);
    }
}
