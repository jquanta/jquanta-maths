package jquanta.maths.exercises.statistics;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.stats.LinearFit;
import jquanta.maths.stats.Sample;
import org.djunits.quantity.Dimensionless;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Solution: after a speed camera, there are fewer accidents. Is that because of the camera?
 *
 * The assignment is in exercises/docs/statistics/5_does_the_camera_work.
 */
public class DoesTheCameraWork {

    /** How many accidents a road really has per year, on average. In real life, nobody can see this number. */
    record Danger(double perYear) {

        Danger {
            if (!(perYear >= 0)) {
                throw new IllegalArgumentException("Accidents per year can't be " + perYear);
            }
        }

        /** What a camera leaves, if it takes away this part. */
        Danger without(double part) {
            return new Danger(perYear * (1 - part));
        }

        /** The accidents of one year: a lot of small chances. This is a way to pick from a Poisson distribution, by Knuth. */
        int year(Random random) {
            double limit = Math.exp(-perYear);
            double product = random.nextDouble();
            int accidents = 0;
            while (product > limit) {
                product *= random.nextDouble();
                accidents++;
            }
            return accidents;
        }
    }

    /** One road, with the accidents of last year. */
    record Road(Danger danger, int lastYear) {
    }

    /** Two groups of roads: how much did the accidents go down in each of them? */
    record Trial(double withCamera, double withoutCamera) {

        /** What the camera did, if you compare it with the roads that didn't get one. */
        double camera() {
            return 1 - (1 - withCamera) / (1 - withoutCamera);
        }
    }

    static final int ROADS = 1000;
    static final int CAMERAS = 50;

    /** To know what happens on average, and not only this time. */
    static final int COUNTRIES = 1000;

    public static void main(String[] args) {
        Random random = new Random(1);
        List<Road> roads = roads(random);
        List<Road> worst = worst(roads, CAMERAS);
        System.out.printf("The worst roads had %.1f accidents, and really have %.1f per year%n",
                worst.stream().mapToInt(Road::lastYear).average().orElseThrow(),
                worst.stream().mapToDouble(road -> road.danger().perYear()).average().orElseThrow());
        System.out.printf("A camera that does nothing: %.0f%% fewer accidents%n", 100 * simple(0, random));
        System.out.printf("A camera that takes away 20%%: %.0f%% fewer accidents%n", 100 * simple(0.2, random));
        for (double effect : new double[] {0, 0.2}) {
            Trial trial = trial(effect, random);
            System.out.printf("Heads or tails: %.0f%% fewer with a camera, %.0f%% without one. So the camera did %.0f%%%n",
                    100 * trial.withCamera(), 100 * trial.withoutCamera(), 100 * trial.camera());
        }

        for (int years : new int[] {1, 3, 10}) {
            System.out.printf("Count for %d years first: %.0f%% fewer accidents, without any camera%n",
                    years, 100 * countLonger(years, random));
        }
        System.out.printf("The safest roads had 0 accidents, and next year %.1f%n", safestNextYear(random));

        LinearFit<Dimensionless, Dimensionless> line = nextYear(new Random(1));
        for (int accidents : new int[] {0, 2, 6}) {
            System.out.printf("After a year with %d, expect %.1f%n", accidents, line.predict(Dimensionless.ofSi(accidents)).si());
        }
        System.out.printf("One accident more last year is only %.2f more this year%n", line.rise(Dimensionless.ONE).si());
        draw(new Random(1)).show();
    }

    /** Roads from very safe to dangerous: from 0 to 4 accidents per year. We invented these numbers. */
    static List<Road> roads(Random random) {
        List<Road> roads = new ArrayList<>();
        for (int i = 0; i < ROADS; i++) {
            Danger danger = new Danger(4 * random.nextDouble());
            roads.add(new Road(danger, danger.year(random)));
        }
        return roads;
    }

    static List<Road> worst(List<Road> roads, int count) {
        return roads.stream().sorted(Comparator.comparingInt(Road::lastYear).reversed()).limit(count).toList();
    }

    /** Which part of the accidents is gone in the next year, if the camera takes away this part of the danger? */
    static double decrease(List<Road> roads, double effect, Random random) {
        double before = roads.stream().mapToInt(Road::lastYear).sum();
        double after = roads.stream().mapToInt(road -> road.danger().without(effect).year(random)).sum();
        return 1 - after / before;
    }

    /** Put the cameras at the worst roads, and look one year later. */
    static double simple(double effect, Random random) {
        double sum = 0;
        for (int i = 0; i < COUNTRIES; i++) {
            sum += decrease(worst(roads(random), CAMERAS), effect, random);
        }
        return sum / COUNTRIES;
    }

    /** Choose the worst roads after counting for so many years. How much do the accidents go down by themselves? */
    static double countLonger(int years, Random random) {
        double before = 0;
        double after = 0;
        for (int i = 0; i < COUNTRIES; i++) {
            List<Road> counted = new ArrayList<>();
            for (Road road : roads(random)) {
                int accidents = 0;
                for (int year = 0; year < years; year++) {
                    accidents += road.danger().year(random);
                }
                counted.add(new Road(road.danger(), accidents));
            }
            for (Road road : worst(counted, CAMERAS)) {
                before += (double) road.lastYear() / years;
                after += road.danger().year(random);
            }
        }
        return 1 - after / before;
    }

    /** The 50 roads with the fewest accidents had none at all. How many do they have in the next year? */
    static double safestNextYear(Random random) {
        double after = 0;
        for (int i = 0; i < COUNTRIES; i++) {
            after += roads(random).stream().sorted(Comparator.comparingInt(Road::lastYear)).limit(CAMERAS)
                    .mapToInt(road -> road.danger().year(random)).average().orElseThrow();
        }
        return after / COUNTRIES;
    }

    /** Take twice as many bad roads as there are cameras. Chance decides which ones get a camera. */
    static Trial trial(double effect, Random random) {
        double with = 0;
        double without = 0;
        for (int i = 0; i < COUNTRIES; i++) {
            List<Road> bad = new ArrayList<>(worst(roads(random), 2 * CAMERAS));
            Collections.shuffle(bad, random);
            with += decrease(bad.subList(0, CAMERAS), effect, random);
            without += decrease(bad.subList(CAMERAS, 2 * CAMERAS), 0, random);
        }
        return new Trial(with / COUNTRIES, without / COUNTRIES);
    }

    /** The line that predicts this year from last year, without any camera. */
    static LinearFit<Dimensionless, Dimensionless> nextYear(Random random) {
        List<Road> roads = roads(random);
        return LinearFit.of(Sample.ofNumbers(roads.stream().mapToDouble(Road::lastYear).toArray()),
                Sample.ofNumbers(roads.stream().mapToDouble(road -> road.danger().year(random)).toArray()));
    }

    static SimpleChart draw(Random random) {
        LinearFit<Dimensionless, Dimensionless> line = nextYear(random);
        SimpleChart chart = new SimpleChart("Is this year the same as last year?");
        chart.setXAxis("Accidents last year");
        chart.setYAxis("Accidents this year, on average");
        for (int accidents = 0; accidents <= 9; accidents += 9) {
            chart.addPoint("If nothing were luck", accidents, accidents);
            chart.addPoint("What really happens", accidents, line.predict(Dimensionless.ofSi(accidents)).si());
        }
        return chart;
    }
}
