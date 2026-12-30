package jquanta.maths.exercises.level1;

import jquanta.maths.exercises.level1.WhenDoYouStopLooking.Room;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static jquanta.maths.exercises.level1.WhenDoYouStopLooking.*;
import static org.junit.jupiter.api.Assertions.*;

public class WhenDoYouStopLookingTest {

    private static final int MANY = 200_000;

    private static List<Room> row(int... places) {
        return java.util.Arrays.stream(places).mapToObj(Room::new).toList();
    }

    @Test
    public void testRow() {
        List<Room> row = randomRow(ROOMS, new Random(1));
        assertEquals(20, row.size());
        assertEquals(20, new HashSet<>(row).size());
        assertTrue(new Room(1).isBetterThan(new Room(2)));
        assertFalse(new Room(2).isBetterThan(new Room(2)));
    }

    @Test
    public void testChoose() {
        assertEquals(new Room(3), choose(row(3, 1, 2), 0));
        assertEquals(new Room(1), choose(row(3, 1, 2), 1));
        // The best one was skipped, so only the last one is left
        assertEquals(new Room(2), choose(row(1, 3, 2), 1));
        assertEquals(new Room(2), choose(row(4, 3, 5, 2, 1), 2));
    }

    @Test
    public void testSimulationAndExactAgree() {
        Random random = new Random(1);
        for (int skip = 0; skip < ROOMS; skip++) {
            assertEquals(exact(ROOMS, skip).value(), simulate(ROOMS, skip, MANY, random).value(), 0.006);
        }
    }

    @Test
    public void testAnswersOnThePage() {
        assertEquals(0.05, exact(20, 0).value(), 0.0005);
        assertEquals(0.18, exact(20, 1).value(), 0.005);
        assertEquals(0.31, exact(20, 3).value(), 0.005);
        assertEquals(0.34, exact(20, 4).value(), 0.005);
        assertEquals(0.38, exact(20, 7).value(), 0.005);
        assertEquals(0.36, exact(20, 10).value(), 0.005);

        int[] rooms = {5, 10, 20, 50, 100};
        int[] skip = {2, 3, 7, 18, 37};
        double[] chance = {0.433, 0.399, 0.384, 0.374, 0.371};
        for (int i = 0; i < rooms.length; i++) {
            assertEquals(skip[i], bestSkip(rooms[i]));
            assertEquals(chance[i], exact(rooms[i], skip[i]).value(), 0.0005);
        }
        assertEquals(1 / Math.E, exact(1000, bestSkip(1000)).value(), 0.001);
        assertEquals(exact(2, 0).value(), exact(2, 1).value(), 1e-12);
    }

    @Test
    public void testMeanPlace() {
        Random random = new Random(1);
        int[] skip = {0, 1, 3, 4, 7, 10};
        double[] place = {10.5, 5.78, 4.20, 4.20, 4.99, 6.20};
        for (int i = 0; i < skip.length; i++) {
            assertEquals(place[i], meanPlace(ROOMS, skip[i], MANY, random), 0.06);
        }
        // More or less than 3 or 4 is worse
        assertTrue(meanPlace(ROOMS, 2, MANY, random) > 4.4);
        assertTrue(meanPlace(ROOMS, 5, MANY, random) > 4.28);
    }

    @Test
    public void testTopThree() {
        assertEquals(0.653, topThree(ROOMS, 5, MANY, new Random(1)).value(), 0.005);
        assertEquals(5, bestSkipForTopThree(new Random(1)), 1);
    }

    @Test
    public void testGoingBack() {
        Random random = new Random(1);
        assertEquals(0.62, exactGoingBack(ROOMS, 12).value(), 0.005);
        assertEquals(0.56, exactGoingBack(ROOMS, 7).value(), 0.005);
        for (int skip = 1; skip < ROOMS; skip++) {
            assertTrue(exactGoingBack(ROOMS, skip).value() <= exactGoingBack(ROOMS, 12).value());
            assertEquals(exactGoingBack(ROOMS, skip).value(), simulateGoingBack(ROOMS, skip, MANY, random).value(), 0.006);
        }
    }

    @Test
    public void testHowSureIsThis() {
        // You skip 7 rooms, but there are not 20 of them
        assertEquals(0.265, exact(10, 7).value(), 0.0005);
        assertEquals(0.399, exact(10, bestSkip(10)).value(), 0.0005);
        assertEquals(0.316, exact(40, 7).value(), 0.0005);
        assertEquals(0.376, exact(40, bestSkip(40)).value(), 0.001);
    }
}
