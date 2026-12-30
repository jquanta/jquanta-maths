package jquanta.maths.exercises.statistics;

import jquanta.maths.exercises.statistics.ThePlanesThatCameBack.Fund;
import jquanta.maths.exercises.statistics.ThePlanesThatCameBack.Part;
import jquanta.maths.exercises.statistics.ThePlanesThatCameBack.Plane;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static jquanta.maths.exercises.statistics.ThePlanesThatCameBack.*;
import static org.junit.jupiter.api.Assertions.*;

public class ThePlanesThatCameBackTest {

    private static final List<Plane> ALL = fly(PLANES, new Random(1));
    private static final List<Plane> BACK = back(ALL);

    @Test
    public void testHoles() {
        assertEquals(0.82, BACK.size() / (double) ALL.size(), 0.005);
        double[] back = {0.427, 0.365, 0.153, 0.054};
        for (Part part : Part.values()) {
            assertEquals(back[part.ordinal()], share(BACK, part).value(), 0.003);
            assertEquals(part.size.value(), share(ALL, part).value(), 0.003);
        }
    }

    /** From only the planes that came back, you find the numbers that we started with. */
    @Test
    public void testFatal() {
        for (Part part : Part.values()) {
            assertEquals(part.fatal.value(), fatal(BACK, part).value(), 0.02);
        }
    }

    @Test
    public void testFunds() {
        List<Fund> funds = funds(new Random(1));
        assertEquals(FUNDS, funds.size());
        assertEquals(531, funds.stream().filter(fund -> !fund.exists()).count());
        assertEquals(0.070, meanReturn(funds, true).si(), 0.003);
        assertEquals(0.050, meanReturn(funds, false).si(), 0.003);
    }

    /** The answers of the extra challenge about armor. The simulation finds the same without armor. */
    @Test
    public void testArmor() {
        assertEquals(BACK.size() / (double) ALL.size(), backWithArmor(null).value(), 0.002);
        double[] back = {0.830, 0.839, 0.832, 0.897};
        for (Part part : Part.values()) {
            assertEquals(back[part.ordinal()], backWithArmor(part).value(), 0.0006);
        }
    }

    @Test
    public void testGoodLuckDoesNotStay() {
        Random random = new Random(2);
        assertEquals(0.12, tenBest(funds(random)), 0.006);
        assertEquals(0.05, nextYears(10, 5, random), 0.002);
    }
}
