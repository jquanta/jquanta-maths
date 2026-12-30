package jquanta.maths.exercises.level3;

import jquanta.maths.exercises.level3.TheBridges.Bridge;
import jquanta.maths.exercises.level3.TheBridges.Land;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static jquanta.maths.exercises.level3.TheBridges.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheBridgesTest {

    @Test
    public void testKonigsberg() {
        assertEquals(7, KONIGSBERG.size());
        assertEquals(6, longestWalk(KONIGSBERG));
        assertEquals(0, completeWalks(KONIGSBERG));
        assertEquals(4, oddLands(KONIGSBERG).size());
        assertEquals(5, bridgesAt(ISLAND, KONIGSBERG));
        assertFalse(isPossible(KONIGSBERG));
        assertThrows(IllegalArgumentException.class, () -> findWalk(KONIGSBERG));
    }

    @Test
    public void testBridgesNeedAName() {
        record Nameless(Land one, Land two) {
        }
        List<Nameless> nameless = KONIGSBERG.stream().map(bridge -> new Nameless(bridge.one(), bridge.two())).toList();
        assertEquals(7, nameless.size());
        assertEquals(5, new HashSet<>(nameless).size());
        assertThrows(IllegalArgumentException.class, () -> Set.of(nameless.toArray()));
        assertNotEquals(new Nameless(ISLAND, NORTH), new Nameless(NORTH, ISLAND));
    }

    @Test
    public void testToday() {
        assertEquals(12, completeWalks(TODAY));
        assertEquals(6, completeWalks(ISLAND, TODAY));
        assertEquals(6, completeWalks(EAST, TODAY));
        assertTrue(isPossible(TODAY));
    }

    @Test
    public void testHouse() {
        assertEquals(88, completeWalks(HOUSE));
        assertEquals(44, completeWalks(new Land("left bottom"), HOUSE));
        assertEquals(44, completeWalks(new Land("right bottom"), HOUSE));
    }

    @Test
    public void testTwoSeparateRoundsAreImpossible() {
        Land a = new Land("a");
        Land b = new Land("b");
        Land c = new Land("c");
        Land d = new Land("d");
        Set<Bridge> separate = Set.of(new Bridge("1", a, b), new Bridge("2", a, b), new Bridge("3", c, d), new Bridge("4", c, d));
        assertEquals(0, oddLands(separate).size());
        assertFalse(isPossible(separate));
        assertEquals(0, completeWalks(separate));
    }

    @Test
    public void testOtherSide() {
        Bridge bridge = new Bridge("1", NORTH, ISLAND);
        assertEquals(ISLAND, bridge.otherSide(NORTH));
        assertEquals(NORTH, bridge.otherSide(ISLAND));
        assertThrows(IllegalArgumentException.class, () -> bridge.otherSide(SOUTH));
    }

    @Test
    public void testNoBridgesAtAll() {
        // Without bridges there is no land that you can't reach
        assertTrue(isConnected(Set.of()));
    }

    @Test
    public void testEulerIsRightForRandomCities() {
        Random random = new Random(1);
        List<Land> lands = List.of(NORTH, SOUTH, ISLAND, EAST, new Land("west"));
        int possible = 0;
        for (int i = 0; i < 500; i++) {
            Set<Bridge> city = new HashSet<>();
            int size = 1 + random.nextInt(7);
            for (int j = 0; j < size; j++) {
                int from = random.nextInt(5);
                city.add(new Bridge("bridge " + j, lands.get(from), lands.get((from + 1 + random.nextInt(4)) % 5)));
            }
            assertEquals(completeWalks(city) > 0, isPossible(city), city.toString());
            if (isPossible(city)) {
                possible++;
                assertIsCompleteWalk(findWalk(city), city);
            }
        }
        assertTrue(possible > 50 && possible < 450, "Was " + possible);
    }

    @Test
    public void testPostman() {
        assertEquals(9, postman(KONIGSBERG, true));
        assertEquals(8, postman(KONIGSBERG, false));
        assertEquals(5, postman(TODAY, false));
        assertEquals(6, postman(TODAY, true));
        Set<Bridge> separate = Set.of(new Bridge("1", NORTH, ISLAND), new Bridge("2", SOUTH, EAST));
        assertThrows(IllegalArgumentException.class, () -> postman(separate, true));
    }

    @Test
    public void testLargeCity() {
        Set<Bridge> city = everyPair(101);
        assertEquals(5050, city.size());
        assertIsCompleteWalk(findWalk(city), city);
    }

    @Test
    public void testACityWithoutBridges() {
        Set<Bridge> none = Set.of();
        assertTrue(isPossible(none));
        assertEquals(List.of(), findWalk(none));
        assertEquals(0, longestWalk(none));
    }

    private static void assertIsCompleteWalk(List<Bridge> walk, Set<Bridge> city) {
        assertEquals(city.size(), walk.size());
        assertEquals(city, new HashSet<>(walk));
        // Try both sides of the first bridge as the start
        assertTrue(canWalk(walk.getFirst().one(), walk) || canWalk(walk.getFirst().two(), walk), walk.toString());
    }

    private static boolean canWalk(Land here, List<Bridge> walk) {
        for (Bridge bridge : walk) {
            if (!bridge.touches(here)) {
                return false;
            }
            here = bridge.otherSide(here);
        }
        return true;
    }
}
