package jquanta.maths.voting;

import jquanta.common.Fraction;
import jquanta.common.Probability;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Who has the most power, and what is a fair share? */
public class PowerAndFairnessTest {

    /** The council of the European Economic Community in 1958: 12 of the 17 votes were enough. */
    private static final WeightedVote<String> COUNCIL = WeightedVote.of(Tally.of(Map.of(
            "Germany", 4L, "France", 4L, "Italy", 4L, "Netherlands", 2L, "Belgium", 2L, "Luxembourg", 1L)), 12);

    @Test
    public void testCouncilOf1958() {
        Map<String, Probability> power = COUNCIL.banzhaf();
        assertEquals(5.0 / 21, power.get("Germany").value(), 1e-12);
        assertEquals(3.0 / 21, power.get("Belgium").value(), 1e-12);
        assertEquals(0, power.get("Luxembourg").value(), 1e-12);
        assertEquals(14.0 / 60, COUNCIL.shapleyShubik().get("France").value(), 1e-12);
        assertEquals(9.0 / 60, COUNCIL.shapleyShubik().get("Netherlands").value(), 1e-12);
        assertTrue(COUNCIL.passes(Set.of("Germany", "France", "Italy")));
        assertFalse(COUNCIL.passes(Set.of("Germany", "France", "Belgium", "Luxembourg")));
    }

    /** The Security Council: 9 of the 15, and none of the five permanent members against. */
    @Test
    public void testSecurityCouncil() {
        Map<Integer, Long> votes = new LinkedHashMap<>();
        for (int member = 0; member < 15; member++) {
            votes.put(member, member < 5 ? 7L : 1L);
        }
        WeightedVote<Integer> council = WeightedVote.of(Tally.of(votes), 39);
        assertEquals(421.0 / 2145, council.shapleyShubik().get(0).value(), 1e-9);
        assertEquals(4.0 / 2145, council.shapleyShubik().get(14).value(), 1e-9);
        assertEquals(848.0 / 5080, council.banzhaf().get(0).value(), 1e-9);
        assertEquals(84.0 / 5080, council.banzhaf().get(14).value(), 1e-9);
    }

    /** The fast way gives the same as simply trying all groups, also with rules about the number of members. */
    @Test
    public void testSameAsAllGroups() {
        Random random = new Random(1);
        for (int i = 0; i < 100; i++) {
            Map<Integer, Long> votes = new LinkedHashMap<>();
            for (int member = 0; member < 9; member++) {
                votes.put(member, 1 + random.nextLong(50));
            }
            WeightedVote<Integer> vote = WeightedVote.of(Tally.of(votes), new Fraction(65, 100)).withMembersAtLeast(5).alwaysWith(8);
            Map<Integer, Probability> power = vote.banzhaf();
            Map<Integer, Integer> decides = new LinkedHashMap<>();
            for (int bits = 0; bits < 1 << 9; bits++) {
                Set<Integer> group = new HashSet<>();
                for (int member = 0; member < 9; member++) {
                    if ((bits >> member & 1) == 1) {
                        group.add(member);
                    }
                }
                for (int member : group) {
                    Set<Integer> others = new HashSet<>(group);
                    others.remove(member);
                    decides.merge(member, vote.passes(group) && !vote.passes(others) ? 1 : 0, Integer::sum);
                }
            }
            double all = decides.values().stream().mapToInt(Integer::intValue).sum();
            decides.forEach((member, own) -> {
                assertEquals(own / all, power.get(member).value(), 1e-12);
                assertEquals(own / 256.0, vote.decides(member).value(), 1e-12);
            });
            assertEquals(1, vote.shapleyShubik().values().stream().mapToDouble(Probability::value).sum(), 1e-9);
        }
    }

    @Test
    public void testTwoFriendsMeetInTheMiddle() {
        // Ann finds the large room 200 better, Bob finds them equal. So a difference of 0 to 200 is fine
        RentDivision<String, String> rent = RentDivision.of(Map.of(
                "Ann", Map.of("large", 600, "small", 400), "Bob", Map.of("large", 500, "small", 500)), 1000);
        assertEquals(Map.of("Ann", "large", "Bob", "small"), rent.rooms());
        assertEquals(new Fraction(550, 1), rent.pays("Ann"));
        assertEquals(new Fraction(450, 1), rent.pays("Bob"));
        assertThrows(IllegalArgumentException.class, () -> rent.pays("Cas"));
    }

