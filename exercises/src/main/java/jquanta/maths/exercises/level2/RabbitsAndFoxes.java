package jquanta.maths.exercises.level2;

import jquanta.common.charts.SimpleChart;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution: foxes eat rabbits. Why do their numbers go up and down in waves?
 *
 * The assignment is in exercises/docs/level-2/7_rabbits_and_foxes.
 */
public class RabbitsAndFoxes {

    /** How many rabbits and foxes there are, in thousands. Or, in another method, how fast that changes per day. */
    record Animals(double rabbits, double foxes) {

        /** Where the animals are after a short time, if they keep changing at this speed. */
        Animals after(Animals changePerDay, double days) {
            return new Animals(rabbits + changePerDay.rabbits * days, foxes + changePerDay.foxes * days);
        }
    }

    /** How fast rabbits are born, per day. */
    static final double RABBIT_BIRTHS = 1.1;

    /** How often a fox catches a rabbit, per day. */
    static final double CATCHES = 0.4;

    /** How many new foxes a catch gives. */
    static final double FOX_BIRTHS = 0.1;

    /** How fast foxes die, per day. */
    static final double FOX_DEATHS = 0.4;

    /** 6000 rabbits and 4000 foxes. */
    static final Animals START = new Animals(6, 4);

    static final double DAYS = 100;
    static final double STEP = 0.05;
    static final double TINY_STEP = 0.001;
    static final double DISEASE_DAY = 40;

    /** Every day, hunters shoot 0.1 times the rabbits, and 0.1 times the foxes. */
    static final double HUNTING = 0.1;

    /** Close to the balance: 4100 rabbits and 2750 foxes. */
    static final Animals SMALL = new Animals(4.1, 2.75);

    public static void main(String[] args) {
        System.out.println("Change on the first day: " + change(START));
        System.out.println("Nothing changes at: " + balance());

        for (double step : new double[] {STEP, 0.01, TINY_STEP}) {
            List<Animals> all = simulate(START, step, DAYS);
            System.out.printf("Steps of %s day: the rabbits go up to %.2f in the first wave, and %.2f in the last%n",
                    step, firstPeak(all), lastPeak(all));
        }
        List<Animals> tiny = simulate(START, TINY_STEP, DAYS);
        System.out.printf("Rabbits from %.1f to %.1f, foxes from %.1f to %.1f, a wave every %.1f days%n",
                lowest(tiny, true), highest(tiny, true), lowest(tiny, false), highest(tiny, false),
                timeBetweenPeaks(tiny, TINY_STEP));

        List<Animals> better = simulateBetter(START, STEP, DAYS);
        System.out.printf("Better steps of %s day: the rabbits go up to %.2f in the first wave, and %.2f in the last%n",
                STEP, firstPeak(better), lastPeak(better));

        System.out.println("On average without hunters: " + average(better));
        List<Animals> hunted = simulateWithHunters(START, STEP, DAYS, HUNTING);
        System.out.println("On average with hunters: " + average(hunted) + ", nothing changes at: " + balance(HUNTING));

        List<Animals> disease = simulateWithDisease(START, STEP, DAYS, DISEASE_DAY);
        List<Animals> afterDisease = disease.subList(stepsIn(DISEASE_DAY, STEP) + 1, disease.size());
        System.out.printf("After the disease: rabbits from %.1f to %.1f%n",
                lowest(afterDisease, true), highest(afterDisease, true));

        List<Animals> small = simulateBetter(SMALL, STEP, DAYS);
        System.out.printf("Small waves: a wave every %.2f days, and the formula says %.2f%n",
                timeBetweenPeaks(small, STEP), smallWaveTime());

        drawWaves(simulate(START, STEP, DAYS)).show();
        drawCircles(simulate(START, STEP, DAYS), tiny).show();
    }

    /** How fast the rabbits and the foxes change, per day. */
    static Animals change(Animals now) {
        return change(now, 0);
    }

    /** The same, but hunters shoot a part of the rabbits and the same part of the foxes, per day. */
    static Animals change(Animals now, double hunting) {
        double meet = now.rabbits() * now.foxes();
        return new Animals(RABBIT_BIRTHS * now.rabbits() - CATCHES * meet - hunting * now.rabbits(),
                FOX_BIRTHS * meet - FOX_DEATHS * now.foxes() - hunting * now.foxes());
    }

    /** The only numbers, besides zero, where nothing changes. */
    static Animals balance() {
        return balance(0);
    }

    /** With hunters, foxes die faster, and it is as if fewer rabbits are born. */
    static Animals balance(double hunting) {
        return new Animals((FOX_DEATHS + hunting) / FOX_BIRTHS, (RABBIT_BIRTHS - hunting) / CATCHES);
    }

    /** How long a very small wave around the balance takes, in days. */
    static double smallWaveTime() {
        return 2 * Math.PI / Math.sqrt(RABBIT_BIRTHS * FOX_DEATHS);
    }

    static int stepsIn(double days, double step) {
        return (int) Math.round(days / step);
    }

