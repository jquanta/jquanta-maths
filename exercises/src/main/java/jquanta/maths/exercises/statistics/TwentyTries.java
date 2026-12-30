package jquanta.maths.exercises.statistics;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.stats.ConfidenceInterval;
import jquanta.maths.stats.Sample;
import jquanta.maths.stats.WelchTest;
import org.djunits.quantity.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Solution: twenty foods, and none of them does anything. Why do you still find one that works?
 *
 * The assignment is in exercises/docs/statistics/6_twenty_tries.
 */
public class TwentyTries {

    /** Below this, people call a result significant. */
    static final Probability LIMIT = new Probability(0.05);

    static final int FOODS = 20;
    static final int GROUP = 15;
    static final int STUDIES = 5000;

    /** Two groups of students: how long did they sleep? */
    record Experiment(Sample<Duration> withFood, Sample<Duration> without) {

        /** How much longer the first group slept. */
        Duration difference() {
            return withFood.mean().subtract(without.mean());
        }

        /** Divides the same students over two new groups, by chance. */
        Experiment shuffle(Random random) {
            List<Duration> all = new ArrayList<>(withFood.values());
            all.addAll(without.values());
            Collections.shuffle(all, random);
            return new Experiment(Sample.of(all.subList(0, withFood.size())), Sample.of(all.subList(withFood.size(), all.size())));
        }

        /** How often does luck alone give a difference that is at least this large? */
        Probability pValue(int times, Random random) {
            int asLarge = 0;
            for (int i = 0; i < times; i++) {
                asLarge += shuffle(random).difference().abs().ge(difference().abs()) ? 1 : 0;
            }
            return Probability.of(asLarge, times);
        }
    }

    public static void main(String[] args) {
        Random random = new Random(11);
        for (int food = 1; food <= FOODS; food++) {
            Experiment experiment = experiment(GROUP, random);
            Probability p = experiment.pValue(5000, random);
            System.out.printf("Food %d: %.0f minutes longer, p = %s%s%n", food,
                    experiment.difference().getInUnit(Duration.Unit.min), p, p.value() < LIMIT.value() ? "  <-- Significant!" : "");
            if (p.value() < LIMIT.value()) {
                System.out.println("  With this food: " + minutes(experiment.withFood())
                        + ", and without: " + minutes(experiment.without()));
            }
        }

        System.out.println("One food that does nothing is significant: " + found(1, LIMIT, random));
        System.out.println("At least one of 20: " + found(FOODS, LIMIT, random) + ", and calculated: " + LIMIT.atLeastOnce(FOODS));
        Probability stricter = new Probability(LIMIT.value() / FOODS);
        System.out.println("With a limit that is 20 times stricter: " + found(FOODS, stricter, random));
        System.out.println("Try the winner again: " + found(1, LIMIT, random));
        System.out.println("Look after every 10 students, and stop if it works: " + stopWhenItWorks(random));
        System.out.println("The chocolate study, with 18 measurements: " + LIMIT.atLeastOnce(18));
        for (int students : new int[] {GROUP, 45}) {
            System.out.println("A food that gives 30 minutes, with " + students + " students in each group, is found: "
                    + foundIfItWorks(new Duration(30, Duration.Unit.min), students, random));
        }
        draw().show();
    }

    /** Everybody sleeps about 8 hours, more or less 50 minutes. The food does nothing! */
    static Sample<Duration> sleep(int students, Random random) {
        List<Duration> nights = new ArrayList<>();
        for (int i = 0; i < students; i++) {
            nights.add(new Duration(480 + 50 * random.nextGaussian(), Duration.Unit.min));
        }
        return Sample.of(nights);
    }

    static Experiment experiment(int students, Random random) {
        return new Experiment(sleep(students, random), sleep(students, random));
    }

    /** Between which two values is the real mean, probably? */
    static String minutes(Sample<Duration> nights) {
        ConfidenceInterval<Duration> interval = nights.meanInterval(new Probability(0.95));
        return "%.0f to %.0f minutes".formatted(interval.low().getInUnit(Duration.Unit.min),
                interval.high().getInUnit(Duration.Unit.min));
    }

    /** This food really works! How often is that significant? */
    static Probability foundIfItWorks(Duration extra, int students, Random random) {
        int found = 0;
        for (int i = 0; i < STUDIES; i++) {
            Sample<Duration> withFood = Sample.of(sleep(students, random).values().stream()
                    .map(night -> night.add(extra)).toList());
            found += WelchTest.pValue(withFood, sleep(students, random)).value() < LIMIT.value() ? 1 : 0;
        }
        return Probability.of(found, STUDIES);
    }

    /** How often do you find at least one food that "works", if you try so many of them? */
    static Probability found(int foods, Probability limit, Random random) {
        int found = 0;
        for (int i = 0; i < STUDIES; i++) {
            boolean works = false;
            for (int food = 0; food < foods; food++) {
                Experiment experiment = experiment(GROUP, random);
                works |= WelchTest.pValue(experiment.withFood(), experiment.without()).value() < limit.value();
            }
            found += works ? 1 : 0;
        }
        return Probability.of(found, STUDIES);
    }

    /** Only one food. But after every 10 students in each group you look, up to 100, and you stop as soon as it "works". */
    static Probability stopWhenItWorks(Random random) {
        int found = 0;
        for (int i = 0; i < STUDIES; i++) {
            Experiment all = experiment(100, random);
            for (int students = 10; students <= 100; students += 10) {
                if (WelchTest.pValue(Sample.of(all.withFood().values().subList(0, students)),
                        Sample.of(all.without().values().subList(0, students))).value() < LIMIT.value()) {
                    found++;
                    break;
                }
            }
        }
        return Probability.of(found, STUDIES);
    }

    static SimpleChart draw() {
        SimpleChart chart = new SimpleChart("Keep trying, until something works");
        chart.setXAxis("Foods that you try");
        chart.setYAxis("At least one seems to work (%)");
        for (int foods = 1; foods <= 60; foods++) {
            chart.addPoint("Limit of 5%", foods, 100 * LIMIT.atLeastOnce(foods).value());
            chart.addPoint("5% divided by the number of foods", foods,
                    100 * new Probability(LIMIT.value() / foods).atLeastOnce(foods).value());
        }
        return chart;
    }
}
