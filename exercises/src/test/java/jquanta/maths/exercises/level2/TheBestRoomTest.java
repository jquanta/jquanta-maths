package jquanta.maths.exercises.level2;

import jquanta.common.Fraction;
import jquanta.maths.voting.RentDivision;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static jquanta.maths.exercises.level2.TheBestRoom.*;
import static jquanta.maths.exercises.level2.TheBestRoom.Room.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheBestRoomTest {

    private static final List<Room> BEST = List.of(BALCONY, GARDEN, ATTIC);

    @Test
    public void testEverybodyWantsTheBalcony() {
        FRIENDS.forEach(friend -> assertEquals(BALCONY, favorite(friend, new Prices(400, 400, 400))));
    }

    @Test
    public void testBestWay() {
        assertEquals(6, allWays().size());
        assertEquals(BEST, bestWay(FRIENDS));
        assertEquals(1350, total(FRIENDS, BEST));
        assertEquals(1250, total(FRIENDS, List.of(GARDEN, BALCONY, ATTIC)));
        assertEquals(1200, total(FRIENDS, List.of(BALCONY, ATTIC, GARDEN)));
        assertEquals(1150, total(FRIENDS, List.of(ATTIC, BALCONY, GARDEN)));
        assertEquals(1150, total(FRIENDS, List.of(ATTIC, GARDEN, BALCONY)));
        assertEquals(1100, total(FRIENDS, List.of(GARDEN, ATTIC, BALCONY)));
    }

    @Test
    public void testFairPrices() {
        assertFalse(nobodyJealous(FRIENDS, BEST, new Prices(400, 400, 400)));
        assertFalse(nobodyJealous(FRIENDS, BEST, new Prices(600, 400, 200)));
        assertTrue(nobodyJealous(FRIENDS, BEST, new Prices(550, 370, 280)));
        List<Prices> fair = fairPrices(FRIENDS, BEST, 10);
        assertEquals(54, fair.size());
        for (List<Room> way : allWays()) {
            assertEquals(way.equals(BEST) ? 54 : 0, fairPrices(FRIENDS, way, 10).size());
        }
        assertEquals(500, fair.stream().mapToInt(Prices::balcony).min().orElseThrow());
        assertEquals(600, fair.stream().mapToInt(Prices::balcony).max().orElseThrow());
    }

    @Test
    public void testLibraryIsInTheMiddle() {
        RentDivision<String, Room> rent = library(FRIENDS);
        assertEquals(Map.of("Ann", BALCONY, "Bob", GARDEN, "Cas", ATTIC), rent.rooms());
        assertEquals(new Fraction(550, 1), rent.pays("Ann"));
        assertEquals(366.67, rent.pays("Bob").value(), 0.005);
        assertEquals(283.33, rent.pays("Cas").value(), 0.005);
    }

    /** A small lie saves some money. A large one costs the balcony. */
    @Test
    public void testAnnLies() {
        RentDivision<String, Room> small = library(List.of(annLies(560, 370, 270), BOB, CAS));
        assertEquals(BALCONY, small.rooms().get("Ann"));
        assertEquals(535.56, small.pays("Ann").value(), 0.005);
        RentDivision<String, Room> large = library(List.of(annLies(500, 400, 300), BOB, CAS));
        assertEquals(GARDEN, large.rooms().get("Ann"));
        assertEquals(377.78, large.pays("Ann").value(), 0.005);
    }

    @Test
    public void testInheritance() {
        assertEquals(new Fraction(7, 8), inheritance().firstGets().get("piano"));
        assertEquals(Fraction.ONE, inheritance().firstGets().get("painting"));
        assertEquals(Fraction.ZERO, inheritance().firstGets().get("boat"));
        assertEquals(Fraction.ZERO, inheritance().firstGets().get("clock"));
        assertEquals(63.75, inheritance().points().value(), 1e-9);
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Prices(400, 400, 300));
        assertThrows(IllegalArgumentException.class, () -> annLies(600, 600, 600));
    }
}
