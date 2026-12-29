package jquanta.maths.exercises.information;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.information.Distribution;
import jquanta.maths.information.Information;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.zip.Deflater;

/**
 * Solution: how many questions with yes or no do you need, to find out the next letter?
 *
 * The assignment is in exercises/docs/information/3_twenty_questions.
 */
public class TwentyQuestions {

    static final int MILLION = 1_000_000;

    public static void main(String[] args) {
        System.out.println("Questions for 1 to 1,000,000: at most " + mostQuestions(MILLION));
        System.out.println("If all 27 were equally likely: " + Information.ofChoices(27));
        for (Text text : Text.values()) {
            String letters = text.letters();
            Distribution<Character> distribution = Distribution.ofText(letters);
            System.out.printf("%-8s %6d letters, %2d kinds, entropy %.2f, after one letter %.2f, zipped %.2f bits for each letter%n", text,
                    letters.length(), distribution.symbols().size(), entropy(letters), entropyAfter(letters, 1), zipped(letters));
        }
        Distribution<Character> english = Distribution.ofText(Text.ENGLISH.letters());
        for (char letter : "ETQZ".toCharArray()) {
            System.out.println(letter + ": " + english.probability(letter) + ", " + english.surprise(letter));
        }
        for (int known = 0; known <= 6; known++) {
            System.out.printf("After %d letters: English %.2f, shuffled %.2f, plague %.2f%n", known, entropyAfter(Text.ENGLISH.letters(), known),
                    entropyAfter(shuffled(Text.ENGLISH.letters(), new Random(1)), known), entropyAfter(Text.PLAGUE.letters(), known));
        }
        draw().show();
    }

    /** Asks "is it higher?" for the middle, again and again, until there is only one number left. */
    static int questions(int secret, int most) {
        int lowest = 1;
        int highest = most;
        int questions = 0;
        while (lowest < highest) {
            int middle = (lowest + highest) / 2;
            questions++;
            if (secret > middle) {
                lowest = middle + 1;
            } else {
                highest = middle;
            }
        }
        return questions;
    }

    static int mostQuestions(int most) {
        int worst = 0;
        for (int secret = 1; secret <= most; secret++) {
            worst = Math.max(worst, questions(secret, most));
        }
        return worst;
    }

    /** The average surprise. The library has this one too: Distribution.ofText(text).entropy(). */
    static double entropy(String text) {
        Distribution<Character> letters = Distribution.ofText(text);
        double sum = 0;
        for (char letter : letters.symbols()) {
            sum += letters.probability(letter).value() * letters.surprise(letter).bits();
        }
        return sum;
    }

    /** How much the next letter still tells you, on average, if you know this many letters before it. */
    static double entropyAfter(String text, int known) {
        Map<String, List<Character>> next = new HashMap<>();
        for (int i = known; i < text.length(); i++) {
            next.computeIfAbsent(text.substring(i - known, i), _ -> new ArrayList<>()).add(text.charAt(i));
        }
        double sum = 0;
        for (List<Character> letters : next.values()) {
            sum += letters.size() * Distribution.count(letters).entropy().bits();
        }
        return sum / (text.length() - known);
    }

    /** The same letters, but in a random order. There is nothing left to predict. */
    static String shuffled(String text, Random random) {
        List<Character> letters = new ArrayList<>(text.chars().mapToObj(c -> (char) c).toList());
        Collections.shuffle(letters, random);
        StringBuilder result = new StringBuilder();
        letters.forEach(result::append);
        return result.toString();
    }

    /** How many bits ZIP needs for each letter. */
    static double zipped(String text) {
        return 8.0 * zip(text.getBytes(StandardCharsets.UTF_8)).length / text.length();
    }

    static byte[] zip(byte[] bytes) {
        try (Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION)) {
            deflater.setInput(bytes);
            deflater.finish();
            byte[] result = new byte[2 * bytes.length + 100];
            return Arrays.copyOf(result, deflater.deflate(result));
        }
    }

    static SimpleChart draw() {
        SimpleChart chart = new SimpleChart("How surprising is the next letter?");
        chart.setXAxis("Letters that you know already");
        chart.setYAxis("Information in the next letter (bits)");
        String english = Text.ENGLISH.letters();
        String shuffled = shuffled(english, new Random(1));
        for (int known = 0; known <= 6; known++) {
            chart.addPoint("English", known, entropyAfter(english, known));
            chart.addPoint("The same letters, shuffled", known, entropyAfter(shuffled, known));
        }
        return chart;
    }
}
