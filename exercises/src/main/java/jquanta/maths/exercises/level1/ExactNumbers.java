package jquanta.maths.exercises.level1;

import java.util.Random;

/**
 * Solution: 0.1 + 0.2 is not 0.3, says Java. Can you make numbers that are always right?
 *
 * The assignment is in exercises/docs/level-1/3_a_computer_that_cant_add.
 */
public class ExactNumbers {

    /** An exact number, always written in the simplest way: 2/4 becomes 1/2. */
    record Fraction(long numerator, long denominator) {

        Fraction {
            if (denominator == 0) {
                throw new IllegalArgumentException("You can't divide by 0");
            }
            long divisor = greatestDivisor(numerator, denominator);
            // A minus always goes to the numerator
            if (denominator / divisor < 0) {
                divisor = -divisor;
            }
            numerator = numerator / divisor;
            denominator = denominator / divisor;
        }

        /** The largest number that divides both. Euclid wrote about this more than 2000 years ago. */
        static long greatestDivisor(long a, long b) {
            while (b != 0) {
                long rest = a % b;
                a = b;
                b = rest;
            }
            return a;
        }

        Fraction plus(Fraction other) {
            long d = other.denominator;
            long mine = Math.multiplyExact(numerator, d);
            long theirs = Math.multiplyExact(other.numerator, denominator);
            long n = Math.addExact(mine, theirs);
            return new Fraction(n, Math.multiplyExact(denominator, d));
        }

        Fraction times(Fraction other) {
            return new Fraction(Math.multiplyExact(numerator, other.numerator), Math.multiplyExact(denominator, other.denominator));
        }

        double value() {
            return (double) numerator / denominator;
        }

        @Override
        public String toString() {
            return denominator == 1 ? "" + numerator : numerator + "/" + denominator;
        }
    }

    public static void main(String[] args) {
        System.out.println("0.1 + 0.2 = " + (0.1 + 0.2));
        System.out.println("Ten times 0.1 = " + tenTimes(0.1));
        System.out.println("Is that 1? " + (tenTimes(0.1) == 1));

        Fraction tenth = new Fraction(1, 10);
        System.out.println("1/10 + 2/10 = " + tenth.plus(new Fraction(2, 10)));
        System.out.println("1/2 + 1/3 = " + new Fraction(1, 2).plus(new Fraction(1, 3)));
        System.out.println("2/4 equals 1/2? " + new Fraction(2, 4).equals(new Fraction(1, 2)));
        System.out.println("Ten times 1/10 = " + tenTimes(tenth));

        Fraction will = new Fraction(1, 2).plus(new Fraction(1, 3)).plus(new Fraction(1, 9));
        System.out.println("The will of the old man: " + will + " of the camels");
        for (int part : new int[] {2, 3, 9}) {
            System.out.println("1/" + part + " of 17: " + new Fraction(1, part).times(new Fraction(17, 1))
                    + ", and of 18: " + new Fraction(1, part).times(new Fraction(18, 1)));
        }

        Fraction sum = new Fraction(0, 1);
        for (int i = 1; i <= 43; i++) {
            sum = sum.plus(new Fraction(1, i));
        }
        System.out.println("1 + 1/2 + ... + 1/43 = " + sum + " = " + sum.value());
        try {
            sum.plus(new Fraction(1, 44));
        } catch (ArithmeticException e) {
            System.out.println("And then + 1/44: " + e.getMessage());
        }

        System.out.println("Index after 475 days: " + playStockExchange(475, new Random()));
    }

    /** The same index three times: with all decimals, with the rest thrown away, and with the rest rounded. */
    record Index(double exact, double thrownAway, double rounded) {
    }

    /** Every change is a random number between -0.05 and 0.05. After each one, only three decimals are kept. */
    static Index playStockExchange(int days, Random random) {
        double exact = 1000;
        double thrownAway = 1000;
        double rounded = 1000;
        for (int i = 0; i < 3000 * days; i++) {
            double change = 0.1 * (random.nextDouble() - 0.5);
            exact = exact + change;
            thrownAway = Math.floor((thrownAway + change) * 1000) / 1000;
            rounded = Math.round((rounded + change) * 1000) / 1000.0;
        }
        return new Index(exact, thrownAway, rounded);
    }

    static double tenTimes(double number) {
        double sum = 0;
        for (int i = 0; i < 10; i++) {
            sum = sum + number;
        }
        return sum;
    }

    static Fraction tenTimes(Fraction number) {
        Fraction sum = new Fraction(0, 1);
        for (int i = 0; i < 10; i++) {
            sum = sum.plus(number);
        }
        return sum;
    }
}
