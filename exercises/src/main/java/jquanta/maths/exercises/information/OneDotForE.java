package jquanta.maths.exercises.information;

import jquanta.maths.information.Bits;
import jquanta.maths.information.Distribution;
import jquanta.maths.information.HuffmanCode;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Solution: how can a text become almost half as long, without losing a single letter?
 *
 * The assignment is in exercises/docs/information/4_one_dot_for_e.
 */
public class OneDotForE {

    static final String TREES = "SEE THE THREE TREES";

    /** To send one row of the table: 8 bits for the letter, and 4 for the length of its code. */
    static final int BITS_FOR_ONE_ROW = 8 + 4;

    public static void main(String[] args) {
        Tree trees = grow(TREES);
        Map<Character, Bits> codes = codes(trees);
        System.out.println(count(TREES));
        System.out.println(codes);
        Bits sent = encode(TREES, codes);
        System.out.println(TREES + " takes " + sent.size() + " bits: " + sent);
        System.out.println("Back again: " + decode(sent, trees));

        for (Text text : List.of(Text.ENGLISH, Text.DUTCH, Text.DANISH)) {
            String all = text.read();
            Map<Character, Bits> best = codes(grow(all));
            int bits = encode(all, best).size();
            int bytes = all.getBytes(StandardCharsets.UTF_8).length;
            int zipped = TwentyQuestions.zip(all.getBytes(StandardCharsets.UTF_8)).length;
            System.out.printf("%s: %d bytes, then %d (%.1f%%), with the table %d, zipped %d (%.1f%%)%n", text, bytes, wholeBytes(bits),
                    100.0 * bits / 8 / bytes, wholeBytes(bits + table(best)), zipped, 100.0 * zipped / bytes);
            System.out.printf("   %.2f bits for each letter, entropy %.2f, library %.2f, longest %d%n", (double) bits / all.length(),
                    Distribution.ofText(all).entropy().bits(), HuffmanCode.of(Distribution.ofText(all)).averageLength(),
                    best.values().stream().mapToInt(Bits::size).max().orElseThrow());
        }
        Map<Character, Bits> english = codes(grow(Text.ENGLISH.read()));
        for (char letter : " etqZ".toCharArray()) {
            System.out.println("'" + letter + "' " + english.get(letter));
        }
        String everything = Text.ENGLISH.read() + Text.DUTCH.read() + Text.DANISH.read();
        Map<Character, Bits> forAll = codes(growForAll(Text.ENGLISH.read(), everything));
        for (Text text : List.of(Text.ENGLISH, Text.DUTCH, Text.DANISH)) {
            String all = text.read();
            long without = count(all).keySet().stream().filter(letter -> !english.containsKey(letter)).count();
            System.out.printf("%s: %d kinds of characters without an English code. With one: %d bytes, and with its own code: %d%n",
                    text, without, wholeBytes(encode(all, forAll).size()), wholeBytes(encode(all, codes(grow(all))).size()));
        }
        byte[] once = TwentyQuestions.zip(Text.ENGLISH.read().getBytes(StandardCharsets.UTF_8));
        System.out.println("Zip it twice: " + once.length + " and then " + TwentyQuestions.zip(once).length);
        System.out.println("Trees: table " + table(codes) + " bits");
    }

    sealed interface Tree {
        int count();
    }

    record Leaf(char letter, int count) implements Tree {
    }

    record Fork(Tree left, Tree right) implements Tree {
        @Override
        public int count() {
            return left.count() + right.count();
        }
    }

    static Map<Character, Integer> count(String text) {
        Map<Character, Integer> counts = new LinkedHashMap<>();
        for (char letter : text.toCharArray()) {
            counts.merge(letter, 1, Integer::sum);
        }
        return counts;
    }

    /** Joins the two smallest trees, until there is only one. */
    static Tree grow(String text) {
        PriorityQueue<Tree> trees = new PriorityQueue<>(Comparator.comparingInt(Tree::count));
        count(text).forEach((letter, count) -> trees.add(new Leaf(letter, count)));
        while (trees.size() > 1) {
            trees.add(new Fork(trees.remove(), trees.remove()));
        }
        return trees.remove();
    }

    /** A tree for this text, but every character of the other text counts once more. So all of them get a code. */
    static Tree growForAll(String text, String other) {
        StringBuilder more = new StringBuilder(text);
        count(other).keySet().forEach(more::append);
        return grow(more.toString());
    }

    static Map<Character, Bits> codes(Tree tree) {
        Map<Character, Bits> codes = new LinkedHashMap<>();
        walk(tree, Bits.of(), codes);
        return codes;
    }

    /** Left is a 0, and right is a 1. */
    static void walk(Tree tree, Bits way, Map<Character, Bits> codes) {
        switch (tree) {
            case Leaf(char letter, int _) -> codes.put(letter, way);
            case Fork(Tree left, Tree right) -> {
                walk(left, way.plus(Bits.parse("0")), codes);
                walk(right, way.plus(Bits.parse("1")), codes);
            }
        }
    }

    static Bits encode(String text, Map<Character, Bits> codes) {
        List<Bits> parts = new ArrayList<>();
        for (char letter : text.toCharArray()) {
            parts.add(codes.get(letter));
        }
        return Bits.join(parts);
    }

    static String decode(Bits bits, Tree tree) {
        StringBuilder text = new StringBuilder();
        Tree here = tree;
        for (int i = 0; i < bits.size(); i++) {
            if (here instanceof Fork(Tree left, Tree right)) {
                here = bits.get(i) ? right : left;
            }
            if (here instanceof Leaf(char letter, int _)) {
                text.append(letter);
                here = tree;
            }
        }
        return text.toString();
    }

    /** Is one of the codes the beginning of another one? Then nobody can read your message. */
    static boolean isReadable(Map<Character, Bits> codes) {
        for (char one : codes.keySet()) {
            for (char other : codes.keySet()) {
                if (one != other && codes.get(other).toString().startsWith(codes.get(one).toString())) {
                    return false;
                }
            }
        }
        return true;
    }

    static int table(Map<Character, Bits> codes) {
        return BITS_FOR_ONE_ROW * codes.size();
    }

    static int wholeBytes(int bits) {
        return (bits + 7) / 8;
    }
}
