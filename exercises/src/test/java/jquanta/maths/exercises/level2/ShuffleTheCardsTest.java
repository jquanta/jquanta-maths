package jquanta.maths.exercises.level2;

import jquanta.maths.exercises.level2.ShuffleTheCards.Card;
import jquanta.maths.exercises.level2.ShuffleTheCards.Deck;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class ShuffleTheCardsTest {

    @Test
    public void testDeckRefusesLostAndDoubleCards() {
        List<Card> cards = new ArrayList<>(ShuffleTheCards.NEW_DECK.cards());
        cards.set(0, cards.get(1));
        assertThrows(IllegalArgumentException.class, () -> new Deck(cards));
        cards.remove(0);
        assertThrows(IllegalArgumentException.class, () -> new Deck(cards));
    }

    @Test
    public void testPerfectShuffle() {
        assertEquals(List.of(1, 4, 2, 5, 3, 6), ShuffleTheCards.perfectShuffle(List.of(1, 2, 3, 4, 5, 6)));
        assertEquals(6, ShuffleTheCards.timesUntilBack(10));
        assertEquals(8, ShuffleTheCards.timesUntilBack(52));
        assertEquals(52, ShuffleTheCards.timesUntilBack(54));
        assertEquals(6, ShuffleTheCards.timesUntilBack(64));
    }

    @Test
    public void testOrders() {
        assertEquals(6, ShuffleTheCards.orders(3).intValueExact());
        assertEquals(68, ShuffleTheCards.orders(52).toString().length());
    }

    @Test
    public void testNeighbors() {
        Random random = new Random(1);
        assertEquals(51, ShuffleTheCards.neighbors(ShuffleTheCards.NEW_DECK));
        assertEquals(25.5, ShuffleTheCards.averageNeighbors(1, 5000, random), 0.3);
        assertEquals(6.4, ShuffleTheCards.averageNeighbors(3, 5000, random), 0.3);
        assertEquals(1.2, ShuffleTheCards.averageNeighbors(7, 5000, random), 0.1);
        assertEquals(1.0, ShuffleTheCards.averageRandomNeighbors(5000, random), 0.1);
    }

    @Test
    public void testWrongShuffleIsNotFair() {
        assertEquals(Map.of("ABC", 4, "ACB", 5, "BAC", 5, "BCA", 5, "CAB", 4, "CBA", 4), ShuffleTheCards.wrongShuffles());
    }

    @Test
    public void testRounds() {
        Random random = new Random(1);
        assertEquals(1, ShuffleTheCards.rounds(ShuffleTheCards.NEW_DECK));
        assertEquals(52, ShuffleTheCards.rounds(new Deck(ShuffleTheCards.NEW_DECK.cards().reversed())));
        double[] rounds = {1, 2.0, 4.0, 7.9, 14.1, 19.6, 23.0, 24.7};
        for (int times = 0; times < rounds.length; times++) {
            assertEquals(rounds[times], ShuffleTheCards.averageRounds(times, 3000, random), 0.15);
        }
        assertEquals(26.5, ShuffleTheCards.averageRandomRounds(3000, random), 0.15);
    }

    @Test
    public void testOneShuffleAtMostDoublesTheRounds() {
        Random random = new Random(1);
        for (int i = 0; i < 2000; i++) {
            Deck deck = ShuffleTheCards.NEW_DECK;
            for (int times = 1; times <= 6; times++) {
                int before = ShuffleTheCards.rounds(deck);
                deck = ShuffleTheCards.humanShuffle(deck, random);
                assertTrue(ShuffleTheCards.rounds(deck) <= 2 * before);
            }
        }
    }
}
