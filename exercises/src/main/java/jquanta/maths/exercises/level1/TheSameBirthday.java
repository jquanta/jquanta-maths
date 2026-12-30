package jquanta.maths.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;

import java.time.MonthDay;
import java.util.Random;

/**
 * Exercise: how many people do you need, until two of them probably have the same birthday?
 *
 * The assignment is in exercises/docs/level-1/2_the_same_birthday. Every method below that says TODO is yours to finish.
 */
public class TheSameBirthday {

    static final int DAYS = 365;
    static final int GROUPS = 100_000;

    public static void main(String[] args) {
        Random random = new Random();

        // Step 2
        System.out.println("A random birthday: " + randomBirthday(random));

        // Step 3
        System.out.println("A group of 23 with the same birthday? " + hasSameBirthday(23, random));

        // Step 4
        System.out.println("The chance with 23 people: " + simulate(23, GROUPS, random));

        // Step 5
        System.out.println("The exact chance with 23 people: " + exact(23));

        // Step 6
        System.out.println("One of 23 others has your birthday: " + sameAsYou(23));

        // When everything works: remove the // in front of the next line
        // drawChart(random);

        // Step 7: remove the // in front of these lines
        // drawBirths().show();
        // System.out.println("The birthday of a random baby: " + randomRealBirthday(random));
    }

    /**
     * Step 2: chooses a random day in a year of 365 days.
     */
    static MonthDay randomBirthday(Random random) {
        return null; // TODO
    }

    /**
     * Step 3: makes a group of people with random birthdays, and tells if two of them have the same one.
     */
    static boolean hasSameBirthday(int people, Random random) {
        return false; // TODO
    }

    /**
     * Step 4: makes many groups, and calculates in which part of them two people have the same birthday.
     */
    static Probability simulate(int people, int groups, Random random) {
        return null; // TODO
    }

    /**
     * Step 5: calculates the same without random numbers.
     */
    static Probability exact(int people) {
        return null; // TODO
    }

    /**
     * Step 6: calculates the chance that at least one of these others has the same birthday as you.
     */
    static Probability sameAsYou(int others) {
        return null; // TODO
    }

    /**
     * Step 7: chooses a random baby out of all babies in Births.UNITED_STATES, and gives back its birthday.
     */
    static MonthDay randomRealBirthday(Random random) {
        return null; // TODO
    }

    /**
     * Draws both chances for groups of 1 to 80 people. This method is finished already.
     */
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

    /**
     * Draws how many babies were born on every day of the year. This method is finished already.
     */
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
