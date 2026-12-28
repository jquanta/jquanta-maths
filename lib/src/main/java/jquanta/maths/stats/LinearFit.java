package jquanta.maths.stats;

import org.djunits.quantity.def.Quantity;

/// The straight line that fits best through your points. Both directions keep their own unit: give it a length, and it can
/// predict a mass.
///
/// "Best" means that the squares of the distances to the line, straight up or down, are together as small as possible.
///
/// Be careful outside your points: nobody measured there, so the line can be completely wrong.
///
/// @param <X> what you know, such as `Length`
/// @param <Y> what you want to predict, such as `Mass`
public final class LinearFit<X extends Quantity<X>, Y extends Quantity<Y>> {

    private final Sample<X> x;
    private final Sample<Y> y;

    /// How much y goes up if x goes up by 1, both in their SI unit
    private final double slope;

    private LinearFit(Sample<X> x, Sample<Y> y) {
        Correlation.checkPairs(x, y);
        this.x = x;
        this.y = y;
        double[] xs = x.siValues();
        double[] ys = y.siValues();
        double both = 0;
        double squares = 0;
        for (int i = 0; i < xs.length; i++) {
            both += (xs[i] - x.siMean()) * (ys[i] - y.siMean());
            squares += (xs[i] - x.siMean()) * (xs[i] - x.siMean());
        }
        if (squares == 0) {
            throw new IllegalArgumentException("If all values of x are the same, no line fits best");
        }
        slope = both / squares;
    }

    /// Finds the line. The first value of x belongs to the first value of y, and so on.
    ///
    /// @throws IllegalArgumentException if the samples don't have the same size, have fewer than two values, or all values of
    /// x are the same
    public static <X extends Quantity<X>, Y extends Quantity<Y>> LinearFit<X, Y> of(Sample<X> x, Sample<Y> y) {
        return new LinearFit<>(x, y);
    }

    /// The y on the line, for this x.
    public Y predict(X at) {
        return y.inUnit(y.siMean() + slope * (at.si() - x.siMean()));
    }

    /// How much y goes up if x goes up by this step. If it is below zero, the line goes down.
    public Y rise(X step) {
        return y.inUnit(slope * step.si());
    }

    /// The y on the line where x is 0.
    public Y start() {
        return y.inUnit(y.siMean() - slope * x.siMean());
    }

    /// How well the points fit on a straight line.
    ///
    /// @throws IllegalArgumentException if all values of y are the same
    public Correlation correlation() {
        return Correlation.of(x, y);
    }
}
