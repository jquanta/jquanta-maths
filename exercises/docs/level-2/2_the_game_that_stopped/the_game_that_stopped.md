# The game that stopped

**You toss a coin with a friend. Heads is a point for you, tails for your friend. The first with 3 points gets 64 coins. It's 2–1 for you, and then dinner is ready. How do you share the coins?**

![A score of 2 to 1, and 64 coins with a question mark](game.svg)

- **Level:** 2, from about 15 years old
- **Maths:** what is a game worth?
- **Java:** methods that call themselves, and a program with a memory
- **You get:** an empty file

This question is more than 500 years old. Smart people gave very different answers. Christiaan Huygens wrote a book about questions like this one.

**Guess first:** how many of the 64 coins are fair for you: **32**, **43**, **48** or **all 64**?

## Step 1: how was it solved before?

In 1494, Luca Pacioli wrote: share the coins in the same way as the points. At 2–1, you get 2 out of 3 parts.

Now suppose that you play until 100 points, and you stop at 1–0. What does each of you get then? Is that fair?

<details>
<summary>The answer</summary>

At 2–1, you would get almost 43 of the 64 coins. But at 1–0, you would get *everything*, and your friend nothing, after a single toss! Niccolò Tartaglia noticed this in the 16th century. He wasn't sure if there is a fair answer at all.

</details>

## Step 2: what still has to happen

Around 1654, Blaise Pascal and Pierre de Fermat wrote letters to each other about this. They found a better idea: it doesn't matter what happened *before*. It only matters what can happen *from now on*.

So your type shouldn't keep the points that you have. Which two numbers do you need instead?

<details>
<summary>The answer</summary>

How many points both of you still *need*. At 2–1, you need 1 and your friend needs 2. It doesn't matter if you play until 3 or until 100.

```java
record Game(int youNeed, int theyNeed) {
}
```

</details>

Which games are impossible? Let your type refuse them. And add methods for the next point: each of them gives back a new `Game`.

Then let your program play on 100,000 times, with a random coin. How often do you win from 2–1?

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/TheGameThatStopped.java`.

<details>
<summary>The answer</summary>

Neither of you can need less than 0 points, and you can't both need 0.

```java
record Game(int youNeed, int theyNeed) {

    Game {
        if (youNeed < 0 || theyNeed < 0 || youNeed + theyNeed == 0) {
            throw new IllegalArgumentException("This can't happen");
        }
    }

    boolean youWon() {
        return youNeed == 0;
    }

