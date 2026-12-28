package jquanta.maths.stats;

import jquanta.common.Probability;
import org.djunits.quantity.def.Quantity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.random.RandomGenerator;

/// How sure is your answer? You have only one sample, so you can't see how different another one would be. The trick: pick
/// new samples from the one that you have, and look how much the answer changes. It needs no formula, and it works for the
/// median as well as for the mean.
///
/// It can't add what is not in your sample. With fewer than about 20 values, the interval is often too narrow.
public final class Bootstrap {

    private Bootstrap() {
    }

    /// Between which two values is the real answer, probably? For example, for the median of all heights:
    ///
    /// ```java
    /// Bootstrap.interval(heights, Sample::median,
    ///         new Probability(0.95), 10_000, new Random());
    /// ```
    ///
    /// @param sample what you measured
    /// @param question what you want to know about it, such as `Sample::median`
    /// @param confidence how often the method should be right, such as 0.95
    /// @param times how many new samples to pick. At least 1000 is a good idea
    /// @param random picks the values. Give it a fixed start, such as `new Random(1)`, to get the same answer every time
    /// @throws IllegalArgumentException if the confidence is 0 or 1, or there are fewer than two new samples
    public static <Q extends Quantity<Q>, A extends Quantity<A>> ConfidenceInterval<A> interval(Sample<Q> sample,
            Function<Sample<Q>, A> question, Probability confidence, int times, RandomGenerator random) {
        ConfidenceInterval.checkConfidence(confidence);
        if (times < 2) {
            throw new IllegalArgumentException("Pick at least 2 new samples, not " + times);
        }
        List<A> answers = new ArrayList<>(times);
        for (int i = 0; i < times; i++) {
            answers.add(question.apply(sample.resample(random)));
        }
        Sample<A> all = Sample.of(answers);
        double outside = confidence.not().value() / 2;
        return new ConfidenceInterval<>(all.quantile(new Probability(outside)), all.quantile(new Probability(1 - outside)),
                confidence);
    }
}
