package jquanta.maths.exercises.level2;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Solution: how often must you shuffle the cards, until they are really mixed?
 *
 * The assignment is in exercises/docs/level-2/5_shuffle_the_cards.
 */
public class ShuffleTheCards {

    enum Suit { CLUBS, DIAMONDS, HEARTS, SPADES }

    enum Rank { ACE, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING }

    record Card(Rank rank, Suit suit) {
    }

    /** All 52 cards, in some order. It's impossible to lose one, or to have one twice. */
    record Deck(List<Card> cards) {

        Deck {
            if (cards.size() != 52 || new HashSet<>(cards).size() != 52) {
                throw new IllegalArgumentException("Not a full deck");
            }
            cards = List.copyOf(cards);
        }
    }

    static final Deck NEW_DECK = newDeck();

    public static void main(String[] args) {
        Random random = new Random();

        for (int cards : new int[] {10, 52, 54, 64}) {
            System.out.println(cards + " cards are back after " + timesUntilBack(cards) + " perfect shuffles");
        }
        System.out.println("Orders of 52 cards: " + orders(52));

        for (int times = 0; times <= 10; times++) {
            System.out.printf("%d times: %.1f neighbors%n", times, averageNeighbors(times, 20_000, random));
        }
        System.out.printf("Completely random: %.1f neighbors%n", averageRandomNeighbors(20_000, random));

        for (int times = 0; times <= 10; times++) {
            System.out.printf("%d times: %.1f rounds%n", times, averageRounds(times, 5000, random));
        }
        System.out.printf("Completely random: %.1f rounds%n", averageRandomRounds(5000, random));

        System.out.println("A wrong way to shuffle 3 cards: " + wrongShuffles());
    }

    static Deck newDeck() {
        List<Card> cards = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        return new Deck(cards);
    }

    /** Cuts the cards exactly in half, and takes one from each half in turn. The first card stays the first. */
    static <T> List<T> perfectShuffle(List<T> cards) {
        int half = cards.size() / 2;
        List<T> shuffled = new ArrayList<>();
        for (int i = 0; i < half; i++) {
            shuffled.add(cards.get(i));
            shuffled.add(cards.get(half + i));
        }
        return shuffled;
    }

    static int timesUntilBack(int size) {
        List<Integer> start = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            start.add(i);
        }
        List<Integer> cards = perfectShuffle(start);
        int times = 1;
        while (!cards.equals(start)) {
            cards = perfectShuffle(cards);
            times++;
        }
        return times;
    }

    static BigInteger orders(int cards) {
        BigInteger orders = BigInteger.ONE;
        for (int i = 2; i <= cards; i++) {
            orders = orders.multiply(BigInteger.valueOf(i));
        }
        return orders;
    }

    /** Like a person: cuts almost in half, and the cards fall from both hands. The fuller hand drops more often. */
    static Deck humanShuffle(Deck deck, Random random) {
        int left = 0;
        for (int i = 0; i < 52; i++) {
            if (random.nextBoolean()) {
                left++;
            }
        }
        int right = 52 - left;
        int nextLeft = 0;
        int nextRight = left;
        List<Card> shuffled = new ArrayList<>();
        while (left + right > 0) {
            if (random.nextInt(left + right) < left) {
                shuffled.add(deck.cards().get(nextLeft++));
                left--;
            } else {
                shuffled.add(deck.cards().get(nextRight++));
                right--;
            }
        }
        return new Deck(shuffled);
    }

    /** How many cards are still followed by the same card as in a new deck. */
    static int neighbors(Deck deck) {
        int neighbors = 0;
        for (int i = 1; i < 52; i++) {
            int before = NEW_DECK.cards().indexOf(deck.cards().get(i - 1));
            int now = NEW_DECK.cards().indexOf(deck.cards().get(i));
            if (now == before + 1) {
                neighbors++;
            }
        }
        return neighbors;
    }

    static double averageNeighbors(int times, int decks, Random random) {
        double sum = 0;
        for (int i = 0; i < decks; i++) {
            Deck deck = NEW_DECK;
            for (int j = 0; j < times; j++) {
                deck = humanShuffle(deck, random);
            }
            sum += neighbors(deck);
        }
        return sum / decks;
    }

    static double averageRandomNeighbors(int decks, Random random) {
        double sum = 0;
        for (int i = 0; i < decks; i++) {
            List<Card> cards = new ArrayList<>(NEW_DECK.cards());
            Collections.shuffle(cards, random);
            sum += neighbors(new Deck(cards));
        }
        return sum / decks;
    }

    /** Swaps every card with any card. There are 27 ways to do that with 3 cards. How often do you get each order? */
    static Map<String, Integer> wrongShuffles() {
        Map<String, Integer> orders = new TreeMap<>();
        for (int a = 0; a < 3; a++) {
            for (int b = 0; b < 3; b++) {
                for (int c = 0; c < 3; c++) {
                    List<String> cards = new ArrayList<>(List.of("A", "B", "C"));
                    Collections.swap(cards, 0, a);
                    Collections.swap(cards, 1, b);
                    Collections.swap(cards, 2, c);
                    orders.merge(String.join("", cards), 1, Integer::sum);
                }
            }
        }
        return orders;
    }

    /**
     * How often you must go through the cards, to find all of them in the order of a new deck. You start with the first card.
     * If the next one is before the card that you just found, you must start again at the top.
     */
    static int rounds(Deck deck) {
        int rounds = 1;
        for (int i = 1; i < 52; i++) {
            int before = deck.cards().indexOf(NEW_DECK.cards().get(i - 1));
            int now = deck.cards().indexOf(NEW_DECK.cards().get(i));
            if (now < before) {
                rounds++;
            }
        }
        return rounds;
    }

    static double averageRounds(int times, int decks, Random random) {
        double sum = 0;
        for (int i = 0; i < decks; i++) {
            Deck deck = NEW_DECK;
            for (int j = 0; j < times; j++) {
                deck = humanShuffle(deck, random);
            }
            sum += rounds(deck);
        }
        return sum / decks;
    }

    static double averageRandomRounds(int decks, Random random) {
        double sum = 0;
        for (int i = 0; i < decks; i++) {
            List<Card> cards = new ArrayList<>(NEW_DECK.cards());
            Collections.shuffle(cards, random);
            sum += rounds(new Deck(cards));
        }
        return sum / decks;
    }
}
