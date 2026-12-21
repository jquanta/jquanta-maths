package jquanta.maths.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.chance.Probability;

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
}
