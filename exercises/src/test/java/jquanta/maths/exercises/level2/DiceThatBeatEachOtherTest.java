package jquanta.maths.exercises.level2;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static jquanta.maths.exercises.level2.DiceThatBeatEachOther.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class DiceThatBeatEachOtherTest {

    private final Random random = new Random(1657);

    @Test
    public void testDie() {
        assertThrows(IllegalArgumentException.class, () -> new Die("five", List.of(1, 2, 3, 4, 5)));
        List<Integer> sides = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        Die die = new Die("normal", sides);
        sides.set(0, 100);
        assertEquals(1, die.sides().getFirst());
    }

    @Test
    public void testCircle() {
        assertEquals(20.0 / 36, RED.beats(BLUE).value(), 1e-12);
        assertEquals(20.0 / 36, BLUE.beats(GREEN).value(), 1e-12);
        assertEquals(20.0 / 36, GREEN.beats(RED).value(), 1e-12);
        assertEquals(RED.beats(BLUE).value(), simulate(RED, BLUE, 100_000, random).value(), 0.01);
        for (Die die : List.of(RED, BLUE, GREEN)) {
            assertEquals(30, die.sides().stream().mapToInt(side -> side).sum());
        }
    }

    @Test
    public void testBestDependsOnTheOrder() {
        assertNotEquals(best(List.of(RED, BLUE, GREEN)), best(List.of(BLUE, GREEN, RED)));
    }

    @Test
    public void testAnswer() {
        List<Die> dice = List.of(RED, BLUE, GREEN);
        assertEquals(GREEN, answerTo(RED, dice));
        assertEquals(RED, answerTo(BLUE, dice));
        assertEquals(BLUE, answerTo(GREEN, dice));
        assertEquals(0.71, winsMost(RED, BLUE, 25, 20_000, random).value(), 0.015);
        assertEquals(0.87, winsMost(RED, BLUE, 101, 20_000, random).value(), 0.015);
    }

    @Test
    public void testTwoDice() {
        assertEquals(44.0 / 81, beatsWithTwo(BLUE, RED).value(), 1e-12);
        assertEquals(39.0 / 81, beatsWithTwo(BLUE, GREEN).value(), 1e-12);
        assertEquals(38.0 / 81, beatsWithTwo(GREEN, BLUE).value(), 1e-12);
        assertEquals(39.0 / 81, beatsWithTwo(GREEN, RED).value(), 1e-12);
        assertEquals(38.0 / 81, beatsWithTwo(RED, GREEN).value(), 1e-12);
    }

    @Test
    public void testOtherCircles() {
        for (int i = 0; i < 4; i++) {
            assertEquals(2.0 / 3, EFRON.get(i).beats(EFRON.get((i + 1) % 4)).value(), 1e-12);
        }
        for (int i = 0; i < 3; i++) {
            assertTrue(NORMAL_NUMBERS.get(i).beats(NORMAL_NUMBERS.get((i + 1) % 3)).value() > 0.5);
        }
    }

    @Test
    public void testHowSureIsThis() {
        double[][] chances = {{1, 0.556}, {5, 0.603}, {25, 0.713}, {101, 0.869}};
        for (double[] row : chances) {
            assertEquals(row[1], exactWinsMost(RED, BLUE, (int) row[0]).value(), 0.001);
        }
        assertEquals(219, rollsNeeded(0.95));
    }
}
