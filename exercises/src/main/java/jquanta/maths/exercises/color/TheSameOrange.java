package jquanta.maths.exercises.color;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.color.DeltaE;
import jquanta.maths.color.Lab;
import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Solution: how do factories all over the world make exactly the same orange?
 *
 * The assignment is in exercises/docs/color/6_the_same_orange.
 */
public class TheSameOrange {

    /** How different two colors look. Always 0 or more. */
    record Difference(double value) {

        Difference {
            if (!(value >= 0)) {
                throw new IllegalArgumentException("A difference is 0 or more, not " + value);
            }
        }

        /** The formula of 1976: Pythagoras with three numbers. */
        static Difference between(Lab one, Lab other) {
            return new Difference(Math.sqrt(Math.pow(one.lightness() - other.lightness(), 2)
                    + Math.pow(one.a() - other.a(), 2) + Math.pow(one.b() - other.b(), 2)));
        }

        boolean isWithin(Difference tolerance) {
            return value <= tolerance.value;
        }
    }

    /** The orange that every factory must make. We invented the numbers. */
    static final Lab STANDARD = new Lab(65, 48, 64);

    static final Difference TOLERANCE = new Difference(2);

    /** What the machine of the factory gets wrong, on average, in each of the three directions. */
    static final double MISTAKE = 0.4;

    static final int BATCHES = 100;

    /** One factory with one sample of its orange. */
    record Sample(String factory, Lab color) {
    }

    static final List<Sample> SAMPLES = List.of(
            new Sample("Too strong", new Lab(65, 49.8, 66.4)),
            new Sample("Too yellow", new Lab(65, 46, 65.5)),
            new Sample("Too light", new Lab(66.9, 48, 64)));

    public static void main(String[] args) {
        System.out.println("The standard on a screen: " + STANDARD.toRgb());
        for (Sample sample : SAMPLES) {
            System.out.printf("%s: %.2f in 1976, and %.2f in 2000%n", sample.factory(),
                    Difference.between(STANDARD, sample.color()).value(),
                    DeltaE.ciede2000(STANDARD, sample.color()).value());
        }

        List<Lab> chain = chain();
        System.out.printf("Every neighbor in the chain: %.2f. The first and the last: %.2f%n",
                Difference.between(chain.get(0), chain.get(1)).value(), Difference.between(chain.getFirst(), chain.getLast()).value());

        Random random = new Random(1);
        List<Lab> copies = copyThePrevious(random);
        List<Lab> good = copyTheStandard(random);
        System.out.println("Copy the previous one: " + differentFromPrevious(copies) + " batches differ too much from the previous one, and "
                + differentFromStandard(copies) + " from the standard");
        System.out.println("Copy the standard: " + differentFromStandard(good) + " batches differ too much from the standard");
        System.out.printf("After %d batches, the copy of a copy is usually %.1f away%n", BATCHES, usualDrift(1000, random));

        for (double mistake : new double[] {0.4, 0.6, 0.8, 1.0}) {
            System.out.printf("With a mistake of %.1f, %.1f%% is refused%n", mistake, 100 * refused(mistake, 200_000, random));
        }

        System.out.printf("The strength of the orange is %.0f, and its angle is %.1f degrees%n", strength(STANDARD), angle(STANDARD));
        System.out.println("The vest is too pale after " + washesUntilTooPale() + " times washing");

        drawSamples().show();
        drawChain().show();
        drawDrift(new Random(1)).show();
    }

