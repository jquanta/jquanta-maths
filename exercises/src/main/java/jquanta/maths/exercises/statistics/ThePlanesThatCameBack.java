package jquanta.maths.exercises.statistics;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.stats.Sample;
import org.djunits.quantity.Dimensionless;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Solution: the planes that come back have few holes in their engines. Which part needs armor?
 *
 * The assignment is in exercises/docs/statistics/4_the_planes_that_came_back.
 */
public class ThePlanesThatCameBack {

    /** The parts of a plane: how large they are, and how often one hit there is the end. We invented the numbers. */
    enum Part {
        WINGS(0.40, 0.02),
        BODY(0.35, 0.04),
        TAIL(0.15, 0.06),
        ENGINES(0.10, 0.50);

        final Probability size;
        final Probability fatal;

        Part(double size, double fatal) {
            this.size = new Probability(size);
            this.fatal = new Probability(fatal);
        }
    }

    /** One plane after its flight: where it was hit, and if it came back. */
    record Plane(List<Part> holes, boolean cameBack) {
    }

    static final int PLANES = 1_000_000;
    static final int MOST_HITS = 5;

    static final int FUNDS = 1000;
    static final int YEARS = 15;

    public static void main(String[] args) {
        Random random = new Random(1);
        List<Plane> all = fly(PLANES, random);
        List<Plane> back = back(all);
        System.out.println(Probability.of(back.size(), all.size()) + " came back");
        for (Part part : Part.values()) {
            System.out.printf("%s: size %s, holes in the planes that came back %s, holes in all planes %s, a hit is fatal: %s%n",
                    part, part.size, share(back, part), share(all, part), fatal(back, part));
        }

        System.out.println("Without armor, " + backWithArmor(null) + " comes back");
        for (Part part : Part.values()) {
            System.out.println("With armor for the " + part + ", " + backWithArmor(part) + " comes back");
        }

        List<Fund> funds = funds(random);
        System.out.printf("The funds that still exist made %.1f%% per year, and all funds %.1f%%. %d are gone%n",
                100 * meanReturn(funds, true).si(), 100 * meanReturn(funds, false).si(),
                funds.stream().filter(fund -> !fund.exists()).count());
        System.out.printf("The 10 best funds made %.1f%% per year. In the next 5 years, they make %.1f%%%n",
                100 * tenBest(funds), 100 * nextYears(10, 5, random));
        drawFunds(new Random(1)).show();
    }

    static List<Plane> fly(int planes, Random random) {
        List<Plane> all = new ArrayList<>();
        for (int i = 0; i < planes; i++) {
            List<Part> holes = new ArrayList<>();
            boolean flies = true;
            int hits = random.nextInt(MOST_HITS + 1);
            for (int hit = 0; hit < hits; hit++) {
                Part part = hitPart(random);
                holes.add(part);
                flies = flies && random.nextDouble() >= part.fatal.value();
            }
            all.add(new Plane(holes, flies));
        }
        return all;
    }

    /** Nobody can aim at a part, so a large part is hit more often. */
    static Part hitPart(Random random) {
        double place = random.nextDouble();
        for (Part part : Part.values()) {
            place -= part.size.value();
            if (place < 0) {
                return part;
            }
        }
        return Part.ENGINES;
    }

    static List<Plane> back(List<Plane> planes) {
        return planes.stream().filter(Plane::cameBack).toList();
    }

    /** Which part of all holes is here? */
    static Probability share(List<Plane> planes, Part part) {
        Map<Part, Integer> holes = new EnumMap<>(Part.class);
        int all = 0;
        for (Plane plane : planes) {
            for (Part hole : plane.holes()) {
                holes.merge(hole, 1, Integer::sum);
                all++;
            }
        }
        return Probability.of(holes.getOrDefault(part, 0), all);
    }

