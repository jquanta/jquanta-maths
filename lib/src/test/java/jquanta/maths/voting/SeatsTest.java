package jquanta.maths.voting;

import jquanta.common.Fraction;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static jquanta.maths.voting.DivisorMethod.*;
import static jquanta.maths.voting.QuotaMethod.*;
import static org.junit.jupiter.api.Assertions.*;

/** Votes become seats. */
public class SeatsTest {

    /** The example of Wikipedia, D'Hondt method. */
    private static final Tally<String> VOTES = Tally.of(Map.of("A", 100_000L, "B", 80_000L, "C", 30_000L, "D", 20_000L));

    @Test
    public void testDivisorMethods() {
        assertEquals(Map.of("A", 4, "B", 3, "C", 1, "D", 0), D_HONDT.divide(VOTES, 8).seats());
        assertEquals(Map.of("A", 3, "B", 3, "C", 1, "D", 1), SAINTE_LAGUE.divide(VOTES, 8).seats());
        // Divide by 1, 4, 7: 100, 80, 30, 25, 20, 20 (B again), 14.3, 11.4 thousand
        assertEquals(Map.of("A", 3, "B", 3, "C", 1, "D", 1), DANISH.divide(VOTES, 8).seats());
        // Everybody has one before somebody has two
        assertEquals(Map.of("A", 1, "B", 1, "C", 1, "D", 1), HUNTINGTON_HILL.divide(VOTES, 4).seats());
        assertEquals(Map.of("A", 1, "B", 1, "C", 0, "D", 0), HUNTINGTON_HILL.divide(VOTES, 2).seats());
    }

    /** The example of Wikipedia: with 26 seats instead of 25, D and E lose one. */
    @Test
    public void testAlabamaParadox() {
        Tally<String> votes = Tally.of(Map.of("A", 1500L, "B", 1500L, "C", 900L, "D", 500L, "E", 500L, "F", 200L));
        assertEquals(Map.of("A", 7, "B", 7, "C", 4, "D", 3, "E", 3, "F", 1), HARE.divide(votes, 25).seats());
        assertEquals(Map.of("A", 8, "B", 8, "C", 5, "D", 2, "E", 2, "F", 1), HARE.divide(votes, 26).seats());
    }

    /** A divisor method can't do that: with one seat more, nobody loses. And the seats always add up. */
    @Test
    public void testNobodyLosesWithDivisors() {
        Random random = new Random(1);
        for (int i = 0; i < 200; i++) {
            Map<Integer, Long> map = new LinkedHashMap<>();
            for (int party = 0; party < 6; party++) {
                map.put(party, 1 + random.nextLong(1_000_000));
            }
            Tally<Integer> votes = Tally.of(map);
            for (DivisorMethod method : DivisorMethod.values()) {
                Seats<Integer> before = method.divide(votes, 20);
                Seats<Integer> after = method.divide(votes, 21);
                assertEquals(20, before.total());
                assertEquals(21, after.total());
                map.keySet().forEach(party -> assertTrue(after.of(party) >= before.of(party)));
            }
            for (QuotaMethod method : QuotaMethod.values()) {
                assertEquals(20, method.divide(votes, 20).total());
            }
        }
    }

    @Test
    public void testQuota() {
        assertEquals(28_750, HARE.quota(VOTES, 8), 1e-9);
        assertEquals(25_556, DROOP.quota(VOTES, 8), 1e-9);
        // 3.48, 2.78, 1.04 and 0.70 quotas
        assertEquals(Map.of("A", 3, "B", 3, "C", 1, "D", 1), HARE.divide(VOTES, 8).seats());
        // 3.91, 3.13, 1.17 and 0.78 quotas
        assertEquals(Map.of("A", 4, "B", 3, "C", 1, "D", 0), DROOP.divide(VOTES, 8).seats());
        assertEquals(0, HARE.divide(VOTES, 0).total());
    }

    /** The people of every state in 2020, and its seats in the House of Representatives (U.S. Census Bureau). */
    private static final String STATES = """
            Alabama 5030053 7; Alaska 736081 1; Arizona 7158923 9; Arkansas 3013756 4;
            California 39576757 52; Colorado 5782171 8; Connecticut 3608298 5; Delaware 990837 1;
            Florida 21570527 28; Georgia 10725274 14; Hawaii 1460137 2; Idaho 1841377 2;
            Illinois 12822739 17; Indiana 6790280 9; Iowa 3192406 4; Kansas 2940865 4;
            Kentucky 4509342 6; Louisiana 4661468 6; Maine 1363582 2; Maryland 6185278 8;
            Massachusetts 7033469 9; Michigan 10084442 13; Minnesota 5709752 8; Mississippi 2963914 4;
            Missouri 6160281 8; Montana 1085407 2; Nebraska 1963333 3; Nevada 3108462 4;
            New Hampshire 1379089 2; New Jersey 9294493 12; New Mexico 2120220 3; New York 20215751 26;
            North Carolina 10453948 14; North Dakota 779702 1; Ohio 11808848 15; Oklahoma 3963516 5;
            Oregon 4241500 6; Pennsylvania 13011844 17; Rhode Island 1098163 2; South Carolina 5124712 7;
            South Dakota 887770 1; Tennessee 6916897 9; Texas 29183290 38; Utah 3275252 4;
            Vermont 643503 1; Virginia 8654542 11; Washington 7715946 10; West Virginia 1795045 2;
            Wisconsin 5897473 8; Wyoming 577719 1;
            """;

