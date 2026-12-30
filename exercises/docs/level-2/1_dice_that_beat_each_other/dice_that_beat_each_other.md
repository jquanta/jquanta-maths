# Dice that beat each other

**You and a friend each take one of three dice. Who rolls the highest number, wins. Which die do you take?**

![A red die with 2, 2, 4, 4, 9, 9, a blue die with 1, 1, 6, 6, 8, 8 and a green die with 3, 3, 5, 5, 7, 7](dice.svg)

- **Level:** 2, from about 15 years old
- **Maths:** chance, and what "better" means
- **Java:** your own type with a list inside, and sorting
- **You get:** an empty file

These are the numbers on the six sides:

| Die | Sides |
|---|---|
| Red | 2, 2, 4, 4, 9, 9 |
| Blue | 1, 1, 6, 6, 8, 8 |
| Green | 3, 3, 5, 5, 7, 7 |

Add up the sides: it's 30 for each die. So on average, they all roll a 5.

**Guess first:** which one is the best: **red**, **blue**, **green**, or **none** of them? And would you like to choose first, or after your friend?

## Step 1: a die is not a list

Make a type `Die`, with a color and a list of six numbers. Let it refuse a list with another length.

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/DiceThatBeatEachOther.java`.

Then try to cheat. Make a list, put it in a die, and change the list afterwards. Does your die change as well?

<details>
<summary>The answer</summary>

It depends on the list. With an `ArrayList`, the die changes, and it can even get a seventh side! The die and you are looking at the same list. So let your type keep a copy, that nobody can change:

```java
record Die(String color, List<Integer> sides) {

    Die {
        if (sides.size() != 6) {
            throw new IllegalArgumentException("A die has 6 sides");
        }
        // A copy that nobody can change anymore
        sides = List.copyOf(sides);
    }
}
```

</details>

## Step 2: red against blue

Let red and blue roll 100,000 times. How often does red win?

Then calculate it exactly. Every side of red can meet every side of blue. How many cases are that? Write a method `beats`, that gives you a `Probability` from the library.

<details>
<summary>The answer</summary>

Red wins in 20 of the 36 cases. That's 5 out of 9, or **55.6%**. They never roll the same number, so blue wins the other 44.4%.

</details>

## Step 3: so which one is the best?

Now let blue roll against green. Before you calculate the last pair: red beats blue, and blue beats green. So what do you expect for green against red?

<details>
<summary>The answer</summary>

- Red beats blue: 55.6%.
- Blue beats green: 55.6%.
- Green beats **red**: 55.6%!

They go around in a circle, like rock, paper, scissors. There is no best die.

</details>

That feels wrong. If Anna is taller than Ben, and Ben is taller than Chris, then Anna is taller than Chris. That's always true for *taller*. But it's not always true for *wins more often*.

## Step 4: let Java choose

Put the three dice in a list, and let Java sort them from weak to strong. The last one must be the best. Then do the same with the dice in another order. What happens?

<details>
<summary>Hint: how do you sort dice?</summary>

Java wants to know how to compare two of them. That's a `Comparator`:

```java
Comparator<Die> weakToStrong = (a, b) ->
        Double.compare(a.beats(b).value(), b.beats(a).value());
```

Then you sort with `list.sort(weakToStrong)`, and `list.getLast()` is the best. You need a list that can change, so a `new ArrayList<>(...)`.

</details>

<details>
<summary>The answer</summary>

| Your list | The best, says Java |
|---|---|
| red, blue, green | red |
| blue, green, red | blue |
| green, red, blue | green |

Java gives you an answer, without any warning. But it only depends on the order of your list, so it means nothing! Java believes you when you say that your dice can be sorted. That's your own responsibility.

So ask yourself first: *is there really an order?* For a length or an age, there is. For dice like these, there isn't. And for teams in a sport, you can't be sure: A can win from B, B from C, and C from A.

</details>

## Step 5: the trick

Now you know why you should choose *after* your friend. Write a method `answerTo`, that gets the die of your friend, and gives back the one that beats it.

55.6% is not very much. How large is your chance to win *most* of 5 rolls? And of 25, or 101?

<details>
<summary>The answer</summary>

| Rolls | You win most of them, about |
|---|---|
| 1 | 56% |
| 5 | 60% |
| 25 | 71% |
| 101 | 87% |

A small advantage becomes a large one, if you play long enough. That's also how a casino earns its money.

</details>

## Step 6: two dice each

Now you both roll *two* dice of the same color, and add them up. Does the trick still work? Guess first, and then count all cases. How many are there?

<details>
<summary>The answer</summary>

There are 36 × 36 = 1296 cases for each pair. Now you can also roll the same number.

| | Wins | Loses | The same |
|---|---|---|---|
| Red against blue | 45.7% | **54.3%** | 0% |
| Blue against green | **48.1%** | 46.9% | 4.9% |
| Green against red | **48.1%** | 46.9% | 4.9% |

Red against blue has turned around! Blue now beats both others, so the circle is broken, and there is a best color. If you want to do the trick, use one die each.

</details>

## Try it for real

Take three normal dice and some stickers. Let somebody else choose first, and be very polite about it. Play 25 rolls.

## How sure is this?

- **Exact:** all chances in steps 2, 3 and 6. You counted every case, so there is no luck in them.
- **Our choice:** the numbers on the three dice. There are many other sets that go around in a circle.

**Left out:**

- **Real dice:** a die with stickers is never perfect. One side can come up a bit more often.

And a chance is not a promise. If you have the better die and roll 25 times, you still lose in 29% of the games. To win *most* rolls with a chance of 95%, you need 219 of them. So don't be sad if the trick fails the first time.

## Extra challenges

- **Four dice:** Bradley Efron made four dice: A has 4, 4, 4, 4, 0, 0, B has only threes, C has 6, 6, 2, 2, 2, 2, and D has 5, 5, 5, 1, 1, 1. Who beats whom, and how often?
- **Your own dice:** find three dice that beat each other in a circle, with only the numbers 1 to 6. Let your program search.

<details>
<summary>Some answers</summary>

- **Four dice:** A beats B, B beats C, C beats D, and D beats A. Each of them wins 2 out of 3 times!
- **Your own dice:** there are many. For example A with 1, 4, 4, 4, 4, 4, B with 3, 3, 3, 3, 3, 6 and C with 2, 2, 2, 5, 5, 5. A beats B, B beats C, and C beats A.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Dice like these, and the four of Efron:** [Intransitive dice](https://en.wikipedia.org/wiki/Intransitive_dice) on Wikipedia.

**Next:** [The game that stopped](../2_the_game_that_stopped/the_game_that_stopped.md)
