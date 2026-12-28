package jquanta.maths.stats;

/// How well two things go up and down together, on a straight line. 1 is a perfect line up, -1 is a perfect line down, and 0
/// means that there is no straight line in it. It has no unit.
///
/// It doesn't tell why. If two things go together, one can cause the other, but there can also be a third thing behind both.
///
/// @param value from -1 to 1
public record Correlation(double value) {

    /// Checks that the value is between -1 and 1.
    ///
    /// @throws IllegalArgumentException if it isn't
    public Correlation {
        if (!(value >= -1 && value <= 1)) {
            throw new IllegalArgumentException("A correlation is between -1 and 1, not " + value);
        }
    }

    /// The correlation of Pearson. The first value of one sample belongs to the first value of the other, and so on.
    ///
    /// @throws IllegalArgumentException if the samples don't have the same size, have fewer than two values, or all values of
    /// one of them are the same
    public static Correlation of(Sample<?> x, Sample<?> y) {
        checkPairs(x, y);
        double[] xs = x.siValues();
        double[] ys = y.siValues();
        double xMean = x.siMean();
        double yMean = y.siMean();
        double both = 0;
        double xSquares = 0;
        double ySquares = 0;
        for (int i = 0; i < xs.length; i++) {
            both += (xs[i] - xMean) * (ys[i] - yMean);
            xSquares += (xs[i] - xMean) * (xs[i] - xMean);
            ySquares += (ys[i] - yMean) * (ys[i] - yMean);
        }
        if (xSquares == 0 || ySquares == 0) {
            throw new IllegalArgumentException("If all values are the same, there is nothing that goes up or down together");
        }
        // A rounding mistake must not make it 1.0000000000000002
        return new Correlation(Math.clamp(both / (Math.sqrt(xSquares) * Math.sqrt(ySquares)), -1, 1));
    }

    static void checkPairs(Sample<?> x, Sample<?> y) {
        if (x.size() != y.size()) {
            throw new IllegalArgumentException("Every value needs a partner, but there are " + x.size() + " and " + y.size());
        }
        if (x.size() < 2) {
            throw new IllegalArgumentException("You need at least two pairs");
        }
    }
}