    /** Small steps, one after the other: the animals at the start, and after every step. */
    static List<Animals> simulate(Animals start, double step, double days) {
        List<Animals> all = new ArrayList<>();
        Animals now = start;
        all.add(now);
        for (int i = 0; i < stepsIn(days, step); i++) {
            now = now.after(change(now), step);
            all.add(now);
        }
        return all;
    }

    /** One better step: first look half a step ahead, and then take the whole step with the speed that you find there. */
    static Animals betterStep(Animals now, double step) {
        return betterStep(now, step, 0);
    }

    static Animals betterStep(Animals now, double step, double hunting) {
        Animals halfway = now.after(change(now, hunting), step / 2);
        return now.after(change(halfway, hunting), step);
    }

    /** The same as simulate, but with better steps. This is called the midpoint method. */
    static List<Animals> simulateBetter(Animals start, double step, double days) {
        return simulateWithDisease(start, step, days, -1); // day -1 never comes, so no disease
    }

    /** With better steps, and on one day, a disease kills half of the foxes. */
    static List<Animals> simulateWithDisease(Animals start, double step, double days, double diseaseDay) {
        List<Animals> all = new ArrayList<>();
        Animals now = start;
        all.add(now);
        for (int i = 1; i <= stepsIn(days, step); i++) {
            now = betterStep(now, step);
            if (i == stepsIn(diseaseDay, step)) {
                now = new Animals(now.rabbits(), now.foxes() / 2);
            }
            all.add(now);
        }
        return all;
    }

    /** With better steps, and with hunters who shoot a part of the rabbits and of the foxes. */
    static List<Animals> simulateWithHunters(Animals start, double step, double days, double hunting) {
        List<Animals> all = new ArrayList<>();
        Animals now = start;
        all.add(now);
        for (int i = 0; i < stepsIn(days, step); i++) {
            now = betterStep(now, step, hunting);
            all.add(now);
        }
        return all;
    }

    /** The average over whole waves: from the first top of the rabbits to the last. */
    static Animals average(List<Animals> all) {
        List<Integer> peaks = peaks(all);
        List<Animals> waves = all.subList(peaks.getFirst(), peaks.getLast());
        return new Animals(waves.stream().mapToDouble(Animals::rabbits).average().orElseThrow(),
                waves.stream().mapToDouble(Animals::foxes).average().orElseThrow());
    }

    static double highest(List<Animals> all, boolean rabbits) {
        return all.stream().mapToDouble(a -> rabbits ? a.rabbits() : a.foxes()).max().orElseThrow();
    }

    static double lowest(List<Animals> all, boolean rabbits) {
        return all.stream().mapToDouble(a -> rabbits ? a.rabbits() : a.foxes()).min().orElseThrow();
    }

    /** The places in the list where the rabbits are at the top of a wave. */
    static List<Integer> peaks(List<Animals> all) {
        List<Integer> peaks = new ArrayList<>();
        for (int i = 1; i < all.size() - 1; i++) {
            double rabbits = all.get(i).rabbits();
            if (rabbits > all.get(i - 1).rabbits() && rabbits >= all.get(i + 1).rabbits()) {
                peaks.add(i);
            }
        }
        return peaks;
    }

    /** The average time from one top of the rabbits to the next, in days. */
    static double timeBetweenPeaks(List<Animals> all, double step) {
        List<Integer> peaks = peaks(all);
        return (peaks.getLast() - peaks.getFirst()) * step / (peaks.size() - 1);
    }

    static double firstPeak(List<Animals> all) {
        return all.get(peaks(all).getFirst()).rabbits();
    }

    static double lastPeak(List<Animals> all) {
        return all.get(peaks(all).getLast()).rabbits();
    }

    /** The rabbits and the foxes over time. Every second step is enough for the chart. */
    static SimpleChart drawWaves(List<Animals> all) {
        SimpleChart chart = new SimpleChart("Rabbits and foxes, in steps of " + STEP + " day");
        chart.setXAxis("Day");
        chart.setYAxis("Thousands of animals");
        for (int i = 0; i < all.size(); i += 2) {
            chart.addPoint("Rabbits", i * STEP, all.get(i).rabbits());
            chart.addPoint("Foxes", i * STEP, all.get(i).foxes());
        }
        return chart;
    }

    /** The foxes against the rabbits: every wave is a loop. */
    static SimpleChart drawCircles(List<Animals> big, List<Animals> tiny) {
        SimpleChart chart = new SimpleChart("Foxes against rabbits, for 100 days");
        chart.setXAxis("Thousands of rabbits");
        chart.setYAxis("Thousands of foxes");
        for (Animals a : big) {
            chart.addPoint("Steps of " + STEP + " day", a.rabbits(), a.foxes());
        }
        for (int i = 0; i < tiny.size(); i += 20) {
            chart.addPoint("Steps of " + TINY_STEP + " day", tiny.get(i).rabbits(), tiny.get(i).foxes());
        }
        return chart;
    }
}
