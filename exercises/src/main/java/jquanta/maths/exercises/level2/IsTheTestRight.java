package jquanta.maths.exercises.level2;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;

import java.util.Random;

/**
 * Solution: a test says that you are ill. Are you?
 *
 * The assignment is in exercises/docs/level-2/3_is_the_test_right.
 */
public class IsTheTestRight {

    /** How good a test is: how often it finds somebody who is ill, and how often it is wrong about somebody who is healthy. */
    record MedicalTest(Probability findsIll, Probability falseAlarm) {
    }

    static final Probability ILL = Probability.of(1, 100);
    static final MedicalTest TEST = new MedicalTest(Probability.of(80, 100), Probability.of(10, 100));

    public static void main(String[] args) {
        System.out.println("Simulated: " + simulate(ILL, TEST, 1_000_000, new Random()));

        Probability ill = ILL;
        for (int i = 1; i <= 4; i++) {
            ill = illIfPositive(ill, TEST);
            System.out.println("Ill after " + i + " times positive: " + ill);
        }
        System.out.println("Ill after one time negative: " + illIfNegative(ILL, TEST).value());

        for (int percent : new int[] {1, 5, 10, 20, 50}) {
            System.out.println("If " + percent + "% is ill: " + illIfPositive(Probability.of(percent, 100), TEST));
        }
        MedicalTest fewerAlarms = new MedicalTest(Probability.of(80, 100), Probability.of(1, 100));
        MedicalTest findsAll = new MedicalTest(new Probability(1), Probability.of(10, 100));
        System.out.println("Ten times fewer false alarms: " + illIfPositive(ILL, fewerAlarms)
                + ", or finds everybody: " + illIfPositive(ILL, findsAll));
        System.out.println("If 1 out of 9 is ill: " + illIfPositive(Probability.of(1, 9), TEST));

        SimpleChart chart = new SimpleChart("The test says: ill. Is it right?");
        chart.setXAxis("How many people are ill (%)");
        chart.setYAxis("Chance that you are ill (%)");
        for (int percent = 0; percent <= 100; percent++) {
            chart.addPoint("After one test", percent, 100 * illIfPositive(Probability.of(percent, 100), TEST).value());
        }
        chart.show();
    }

    static boolean happens(Probability probability, Random random) {
        return random.nextDouble() < probability.value();
    }

    /** Tests many people. Which part of everybody with a positive test is really ill? */
    static Probability simulate(Probability ill, MedicalTest test, int people, Random random) {
        int positive = 0;
        int positiveAndIll = 0;
        for (int i = 0; i < people; i++) {
            boolean isIll = happens(ill, random);
            if (happens(isIll ? test.findsIll() : test.falseAlarm(), random)) {
                positive++;
                if (isIll) {
                    positiveAndIll++;
                }
            }
        }
        return Probability.of(positiveAndIll, positive);
    }

    static Probability illIfPositive(Probability ill, MedicalTest test) {
        double rightAlarms = ill.and(test.findsIll()).value();
        double falseAlarms = ill.not().and(test.falseAlarm()).value();
        return new Probability(rightAlarms / (rightAlarms + falseAlarms));
    }

    static Probability illIfNegative(Probability ill, MedicalTest test) {
        double missed = ill.and(test.findsIll().not()).value();
        double rightlyHealthy = ill.not().and(test.falseAlarm().not()).value();
        return new Probability(missed / (missed + rightlyHealthy));
    }
}
