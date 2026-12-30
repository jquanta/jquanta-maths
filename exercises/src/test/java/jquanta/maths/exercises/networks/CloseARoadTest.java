package jquanta.maths.exercises.networks;

import jquanta.maths.exercises.networks.CloseARoad.Place;
import jquanta.maths.exercises.networks.CloseARoad.Road;
import jquanta.maths.exercises.networks.CloseARoad.Traffic;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static jquanta.maths.exercises.networks.CloseARoad.*;
import static jquanta.maths.exercises.networks.CloseARoad.Place.*;
import static org.junit.jupiter.api.Assertions.*;

public class CloseARoadTest {

    private static final List<Place> THROUGH_NORTH = List.of(HOME, NORTH, WORK);
    private static final List<Place> THROUGH_SOUTH = List.of(HOME, SOUTH, WORK);
    private static final List<Place> SHORT = List.of(HOME, NORTH, SOUTH, WORK);

    @Test
    public void testOldRoads() {
        Traffic traffic = new Traffic(OLD, DRIVERS);
        traffic.untilNobodyChanges();
        assertEquals(Map.of(THROUGH_NORTH, 2000, THROUGH_SOUTH, 2000), traffic.routes());
        assertEquals(65, traffic.mean().si() / 60, 1e-9);
    }

    @Test
    public void testNewRoad() {
        Traffic traffic = new Traffic(NEW, DRIVERS);
        traffic.untilNobodyChanges();
        assertEquals(Map.of(SHORT, 4000), traffic.routes());
        assertEquals(81, traffic.mean().si() / 60, 1e-9);
        assertEquals(85, traffic.time(THROUGH_NORTH).si() / 60, 1e-9);
    }

    @Test
    public void testOneBreaksThePromise() {
        Traffic traffic = new Traffic(NEW, DRIVERS);
        traffic.halfNorthHalfSouth();
        assertEquals(65, traffic.mean().si() / 60, 1e-9);
        assertEquals(SHORT, traffic.bestRoute(0).nodes());
        assertEquals(41, traffic.bestRoute(0).weight().si() / 60, 0.02);
        assertEquals(41, traffic.bestRoute(1).weight().si() / 60, 0.02);
    }

    @Test
    public void testHowManyDrivers() {
        assertTrue(minutes(NEW, 2800) < minutes(OLD, 2800));
        assertTrue(minutes(NEW, 3000) > minutes(OLD, 3000));
        assertTrue(minutes(NEW, 8500) > minutes(OLD, 8500));
        assertEquals(minutes(OLD, 9000), minutes(NEW, 9000), 0.02);
    }

    /** With a toll that feels like 24 minutes, nobody takes the bridge anymore. */
    @Test
    public void testToll() {
        List<Road> roads = new ArrayList<>(OLD);
        roads.add(wide(NORTH, SOUTH, 1 + 24));
        Traffic traffic = new Traffic(roads, DRIVERS);
        traffic.untilNobodyChanges();
        assertEquals(65, traffic.mean().si() / 60, 1e-9);
    }

    /** The guess: on a quiet Sunday, the bridge helps. */
    @Test
    public void testQuietSunday() {
        assertEquals(41, minutes(NEW, 2000), 1e-9);
        assertEquals(55, minutes(OLD, 2000), 1e-9);
    }

    /** The answer of the extra challenge: the better roads help, until there are twice as many cars. */
    @Test
    public void testBetterNarrowRoads() {
        assertEquals(41, minutes(better(NEW), DRIVERS), 1e-9);
        assertEquals(55, minutes(better(OLD), DRIVERS), 1e-9);
        assertEquals(81, minutes(better(NEW), 2 * DRIVERS), 1e-9);
        assertEquals(65, minutes(better(OLD), 2 * DRIVERS), 1e-9);
    }
}