    /** Ten colors, from orange to red. Everyone matches its neighbors. */
    static List<Lab> chain() {
        List<Lab> chain = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            chain.add(new Lab(STANDARD.lightness() - 0.8 * i, STANDARD.a() + 0.8 * i, STANDARD.b() - 1.6 * i));
        }
        return chain;
    }

    /** The factory tries to make this color, but every batch is a little bit different. */
    static Lab tryToMake(Lab wanted, double mistake, Random random) {
        return new Lab(wanted.lightness() + mistake * random.nextGaussian(), wanted.a() + mistake * random.nextGaussian(),
                wanted.b() + mistake * random.nextGaussian());
    }

    /** Every batch is a copy of the batch before. */
    static List<Lab> copyThePrevious(Random random) {
        List<Lab> batches = new ArrayList<>();
        Lab now = STANDARD;
        for (int i = 0; i < BATCHES; i++) {
            now = tryToMake(now, MISTAKE, random);
            batches.add(now);
        }
        return batches;
    }

    /** Every batch is a copy of the standard. */
    static List<Lab> copyTheStandard(Random random) {
        List<Lab> batches = new ArrayList<>();
        for (int i = 0; i < BATCHES; i++) {
            batches.add(tryToMake(STANDARD, MISTAKE, random));
        }
        return batches;
    }

    static int differentFromPrevious(List<Lab> batches) {
        int different = 0;
        Lab previous = STANDARD;
        for (Lab batch : batches) {
            different += Difference.between(previous, batch).isWithin(TOLERANCE) ? 0 : 1;
            previous = batch;
        }
        return different;
    }

    static int differentFromStandard(List<Lab> batches) {
        return (int) batches.stream().filter(batch -> !Difference.between(STANDARD, batch).isWithin(TOLERANCE)).count();
    }

    /** How far the last batch is from the standard on average, if every batch copies the one before. */
    static double usualDrift(int factories, Random random) {
        double sum = 0;
        for (int i = 0; i < factories; i++) {
            sum += Difference.between(STANDARD, copyThePrevious(random).getLast()).value();
        }
        return sum / factories;
    }

    /** The part of the batches that is too far away from the standard. */
    static double refused(double mistake, int batches, Random random) {
        int refused = 0;
        for (int i = 0; i < batches; i++) {
            refused += Difference.between(STANDARD, tryToMake(STANDARD, mistake, random)).isWithin(TOLERANCE) ? 0 : 1;
        }
        return refused / (double) batches;
    }

    /** How strong a color is: 0 is gray. */
    static double strength(Lab color) {
        return Math.hypot(color.a(), color.b());
    }

    /** Which color it is, as an angle in degrees: 0 is red, 90 is yellow, and 180 is green. */
    static double angle(Lab color) {
        return Math.toDegrees(Math.atan2(color.b(), color.a()));
    }

    /** Every time that you wash it, the orange loses 1% of its strength. How often until the difference is more than 10? */
    static int washesUntilTooPale() {
        Lab vest = STANDARD;
        int times = 0;
        while (Difference.between(STANDARD, vest).isWithin(new Difference(10))) {
            vest = new Lab(vest.lightness(), 0.99 * vest.a(), 0.99 * vest.b());
            times++;
        }
        return times;
    }

    static SimplePicture drawSamples() {
        SimplePicture picture = new SimplePicture("Which one is closest to the standard?");
        for (Sample sample : SAMPLES) {
            picture.addPixels("Standard, and " + sample.factory().toLowerCase(), 300, 200,
                    (x, _) -> x < 150 ? STANDARD.toRgb() : sample.color().toRgb());
        }
        return picture;
    }

    static SimplePicture drawChain() {
        SimplePicture picture = new SimplePicture("Every neighbor matches. Do the first and the last?");
        List<Rgb> colors = chain().stream().map(Lab::toRgb).toList();
        picture.addPixels("Ten batches", 900, 250, (x, _) -> colors.get(x / 90));
        picture.addPixels("The first and the last", 900, 250, (x, _) -> x < 450 ? colors.getFirst() : colors.getLast());
        return picture;
    }

    static SimpleChart drawDrift(Random random) {
        SimpleChart chart = new SimpleChart("A copy of a copy of a copy");
        chart.setXAxis("Batch");
        chart.setYAxis("Difference from the standard");
        List<Lab> copies = copyThePrevious(random);
        List<Lab> good = copyTheStandard(random);
        for (int i = 0; i < BATCHES; i++) {
            chart.addPoint("Copy the previous batch", i + 1, Difference.between(STANDARD, copies.get(i)).value());
            chart.addPoint("Copy the standard", i + 1, Difference.between(STANDARD, good.get(i)).value());
        }
        chart.addPoint("Tolerance", 1, TOLERANCE.value());
        chart.addPoint("Tolerance", BATCHES, TOLERANCE.value());
        return chart;
    }
}
