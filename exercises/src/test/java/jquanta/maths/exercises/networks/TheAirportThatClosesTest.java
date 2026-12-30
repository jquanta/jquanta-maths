package jquanta.maths.exercises.networks;

import jquanta.maths.exercises.networks.TheAirportThatCloses.Kind;
import jquanta.maths.graphs.Graph;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.networks.TheAirportThatCloses.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheAirportThatClosesTest {

    @Test
    public void testNetworks() {
        assertEquals(760, grid().links().size());
        assertEquals(13.3, grid().averageSteps(), 0.05);
        Random random = new Random(1);
        double routes = 0;
        double steps = 0;
        for (int i = 0; i < 20; i++) {
            Graph<Integer> hubs = hubs(random);
            assertEquals(AIRPORTS, hubs.nodes().size());
            assertTrue(hubs.isConnected());
            routes += hubs.links().size() / 20.0;
            steps += hubs.averageSteps() / 20;
        }
        assertEquals(520, routes, 10);
        assertEquals(4.6, steps, 0.2);
    }

    @Test
    public void testBadLuckAndAttack() {
        Random random = new Random(2);
        assertEquals(20, CLOSED);
        assertEquals(1, accident(Kind.GRID, CLOSED, random), 0.005);
        assertEquals(1, attack(Kind.GRID, CLOSED, random), 1e-12);
        assertEquals(0.97, accident(Kind.HUBS, CLOSED, random), 0.01);
        assertEquals(0.33, attack(Kind.HUBS, CLOSED, random), 0.06);
    }

    @Test
    public void testOneRow() {
        assertEquals(CLOSED, row(SIDE / 2).size());
        assertEquals(0.53, together(grid().withoutNodes(row(SIDE / 2))), 0.005);
    }

    @Test
    public void testBackup() {
        Random random = new Random(3);
        assertEquals(185, moreRoutes(random), 8);
        assertEquals(0.93, attack(Kind.BACKUP, CLOSED, random), 0.02);
    }

    /** The answers of the extra challenges. */
    @Test
    public void testOtherAttacksAndGuards() {
        Random random = new Random(4);
        assertEquals(0.29, smartAttack(random), 0.04);
        assertEquals(0.39, betweennessAttack(random), 0.06);
        assertEquals(0.74, guarded(5, random), 0.03);
    }
}
