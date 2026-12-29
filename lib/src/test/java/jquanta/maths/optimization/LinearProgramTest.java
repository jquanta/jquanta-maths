package jquanta.maths.optimization;

import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Volume;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class LinearProgramTest {

    private static Length m(double si) {
        return Length.ofSi(si);
    }

    private static Length[] m(double... si) {
        Length[] lengths = new Length[si.length];
        for (int i = 0; i < si.length; i++) {
            lengths[i] = m(si[i]);
        }
        return lengths;
    }

    private static LinearProgram van() {
        return LinearProgram.most(40, 30)
                .atMost(Mass.ofSi(1000), Mass.ofSi(20), Mass.ofSi(8))
                .atMost(Volume.ofSi(5.2), Volume.ofSi(0.04), Volume.ofSi(0.08));
    }

    @Test
    public void testVan() {
        LinearProgram.Best best = van().solve();
        assertEquals(30, best.amounts().get(0), 1e-9);
        assertEquals(50, best.amounts().get(1), 1e-9);
        assertEquals(2700, best.total(), 1e-9);
    }

    @Test
    public void testNoMoreThan() {
        LinearProgram.Best best = van().noMoreThan(40, 1).solve();
        assertEquals(34, best.amounts().get(0), 1e-9);
        assertEquals(40, best.amounts().get(1), 1e-9);
        // The old program didn't change
        assertThrows(IllegalArgumentException.class, () -> van().noMoreThan(1, 2));
    }

    @Test
    public void testLeast() {
        // x + y at least 10, and x at most 4: the cheap one first
        LinearProgram.Best best = LinearProgram.least(1, 3).atLeast(m(10), m(1), m(1)).noMoreThan(4, 0).solve();
        assertEquals(4, best.amounts().get(0), 1e-9);
        assertEquals(6, best.amounts().get(1), 1e-9);
        assertEquals(22, best.total(), 1e-9);
    }

    @Test
    public void testNoAnswer() {
        assertThrows(IllegalStateException.class, () -> LinearProgram.most(1).atMost(m(1), m(1)).atLeast(m(2), m(1)).solve());
        assertThrows(IllegalStateException.class, () -> LinearProgram.most(1, 1).atMost(m(1), m(1), m(0)).solve());
        assertThrows(IllegalStateException.class, () -> LinearProgram.most(1).solve());
        assertEquals(0, LinearProgram.least(1).solve().total());
    }

    @Test
    public void testMistakes() {
        assertThrows(IllegalArgumentException.class, LinearProgram::most);
        assertThrows(IllegalArgumentException.class, () -> LinearProgram.most(1, 2).atMost(m(1), m(1)));
        assertThrows(IllegalArgumentException.class, () -> LinearProgram.most(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> LinearProgram.most(1).atMost(m(Double.POSITIVE_INFINITY), m(1)));
    }

    /** With this example of Beale, a careless simplex method goes around in a circle forever. */
    @Test
    public void testNoCircle() {
        LinearProgram.Best best = LinearProgram.most(0.75, -150, 0.02, -6)
                .atMost(m(0), m(0.25, -60, -0.04, 9))
                .atMost(m(0), m(0.5, -90, -0.02, 3))
                .atMost(m(1), m(0, 0, 1, 0)).solve();
        assertEquals(0.05, best.total(), 1e-9);
    }

    /** Two things: the answer must be the best of all corners. */
    @Test
    public void testAgainstAllCorners() {
        Random random = new Random(1);
        int solved = 0;
        for (int round = 0; round < 3000; round++) {
            int rules = 2 + random.nextInt(4);
            // The last two rules say that no amount is negative
            double[][] rule = new double[rules + 2][];
            boolean most = random.nextBoolean();
            double[] worth = {1 + random.nextInt(9), 1 + random.nextInt(9)};
            LinearProgram program = most ? LinearProgram.most(worth) : LinearProgram.least(worth);
            for (int r = 0; r < rules; r++) {
                boolean atMost = random.nextInt(3) > 0;
                double[] each = {random.nextInt(9), random.nextInt(9)};
                double limit = random.nextInt(40);
                program = atMost ? program.atMost(m(limit), m(each)) : program.atLeast(m(limit), m(each));
                int sign = atMost ? 1 : -1;
                rule[r] = new double[]{sign * each[0], sign * each[1], sign * limit};
            }
            rule[rules] = new double[]{-1, 0, 0};
            rule[rules + 1] = new double[]{0, -1, 0};

            double best = Double.NaN;
            for (int a = 0; a < rule.length; a++) {
                for (int b = 0; b < a; b++) {
                    double cross = rule[a][0] * rule[b][1] - rule[a][1] * rule[b][0];
                    double x = (rule[a][2] * rule[b][1] - rule[a][1] * rule[b][2]) / cross;
                    double y = (rule[a][0] * rule[b][2] - rule[a][2] * rule[b][0]) / cross;
                    boolean allowed = cross != 0;
                    for (double[] each : rule) {
                        allowed &= each[0] * x + each[1] * y <= each[2] + 1e-9;
                    }
                    double total = worth[0] * x + worth[1] * y;
                    if (allowed && (Double.isNaN(best) || (most ? total > best : total < best))) {
                        best = total;
                    }
                }
            }
            if (Double.isNaN(best)) {
                assertThrows(IllegalStateException.class, program::solve);
                continue;
            }
            try {
                assertEquals(best, program.solve().total(), 1e-7);
                solved++;
            } catch (IllegalStateException e) {
                // Only the most can be without an end. Then a very large limit is reached
                assertTrue(most);
                assertTrue(program.atMost(m(1e6), m(1, 1)).solve().total() > 1e5);
            }
        }
        assertTrue(solved > 1000);
    }
}
