package huygens.exercises.level2;

import huygens.maths.numbers.Fraction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Solution: which wheels do you need to let Saturn turn 29.425 times as slowly as the Earth?
 */
public class HowManyTeeth {

    static final int FEWEST_TEETH = 7;
    static final int MOST_TEETH = 220;

    /** The years that a planet needs for one round, as Christiaan Huygens calculated them. */
    static final Fraction MERCURY = new Fraction(25_335, 105_190);
    static final Fraction VENUS = new Fraction(64_725, 105_190);
    static final Fraction MARS = new Fraction(197_836, 105_190);
    static final Fraction JUPITER = new Fraction(1_247_057, 105_190);
    static final Fraction SATURN = new Fraction(77_708_431, 2_640_858);

    /** Two wheels. The first turns once a year, and the second carries the planet. */
    record Gears(int driver, int ring) {

        Gears {
            check(driver);
            check(ring);
        }

        private static void check(int teeth) {
            if (teeth < FEWEST_TEETH || teeth > MOST_TEETH) {
                throw new IllegalArgumentException("You can't make a wheel with " + teeth + " teeth");
            }
        }

        Fraction yearsPerRound() {
            return new Fraction(ring, driver);
        }
    }

    /** Two pairs of wheels, one after the other. */
    record GearTrain(Gears first, Gears second) {

        Fraction yearsPerRound() {
            return first.yearsPerRound().times(second.yearsPerRound());
        }
    }

    public static void main(String[] args) {
        System.out.println("Try everything: " + best(SATURN));
        List<Long> parts = parts(SATURN);
        System.out.println("The parts of " + SATURN + ": " + parts);
        for (int i = 1; i <= 5; i++) {
            Fraction fraction = combine(parts.subList(0, i));
            System.out.printf("%s is %.2f degrees wrong after 100 years%n", fraction, mistake(fraction, SATURN));
        }
        GearTrain huygens = new GearTrain(new Gears(121, 12), new Gears(7, 17));
        System.out.printf("Mercury of Huygens: %.2f degrees wrong%n", mistake(huygens.yearsPerRound(), MERCURY));
        GearTrain better = bestTrain(MERCURY, 121);
        System.out.printf("%s: %.3f degrees wrong%n", better, mistake(better.yearsPerRound(), MERCURY));
    }

    /** How many degrees the planet is in the wrong place after 100 years. */
    static double mistake(Fraction wheels, Fraction planet) {
        return Math.abs(100 / wheels.value() - 100 / planet.value()) * 360;
    }

    /** Tries all wheels. If two pairs are equally good, it takes the one with fewer teeth. */
    static Gears best(Fraction planet) {
        Gears best = null;
        for (int driver = FEWEST_TEETH; driver <= MOST_TEETH; driver++) {
            for (int ring = FEWEST_TEETH; ring <= MOST_TEETH; ring++) {
                Gears gears = new Gears(driver, ring);
                if (best == null || mistake(gears.yearsPerRound(), planet) < mistake(best.yearsPerRound(), planet)) {
                    best = gears;
                }
            }
        }
        return best;
    }

    /** Takes the whole part, turns the rest upside down, and goes on until there is no rest. */
    static List<Long> parts(Fraction number) {
        List<Long> parts = new ArrayList<>();
        long top = number.top();
        long bottom = number.bottom();
        while (bottom != 0) {
            parts.add(top / bottom);
            long rest = top % bottom;
            top = bottom;
            bottom = rest;
        }
        return parts;
    }

    /** The other way around: makes one fraction of the parts. */
    static Fraction combine(List<Long> parts) {
        Fraction result = new Fraction(parts.getLast(), 1);
        for (int i = parts.size() - 2; i >= 0; i--) {
            Fraction upsideDown = new Fraction(result.bottom(), result.top());
            result = new Fraction(parts.get(i), 1).plus(upsideDown);
        }
        return result;
    }

    /**
     * The best two pairs of wheels. Trying all four wheels takes too long, but only the products matter. So for each product of
     * the drivers, it only looks at the products of the rings that are closest.
     */
    static GearTrain bestTrain(Fraction planet, int mostTeeth) {
        Map<Integer, int[]> products = new HashMap<>();
        for (int a = FEWEST_TEETH; a <= mostTeeth; a++) {
            for (int b = a; b <= mostTeeth; b++) {
                products.putIfAbsent(a * b, new int[]{a, b});
            }
        }
        List<GearTrain> trains = new ArrayList<>();
        for (int drivers : products.keySet()) {
            int rings = (int) Math.round(drivers * planet.value());
            if (products.containsKey(rings)) {
                int[] driver = products.get(drivers);
                int[] ring = products.get(rings);
                trains.add(new GearTrain(new Gears(driver[0], ring[0]), new Gears(driver[1], ring[1])));
            }
        }
        return trains.stream().min(Comparator.comparingDouble(train -> mistake(train.yearsPerRound(), planet))).orElseThrow();
    }
}
