package jquanta.maths.exercises.networks;

import jquanta.common.Probability;
import jquanta.maths.graphs.Graph;
import jquanta.maths.graphs.Link;
import jquanta.maths.graphs.PageRank;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static jquanta.maths.exercises.networks.TheMostImportantPage.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheMostImportantPageTest {

    private static final Map<String, Double> RANKS = Map.of("Encyclopedia", 0.220, "News", 0.216, "Videos", 0.180, "Weather", 0.125,
            "School", 0.110, "Shop", 0.098, "Recipes", 0.017, "Cats", 0.017, "Dogs", 0.017);

    private static final Graph<String> WITH_DOGS = WEB.with(new Link<>("Encyclopedia", "Dogs"));

    @Test
    public void testLinks() {
        assertEquals(Map.of("Encyclopedia", 6, "Videos", 5, "News", 2, "Weather", 2, "Shop", 2, "School", 1, "Recipes", 0, "Cats", 0,
                "Dogs", 0), linksTo(WEB));
    }

    @Test
    public void testRanks() {
        Map<String, Probability> exact = PageRank.of(WEB).ranks();
        Map<String, Probability> surfer = surf(WEB, "Cats", STEPS, PageRank.USUAL, new Random(2));
        RANKS.forEach((page, rank) -> {
            assertEquals(rank, exact.get(page).value(), 0.0006, page);
            assertEquals(exact.get(page).value(), surfer.get(page).value(), 0.003, page);
        });
    }

    @Test
    public void testTrap() {
        Random random = new Random(3);
        Map<String, Probability> stuck = surf(trap(), "Cats", STEPS, new Probability(1), random);
        assertEquals(0.5, stuck.get("Videos").value(), 0.001);
        assertEquals(0.5, stuck.get("Shop").value(), 0.001);
        Map<String, Probability> free = surf(trap(), "Cats", STEPS, PageRank.USUAL, random);
        assertEquals(0.32, free.get("Videos").value(), 0.006);
        assertEquals(0.09, free.get("Encyclopedia").value(), 0.006);
    }

    @Test
    public void testFarm() {
        Graph<String> web = farm(WITH_DOGS, FARM);
        assertEquals(5, linksTo(web).get("Cats"));
        assertEquals(1, linksTo(web).get("Dogs"));
        assertEquals(0.056, PageRank.of(web).ranks().get("Cats").value(), 0.0005);
        assertEquals(0.073, PageRank.of(web).ranks().get("Dogs").value(), 0.0005);
        assertEquals(9, farmPagesNeeded());
        Map<String, Probability> circle = PageRank.of(circle(FARM)).ranks();
        assertEquals(0.20, circle.get("Cats").value(), 0.005);
        assertEquals("Cats", order(circle).getFirst());
        assertEquals(PageRank.of(WEB).ranks().get("Cats").value(), PageRank.of(WITH_DOGS).ranks().get("Cats").value(), 1e-9);
    }

    /** The answer of the extra challenge about another surfer. */
    @Test
    public void testAnotherSurfer() {
        Map<String, Probability> jumper = PageRank.of(WEB, new Probability(0.5)).ranks();
        assertEquals(0.187, jumper.get("Encyclopedia").value(), 0.0006);
        assertEquals(0.056, jumper.get("Cats").value(), 0.0006);
        Map<String, Probability> clicker = PageRank.of(WEB, new Probability(0.99)).ranks();
        assertEquals("News", order(clicker).getFirst());
        assertEquals(0.254, clicker.get("News").value(), 0.0006);
        assertEquals(0.001, clicker.get("Cats").value(), 0.0006);
    }
}