    /** The real House of Representatives, since 2023. Minnesota got the last seat. With 89 people more, it was New York. */
    @Test
    public void testHouseOfRepresentatives() {
        Map<String, Long> people = new LinkedHashMap<>();
        Map<String, Integer> real = new LinkedHashMap<>();
        for (String state : STATES.split(";")) {
            if (!state.isBlank()) {
                String[] words = state.strip().split(" (?=[0-9])");
                people.put(words[0], Long.valueOf(words[1]));
                real.put(words[0], Integer.valueOf(words[2]));
            }
        }
        assertEquals(50, people.size());
        assertEquals(331_108_434, Tally.of(people).total());
        assertEquals(real, HUNTINGTON_HILL.divide(Tally.of(people), 435).seats());

        people.merge("New York", 88L, Long::sum);
        assertEquals(26, HUNTINGTON_HILL.divide(Tally.of(people), 435).of("New York"));
        people.merge("New York", 1L, Long::sum);
        assertEquals(27, HUNTINGTON_HILL.divide(Tally.of(people), 435).of("New York"));
        assertEquals(7, HUNTINGTON_HILL.divide(Tally.of(people), 435).of("Minnesota"));
    }

    /** A party that has more than its part already keeps it, and gets nothing extra. */
    @Test
    public void testExtraSeats() {
        Seats<String> districts = new Seats<>(Map.of("A", 5, "E", 1));
        assertEquals(Map.of("A", 5, "B", 3, "C", 1, "D", 0, "E", 1), D_HONDT.addTo(districts, VOTES, 4).seats());
    }

    @Test
    public void testTies() {
        Tally<String> equal = Tally.of(Map.of("A", 100L, "B", 100L, "C", 1L));
        for (Apportionment method : List.of(D_HONDT, SAINTE_LAGUE, DANISH, HUNTINGTON_HILL, HARE, DROOP)) {
            assertEquals(2, List.copyOf(assertThrows(TieException.class, () -> method.divide(equal, 1)).tied()).size());
            assertEquals(1, method.divide(equal, 2).of("A"));
        }
        assertEquals("The last place: a tie between A and B", assertThrows(TieException.class,
                () -> Tally.of(new java.util.TreeMap<>(equal.votes())).winner()).getMessage());
    }

    /** 1 of 3 is exactly one third, also if a double can't say so. */
    @Test
    public void testThreshold() {
        Tally<String> votes = Tally.of(Map.of("A", 2L, "B", 1L));
        assertEquals(2, votes.withAtLeast(new Fraction(1, 3)).votes().size());
        assertEquals(1, votes.withAtLeast(new Fraction(34, 100)).votes().size());
        assertThrows(IllegalArgumentException.class, () -> votes.withAtLeast(new Fraction(9, 10)));
    }

    @Test
    public void testGallagher() {
        Tally<String> votes = Tally.of(Map.of("A", 60L, "B", 30L, "C", 10L));
        assertEquals(0, new Seats<>(Map.of("A", 6, "B", 3, "C", 1)).gallagherIndex(votes), 1e-9);
        // 40, -30 and -10 points: √((1600 + 900 + 100) / 2)
        assertEquals(Math.sqrt(1300), new Seats<>(Map.of("A", 10)).gallagherIndex(votes), 1e-9);
    }

    @Test
    public void testTally() {
        assertEquals(List.of("A", "B"), VOTES.top(2));
        assertEquals("A", VOTES.winner());
        assertEquals(230_000, VOTES.total());
        assertEquals(10.0 / 23, VOTES.share("A").value(), 1e-12);
        assertEquals(200_000, VOTES.plus(VOTES).of("A"));
        assertEquals(8, D_HONDT.divide(VOTES, 4).plus(D_HONDT.divide(VOTES, 4)).total());
        assertThrows(UnsupportedOperationException.class, () -> VOTES.votes().put("E", 1L));
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> Tally.of(Map.of()));
        assertThrows(IllegalArgumentException.class, () -> Tally.of(Map.of("A", 0L)));
        assertThrows(IllegalArgumentException.class, () -> Tally.of(Map.of("A", -1L, "B", 5L)));
        assertThrows(IllegalArgumentException.class, () -> VOTES.of("Z"));
        assertThrows(IllegalArgumentException.class, () -> VOTES.top(5));
        assertThrows(IllegalArgumentException.class, () -> new Seats<>(Map.of("A", -1)));
        assertThrows(IllegalStateException.class, () -> new Seats<>(Map.of("A", 0)).share("A"));
        assertThrows(IllegalArgumentException.class, () -> D_HONDT.divide(VOTES, -1));
        assertThrows(IllegalArgumentException.class, () -> HARE.divide(VOTES, -1));
        assertThrows(IllegalArgumentException.class, () -> HARE.quota(VOTES, 0));
        assertThrows(IllegalArgumentException.class, () -> DROOP.divide(Tally.of(Map.of("A", 5L)), 10));
    }
}
