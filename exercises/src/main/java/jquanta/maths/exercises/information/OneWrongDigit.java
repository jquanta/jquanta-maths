package jquanta.maths.exercises.information;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Solution: how does a website know that you made a typing mistake, before it looks up the number?
 *
 * The assignment is in exercises/docs/information/1_one_wrong_digit.
 */
public class OneWrongDigit {

    static final String BOOK = "9780306406157";
    static final String CARD = "17893729974";
    static final String BANK = "GB82WEST12345698765432";

    static final int TRIES = 2000;

    public static void main(String[] args) {
        System.out.println(BOOK + " is an ISBN: " + isIsbn(BOOK));
        System.out.println(CARD + " can be a card: " + isCard(CARD));
        System.out.println(BANK + " is an IBAN: " + isIban(BANK));
        System.out.println("Typing mistakes in " + new Isbn(BOOK) + ": " + typos(BOOK) + ", and not noticed: "
                + missedTypos(BOOK, OneWrongDigit::isIsbn));

        Random random = new Random(1);
        System.out.println("Swaps that an ISBN misses: " + missedSwaps(13, OneWrongDigit::isIsbn, random));
        System.out.println("Swaps that a card misses: " + missedSwaps(16, OneWrongDigit::isCard, random));
        System.out.println("Swaps that an IBAN misses: " + missedSwaps(12, OneWrongDigit::isDutchBank, random));
        System.out.printf("Random numbers that are accepted: ISBN %.1f%%, card %.1f%%, IBAN %.1f%%%n",
                100 * accepted(13, OneWrongDigit::isIsbn, random), 100 * accepted(16, OneWrongDigit::isCard, random),
                100 * accepted(12, OneWrongDigit::isDutchBank, random));
        System.out.println("1B or B1 at the same place: " + remainder("1B") + " and " + remainder("B1"));
    }

    /** A number of a book. If it is wrong, it can't exist. */
    record Isbn(String digits) {
        Isbn {
            if (!isIsbn(digits)) {
                throw new IllegalArgumentException("There is a mistake in " + digits);
            }
        }
    }

    static int digit(String number, int place) {
        return Character.digit(number.charAt(place), 10);
    }

    /** Every second digit counts three times. */
    static boolean isIsbn(String number) {
        if (!number.matches("[0-9]{13}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            sum += i % 2 == 0 ? digit(number, i) : 3 * digit(number, i);
        }
        return sum % 10 == 0;
    }

    /** Every second digit, from the right, counts twice. If that is more than 9, add the two digits. */
    static boolean isCard(String number) {
        if (!number.matches("[0-9]{2,19}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            int fromTheRight = number.length() - 1 - i;
            int value = fromTheRight % 2 == 0 ? digit(number, i) : 2 * digit(number, i);
            sum += value > 9 ? value - 9 : value;
        }
        return sum % 10 == 0;
    }

    /** The first four go to the end, the letters become numbers, and then you divide by 97. */
    static boolean isIban(String number) {
        return number.matches("[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}") && remainder(number.substring(4) + number.substring(0, 4)) == 1;
    }

    /** What is left if you divide a very long number by 97, digit by digit. A is 10, B is 11, and Z is 35. */
    static int remainder(String text) {
        int rest = 0;
        for (char c : text.toCharArray()) {
            int value = Character.digit(c, 36);
            rest = (value > 9 ? 100 * rest + value : 10 * rest + value) % 97;
        }
        return rest;
    }

    /** The digits of an invented Dutch account, without NL and the name of the bank: first the 2 check digits, then the rest. */
    static boolean isDutchBank(String digits) {
        return isIban("NL" + digits.substring(0, 2) + "TEST" + digits.substring(2));
    }

    static int typos(String number) {
        return 9 * number.length();
    }

    /** Changes every digit into every other digit. How many mistakes does nobody notice? */
    static int missedTypos(String number, Predicate<String> check) {
        int missed = 0;
        for (int place = 0; place < number.length(); place++) {
            for (char wrong = '0'; wrong <= '9'; wrong++) {
                String typed = number.substring(0, place) + wrong + number.substring(place + 1);
                if (!typed.equals(number) && check.test(typed)) {
                    missed++;
                }
            }
        }
        return missed;
    }

    static String randomNumber(int length, Random random) {
        StringBuilder number = new StringBuilder();
        for (int i = 0; i < length; i++) {
            number.append(random.nextInt(10));
        }
        return number.toString();
    }

    /** A random number that passes the check. */
    static String randomGood(int length, Predicate<String> check, Random random) {
        String number = randomNumber(length, random);
        while (!check.test(number)) {
            number = randomNumber(length, random);
        }
        return number;
    }

    /** Swaps two digits next to each other, everywhere in many good numbers. Which pairs does nobody notice? */
    static Set<String> missedSwaps(int length, Predicate<String> check, Random random) {
        Set<String> missed = new TreeSet<>();
        for (int i = 0; i < TRIES; i++) {
            String number = randomGood(length, check, random);
            for (int place = 0; place < length - 1; place++) {
                char first = number.charAt(place);
                char second = number.charAt(place + 1);
                String typed = number.substring(0, place) + second + first + number.substring(place + 2);
                if (first != second && check.test(typed)) {
                    missed.add("" + first + second);
                }
            }
        }
        return missed;
    }

    /** Which part of all numbers passes the check, just by luck? */
    static double accepted(int length, Predicate<String> check, Random random) {
        int tries = 200_000;
        int accepted = 0;
        for (int i = 0; i < tries; i++) {
            accepted += check.test(randomNumber(length, random)) ? 1 : 0;
        }
        return (double) accepted / tries;
    }
}
