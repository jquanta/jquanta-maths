package jquanta.maths.stats;

import jquanta.common.Probability;
import org.djunits.quantity.Dimensionless;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Samples, and how sure you can be about them. The answers are calculated by hand, or come from R. */
public class SampleTest {

    private static final Probability SURE = new Probability(0.95);

    private static Length cm(double cm) {
        return new Length(cm, Length.Unit.cm);
    }

    @Test
    public void testAnswersKeepTheUnit() {
        Sample<Length> heights = Sample.of(cm(160), cm(170), new Length(1.8, Length.Unit.m), cm(190));
        assertEquals(175, heights.mean().getInUnit(), 1e-9);
        assertEquals(Length.Unit.cm, heights.mean().getDisplayUnit());
        assertEquals(175, heights.median().getInUnit(), 1e-9);
        assertEquals(1.6, heights.min().si(), 1e-12);
        assertEquals(1.9, heights.max().si(), 1e-12);
        assertEquals(Math.sqrt(500 / 3.0), heights.stdDev().getInUnit(), 1e-9);
        assertEquals(Math.sqrt(500 / 3.0) / 2, heights.stdError().getInUnit(), 1e-9);
        assertEquals(4, heights.size());
        assertEquals(cm(160), heights.values().getFirst());
    }

    /** In R: quantile(c(1, 2, 4, 8, 16), c(0, 0.1, 0.25, 0.75, 1)). */
    @Test
    public void testQuantiles() {
        Sample<Dimensionless> sample = Sample.ofNumbers(16, 1, 8, 2, 4);
        assertEquals(1, sample.quantile(new Probability(0)).si(), 1e-12);
        assertEquals(1.4, sample.quantile(new Probability(0.1)).si(), 1e-12);
        assertEquals(2, sample.quantile(new Probability(0.25)).si(), 1e-12);
        assertEquals(4, sample.median().si(), 1e-12);
        assertEquals(16, sample.quantile(new Probability(1)).si(), 1e-12);
        assertEquals(6, sample.iqr().si(), 1e-12);
    }

    /** The t-value for 95% and 4 degrees of freedom is 2.776445, in every table. */
    @Test
    public void testMeanInterval() {
        Sample<Dimensionless> sample = Sample.ofNumbers(1, 2, 3, 4, 5);
        ConfidenceInterval<Dimensionless> interval = sample.meanInterval(SURE);
        assertEquals(2.776445 * Math.sqrt(2.5 / 5), interval.margin().si(), 1e-6);
        assertTrue(interval.contains(sample.mean()));
        assertFalse(interval.contains(Dimensionless.ofSi(5)));
    }

    /** The promise of 95% must be true: try it on 4000 samples of which we know the real mean. */
    @Test
    public void testMeanIntervalIsRightAsOftenAsItSays() {
        Random random = new Random(1);
        int right = 0;
        for (int i = 0; i < 4000; i++) {
            Sample<Length> sample = bell(8, random);
            right += sample.meanInterval(SURE).contains(cm(170)) ? 1 : 0;
        }
        assertEquals(0.95, right / 4000.0, 0.012);
    }

    @Test
    public void testBootstrapLooksLikeTheFormula() {
        Sample<Length> sample = bell(100, new Random(1));
        ConfidenceInterval<Length> formula = sample.meanInterval(SURE);
        ConfidenceInterval<Length> picked = Bootstrap.interval(sample, Sample::mean, SURE, 10_000, new Random(1));
        assertEquals(formula.low().si(), picked.low().si(), 0.002);
        assertEquals(formula.high().si(), picked.high().si(), 0.002);
        assertEquals(picked, Bootstrap.interval(sample, Sample::mean, SURE, 10_000, new Random(1)));
    }

    @Test
    public void testResampleOnlyPicksWhatIsThere() {
        Sample<Dimensionless> sample = Sample.ofNumbers(1, 2, 3);
        Sample<Dimensionless> picked = sample.resample(new Random(1));
        assertEquals(3, picked.size());
        assertTrue(sample.values().containsAll(picked.values()));
    }

    @Test
    public void testASampleNeverChanges() {
        List<Length> list = new ArrayList<>(List.of(cm(1), cm(2)));
        Sample<Length> sample = Sample.of(list);
        list.add(cm(100));
        assertEquals(2, sample.size());
        assertThrows(UnsupportedOperationException.class, () -> sample.values().add(cm(3)));
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> Sample.of(List.<Length>of()));
        assertThrows(IllegalArgumentException.class, () -> Sample.ofNumbers(1, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> Sample.ofNumbers(Double.POSITIVE_INFINITY));
        Sample<Dimensionless> one = Sample.ofNumbers(1);
        assertEquals(1, one.median().si());
        assertThrows(IllegalStateException.class, one::stdDev);
        assertThrows(IllegalStateException.class, () -> one.meanInterval(SURE));
        Sample<Dimensionless> two = Sample.ofNumbers(1, 2);
        assertThrows(IllegalArgumentException.class, () -> two.meanInterval(new Probability(1)));
        assertThrows(IllegalArgumentException.class, () -> two.meanInterval(new Probability(0)));
        assertThrows(IllegalArgumentException.class, () -> Bootstrap.interval(two, Sample::mean, SURE, 1, new Random(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new ConfidenceInterval<>(new Duration(2, Duration.Unit.s), new Duration(1, Duration.Unit.s), SURE));
    }

    private static Sample<Length> bell(int size, Random random) {
        return Sample.of(random.doubles(size).mapToObj(_ -> cm(170 + 8 * random.nextGaussian())).toList());
    }
}