    @Test
    public void testNobodyIsJealous() {
        Random random = new Random(1);
        for (int i = 0; i < 300; i++) {
            int size = 1 + random.nextInt(6);
            Map<Integer, Map<String, Integer>> values = new LinkedHashMap<>();
            for (int person = 0; person < size; person++) {
                Map<String, Integer> own = new LinkedHashMap<>();
                for (int room = 0; room < size; room++) {
                    own.put("room " + room, random.nextInt(800));
                }
                values.put(person, own);
            }
            RentDivision<Integer, String> rent = RentDivision.of(values, 1500);
            assertEquals(size, Set.copyOf(rent.rooms().values()).size());
            assertEquals(new Fraction(1500, 1), rent.prices().values().stream().reduce(Fraction.ZERO, Fraction::plus));
            values.forEach((person, own) -> {
                double mine = own.get(rent.rooms().get(person)) - rent.pays(person).value();
                own.forEach((room, value) -> assertTrue(mine >= value - rent.prices().get(room).value() - 1e-9));
            });
        }
    }

    @Test
    public void testInheritance() {
        AdjustedWinner<String> result = AdjustedWinner.of(
                Map.of("house", 40, "piano", 50, "car", 10), Map.of("house", 60, "piano", 30, "car", 10));
        // The piano for the first one, the house for the second one, and with the car they are equal: 50 + 10 = 60
        assertEquals(Fraction.ONE, result.firstGets().get("piano"));
        assertEquals(Fraction.ONE, result.firstGets().get("car"));
        assertEquals(Fraction.ZERO, result.firstGets().get("house"));
        assertEquals(new Fraction(60, 1), result.points());
    }

    @Test
    public void testBothGetTheSame() {
        Random random = new Random(1);
        for (int i = 0; i < 500; i++) {
            Map<Integer, Integer> first = points(random);
            Map<Integer, Integer> second = points(random);
            AdjustedWinner<Integer> result = AdjustedWinner.of(first, second);
            Fraction one = Fraction.ZERO;
            Fraction other = Fraction.ZERO;
            int shared = 0;
            for (Map.Entry<Integer, Fraction> entry : result.firstGets().entrySet()) {
                Fraction part = entry.getValue();
                Fraction rest = Fraction.ONE.plus(part.times(new Fraction(-1, 1)));
                one = one.plus(part.times(new Fraction(first.get(entry.getKey()), 1)));
                other = other.plus(rest.times(new Fraction(second.get(entry.getKey()), 1)));
                shared += part.denominator() == 1 ? 0 : 1;
            }
            assertEquals(one, other);
            assertEquals(one, result.points());
            assertTrue(one.value() >= 50);
            assertTrue(shared <= 1);
        }
    }

    /** 100 points over five things, each at least 1. */
    private static Map<Integer, Integer> points(Random random) {
        Map<Integer, Integer> points = new LinkedHashMap<>();
        int left = 100;
        for (int thing = 0; thing < 4; thing++) {
            int own = 1 + random.nextInt(left - 5 + thing);
            points.put(thing, own);
            left -= own;
        }
        points.put(4, left);
        return points;
    }

    @Test
    public void testImpossible() {
        Tally<String> votes = Tally.of(Map.of("A", 2L, "B", 1L));
        assertThrows(IllegalArgumentException.class, () -> WeightedVote.of(votes, 4));
        assertThrows(IllegalArgumentException.class, () -> WeightedVote.of(votes, 0));
        assertThrows(IllegalArgumentException.class, () -> WeightedVote.of(votes, 2).withMembersAtLeast(3));
        assertThrows(IllegalArgumentException.class, () -> WeightedVote.of(votes, 2).withMembersAtLeast(2).alwaysWith(1));
        assertThrows(IllegalArgumentException.class, () -> WeightedVote.of(votes, 2).decides("C"));
        assertThrows(IllegalArgumentException.class, () -> RentDivision.of(Map.<String, Map<String, Integer>>of(), 10));
        assertThrows(IllegalArgumentException.class, () -> RentDivision.of(Map.of("A", Map.of("x", 1, "y", 2)), 10));
        assertThrows(IllegalArgumentException.class, () -> AdjustedWinner.of(Map.of("x", 1), Map.of("y", 1)));
        assertThrows(IllegalArgumentException.class, () -> AdjustedWinner.of(Map.of("x", 1), Map.of("x", 2)));
        assertThrows(IllegalArgumentException.class, () -> AdjustedWinner.of(Map.of("x", 0, "y", 1), Map.of("x", 0, "y", 1)));
        assertEquals(List.of("A"), Tally.of(Map.of("A", 1L)).top(1));
    }
}
