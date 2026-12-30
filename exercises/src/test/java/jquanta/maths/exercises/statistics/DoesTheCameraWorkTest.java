package jquanta.maths.exercises.statistics;

import jquanta.maths.exercises.statistics.DoesTheCameraWork.Danger;
import jquanta.maths.exercises.statistics.DoesTheCameraWork.Trial;
import org.djunits.quantity.Dimensionless;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.maths.exercises.statistics.DoesTheCameraWork.*;
import static org.junit.jupiter.api.Assertions.*;

public class DoesTheCameraWorkTest {

    @Test
    public void testYearsAreRightOnAverage() {
        Random random = new Random(1);
        Danger danger = new Danger(2.5);
        assertEquals(2.5, random.ints(200_000).map(_ -> danger.year(random)).average().orElseThrow(), 0.02);
        assertEquals(0, new Danger(0).year(random));
    }

    @Test
    public void testWorstRoads() {
        var worst = worst(roads(new Random(1)), CAMERAS);
        assertEquals(6.5, worst.stream().mapToInt(DoesTheCameraWork.Road::lastYear).average().orElseThrow(), 0.05);
        assertEquals(3.3, worst.stream().mapToDouble(road -> road.danger().perYear()).average().orElseThrow(), 0.05);
    }

    @Test
    public void testSimpleComparison() {
        assertEquals(0.50, simple(0, new Random(1)), 0.01);
        assertEquals(0.60, simple(0.2, new Random(1)), 0.01);
    }

    @Test
    public void testHonestComparison() {
        assertEquals(0, trial(0, new Random(1)).camera(), 0.01);
        Trial trial = trial(0.2, new Random(1));
        assertEquals(0.56, trial.withCamera(), 0.01);
        assertEquals(0.45, trial.withoutCamera(), 0.01);
        assertEquals(0.20, trial.camera(), 0.01);
    }

    /** In theory, the line is 1.2 + 0.4 x, because the danger is evenly spread from 0 to 4. */
    @Test
    public void testNextYear() {
        var line = nextYear(new Random(1));
        assertEquals(1.3, line.predict(Dimensionless.ofSi(0)).si(), 0.05);
        assertEquals(2.1, line.predict(Dimensionless.ofSi(2)).si(), 0.05);
        assertEquals(3.7, line.predict(Dimensionless.ofSi(6)).si(), 0.05);
        assertEquals(0.40, line.rise(Dimensionless.ONE).si(), 0.005);
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new Danger(-1));
        assertThrows(IllegalArgumentException.class, () -> new Danger(Double.NaN));
    }

    /** The answers of the extra challenges: count for more years, and look at the safest roads. */
    @Test
    public void testExtraChallenges() {
        Random random = new Random(2);
        assertEquals(0.50, countLonger(1, random), 0.01);
        assertEquals(0.33, countLonger(3, random), 0.01);
        assertEquals(0.18, countLonger(10, random), 0.01);
        assertEquals(0, roads(random).stream().mapToInt(DoesTheCameraWork.Road::lastYear).sorted().limit(CAMERAS).sum());
        assertEquals(0.9, safestNextYear(random), 0.05);
    }
}
