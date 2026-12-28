package jquanta.maths.exercises.networks;

import jquanta.maths.exercises.networks.MoreFriendsThanYou.Warning;
import jquanta.maths.exercises.networks.MoreFriendsThanYou.Who;
import jquanta.maths.graphs.Centrality;
import jquanta.maths.graphs.Graph;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static jquanta.maths.exercises.networks.MoreFriendsThanYou.*;
import static org.junit.jupiter.api.Assertions.*;

public class MoreFriendsThanYouTest {

    @Test
    public void testEightGirls() {
        assertEquals(10, GIRLS.links().size());
        assertEquals(2.5, meanFriends(GIRLS), 1e-12);
        assertEquals(2.99, meanOfFriends(GIRLS), 0.005);
        Map<String, Double> friends = Map.of("Betty", 4.0, "Sue", 2.75, "Alice", 3.0, "Jane", 3.5, "Dale", 3.33, "Pam", 3.33,
                "Carol", 2.0, "Tina", 2.0);
        friends.forEach((girl, mean) -> assertEquals(mean, friendsOfFriends(girl, GIRLS), 0.005));
        assertEquals(5.0 / 8, friendsHaveMore(GIRLS).value(), 1e-12);
        assertEquals("Pam", Centrality.BETWEENNESS.order(GIRLS).getFirst());
    }

    @Test
    public void testSchool() {
        Graph<Integer> school = school(STUDENTS, new Random(2));
        assertEquals(6, meanFriends(school), 0.05);
        assertEquals(16, meanOfFriends(school), 3);
        assertEquals(0.9, friendsHaveMore(school).value(), 0.04);
        assertEquals(100, school.nodes().stream().mapToInt(school::degree).max().orElseThrow(), 50);
    }

    @Test
    public void testFriendsAreEarlier() {
        Random random = new Random(3);
        Warning warning = warning(school(STUDENTS, random), random);
        assertEquals(14.8, warning.randomGroup(), 1.5);
        assertEquals(12, warning.friendsGroup(), 1.5);
        assertTrue(warning.friendsGroup() < warning.randomGroup() - 1.5);
    }

    @Test
    public void testVaccines() {
        Random random = new Random(4);
        Graph<Integer> school = school(STUDENTS, random);
        assertEquals(0.16, illInTheEnd(school, Who.NOBODY, random), 0.04);
        assertEquals(0.03, illInTheEnd(school, Who.RANDOM, random), 0.02);
        assertEquals(0.002, illInTheEnd(school, Who.FRIENDS, random), 0.002);
    }

    @Test
    public void testGroups() {
        Random random = new Random(5);
        Graph<Integer> school = school(STUDENTS, random);
        assertEquals(WATCHED, randomStudents(WATCHED, school, random).size());
        assertEquals(VACCINES, theirFriends(VACCINES, school, random).size());
    }
}
