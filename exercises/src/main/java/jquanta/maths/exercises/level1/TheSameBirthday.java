package jquanta.maths.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Solution: how many people do you need, until two of them probably have the same birthday?
 *
 * The assignment is in exercises/docs/level-1/2_the_same_birthday.
 */
public class TheSameBirthday {

    static final int DAYS = 365;
    static final int GROUPS = 100_000;
    static final int ALL_BABIES = Births.UNITED_STATES.stream().mapToInt(Births::babies).sum();

    public static void main(String[] args) {
        Random random = new Random();
        System.out.println("A random birthday: " + randomBirthday(random));

        for (int people = 10; people <= 60; people += 10) {
            System.out.println(people + " people: " + simulate(people, GROUPS, random) + ", exactly " + exact(people));
        }

        int needed = peopleNeeded();
        System.out.println("More than half for the first time with " + needed + " people: " + exact(needed));
        System.out.println("One of 23 others has the same birthday as you: " + sameAsYou(23));
        System.out.println("One of 182 others: " + sameAsYou(182));
        System.out.println("One of 252 others: " + sameAsYou(252).value() + ", and of 253: " + sameAsYou(253).value());

        drawChart(random);

        drawBirths().show();
        System.out.println("The birthday of a random baby: " + randomRealBirthday(random));
        for (int people : new int[] {22, 23, 30}) {
            System.out.printf("%d people with real birthdays: %s, exactly %.2f%% (and %.2f%% if all days were equal)%n", people,
                    simulateReal(people, GROUPS, random), 100 * exactReal(people).value(), 100 * exact(people).value());
        }
    }

    /** A random day in a year of 365 days. */
    static MonthDay randomBirthday(Random random) {
        int day = 1 + random.nextInt(DAYS);
        return MonthDay.from(LocalDate.ofYearDay(2027, day));
    }

    /** Makes a group of people with random birthdays, and tells if two of them have the same one. */
    static boolean hasSameBirthday(int people, Random random) {
        Set<MonthDay> birthdays = new HashSet<>();
        for (int i = 0; i < people; i++) {
            if (!birthdays.add(randomBirthday(random))) {
                return true;
            }
        }
        return false;
    }

    static Probability simulate(int people, int groups, Random random) {
        int found = 0;
        for (int i = 0; i < groups; i++) {
            if (hasSameBirthday(people, random)) {
                found++;
            }
        }
        return Probability.of(found, groups);
    }

    /** Everybody who comes in must have a birthday that nobody has yet. */
    static Probability exact(int people) {
        Probability allDifferent = new Probability(1);
        for (int i = 0; i < people; i++) {
            allDifferent = allDifferent.and(Probability.of(DAYS - i, DAYS));
        }
        return allDifferent.not();
    }

    /** The smallest group with a chance of more than a half. */
    static int peopleNeeded() {
        int people = 1;
        while (exact(people).value() <= 0.5) {
            people++;
        }
        return people;
    }

    static Probability sameAsYou(int others) {
        return Probability.of(1, DAYS).atLeastOnce(others);
    }

    /** Step 7: a random baby of all babies. So a day with many babies is chosen more often. */
    static MonthDay randomRealBirthday(Random random) {
        int baby = random.nextInt(ALL_BABIES);
        for (Births births : Births.UNITED_STATES) {
            if (baby < births.babies()) {
                return births.day();
            }
            baby -= births.babies();
        }
        throw new IllegalStateException("There are not so many babies");
    }

    /** The same as simulate and hasSameBirthday, but with real birthdays. */
    static Probability simulateReal(int people, int groups, Random random) {
        int found = 0;
        for (int i = 0; i < groups; i++) {
            Set<MonthDay> birthdays = new HashSet<>();
            boolean same = false;
            for (int j = 0; j < people && !same; j++) {
                same = !birthdays.add(randomRealBirthday(random));
            }
            if (same) {
                found++;
            }
        }
        return Probability.of(found, groups);
    }

    /**
     * The exact chance if the days are not equally likely. The days come one by one, and nobody or one person has that day as
     * birthday. different[n] is the chance that n people all have another birthday, if you only use the days until now.
     */
    static Probability exactReal(int people) {
        double[] different = new double[people + 1];
        different[0] = 1;
        for (Births births : Births.UNITED_STATES) {
            double chance = (double) births.babies() / ALL_BABIES;
            for (int n = people; n > 0; n--) {
                // Any of these n people can be the one with this birthday
                different[n] += n * chance * different[n - 1];
            }
        }
        return new Probability(different[people]).not();
    }

    static void drawChart(Random random) {
        SimpleChart chart = new SimpleChart("Do two people have the same birthday?");
        chart.setXAxis("People");
        chart.setYAxis("Chance (%)");
        for (int people = 1; people <= 80; people++) {
            chart.addPoint("Two of them have the same birthday", people, 100 * simulate(people, 10_000, random).value());
            chart.addPoint("One of them has your birthday", people, 100 * sameAsYou(people).value());
        }
        chart.show();
    }

    static SimpleChart drawBirths() {
        SimpleChart chart = new SimpleChart("Babies born in the United States, 2000 to 2014");
        chart.setXAxis("Day of the year (1 is 1 January)");
        chart.setYAxis("Babies per day");
        int day = 1;
        for (Births births : Births.UNITED_STATES) {
            // 29 February was there only 4 times in these 15 years, so it can't be compared with the others
            if (!births.day().equals(MonthDay.of(2, 29))) {
                chart.addPoint("Average of 15 years", day++, births.babies() / 15.0);
            }
        }
        return chart;
    }
}
