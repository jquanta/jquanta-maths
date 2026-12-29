package jquanta.maths.exercises.level3;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.queues.WaitingLine;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;

import java.util.Arrays;
import java.util.Random;

/**
 * Solution: a shop gets a little busier, and everybody waits more than twice as long. How can that happen?
 *
 * The assignment is in exercises/docs/level-3/3_the_queue_that_explodes.
 */
public class TheQueueThatExplodes {

    static final Duration SERVICE = Duration.of(1, "min");
    static final int CUSTOMERS = 5_000_000;

    /** How long customers wait on average, and which part of them has to wait. */
    record Result(Duration waiting, Probability mustWait) {
    }

    public static void main(String[] args) {
        Random random = new Random();
        System.out.println("48 customers an hour, without luck: " + minutes(noLuck(perHour(48), SERVICE)));
        for (int customers : new int[]{30, 45, 48, 51, 54, 57, 59}) {
            Result result = simulate(perHour(customers), SERVICE, 1, CUSTOMERS, random);
            System.out.printf("%d an hour: load %.0f%%, simulated %.1f min, exactly %.1f min%n", customers,
                    100 * load(perHour(customers), SERVICE), minutes(result.waiting()), minutes(waiting(perHour(customers), SERVICE)));
        }
        System.out.println("Inside, on average: " + little(perHour(48), waiting(perHour(48), SERVICE).add(SERVICE)));

        System.out.printf("Two cashiers, two lines: %.2f min%n", minutes(simulate(perHour(48), SERVICE, 1, CUSTOMERS, random).waiting()));
        System.out.printf("Two cashiers, one line: %.2f min%n", minutes(simulate(perHour(96), SERVICE, 2, CUSTOMERS, random).waiting()));
        System.out.printf("One cashier, twice as fast: %.2f min%n",
                minutes(simulate(perHour(96), SERVICE.scaleBy(0.5), 1, CUSTOMERS, random).waiting()));

        for (int servers : new int[]{1, 2, 5, 10, 50, 200}) {
            WaitingLine line = beds(servers, 0.85);
            System.out.printf("%d beds, 85%% full: %s must wait, on average %.1f hours%n", servers, line.chanceToWait(),
                    line.waiting().si() / 3600);
        }
        System.out.printf("Always exactly one minute: %.2f min%n",
                minutes(simulate(perHour(48), SERVICE, 1, CUSTOMERS, random, false).waiting()));
        drawLoad().show();
    }

    static Frequency perHour(double customers) {
        return Duration.of(1 / customers, "h").reciprocal();
    }

    static double minutes(Duration time) {
        return time.si() / 60;
    }

    /** Step 1: a customer every 75 seconds, and always exactly one minute of work. */
    static Duration noLuck(Frequency arrivals, Duration service) {
        double gap = arrivals.reciprocal().si();
        double wait = 0;
        for (int i = 0; i < 1000; i++) {
            wait = Math.max(0, wait + service.si() - gap);
        }
        return Duration.ofSi(wait);
    }

    /** Step 1: a random time. Short ones happen often, and long ones sometimes. */
    static Duration randomTime(Duration mean, Random random) {
        return mean.scaleBy(-Math.log(1 - random.nextDouble()));
    }

    /** Steps 2 and 5: customers come one by one, and go to the first cashier who is free. */
    static Result simulate(Frequency arrivals, Duration service, int cashiers, int customers, Random random) {
        return simulate(arrivals, service, cashiers, customers, random, true);
    }

    static Result simulate(Frequency arrivals, Duration service, int cashiers, int customers, Random random, boolean randomService) {
        Duration gap = arrivals.reciprocal();
        // In how much time each cashier is free, counted from now. In seconds, because there are millions of customers
        double[] busy = new double[cashiers];
        double sum = 0;
        int waited = 0;
        for (int i = 0; i < customers; i++) {
            double passed = randomTime(gap, random).si();
            int first = 0;
            for (int cashier = 0; cashier < cashiers; cashier++) {
                busy[cashier] = Math.max(0, busy[cashier] - passed);
                if (busy[cashier] < busy[first]) {
                    first = cashier;
                }
            }
            sum += busy[first];
            if (busy[first] > 0) {
                waited++;
            }
            busy[first] += randomService ? randomTime(service, random).si() : service.si();
        }
        return new Result(Duration.ofSi(sum / customers), Probability.of(waited, customers));
    }

    /** Step 3: which part of the time the cashier is busy. */
    static double load(Frequency arrivals, Duration service) {
        return arrivals.multiply(service).si();
    }

    /** Step 3: a times as long as helping somebody, with a = load ÷ (1 − load). */
    static Duration waiting(Frequency arrivals, Duration service) {
        double load = load(arrivals, service);
        if (load >= 1) {
            throw new IllegalArgumentException("With a load of " + load + ", the line grows forever");
        }
        return service.scaleBy(load / (1 - load));
    }

    /** Step 4: how many customers are inside. */
    static double little(Frequency arrivals, Duration inside) {
        return arrivals.multiply(inside).si();
    }

    /** Step 4: the chances of 0, 1, 2 and more customers inside, from the balance between every two neighbors. */
    static double meanInside(double load) {
        double[] chance = new double[10_000];
        chance[0] = 1;
        for (int n = 1; n < chance.length; n++) {
            chance[n] = chance[n - 1] * load;
        }
        double all = Arrays.stream(chance).sum();
        double mean = 0;
        for (int n = 0; n < chance.length; n++) {
            mean += n * chance[n] / all;
        }
        return mean;
    }

    /** Step 6: patients who stay in a hospital for a week, on average. */
    static WaitingLine beds(int beds, double load) {
        Duration stay = Duration.of(7, "day");
        return new WaitingLine(stay.reciprocal().scaleBy(beds * load), stay, beds);
    }

    static SimpleChart drawLoad() {
        SimpleChart chart = new SimpleChart("How long do you wait, if helping takes 1 minute?");
        chart.setXAxis("How busy the cashiers are (%)");
        chart.setYAxis("Waiting (minutes)");
        for (int percent = 2; percent <= 96; percent++) {
            double load = percent / 100.0;
            chart.addPoint("1 cashier", percent, minutes(new WaitingLine(perHour(60 * load), SERVICE, 1).waiting()));
            chart.addPoint("2 cashiers, 1 line", percent, minutes(new WaitingLine(perHour(120 * load), SERVICE, 2).waiting()));
            chart.addPoint("10 cashiers, 1 line", percent, minutes(new WaitingLine(perHour(600 * load), SERVICE, 10).waiting()));
        }
        return chart;
    }
}
