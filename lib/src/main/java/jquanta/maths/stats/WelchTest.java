package jquanta.maths.stats;

import jquanta.common.Probability;
import org.apache.commons.statistics.inference.DataDispersion;
import org.apache.commons.statistics.inference.TTest;
import org.djunits.quantity.def.Quantity;

/// Two groups have a different mean. Can that be just luck? This is the t-test in the version of Welch, so one group may be
/// larger than the other, or more different inside.
///
/// It only compares two samples of the same kind: heights with heights, and never heights with durations.
public final class WelchTest {

    private WelchTest() {
    }

    /// The p-value: suppose that there is really no difference. How likely is it then that you find a difference like this
    /// one, or a larger one? It counts both directions: more and less.
    ///
    /// A small p-value is *not* the chance that there is no difference. And if you do many tests, some of them give a small
    /// p-value by luck.
    ///
    /// @throws IllegalArgumentException if a sample has fewer than two values, or both have no differences inside at all
    public static <Q extends Quantity<Q>> Probability pValue(Sample<Q> one, Sample<Q> other) {
        if (one.size() < 2 || other.size() < 2) {
            throw new IllegalArgumentException("Both samples need at least two values");
        }
        if (one.siStdDev() == 0 && other.siStdDev() == 0) {
            throw new IllegalArgumentException("Both samples have only equal values, so there is no luck to compare with");
        }
        double p = TTest.withDefaults().with(DataDispersion.HETEROSCEDASTIC).test(one.siValues(), other.siValues()).getPValue();
        return new Probability(p);
    }
}
