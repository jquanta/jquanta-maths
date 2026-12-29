package jquanta.maths.information;

import jquanta.common.Probability;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/// How often every symbol occurs, such as the letters in a text or the bases in DNA. All chances together are 1.
///
/// ```
/// Distribution<Character> letters = Distribution.ofText("BANANA");
/// letters.probability('A');    // 50.0%
/// letters.entropy();           // 1.5 bits for each letter
/// ```
///
/// It never changes. The symbols are in order: the most common one is first. If two are equally common, the one that came
/// first in your text or your map stays first.
///
/// @param <S> the symbols, such as a `Character`, or your own type
public final class Distribution<S> {

    private static final double PRECISE_ENOUGH = 1e-9;

    private final Map<S, Probability> chances;

    private Distribution(Map<S, Probability> chances) {
        Map<S, Probability> sorted = new LinkedHashMap<>();
        chances.entrySet().stream()
                .filter(entry -> entry.getValue().value() > 0)
                .sorted(Map.Entry.comparingByValue(Comparator.comparingDouble(Probability::value).reversed()))
                .forEach(entry -> sorted.put(entry.getKey(), entry.getValue()));
        this.chances = Collections.unmodifiableMap(sorted);
    }

    /// With the chances that you know already. A symbol with a chance of 0 is left out.
    ///
    /// @throws IllegalArgumentException if the chances together are not 1
    public static <S> Distribution<S> of(Map<S, Probability> chances) {
        double sum = chances.values().stream().mapToDouble(Probability::value).sum();
        if (Math.abs(sum - 1) > PRECISE_ENOUGH) {
            throw new IllegalArgumentException("All chances together must be 1, not " + sum);
        }
        return new Distribution<>(chances);
    }

    /// Counts how often every symbol occurs.
    ///
    /// @throws IllegalArgumentException if there is nothing to count
    public static <S> Distribution<S> count(Collection<S> symbols) {
        if (symbols.isEmpty()) {
            throw new IllegalArgumentException("There is nothing to count");
        }
        Map<S, Integer> counts = new LinkedHashMap<>();
        symbols.forEach(symbol -> counts.merge(symbol, 1, Integer::sum));
        Map<S, Probability> chances = new LinkedHashMap<>();
        counts.forEach((symbol, count) -> chances.put(symbol, Probability.of(count, symbols.size())));
        return new Distribution<>(chances);
    }

    /// Counts every character of a text: letters, but also spaces and commas. A capital is another symbol than a small letter.
    ///
    /// @throws IllegalArgumentException if the text is empty
    public static Distribution<Character> ofText(String text) {
        return count(characters(text));
    }

    /// The characters of a text, one by one.
    static List<Character> characters(String text) {
        return text.chars().mapToObj(c -> (char) c).toList();
    }

    /// All symbols that can occur, the most common one first.
    public Set<S> symbols() {
        return chances.keySet();
    }

    /// The chance of this symbol. It is 0 if it never occurs.
    public Probability probability(S symbol) {
        return chances.getOrDefault(symbol, new Probability(0));
    }

    /// How much information this symbol gives you. A rare one tells you more.
    ///
    /// @throws IllegalArgumentException if this symbol never occurs
    public Information surprise(S symbol) {
        return Information.of(probability(symbol));
    }

    /// The entropy: how much information one symbol gives you, on average. If you may only look at how often each symbol
    /// occurs, you can never store the symbols in fewer bits than this.
    public Information entropy() {
        double bits = 0;
        for (S symbol : chances.keySet()) {
            bits += probability(symbol).value() * surprise(symbol).bits();
        }
        return new Information(bits);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Distribution<?> that && chances.equals(that.chances);
    }

    @Override
    public int hashCode() {
        return chances.hashCode();
    }

    /// For example `{A=50.0%, N=33.3%, B=16.7%}`.
    @Override
    public String toString() {
        return chances.toString();
    }
}
