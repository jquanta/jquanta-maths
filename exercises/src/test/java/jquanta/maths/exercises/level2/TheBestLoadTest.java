package jquanta.maths.exercises.level2;

import jquanta.maths.exercises.level2.TheBestLoad.Load;
import jquanta.maths.optimization.LinearProgram.Best;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Volume;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static jquanta.maths.exercises.level2.TheBestLoad.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheBestLoadTest {

    private static void assertBest(double first, double second, double total, Best best) {
        assertEquals(first, best.amounts().get(0), 0.05);
        assertEquals(second, best.amounts().get(1), 0.05);
        assertEquals(total, best.total(), 0.05);
    }

    @Test
    public void testOnlyOneKind() {
        Load potatoes = mostPotatoes(0);
        assertEquals(new Load(50, 0), potatoes);
        assertEquals(2000, potatoes.meals());
        assertEquals(3.2, 5.2 - potatoes.volume().si(), 1e-9);
        Load bread = mostBread();
        assertEquals(new Load(0, 65), bread);
        assertEquals(1950, bread.meals());
        assertEquals(480, 1000 - bread.mass().si(), 1e-9);
    }

    @Test
    public void testBest() {
        assertEquals(2296, allLoads(MOST_MASS, MOST_VOLUME).size());
        Load best = best(MOST_MASS, MOST_VOLUME);
        assertEquals(new Load(30, 50), best);
        assertEquals(2700, best.meals());
        assertEquals(1000, best.mass().si(), 1e-9);
        assertEquals(5.2, best.volume().si(), 1e-9);
    }

    @Test
    public void testLibrary() {
        assertBest(30, 50, 2700, library(MOST_MASS, MOST_VOLUME));
        assertBest(34, 40, 2560, program(MOST_MASS, MOST_VOLUME).noMoreThan(40, 1).solve());
    }

    @Test
    public void testExtraChallenges() {
        Volume roofBox = Volume.of(5.3, "m3");
        assertBest(29.4, 51.6, 2721.9, library(MOST_MASS, roofBox));
        assertFalse(new Load(29, 52).fits(MOST_MASS, roofBox));
        assertTrue(new Load(29, 51).fits(MOST_MASS, roofBox));
        assertEquals(2690, new Load(29, 51).meals());
        assertEquals(new Load(30, 50), best(MOST_MASS, roofBox));

        assertEquals(156, library(Mass.of(1100, "kg"), MOST_VOLUME).total() - 2700, 0.5);
        assertEquals(219, library(MOST_MASS, Volume.of(6.2, "m3")).total() - 2700, 0.5);
        assertBest(3, 2, 300, bars());
    }

    @Test
    public void testParcels() {
        assertEquals(6, firstFit(PARCELS, BIKE).size());
        List<List<Mass>> heaviestFirst = firstFit(heaviestFirst(PARCELS), BIKE);
        assertEquals(5, heaviestFirst.size());
        assertEquals(kilograms(57, 37), heaviestFirst.getFirst());

        List<List<Mass>> best = fewestBikes(PARCELS, BIKE);
        assertEquals(List.of(kilograms(57, 23, 20), kilograms(54, 29, 17), kilograms(50, 50), kilograms(47, 37, 16)), best);
        List<Mass> all = new ArrayList<>();
        for (List<Mass> bike : best) {
            assertEquals(100, total(bike).si(), 1e-9);
            all.addAll(bike);
        }
        assertEquals(heaviestFirst(PARCELS), heaviestFirst(all));
        assertEquals(400, total(PARCELS).si(), 1e-9);
    }
}
