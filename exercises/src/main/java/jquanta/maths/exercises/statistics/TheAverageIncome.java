package jquanta.maths.exercises.statistics;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.stats.Sample;
import org.djunits.quantity.Dimensionless;
import org.djunits.quantity.Length;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution: why does almost nobody earn the average income?
 *
 * The assignment is in exercises/docs/statistics/1_the_average_income.
 */
public class TheAverageIncome {

    /** What somebody earns in a year, in whole euros. Never less than nothing. */
    record Income(long euros) implements Comparable<Income> {

        Income {
            if (euros < 0) {
                throw new IllegalArgumentException("An income is 0 or more, not " + euros);
            }
        }

        @Override
        public int compareTo(Income other) {
            return Long.compare(euros, other.euros);
        }
    }

    /** The nine houses in the street. We invented the numbers. */
    static final List<Income> STREET = incomes(36_000, 24_000, 47_000, 31_000, 53_000, 28_000, 39_000, 33_000, 42_000);

    static final Income FOOTBALL_PLAYER = new Income(5_000_000);

    /** The nine people in the same street, in cm. Also invented. */
    static final double[] HEIGHTS = {171, 158, 186, 165, 178, 162, 174, 168, 181};

    /** Robert Wadlow, the tallest person ever measured. */
    static final Length TALLEST = new Length(272, Length.Unit.cm);

    /** The Netherlands on January 1, 2024, from Statistics Netherlands: all wealth together, and the household in the middle. */
    static final double DUTCH_WEALTH = 2754e9;
    static final double DUTCH_HOUSEHOLDS = 8.3e6;
    static final double DUTCH_MEDIAN_WEALTH = 135_500;

    public static void main(String[] args) {
        List<Income> withPlayer = with(STREET, FOOTBALL_PLAYER);
        System.out.println("The street: mean " + mean(STREET).euros() + ", median " + median(STREET).euros());
        System.out.println("With the football player: mean " + mean(withPlayer).euros() + ", median " + median(withPlayer).euros());
        System.out.println("Below the mean: " + belowMean(STREET) + " before, and " + belowMean(withPlayer) + " after");

        Sample<Length> heights = heights();
        Sample<Length> withTallest = withTallest();
        System.out.printf("Heights: mean %.1f cm, median %.1f cm%n", heights.mean().getInUnit(), heights.median().getInUnit());
        System.out.printf("With Robert Wadlow: mean %.1f cm, median %.1f cm%n",
                withTallest.mean().getInUnit(), withTallest.median().getInUnit());

        System.out.printf("The mean wealth of a Dutch household is %.0f euros, and that is %.1f times the median%n",
                DUTCH_WEALTH / DUTCH_HOUSEHOLDS, DUTCH_WEALTH / DUTCH_HOUSEHOLDS / DUTCH_MEDIAN_WEALTH);

        for (List<Income> street : List.of(STREET, withPlayer)) {
            System.out.printf("The middle half is %.0f euros wide, and the standard deviation is %.0f euros%n",
                    euros(street).iqr().si(), euros(street).stdDev().si());
        }

        drawPlayer().show();
    }

    static List<Income> incomes(long... euros) {
        List<Income> incomes = new ArrayList<>();
        for (long amount : euros) {
            incomes.add(new Income(amount));
        }
        return incomes;
    }

    static List<Income> with(List<Income> street, Income extra) {
        List<Income> all = new ArrayList<>(street);
        all.add(extra);
        return all;
    }

    /** Put everything together, and give everybody the same. */
    static Income mean(List<Income> incomes) {
        long sum = 0;
        for (Income income : incomes) {
            sum += income.euros();
        }
        return new Income(Math.round((double) sum / incomes.size()));
    }

    /** Put everybody in a row, from low to high, and take the one in the middle. */
    static Income median(List<Income> incomes) {
        List<Income> row = incomes.stream().sorted().toList();
        int middle = row.size() / 2;
        if (row.size() % 2 == 1) {
            return row.get(middle);
        }
        return mean(List.of(row.get(middle - 1), row.get(middle)));
    }

    /** Which part of the people earns less than the mean? */
    static Probability belowMean(List<Income> incomes) {
        Income mean = mean(incomes);
        int below = 0;
        for (Income income : incomes) {
            below += income.compareTo(mean) < 0 ? 1 : 0;
        }
        return Probability.of(below, incomes.size());
    }

    /** The same incomes for the library. */
    static Sample<Dimensionless> euros(List<Income> incomes) {
        return Sample.ofNumbers(incomes.stream().mapToDouble(Income::euros).toArray());
    }

    static Sample<Length> heights() {
        List<Length> heights = new ArrayList<>();
        for (double cm : HEIGHTS) {
            heights.add(new Length(cm, Length.Unit.cm));
        }
        return Sample.of(heights);
    }

    static Sample<Length> withTallest() {
        List<Length> heights = new ArrayList<>(heights().values());
        heights.add(TALLEST);
        return Sample.of(heights);
    }

    static SimpleChart drawPlayer() {
        SimpleChart chart = new SimpleChart("Somebody new in the street");
        chart.setXAxis("What the new person earns (1000 euros)");
        chart.setYAxis("What the street earns (1000 euros)");
        for (int thousands = 0; thousands <= 1000; thousands += 5) {
            List<Income> street = with(STREET, new Income(1000L * thousands));
            chart.addPoint("Mean", thousands, mean(street).euros() / 1000.0);
            chart.addPoint("Median", thousands, median(street).euros() / 1000.0);
        }
        return chart;
    }
}
