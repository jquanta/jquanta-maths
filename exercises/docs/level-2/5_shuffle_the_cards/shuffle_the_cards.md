# Shuffle the cards

**You shuffle the cards three times. Are they really mixed? And can you shuffle so well, that they are back in the same order?**

![Two halves of a pack of cards, that fall into each other](cards.svg)

- **Level:** 2, from about 15 years old
- **Maths:** counting orders, and what random means
- **Java:** enums, and a type that can't lose a card
- **You get:** an empty file

This is called a *riffle shuffle*: you cut the cards into two halves, and let them fall into each other.

**Guess first:** how often must you do that, until the order is really random? **2**, **3**, **7**, **20** or **100** times?

## Step 1: cards that can't get lost

Make a type for a card, with an `enum` for the suits and one for the ranks. Then nobody can make the 14 of bananas.

Then make a type `Deck`, with a list of cards. What must always be true for a deck? Let it refuse everything else.

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/ShuffleTheCards.java`.

<details>
<summary>The answer</summary>

There are always 52 cards, and they are all different. A `Set` forgets doubles, so you can use that to check it:

```java
record Deck(List<Card> cards) {

    Deck {
        if (cards.size() != 52 || new HashSet<>(cards).size() != 52) {
            throw new IllegalArgumentException("Not a full deck");
        }
        cards = List.copyOf(cards);
    }
}
```

If you make a mistake in a shuffle below, your program tells you at once.

</details>

## Step 2: the perfect shuffle

A very good magician can cut the cards exactly in half, and then take one card from each half in turn. The first card stays the first, and the last card stays the last.

Let your program do that. How often can it repeat this, until all cards are back in the order of the start?

<details>
<summary>Hint: use numbers first</summary>

You don't need real cards for this. Make a list with the numbers 0 to 51, shuffle it until it `equals` the list of the start, and count.

</details>

<details>
<summary>The answer</summary>

Only **8** times! So a perfect shuffle doesn't mix anything. You can always predict where every card is.

</details>

Now add the two jokers, so you have 54 cards. How often is it now? And with 64 cards? Guess first.

<details>
<summary>The answer</summary>

With 54 cards, it's **52** times instead of 8. But with 64 cards, only 6! More cards doesn't always mean more shuffles.

</details>

## Step 3: how many orders are there?

With 3 cards, there are 3 × 2 × 1 = 6 orders. How many are there with 52 cards? Calculate it with a `long`. Do you trust the answer?

<details>
<summary>Hint: the numbers get too large</summary>

A `long` silently goes wrong here. Use a `BigInteger`: that's as large as you need. You multiply with `a.multiply(b)`.

</details>

<details>
<summary>The answer</summary>

It's a number with 68 digits: 8 followed by 67 others. If you shuffle well, it's almost certain that nobody has *ever* had your order before.

</details>

## Step 4: shuffle like a person

You are not a magician. You cut *almost* in half, and sometimes two or three cards fall from the same hand. These are the rules:

1. Toss a coin 52 times. The number of heads is the number of cards in your left hand.
2. Each time, a card falls from one of your hands. The more cards a hand has, the more likely it is that hand. With 20 cards left and 10 right, it's the left one in 20 out of 30 cases.

Write this as a method, that gets a `Deck` and a `Random`, and gives back a new `Deck`.

<details>
<summary>Hint: which hand?</summary>

If `left` and `right` are the number of cards in your hands, then it's the left one if `random.nextInt(left + right) < left`. That also works if a hand is empty!

</details>

## Step 5: are they mixed?

How can you measure that? Here is one way. In a new deck, every card has a fixed *neighbor* after it: after the 3 of hearts comes the 4 of hearts. Count how many of those pairs are still together.

1. How many are there in a new deck?
2. How many are there on average if you use `Collections.shuffle`, which really mixes them?
3. How many are there after 1, 2, 3... of your own shuffles? Take the average of some thousands of decks.

<details>
<summary>The answer</summary>

1. 51, because the last card has nothing after it.
2. Only 1.
3. After each shuffle, about half of them are left:

| Shuffles | Pairs together |
|---|---|
| 1 | 25.5 |
| 2 | 12.7 |
| 3 | 6.4 |
| 4 | 3.3 |
| 5 | 2.0 |
| 6 | 1.4 |
| 7 | 1.2 |

So after three shuffles, the cards are not mixed at all! You can still see a lot of the old order.

</details>

Mathematicians looked at this in a much stricter way, with the same rules for the shuffle. Their advice is to shuffle **seven** times. Does your table agree?

<details>
<summary>The answer</summary>

It fits well: after seven times, you are close to the 1 of a random deck. But it's not a proof. Your program only looks at neighbors, and there could be another pattern that you don't see. Let's look for one!

</details>

## Step 6: a better detective

After five shuffles, only 2 pairs are together. That looks good. But here is a better detective.

Take the shuffled cards, and look for the *old* order: first the ace of clubs, then the 2 of clubs, the 3 of clubs, and so on. Go through the cards from top to bottom. Is the next one above the card that you just found? Then start again at the top. That's a new *round*.

With six cards in the order 1, 4, 2, 5, 3, 6, you need two rounds. In the first you find 1, 2 and 3, and in the second 4, 5 and 6.

A new deck needs only one round. How many do you need after one shuffle? And after two? Think first. Then write a method `rounds`, and make the same table as in step 5.

<details>
<summary>Hint: think of your two hands</summary>

After one shuffle, the cards of your left hand are still in the old order, with other cards in between. The same is true for your right hand. So you need one round for each hand.

</details>

<details>
<summary>The answer</summary>

| Shuffles | Rounds |
|---|---|
| 0 | 1 |
| 1 | 2.0 |
| 2 | 4.0 |
| 3 | 7.9 |
| 4 | 14.1 |
| 5 | 19.6 |
| 6 | 23.0 |
| 7 | 24.7 |
| 10 | 26.3 |
| Really random | 26.5 |

After five shuffles, this detective still sees a big difference: 19.6 and not 26.5. After seven, there is only a little bit left.

</details>

Each shuffle can at most *double* the number of rounds. So after five shuffles, how many can there be at most? And how many rounds does a deck need that is exactly upside down? What does that tell you?

<details>
<summary>The answer</summary>

At most 2 × 2 × 2 × 2 × 2 = **32** rounds. But upside down, every card needs its own round: **52**! So you can shuffle five times as often as you like, but that order never comes. And neither does any other order with more than 32 rounds.

If the cards are really mixed, *every* order must be possible. So now you have a proof: five shuffles are not enough.

</details>

## Step 7: a mistake that looks right

You can also write your own version of `Collections.shuffle`. This looks like a good idea: go through all cards, and swap each of them with a random card.

Try it with only 3 cards: A, B and C. You choose 3 times out of 3, so there are 3 × 3 × 3 = 27 cases. Don't use random numbers, but go through all of them. How often do you get each order?

<details>
<summary>The answer</summary>

| Order | ABC | ACB | BAC | BCA | CAB | CBA |
|---|---|---|---|---|---|---|
| Times | 4 | 5 | 5 | 5 | 4 | 4 |

It isn't fair! And you could know that without a program: there are 6 orders, and you can't divide 27 by 6.

</details>

Can you repair it, with a very small change?

<details>
<summary>The answer</summary>

Swap each card only with itself, or with a card that comes *after* it. Then there are 3 × 2 × 1 = 6 cases, exactly one for each order. This is called the *Fisher–Yates shuffle*, and `Collections.shuffle` works in the same way.

</details>

## How sure is this?

- **From real sources:** the rules for a person, and the advice to shuffle seven times. Scientists tested the rules with real people, and they fit well.
- **Exact:** the perfect shuffles, the number of orders, and the proof with the 32 rounds.

**Left out:**

- **You:** perhaps you drop the cards in larger groups. Then you need more shuffles.
- **Your game:** it doesn't always matter if there is a bit of the old order left. For many games, four shuffles are enough.

There is no moment when the cards are suddenly mixed. Each shuffle makes the old order harder to see. After seven, you can hardly see it anymore, and that's what "enough" means here.

## Extra challenges

- **Real cards:** shuffle new cards three times, and look for the old order. How many pairs do you find?
- **The other perfect shuffle:** now the first card becomes the second. How often must you do that with 52 cards?

<details>
<summary>Some answers</summary>

- **Real cards:** most people don't shuffle exactly like our rules, so your number will be different.
- **The other perfect shuffle:** 52 times.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The seven times:** [Shuffling](https://en.wikipedia.org/wiki/Shuffling) on Wikipedia.
- **The rules for a person:** [Gilbert–Shannon–Reeds model](https://en.wikipedia.org/wiki/Gilbert%E2%80%93Shannon%E2%80%93Reeds_model) on Wikipedia. In 1992, Dave Bayer and Persi Diaconis [found the exact chance](https://doi.org/10.1214/aoap/1177005705) of every order, after any number of shuffles like these.
- **The perfect shuffle:** [Faro shuffle](https://en.wikipedia.org/wiki/Faro_shuffle) on Wikipedia.
- **The fair one:** [Fisher–Yates shuffle](https://en.wikipedia.org/wiki/Fisher%E2%80%93Yates_shuffle) on Wikipedia.

**Next:** [How many teeth?](../6_how_many_teeth/how_many_teeth.md)
