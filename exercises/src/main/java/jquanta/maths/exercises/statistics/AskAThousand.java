package jquanta.maths.exercises.statistics;

import jquanta.common.Probability;
import jquanta.common.charts.HistogramAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.stats.ConfidenceInterval;
import jquanta.maths.stats.Sample;
import org.djunits.quantity.Dimensionless;

import java.util.Arrays;
import java.util.Random;

/**
 * Solution: you ask 1000 people. Is that enough for a whole country?
 *
 * The assignment is in exercises/docs/statistics/2_ask_a_thousand.
 */
public class AskAThousand {

    /** What came out: so many people said yes. */
    record Poll(int yes, int asked) {

        Poll {
            if (asked <= 0 || yes < 0 || yes > asked) {
                throw new IllegalArgumentException(yes + " of " + asked + " people can't say yes");
            }
        }

        Probability share() {
            return Probability.of(yes, asked);
        }

        /** 95 of 100 polls are not further away from the truth than this. */
        double margin() {
            double share = share().value();
            return 1.96 * Math.sqrt(share * (1 - share) / asked);
        }

        /** How far one is ahead of the other, if there are only two. Below zero, the other one leads. */
        double lead() {
            return (2.0 * yes - asked) / asked;
        }
    }

    static final Probability TRUTH = new Probability(0.4);

    /** How many people live there, about. */
    static final long VILLAGE = 2_000;
    static final long DENMARK = 6_000_000;
    static final long UNITED_STATES = 340_000_000;

    static final int POLLS = 10_000;

    public static void main(String[] args) {
        Random random = new Random(1);
        for (int i = 0; i < 5; i++) {
            System.out.println("Poll: " + ask(1000, DENMARK, TRUTH, random).share());
        }
        for (long country : new long[] {VILLAGE, DENMARK, UNITED_STATES}) {
            System.out.println("Of " + country + " people, at most 3 points away: " + closeEnough(1000, country, 0.03, random));
        }
        for (int asked : new int[] {100, 1000, 10_000}) {
            System.out.printf("With %d people, the margin is %.1f points%n", asked, 100 * new Poll(asked * 4 / 10, asked).margin());
        }
        System.out.println("An equal race, and still a lead of 2 points or more: " + falseLead(0.02, random));

        ConfidenceInterval<Dimensionless> interval = answers(new Poll(400, 1000)).meanInterval(new Probability(0.95));
        System.out.printf("The library says: from %.3f to %.3f%n", interval.low().si(), interval.high().si());

        System.out.println("If one side answers less often: " + shyVoters(1_000_000, random).share());

        System.out.println("In a school of 800 students, ask " + enough(800, 0.05) + " for a margin of 5 points");

        drawMargin().show();
        drawPolls(random).show();
    }

    /** Asks different people, so there is always one less of them left. */
    static Poll ask(int asked, long people, Probability truth, Random random) {
        long left = people;
        long yesLeft = Math.round(people * truth.value());
        int yes = 0;
        for (int i = 0; i < asked; i++) {
            if (random.nextDouble() * left < yesLeft) {
                yes++;
                yesLeft--;
            }
            left--;
        }
        return new Poll(yes, asked);
    }

    /** How often is a poll at most this far away from the truth? */
    static Probability closeEnough(int asked, long people, double distance, Random random) {
        int close = 0;
        for (int i = 0; i < POLLS; i++) {
            Poll poll = ask(asked, people, TRUTH, random);
            // A little bit extra, because 0.43 - 0.4 is not exactly 0.03 in a computer
            close += Math.abs(poll.share().value() - TRUTH.value()) <= distance + 1e-9 ? 1 : 0;
        }
        return Probability.of(close, POLLS);
    }

    /** Both have exactly half of the voters. How often does somebody seem to lead by at least this much? */
    static Probability falseLead(double lead, Random random) {
        int leads = 0;
        for (int i = 0; i < POLLS; i++) {
            Poll poll = ask(1000, DENMARK, new Probability(0.5), random);
            leads += Math.abs(poll.lead()) >= lead - 1e-9 ? 1 : 0;
        }
        return Probability.of(leads, POLLS);
    }

    /** The same poll for the library: a 1 for every yes, and a 0 for every no. */
    static Sample<Dimensionless> answers(Poll poll) {
        double[] answers = new double[poll.asked()];
        Arrays.fill(answers, 0, poll.yes(), 1);
        return Sample.ofNumbers(answers);
    }

    /** Everybody who would say no answers. But of the others, only 8 out of 10 do. */
    static Poll shyVoters(int called, Random random) {
        int yes = 0;
        int asked = 0;
        for (int i = 0; i < called; i++) {
            boolean wouldSayYes = random.nextDouble() < TRUTH.value();
            if (!wouldSayYes || random.nextDouble() < 0.8) {
                asked++;
                yes += wouldSayYes ? 1 : 0;
            }
        }
        return new Poll(yes, asked);
    }

    /**
     * How many of these people must you ask for this margin? If you ask a large part of them, less luck is left, so the margin gets
     * smaller. We take a share of 50%, because that has the largest margin.
     */
    static int enough(int people, double margin) {
        int asked = 1;
        while (1.96 * Math.sqrt(0.5 * 0.5 / asked * (people - asked) / (people - 1.0)) > margin) {
            asked++;
        }
        return asked;
    }

    static SimpleChart drawMargin() {
        SimpleChart chart = new SimpleChart("More people, a smaller margin");
        chart.setXAxis("People that you ask");
        chart.setYAxis("Margin (percentage points)");
        for (int asked = 50; asked <= 5000; asked += 10) {
            chart.addPoint("Margin", asked, 100 * new Poll(asked * 4 / 10, asked).margin());
        }
        chart.addPoint("1000 people", 1000, 100 * new Poll(400, 1000).margin());
        return chart;
    }

    static HistogramAnimation drawPolls(Random random) {
        HistogramAnimation polls = new HistogramAnimation("One truth, many polls");
        polls.setBins(34, 46, 24);
        polls.setName("What the poll says (%)");
        polls.setExperiment(() -> 100 * ask(1000, DENMARK, TRUTH, random).share().value());
        polls.setMostValues(POLLS);
        return polls;
    }
}