    /**
     * How often is a hit here the end? Uses only the planes that came back, and the number of planes that left. Every number of
     * hits was as likely as the others, so we know how many planes got exactly one hit, and how many of those hits were here.
     */
    static Probability fatal(List<Plane> back, Part part) {
        double oneHit = PLANES / (MOST_HITS + 1.0) * part.size.value();
        long survived = back.stream().filter(plane -> plane.holes().equals(List.of(part))).count();
        return new Probability(Math.clamp(1 - survived / oneHit, 0, 1));
    }

    /**
     * How many planes come back, if one part has armor? Then a hit there is the end 4 times less often. You don't need a simulation
     * for this: a plane with three hits must survive one hit, and another one, and another one.
     */
    static Probability backWithArmor(Part armor) {
        double oneHitIsTheEnd = 0;
        for (Part part : Part.values()) {
            oneHitIsTheEnd += part.size.value() * part.fatal.value() / (part == armor ? 4 : 1);
        }
        double back = 0;
        for (int hits = 0; hits <= MOST_HITS; hits++) {
            back += Math.pow(1 - oneHitIsTheEnd, hits) / (MOST_HITS + 1);
        }
        return new Probability(back);
    }

    /** What an investment fund made in every year. After its last year, it is gone. */
    record Fund(List<Double> years, boolean exists) {

        double perYear() {
            return years.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        }
    }

    /** All funds are only luck: 5% per year on average. Every year, the ones that did worst until now are closed. */
    static List<Fund> funds(Random random) {
        List<Fund> open = new ArrayList<>();
        List<Fund> closed = new ArrayList<>();
        for (int i = 0; i < FUNDS; i++) {
            open.add(new Fund(new ArrayList<>(), true));
        }
        for (int year = 0; year < YEARS; year++) {
            for (Fund fund : open) {
                fund.years().add(0.05 + 0.10 * random.nextGaussian());
            }
            open.sort((one, other) -> Double.compare(one.perYear(), other.perYear()));
            // 5 out of every 100
            for (int i = open.size() / 20; i > 0; i--) {
                closed.add(new Fund(open.removeFirst().years(), false));
            }
        }
        open.addAll(closed);
        return open;
    }

    /** The mean of all years of all these funds. A fund that closed early has fewer years, so it also counts less. */
    static Dimensionless meanReturn(List<Fund> funds, boolean onlyExisting) {
        return Sample.ofNumbers(funds.stream().filter(fund -> fund.exists() || !onlyExisting)
                .flatMap(fund -> fund.years().stream()).mapToDouble(Double::doubleValue).toArray()).mean();
    }

    /** What the 10 best funds that still exist made per year. */
    static double tenBest(List<Fund> funds) {
        return funds.stream().filter(Fund::exists).mapToDouble(Fund::perYear).map(made -> -made).sorted().limit(10)
                .map(made -> -made).average().orElseThrow();
    }

    /** A good past changes nothing: a new year is 5% plus luck for every fund, also the best ones. The mean of many tries. */
    static double nextYears(int funds, int years, Random random) {
        return random.doubles(1000L * funds * years).map(_ -> 0.05 + 0.10 * random.nextGaussian()).average().orElseThrow();
    }

    /** For every year: what did the funds make, that still exist at the end? And what did all funds make that were open then? */
    static SimpleChart drawFunds(Random random) {
        List<Fund> funds = funds(random);
        SimpleChart chart = new SimpleChart("What did the funds make?");
        chart.setXAxis("Year");
        chart.setYAxis("On average (% per year)");
        for (int year = 0; year < YEARS; year++) {
            int now = year;
            chart.addPoint("Funds that still exist at the end", year + 1, 100 * funds.stream().filter(Fund::exists)
                    .mapToDouble(fund -> fund.years().get(now)).average().orElseThrow());
            chart.addPoint("All funds of that year", year + 1, 100 * funds.stream().filter(fund -> fund.years().size() > now)
                    .mapToDouble(fund -> fund.years().get(now)).average().orElseThrow());
        }
        return chart;
    }
}
