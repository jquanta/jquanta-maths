package jquanta.maths.exercises.level1;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.level1.ThreeDoors.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ThreeDoorsTest {

    private static final int GAMES = 100_000;

    private final Random random = new Random(1657);

    @Test
    public void testHostNeverOpensYourDoorOrTheCar() {
        for (int i = 0; i < 1000; i++) {
            Door car = randomDoor(random);
            Door choice = randomDoor(random);
            Door opened = hostOpens(car, choice, random);
            assertNotEquals(car, opened);
            assertNotEquals(choice, opened);
        }
    }

    @Test
    public void testOtherDoor() {
        assertEquals(Door.RIGHT, otherDoor(Door.LEFT, Door.MIDDLE));
        assertEquals(Door.LEFT, otherDoor(Door.RIGHT, Door.MIDDLE));
    }

    @Test
    public void testManyGames() {
        assertEquals(1.0 / 3, play(Strategy.STAY, GAMES, random).value(), 0.01);
        assertEquals(2.0 / 3, play(Strategy.SWITCH, GAMES, random).value(), 0.01);
    }

    @Test
    public void testNineCases() {
        assertEquals(Probability.of(3, 9), exact(Strategy.STAY));
        assertEquals(Probability.of(6, 9), exact(Strategy.SWITCH));
        assertEquals(exact(Strategy.SWITCH).value(), exact(Strategy.STAY).not().value(), 1e-12);
    }

    @Test
    public void testForgetfulHost() {
        assertEquals(0.5, playWithForgetfulHost(Strategy.STAY, GAMES, random).value(), 0.01);
        assertEquals(0.5, playWithForgetfulHost(Strategy.SWITCH, GAMES, random).value(), 0.01);
    }

    @Test
    public void testImpossibleProbabilitiesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Probability(1.2));
        assertThrows(IllegalArgumentException.class, () -> new Probability(-0.1));
        assertThrows(IllegalArgumentException.class, () -> Probability.of(0, 0));
        assertThrows(IllegalArgumentException.class, () -> Probability.of(9, 6));
    }

    @Test
    public void testMeanHost() {
        assertEquals(1.0 / 3, playWithMeanHost(Strategy.STAY, GAMES, random).value(), 0.01);
        assertEquals(0, playWithMeanHost(Strategy.SWITCH, GAMES, random).value());
    }

    @Test
    public void testHowSureIsThis() {
        // After 100,000 games, you are usually less than 0.3 percentage points away from the real chance
        int close = 0;
        for (int i = 0; i < 100; i++) {
            if (Math.abs(play(Strategy.SWITCH, GAMES, random).value() - 2.0 / 3) < 0.003) {
                close++;
            }
        }
        assertTrue(close >= 87, "Only " + close + " of 100 times");
    }
}
