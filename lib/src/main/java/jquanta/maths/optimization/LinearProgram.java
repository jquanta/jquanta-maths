package jquanta.maths.optimization;

import org.djunits.quantity.def.Quantity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/// Finds the best amounts of some things, if there are rules that you can't break. How many crates of potatoes and of bread do
/// you put in a van? It can carry 1000 kg, and there is room for 5.2 m³.
///
/// ```
/// LinearProgram.Best best = LinearProgram.most(40, 30)    // meals in one crate
///         .atMost(Mass.of(1000, "kg"), Mass.of(20, "kg"), Mass.of(8, "kg"))
///         .atMost(Volume.of(5.2, "m3"), Volume.of(0.04, "m3"), Volume.of(0.08, "m3"))
///         .solve();
/// best.amounts();    // 30 and 50
/// best.total();      // 2700
/// ```
///
/// Each rule has its own unit. Java refuses a rule in which you mix up kilograms and cubic meters.
///
/// An amount is never negative, but it can be a part, such as 2.5 crates. If only whole ones make sense, look near the answer,
/// but be careful: rounding is not always the best, and sometimes it breaks a rule.
///
/// It uses the simplex method of George Dantzig, that goes from corner to corner.
public final class LinearProgram {

    private static final double ALMOST_ZERO = 1e-9;

    private final double[] worth;
    private final boolean most;
    private final List<Rule> rules;

    /// The best answer.
    ///
    /// @param amounts how much you take of each thing, in the same order as you gave them
    /// @param total what that is worth, or what it costs
    public record Best(List<Double> amounts, double total) {

        public Best {
            amounts = List.copyOf(amounts);
        }
    }

    /// The sum of each × amount is at most the limit, or at least the limit.
    private record Rule(double[] each, double limit, boolean atMost) {
    }

    private LinearProgram(double[] worth, boolean most, List<Rule> rules) {
        this.worth = worth;
        this.most = most;
        this.rules = rules;
    }

    /// You want as much as possible.
    ///
    /// @param worth what one of each thing is worth
    public static LinearProgram most(double... worth) {
        return start(worth, true);
    }

    /// You want as little as possible.
    ///
    /// @param cost what one of each thing costs
    public static LinearProgram least(double... cost) {
        return start(cost, false);
    }

    private static LinearProgram start(double[] worth, boolean most) {
        if (worth.length == 0) {
            throw new IllegalArgumentException("There must be something to choose");
        }
        checkNumbers(worth);
        return new LinearProgram(worth.clone(), most, List.of());
    }

    /// Adds a rule: all together, it may not be more than this.
    ///
    /// @param limit for example what a van can carry
    /// @param each how much one of each thing uses, in the same order as before
    /// @throws IllegalArgumentException if there are not as many as there are things
    @SafeVarargs
    public final <Q extends Quantity<Q>> LinearProgram atMost(Q limit, Q... each) {
        return with(new Rule(si(each), limit.si(), true));
    }

    /// Adds a rule: all together, it may not be less than this.
    ///
    /// @param limit for example how much protein you need
    /// @param each how much one of each thing gives, in the same order as before
    /// @throws IllegalArgumentException if there are not as many as there are things
    @SafeVarargs
    public final <Q extends Quantity<Q>> LinearProgram atLeast(Q limit, Q... each) {
        return with(new Rule(si(each), limit.si(), false));
    }

    /// Adds a rule about one thing: there are not more of it.
    ///
    /// @param thing the number of the thing. The first one is 0
    public LinearProgram noMoreThan(double amount, int thing) {
        if (thing < 0 || thing >= worth.length) {
            throw new IllegalArgumentException("There is no thing with number " + thing);
        }
        double[] each = new double[worth.length];
        each[thing] = 1;
        return with(new Rule(each, amount, true));
    }

    private LinearProgram with(Rule rule) {
        if (rule.each().length != worth.length) {
            throw new IllegalArgumentException("There are " + worth.length + " things, but this rule is about "
                    + rule.each().length);
        }
        checkNumbers(rule.each());
        checkNumbers(rule.limit());
        List<Rule> all = new ArrayList<>(rules);
        all.add(rule);
        return new LinearProgram(worth, most, List.copyOf(all));
    }

    private static double[] si(Quantity<?>[] quantities) {
        return Arrays.stream(quantities).mapToDouble(Quantity::si).toArray();
    }

    private static void checkNumbers(double... numbers) {
        for (double number : numbers) {
            if (!Double.isFinite(number)) {
                throw new IllegalArgumentException("Use normal numbers, not " + number);
            }
        }
    }

    /// Finds the best answer. If there is more than one, you get one of them.
    ///
    /// @throws IllegalStateException if nothing follows all rules, or if there is no best one, because it can always be better
    public Best solve() {
        return new Table().solve();
    }

