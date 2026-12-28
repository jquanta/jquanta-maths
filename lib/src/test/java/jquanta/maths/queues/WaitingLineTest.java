package jquanta.maths.queues;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WaitingLineTest {

    private static final Duration MINUTE = Duration.ofSi(60);

    /** This many customers in an hour, and one minute for each of them. */
    private static WaitingLine line(double perHour, int servers) {
        return new WaitingLine(Frequency.ofSi(perHour / 3600), MINUTE, servers);
    }

    @Test
    public void testOneServer() {
        WaitingLine line = line(48, 1);
        assertEquals(0.8, line.load(), 1e-12);
        assertEquals(0.8, line.chanceToWait().value(), 1e-12);
        assertEquals(240, line.waiting().si(), 1e-9);
        assertEquals(300, line.timeInside().si(), 1e-9);
        assertEquals(3.2, line.peopleWaiting(), 1e-12);
        assertEquals(4, line.peopleInside(), 1e-12);
    }

    /** For two servers, there is a short formula: the load squared, divided by 1 minus the load squared. */
    @Test
    public void testTwoServers() {
        assertEquals(60 * 0.64 / 0.36, line(96, 2).waiting().si(), 1e-9);
        assertEquals(60 * 0.16 / 0.84, line(48, 2).waiting().si(), 1e-9);
    }

    /** The formula of Erlang as it is in the books, with powers and factorials. */
    @Test
    public void testManyServers() {
        for (int servers = 1; servers <= 20; servers++) {
            double work = 0.85 * servers;
            double term = 1;
            double sum = 0;
            for (int k = 0; k < servers; k++) {
                sum += term;
                term *= work / (k + 1);
            }
            double all = term / (1 - 0.85);
            assertEquals(all / (sum + all), line(60 * work, servers).chanceToWait().value(), 1e-12);
        }
    }

    @Test
    public void testVeryManyServers() {
        double chance = line(60 * 1900, 2000).chanceToWait().value();
        assertTrue(chance > 0 && chance < 0.05);
    }

    @Test
    public void testChanceToWaitLonger() {
        WaitingLine line = line(96, 2);
        assertEquals(line.chanceToWait().value(), line.chanceToWaitLongerThan(Duration.ZERO).value(), 1e-12);
        // The area under this chance is the mean
        double sum = 0;
        for (int second = 0; second < 5000; second++) {
            sum += line.chanceToWaitLongerThan(Duration.ofSi(second + 0.5)).value();
        }
        assertEquals(line.waiting().si(), sum, 0.01);
        assertThrows(IllegalArgumentException.class, () -> line.chanceToWaitLongerThan(Duration.ofSi(-1)));
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> line(60, 1));
        assertThrows(IllegalArgumentException.class, () -> line(61, 1));
        assertThrows(IllegalArgumentException.class, () -> line(10, 0));
        assertThrows(IllegalArgumentException.class, () -> line(0, 1));
        assertThrows(IllegalArgumentException.class, () -> line(Double.NaN, 1));
        assertThrows(IllegalArgumentException.class, () -> new WaitingLine(Frequency.ofSi(1), Duration.ZERO, 1));
    }
}
