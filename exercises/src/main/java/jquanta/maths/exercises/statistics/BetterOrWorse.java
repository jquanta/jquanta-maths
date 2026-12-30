package jquanta.maths.exercises.statistics;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;

import java.util.Random;

/**
 * Solution: a treatment is better for small stones, and better for large stones. How can it be worse for all of them?
 *
 * The assignment is in exercises/docs/statistics/3_better_or_worse.
 */
public class BetterOrWorse {

    /** So many patients got a treatment, and it helped so many of them. */
    record Result(int helped, int patients) {

        Result {
            if (patients <= 0 || helped < 0 || helped > patients) {
                throw new IllegalArgumentException("It can't help " + helped + " of " + patients + " patients");
            }
        }

        Probability success() {
            return Probability.of(helped, patients);
        }

        Result plus(Result other) {
            return new Result(helped + other.helped, patients + other.patients);
        }
    }

    /** One treatment, for the two kinds of patients. */
    record Treatment(String name, Result small, Result large) {

        Result all() {
            return small.plus(large);
        }

        /** Which part of its patients had a large stone? */
        Probability largeStones() {
            return Probability.of(large.patients(), all().patients());
        }

        /** How often would it help, if this part of the patients had a large stone? */
        Probability successWith(Probability largeStones) {
            return new Probability(largeStones.and(large.success()).value() + largeStones.not().and(small.success()).value());
        }
    }

    /** Real patients, from the study of Charig and others in 1986. */
    static final Treatment OPERATION = new Treatment("Operation", new Result(81, 87), new Result(192, 263));
    static final Treatment KEYHOLE = new Treatment("Keyhole", new Result(234, 270), new Result(55, 80));

    static final int PATIENTS = OPERATION.all().patients() + KEYHOLE.all().patients();
    static final int LARGE_STONES = OPERATION.large().patients() + KEYHOLE.large().patients();

    static final int STUDIES = 5000;

    public static void main(String[] args) {
        for (Treatment treatment : new Treatment[] {OPERATION, KEYHOLE}) {
            System.out.println(treatment.name() + ": small " + treatment.small().success() + ", large "
                    + treatment.large().success() + ", all " + treatment.all().success()
                    + ". Large stones: " + treatment.largeStones());
        }
        Probability everybody = largeStonesOfEverybody();
        System.out.println("Of everybody, " + everybody + " had a large stone");
        System.out.println("With the same patients: operation " + OPERATION.successWith(everybody) + ", keyhole "
                + KEYHOLE.successWith(everybody));
        System.out.println("Is it a paradox? " + isParadox(OPERATION, KEYHOLE));
        System.out.println("If a coin decides, the operation wins in " + operationWins(new Random(1)) + " of the studies");
        draw().show();
    }

    static Probability largeStonesOfEverybody() {
        return Probability.of(LARGE_STONES, PATIENTS);
    }

    /** Is the first one better in both groups, and still worse for everybody together? */
    static boolean isParadox(Treatment one, Treatment other) {
        return better(one.small(), other.small()) && better(one.large(), other.large()) && better(other.all(), one.all());
    }

    /** The same 700 patients, but now a coin decides who gets what. How often does the operation look better, without splitting? */
    static Probability operationWins(Random random) {
        int wins = 0;
        for (int study = 0; study < STUDIES; study++) {
            int operations = 0;
            int helpedByOperation = 0;
            int helpedByKeyhole = 0;
            for (int patient = 0; patient < PATIENTS; patient++) {
                boolean largeStone = patient < LARGE_STONES;
                Treatment treatment = random.nextBoolean() ? OPERATION : KEYHOLE;
                Result known = largeStone ? treatment.large() : treatment.small();
                boolean helped = random.nextDouble() < known.success().value();
                if (treatment == OPERATION) {
                    operations++;
                    helpedByOperation += helped ? 1 : 0;
                } else {
                    helpedByKeyhole += helped ? 1 : 0;
                }
            }
            wins += better(new Result(helpedByOperation, operations), new Result(helpedByKeyhole, PATIENTS - operations)) ? 1 : 0;
        }
        return Probability.of(wins, STUDIES);
    }

    private static boolean better(Result one, Result other) {
        return one.success().value() > other.success().value();
    }

    static SimpleChart draw() {
        SimpleChart chart = new SimpleChart("How large are the stones of your patients?");
        chart.setXAxis("Patients with a large stone (%)");
        chart.setYAxis("It helps (%)");
        for (Treatment treatment : new Treatment[] {OPERATION, KEYHOLE}) {
            for (int percent = 0; percent <= 100; percent += 100) {
                chart.addPoint(treatment.name(), percent, 100 * treatment.successWith(new Probability(percent / 100.0)).value());
            }
        }
        for (Treatment treatment : new Treatment[] {OPERATION, KEYHOLE}) {
            chart.addPoint(treatment.name() + ": the real patients", 100 * treatment.largeStones().value(),
                    100 * treatment.all().success().value());
        }
        return chart;
    }
}