    /// The table of the simplex method. Every row is a rule, and says how large one amount is, if all others are 0.
    private final class Table {

        private final int things = worth.length;
        // After the things: what is left over in every rule, and then the help that a rule needs to begin
        private final int helpFrom = things + rules.size();
        private final int limit = helpFrom + rules.size();
        private final double[][] rows = new double[rules.size()][limit + 1];
        private final int[] inside = new int[rules.size()];

        private Table() {
            for (int r = 0; r < rows.length; r++) {
                Rule rule = rules.get(r);
                // Kilograms and cubic meters can be very different numbers, so make every rule about the same size
                double size = Arrays.stream(rule.each()).map(Math::abs).max().orElseThrow();
                double scale = size == 0 ? 1 : 1 / size;
                for (int thing = 0; thing < things; thing++) {
                    rows[r][thing] = rule.each()[thing] * scale;
                }
                rows[r][things + r] = rule.atMost() ? 1 : -1;
                rows[r][limit] = rule.limit() * scale;
                if (rows[r][limit] < 0) {
                    for (int column = 0; column <= limit; column++) {
                        rows[r][column] = -rows[r][column];
                    }
                }
                rows[r][helpFrom + r] = 1;
                inside[r] = rows[r][things + r] > 0 ? things + r : helpFrom + r;
            }
        }

        private Best solve() {
            double[] help = new double[limit];
            Arrays.fill(help, helpFrom, limit, -1);
            improve(help, limit);
            double missing = 0;
            for (int r = 0; r < rows.length; r++) {
                if (inside[r] >= helpFrom) {
                    missing += rows[r][limit];
                }
            }
            if (missing > ALMOST_ZERO * (1 + largestLimit())) {
                throw new IllegalStateException("Nothing follows all of these rules");
            }
            withoutHelp();

            double[] goal = new double[limit];
            for (int thing = 0; thing < things; thing++) {
                goal[thing] = most ? worth[thing] : -worth[thing];
            }
            improve(goal, helpFrom);

            double[] amounts = new double[things];
            for (int r = 0; r < rows.length; r++) {
                if (inside[r] < things) {
                    amounts[inside[r]] = Math.max(0, rows[r][limit]);
                }
            }
            double total = 0;
            for (int thing = 0; thing < things; thing++) {
                total += worth[thing] * amounts[thing];
            }
            return new Best(Arrays.stream(amounts).boxed().toList(), total);
        }

        private double largestLimit() {
            return Arrays.stream(rows).mapToDouble(row -> Math.abs(row[limit])).max().orElse(0);
        }

        /// Goes to a better corner, until there is none.
        private void improve(double[] goal, int columns) {
            double size = Arrays.stream(goal).map(Math::abs).max().orElse(0);
            while (true) {
                int in = betterColumn(goal, columns, size * ALMOST_ZERO);
                if (in < 0) {
                    return;
                }
                int out = firstFullRow(in);
                if (out < 0) {
                    throw new IllegalStateException("There is no best answer: it can always be better");
                }
                change(out, in);
            }
        }

        /// The first column that makes it better. Always taking the first one makes sure that it never goes around in a circle.
        private int betterColumn(double[] goal, int columns, double almostZero) {
            for (int column = 0; column < columns; column++) {
                double better = goal[column];
                for (int r = 0; r < rows.length; r++) {
                    better -= goal[inside[r]] * rows[r][column];
                }
                if (better > almostZero) {
                    return column;
                }
            }
            return -1;
        }

        private int firstFullRow(int in) {
            int out = -1;
            double least = Double.POSITIVE_INFINITY;
            for (int r = 0; r < rows.length; r++) {
                if (rows[r][in] > ALMOST_ZERO) {
                    double room = rows[r][limit] / rows[r][in];
                    if (room < least || room == least && inside[r] < inside[out]) {
                        least = room;
                        out = r;
                    }
                }
            }
            return out;
        }

        /// The help is 0 now. Take it out, so that it can't come back.
        private void withoutHelp() {
            for (int r = 0; r < rows.length; r++) {
                for (int column = 0; inside[r] >= helpFrom && column < helpFrom; column++) {
                    if (Math.abs(rows[r][column]) > ALMOST_ZERO) {
                        change(r, column);
                    }
                }
            }
        }

        private void change(int out, int in) {
            double pivot = rows[out][in];
            for (int column = 0; column <= limit; column++) {
                rows[out][column] /= pivot;
            }
            for (int r = 0; r < rows.length; r++) {
                double times = rows[r][in];
                if (r != out && times != 0) {
                    for (int column = 0; column <= limit; column++) {
                        rows[r][column] -= times * rows[out][column];
                    }
                }
            }
            inside[out] = in;
        }
    }
}
