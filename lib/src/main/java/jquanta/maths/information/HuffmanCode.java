package jquanta.maths.information;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/// A code with short codes for symbols that occur often, and long ones for symbols that are rare. David Huffman found it in
/// 1951. If every symbol gets its own code, no other code makes the message shorter on average.
///
/// No code is the beginning of another one. So you can put them after each other without anything in between, and the
/// receiver still knows where each symbol ends.
///
/// ```
/// HuffmanCode<Character> code = HuffmanCode.of(Distribution.ofText("BANANA"));
/// code.codes();              // {A=1, N=00, B=01}
/// code.averageLength();      // 1.5 bits for each letter
/// ```
///
/// @param <S> the symbols, such as a `Character`, or your own type
public final class HuffmanCode<S> {

    private final Distribution<S> distribution;
    private final Map<S, Bits> codes;
    private final Tree<S> tree;

    /// Every symbol is at the end of a branch. Its code is the way to get there: left is a 0, and right is a 1.
    private sealed interface Tree<S> {
    }

    private record Leaf<S>(S symbol) implements Tree<S> {
    }

    private record Fork<S>(Tree<S> left, Tree<S> right) implements Tree<S> {
    }

    /// A tree that waits to be joined with another one. The number decides if two are equally likely, so that you always get
    /// the same code.
    private record Waiting<S>(double chance, int number, Tree<S> tree) {
    }

    private HuffmanCode(Distribution<S> distribution) {
        this.distribution = distribution;
        this.tree = grow(distribution);
        Map<S, Bits> found = new LinkedHashMap<>();
        // With only one symbol there is no branch, but it still needs a code
        walk(tree, tree instanceof Leaf ? Bits.of(false) : Bits.of(), found);
        Map<S, Bits> ordered = new LinkedHashMap<>();
        distribution.symbols().forEach(symbol -> ordered.put(symbol, found.get(symbol)));
        this.codes = Collections.unmodifiableMap(ordered);
    }

    /// The best code for symbols that occur this often.
    public static <S> HuffmanCode<S> of(Distribution<S> distribution) {
        return new HuffmanCode<>(distribution);
    }

    /// Joins the two trees that are the least likely, until there is only one.
    private static <S> Tree<S> grow(Distribution<S> distribution) {
        PriorityQueue<Waiting<S>> queue = new PriorityQueue<>(
                Comparator.<Waiting<S>>comparingDouble(Waiting::chance).thenComparingInt(Waiting::number));
        int number = 0;
        for (S symbol : distribution.symbols()) {
            queue.add(new Waiting<>(distribution.probability(symbol).value(), number++, new Leaf<>(symbol)));
        }
        while (queue.size() > 1) {
            Waiting<S> rarest = queue.remove();
            Waiting<S> next = queue.remove();
            queue.add(new Waiting<>(rarest.chance() + next.chance(), number++, new Fork<>(next.tree(), rarest.tree())));
        }
        return queue.remove().tree();
    }

    private static <S> void walk(Tree<S> tree, Bits code, Map<S, Bits> codes) {
        switch (tree) {
            case Leaf<S>(S symbol) -> codes.put(symbol, code);
            case Fork<S>(Tree<S> left, Tree<S> right) -> {
                walk(left, code.plus(Bits.of(false)), codes);
                walk(right, code.plus(Bits.of(true)), codes);
            }
        }
    }

    /// The code of every symbol, the most common symbol first.
    public Map<S, Bits> codes() {
        return codes;
    }

    /// The code of one symbol.
    ///
    /// @throws IllegalArgumentException if this symbol has no code
    public Bits codeOf(S symbol) {
        Bits code = codes.get(symbol);
        if (code == null) {
            throw new IllegalArgumentException("There is no code for " + symbol);
        }
        return code;
    }

    /// How many bits a symbol takes, on average. It is never less than the entropy, and always less than one bit more.
    /// The only exception is a message with one single symbol: that has no entropy at all, and still takes one bit.
    public double averageLength() {
        return codes.entrySet().stream()
                .mapToDouble(entry -> distribution.probability(entry.getKey()).value() * entry.getValue().size()).sum();
    }

    /// The codes of all these symbols, after each other.
    ///
    /// @throws IllegalArgumentException if one of the symbols has no code
    public Bits encode(Collection<S> message) {
        return Bits.join(message.stream().map(this::codeOf).toList());
    }

    /// Reads the symbols again.
    ///
    /// @throws IllegalArgumentException if the bits stop in the middle of a code, or this code can't be the right one
    public List<S> decode(Bits bits) {
        List<S> message = new ArrayList<>();
        Tree<S> here = tree;
        for (int i = 0; i < bits.size(); i++) {
            boolean one = bits.get(i);
            here = switch (here) {
                case Fork<S>(Tree<S> left, Tree<S> right) -> one ? right : left;
                case Leaf<S> only when !one -> only;
                case Leaf<S> _ -> throw new IllegalArgumentException("There is a 1, but the only code is a 0");
            };
            if (here instanceof Leaf<S>(S symbol)) {
                message.add(symbol);
                here = tree;
            }
        }
        if (here != tree) {
            throw new IllegalArgumentException("The bits stop in the middle of a code");
        }
        return Collections.unmodifiableList(message);
    }

    /// The codes, for example `{A=1, N=00, B=01}`.
    @Override
    public String toString() {
        return codes.toString();
    }
}