    Game yourPoint() {
        return new Game(youNeed - 1, theyNeed);
    }
}
```

`theyWon` and `theirPoint` work in the same way.

You win about **75%** of the games. So it's fair if you get 75% of the coins.

</details>

## Step 3: one toss ahead

A simulation gives you *about* 75%. What is it exactly? Think only about the *next* toss:

- If it's heads, you win. How many coins do you get then?
- If it's tails, it's 2–2. How many coins are yours then?
- Both are equally likely. So how much is the game worth now?

<details>
<summary>The answer</summary>

64 coins, or 32, because at 2–2 you both have the same chance. Exactly in between is **48** coins. That's 3/4 of 64.

</details>

## Step 4: let the program think

The same idea works for every game. Your share is exactly in between what you get if you win the next point, and what you get if you lose it. So a method can ask *itself* how much those two games are worth!

Write a method `yourShare`, that gets a `Game` and gives back a `Fraction` from the library. You made one yourself in [A computer that can't add](../../level-1/3_a_computer_that_cant_add/a_computer_that_cant_add.md). Use it for every score with at most 2 points.

<details>
<summary>Hint: where does it stop?</summary>

A method that calls itself must stop somewhere. Here it stops when somebody has won. Then your share is `Fraction.ONE` or `Fraction.ZERO`.

</details>

<details>
<summary>The answer</summary>

```java
static Fraction yourShare(Game game) {
    if (game.youWon()) {
        return Fraction.ONE;
    }
    if (game.theyWon()) {
        return Fraction.ZERO;
    }
    Fraction win = yourShare(game.yourPoint());
    Fraction lose = yourShare(game.theirPoint());
    return win.plus(lose).times(HALF);
}
```

| Score | Your share | Coins |
|---|---|---|
| 0–0 | 1/2 | 32 |
| 1–0 | 11/16 | 44 |
| 2–0 | 7/8 | 56 |
| 2–1 | 3/4 | 48 |

`HALF` is `new Fraction(1, 2)`. A method that calls itself is called *recursive*.

</details>

Do you see why we took 64 coins?

<details>
<summary>The answer</summary>

You can divide 64 by 2 again and again: 32, 16, 8, 4, 2, 1. So every share is a whole number of coins. With 10 coins, you would have to cut some of them.

</details>

## Step 5: a longer game

How much is 0–0 worth if you play until 5 points? Until 10? Until 14? You know the answer already: 1/2. But look at the *time* that your program needs. Measure it, with `System.nanoTime()` before and after.

Then guess: how long would 20 points take? And 30? Don't try that last one!

<details>
<summary>The answer</summary>

On our computer, 14 points took 0.6 seconds. Each extra point takes almost 4 times as long. So 20 points would take about half an hour, and 30 points **tens of years**!

</details>

Why does it take so long? There are only 30 × 30 = 900 different games!

<details>
<summary>The answer</summary>

Your program calculates the same games again and again. You can reach 2–2 by winning, winning, losing, losing. Or by losing, winning, winning, losing. Every time, it forgets that it has been there before.

</details>

So give it a memory: a `Map` with all games that it knows already. How long does it take now?

<details>
<summary>Hint: a record is a good key</summary>

```java
private static final Map<Game, Fraction> KNOWN = new HashMap<>();
```

Two records with the same numbers are equal, so the map finds them back. Look in the map first, with `containsKey`. If the game isn't there, calculate it, and `put` it in the map.

</details>

<details>
<summary>The answer</summary>

Only an instant. It calculates 900 games instead of hundreds of millions of billions. A faster computer doesn't help much here, but a better idea does. Programmers call this *memoization*.

</details>

And if you play until 40 points?

<details>
<summary>The answer</summary>

Your program stops, with *long overflow*. The exact fractions no longer fit in a `long`. From 33 points on, `Fraction` refuses to go on, instead of giving you a wrong answer.

</details>

## Step 6: was Pacioli wrong?

You are 1–0 ahead. How large is your share if you play until 3 points? Until 10? Until 30? Compare that with step 1.

<details>
<summary>The answer</summary>

- **Until 3:** 69%.
- **Until 10:** 59%.
- **Until 30:** 55%.

The longer the game, the less that first point is worth. With Pacioli, you would always get 100%.

</details>

In 1657, Huygens used this idea as the start of his book: a game is worth as much as the *fair share* of what you can still get. Today we call that the *expected value*. Insurance companies use it every day, to decide how much you must pay.

## How sure is this?

- **From real sources:** Pacioli, Tartaglia, Pascal, Fermat and Huygens.
- **Our choice:** the 64 coins, a game until 3 points, and the dinner.

**Left out:**

- **Somebody plays better.** With a coin, you both have the same chance for every point. In a game like tennis, that's different. At 2–1, your share is 75% if you are equally good. But if you win only 45% of the points it's 70%, and if you win 60% of them it's 84%.

The 48 coins are exact, *if* you agree that only the future counts. That's a choice, and maths can't make it for you. You could also give the coins back, 32 each, because nobody won. But everybody should agree on it before the game starts!

## Extra challenges

- **An unfair coin:** it gives heads only 1 out of 3 times. How large is your share at 2–1 now?
- **Three players:** they throw a die. 1 or 2 is a point for you, 3 or 4 for Anna, 5 or 6 for Ben. You play until 3 points. You have 2, and Anna and Ben both have 1. How do you share?

<details>
<summary>The answers</summary>

- **An unfair coin:** 5/9. You can win at once, with a chance of 1/3. Or it becomes 2–2 first, and then you win: 2/3 × 1/3 = 2/9.
- **Three players:** you get 17/27, and Anna and Ben each get 5/27.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The history:** [Problem of points](https://en.wikipedia.org/wiki/Problem_of_points) on Wikipedia.
- **The book:** [Christiaan Huygens](https://en.wikipedia.org/wiki/Christiaan_Huygens) on Wikipedia.

**Next:** [Is the test right?](../3_is_the_test_right/is_the_test_right.md)
