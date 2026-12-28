package jquanta.maths.stats;

import jquanta.common.Probability;
import org.apache.commons.statistics.descriptive.Quantile;
import org.apache.commons.statistics.distribution.TDistribution;
import org.djunits.quantity.Dimensionless;
import org.djunits.quantity.def.Quantity;
import org.djunits.unit.UnitInterface;
import org.djunits.unit.Unitless;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.random.RandomGenerator;

/// Values that you measured, all of the same kind, such as the heights of the students in a class. The answers are of that
/// kind too: the mean of lengths is a length. They have the unit of the first value.
///
/// A sample never changes after you made it.
///
/// A temperature in °C is not a quantity but a point on a scale, so it doesn't fit in here. Use the difference from 0 °C: a
/// `TemperatureDifference`.
///
/// @param <Q> what you measured, such as `Length` or `Duration`
public final class Sample<Q extends Quantity<Q>> {

    private final List<Q> values;

    /// The same values in the SI unit, for the calculations
    private final double[] si;

    private Sample(List<Q> values) {
        this.values = List.copyOf(values);
        if (this.values.isEmpty()) {
            throw new IllegalArgumentException("A sample needs at least one value");
        }
        si = this.values.stream().mapToDouble(Quantity::si).toArray();
        for (double value : si) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Every value must be a real number, not " + value);
            }
        }
    }

    /// Makes a sample of a list of values.
    ///
    /// @throws IllegalArgumentException if there are no values, or one of them is infinite or not a number
    public static <Q extends Quantity<Q>> Sample<Q> of(List<Q> values) {
        return new Sample<>(values);
    }

    /// Makes a sample of these values.
    ///
    /// @throws IllegalArgumentException if there are no values, or one of them is infinite or not a number
    @SafeVarargs
    public static <Q extends Quantity<Q>> Sample<Q> of(Q... values) {
        return new Sample<>(Arrays.asList(values));
    }

    /// Makes a sample of numbers without a unit, such as how many accidents there were, or an amount of money.
    ///
    /// @throws IllegalArgumentException if there are no numbers, or one of them is infinite or not a number
    public static Sample<Dimensionless> ofNumbers(double... numbers) {
        return new Sample<>(Arrays.stream(numbers).mapToObj(number -> Dimensionless.of(number, Unitless.BASE)).toList());
    }

    /// How many values there are.
    public int size() {
        return values.size();
    }

    /// The values, in the order in which you gave them.
    public List<Q> values() {
        return values;
    }

    /// The smallest value.
    public Q min() {
        return inUnit(Arrays.stream(si).min().orElseThrow());
    }

    /// The largest value.
    public Q max() {
        return inUnit(Arrays.stream(si).max().orElseThrow());
    }

    /// The average: everything together, divided by how many there are. One extreme value can change it a lot.
    public Q mean() {
        return inUnit(siMean());
    }

    /// The value in the middle: half of the values are smaller, and half are larger. An extreme value hardly changes it.
    public Q median() {
        return quantile(new Probability(0.5));
    }

    /// The value with this part of the sample below it. So 0.9 gives the value that is larger than 90% of the others.
    ///
    /// Between two values, it takes a point on the straight line between them, just like Excel, R and NumPy (method 7 of
    /// Hyndman and Fan).
    public Q quantile(Probability part) {
        return inUnit(Quantile.withDefaults().with(Quantile.EstimationMethod.HF7).evaluate(si, part.value()));
    }

    /// How wide the middle half of the values is: from a quarter to three quarters. An extreme value hardly changes it.
    public Q iqr() {
        return quantile(new Probability(0.75)).subtract(quantile(new Probability(0.25)));
    }

    /// The standard deviation: how far the values usually are from their mean. It has the same unit as the values.
    ///
    /// It divides by n - 1, because a sample is only a part of everything that you could measure.
    ///
    /// @throws IllegalStateException if there is only one value
    public Q stdDev() {
        return inUnit(siStdDev());
    }

    /// The standard error: how far the mean of a sample like this one usually is from the real mean. Four times as many
    /// values make it half as large.
    ///
    /// @throws IllegalStateException if there is only one value
    public Q stdError() {
        return inUnit(siStdDev() / Math.sqrt(si.length));
    }

    /// Between which two values is the real mean, probably? It uses the t-distribution of Student, so it is also right for a
    /// small sample, as long as the values look like a bell. If they don't, take a larger sample, or use [Bootstrap].
    ///
    /// @param confidence how often a method like this one is right, such as 0.95
    /// @throws IllegalArgumentException if the confidence is 0 or 1. You can never be completely sure
    /// @throws IllegalStateException if there is only one value
    public ConfidenceInterval<Q> meanInterval(Probability confidence) {
        ConfidenceInterval.checkConfidence(confidence);
        double error = siStdDev() / Math.sqrt(si.length);
        double margin = error * TDistribution.of(si.length - 1).inverseSurvivalProbability(confidence.not().value() / 2);
        return new ConfidenceInterval<>(inUnit(siMean() - margin), inUnit(siMean() + margin), confidence);
    }

    /// A new sample of the same size, with values that are picked from this one by chance. A value can be picked more than
    /// once, as if you put it back every time. [Bootstrap] does this many times.
    public Sample<Q> resample(RandomGenerator random) {
        List<Q> picked = new ArrayList<>(values.size());
        for (int i = 0; i < values.size(); i++) {
            picked.add(values.get(random.nextInt(values.size())));
        }
        return new Sample<>(picked);
    }

    /// For example: 25 values, mean 1.71 m, median 1.70 m.
    @Override
    public String toString() {
        return size() + (size() == 1 ? " value" : " values") + ", mean " + mean() + ", median " + median();
    }

    double siMean() {
        // The second step takes away most of the rounding mistakes of the first one
        double first = Arrays.stream(si).sum() / si.length;
        return first + Arrays.stream(si).map(value -> value - first).sum() / si.length;
    }

    double siStdDev() {
        if (si.length < 2) {
            throw new IllegalStateException("With only one value, you can't know how different the values are");
        }
        double mean = siMean();
        return Math.sqrt(Arrays.stream(si).map(value -> (value - mean) * (value - mean)).sum() / (si.length - 1));
    }

    double[] siValues() {
        return si.clone();
    }

    /// Back from the SI unit to a quantity, in the unit of the first value.
    Q inUnit(double siValue) {
        Q first = values.getFirst();
        UnitInterface<Q> unit = first.getDisplayUnit();
        return first.instantiateSi(siValue, unit);
    }
}
