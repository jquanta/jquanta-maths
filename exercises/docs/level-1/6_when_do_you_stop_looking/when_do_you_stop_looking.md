# When do you stop looking?

**You look at twenty rooms, one after the other. After every room, you must say yes or no, and you can't go back. How do you get the best one?**

![A row of doors. Behind the first ones are rooms with a cross, and the others are still closed, with a question mark. A person stands in front of the next door](doors.svg)

- **Level:** 1, from about 13 years old
- **Maths:** chance, and a rule that tells you when to stop
- **Java:** your own type, a list, a loop in a loop
- **You get:** an empty file, and many hints

You want to rent a room in a city where everybody is looking for one. You can visit twenty. But if you don't say yes at once, somebody else takes it. And if you do say yes, you never see the others.

If you say yes too early, a better room probably comes later. If you wait too long, the best one is gone. And you only want the very best!

**Guess first:** how large is your chance to get the best room, if you are smart about it? About **5%**, **15%**, **40%** or **80%**?

## Step 1: a room that keeps a secret

Afterwards, somebody could put all twenty rooms in order: the best one has place 1, and the worst one place 20. But while you are looking, you don't know those places. You only know if this room is better than another one that you saw.

Make a type for that:

```java
record Room(int place) {

    boolean isBetterThan(Room other) {
        return place < other.place;
    }
}
```

Why is this method useful? You could also compare the numbers yourself.

<details>
<summary>The answer</summary>

There are two reasons:

- Place 1 is better than place 2, so the *smaller* number is better. That's easy to turn around by mistake. Now you have to think about it only once.
- It keeps you honest. If your program looks at `place` while it is choosing, it cheats, because in real life nobody tells you that. So only use `isBetterThan`, until you have said yes.

</details>

Now make a list with twenty rooms in a random order. Work in `exercises/src/main/java/jquanta/maths/exercises/level1/WhenDoYouStopLooking.java`.

<details>
<summary>Hint</summary>

Add them to a list from 1 to 20, and then shuffle it:

```java
static List<Room> randomRow(int rooms, Random random) {
    List<Room> row = new ArrayList<>();
    for (int place = 1; place <= rooms; place++) {
        row.add(new Room(place));
    }
    Collections.shuffle(row, random);
    return row;
}
```

At the top, you need `import java.util.*;`.

</details>

## Step 2: first only look

This is your plan. You *only look* at the first few rooms, and always say no. So you find out what is normal here. After that, you say yes to the first room that is better than everything you saw.

If no better room comes, you have to take the last one, because you need somewhere to sleep.

Write a method `choose(List<Room> row, int skip)`. It gives back the room that you get, if you only look at the first `skip` rooms.

<details>
<summary>Hint</summary>

Remember the best room so far. In the beginning, there is none, so it's `null`.

```java
static Room choose(List<Room> row, int skip) {
    Room best = null;
    for (int i = 0; i < row.size(); i++) {
        Room room = row.get(i);
        if (best == null || room.isBetterThan(best)) {
            best = room;
            if (i >= skip) {
                return room;
            }
        }
    }
    return row.getLast();
}
```

Lists start at 0. So if you skip 7 rooms, those are the numbers 0 to 6.

</details>

## Step 3: a hundred thousand rows

Try it 100,000 times, each time with a new row. How often do you get the room with place 1? Write a method `simulate`, that gives back a `Probability`. You get that type from the library: `Probability.of(best, tries)`, with the import `jquanta.common.Probability`.

Begin with `skip` 0. Then you take the first room that you see. After that, try 10.

<details>
<summary>The answer</summary>

- **0:** about 5%. That's 1 out of 20, so it's only luck.
- **10:** about 36%. You throw away half of all rooms, and it makes your chance seven times as large!

</details>

## Step 4: the best number

How many rooms should you only look at? Try all numbers from 0 to 19, and draw a [chart](../../charts_and_drawings.md).

<details>
<summary>The answer</summary>

![A line that goes up steeply from 5% at 0 rooms to 38% at 7 rooms, and then slowly down to 5% at 19 rooms](chances.png)

**7 rooms**, and then you get the best one in **38%** of all tries. With 6 or 8, it's almost the same. So don't worry if you are one off. But if you look at only 1 room, or at 15, your chance is much smaller.

</details>

## Step 5: a hundred rooms

Now there are 100 rooms. Guess first: is it harder to find the best one? And how many do you only look at now?

Do it for 5, 10, 20, 50 and 100 rooms.

<details>
<summary>The answer</summary>

| Rooms | Only look at | Chance to get the best one |
|---|---|---|
| 5 | 2 | 43.3% |
| 10 | 3 | 39.9% |
| 20 | 7 | 38.4% |
| 50 | 18 | 37.4% |
| 100 | 37 | 37.1% |

It's hardly harder! The chance doesn't go to zero, but stops at about **37%**. And the number of rooms that you only look at is also about 37% of all rooms. Even with 1000 rooms, you find the best one more than once in three times.

</details>

Did you find other numbers for 50 and 100 rooms? Then your simulation has a problem: 36, 37 and 38 rooms are almost equally good, and luck decides which one wins. You can also calculate the exact chance. Do you see how?

<details>
<summary>Hint: suppose that the best room is number 12</summary>

You look at 20 rooms, and skip 7. If the best room is number 12, you only get it if you didn't say yes *before* number 12. When does that go well?

It goes well if the best one of the first 11 is one of the 7 that you skipped. Then nothing in between is better. That chance is 7 out of 11.

The best room is equally likely to be number 1, 2, 3 and so on. So take the mean of all those chances. For the rooms that you skipped, it's 0.

</details>

<details>
<summary>The answer</summary>

```java
static Probability exact(int rooms, int skip) {
    if (skip == 0) {
        return Probability.of(1, rooms);
    }
    double sum = 0;
    for (int n = skip + 1; n <= rooms; n++) {
        sum += (double) skip / (n - 1);
    }
    return new Probability(sum / rooms);
}
```

If there are more and more rooms, both numbers go to 1 ÷ *e*. The number *e* is about 2.718, and you find it in many places in maths. 1 divided by *e* is 36.8%.

</details>

## Step 6: is that what you want?

You get the best room in 38% of the tries. But what happens in all other tries?

Calculate the *average place* of the room that you get, for each number of rooms that you skip. Which number is the best now?

<details>
<summary>The answer</summary>

| Only look at | The best room | Average place |
|---|---|---|
| 0 | 5% | 10.5 |
| 1 | 18% | 5.8 |
| 3 | 31% | 4.2 |
| 4 | 34% | 4.2 |
| 7 | 38% | 5.0 |
| 10 | 36% | 6.2 |

Now **3 or 4** is the best! If you skip 7 rooms, the best one is often among those. In 35% of all tries, to be exact: 7 out of 20. Then no better one ever comes, and you have to take the last room, whatever it looks like.

So the famous 37% is only right if nothing but the very best is good enough. If you are happy with a *good* room, you should stop earlier. Maths gives you the answer, but you have to choose the question.

</details>

## In real life

- **Too soon:** scientists have let people play this game many times. They often stopped too early. But if they were happy with a good one, maybe that wasn't so silly!
- **Kepler:** the astronomer Johannes Kepler looked for a wife from 1611 to 1613, and thought about eleven women before he chose.
- **Another name:** in books, you find it as the *secretary problem*. Then somebody looks for the best person for a job. The first name was the *fiancée problem*.

## How sure is this?

- **From real sources:** the puzzle, Kepler, and the people who stop too soon.
- **Our choice:** the twenty rooms, and that you must take the last one if you said no to all others.

The chances are exact, but the puzzle is stricter than life.

**Left out:**

- **You don't know how many rooms there are.** Does that matter? Suppose that you skip 7, but there are only 10 rooms. Then your chance is 27%, and it could be 40%. With 40 rooms it's 32%, and it could be 38%. So a wrong guess costs you something, but your plan still works.
- **You know something already:** what a room costs, and what is normal in your city. Then you don't need to skip so many.
- **The order isn't always random.** Perhaps the best rooms are gone first.

## Extra challenges

- **Two rooms:** what is your chance if there are only two? Does it matter what you do?
- **One of the best three:** you are happy with place 1, 2 or 3. How many of the 20 rooms do you only look at now?
- **You may go back:** no better room came, so you go back to the best one that you saw. With a chance of 50%, it's still free. How many rooms do you only look at now?

<details>
<summary>Some answers</summary>

- **Two rooms:** always 50%. The first room tells you nothing about the second one.
- **One of the best three:** 5 rooms, and then it works in 65% of all tries.
- **You may go back:** 12 rooms, and then you get the best one in 62% of all tries. It's not so bad anymore if the best one is among the first rooms, so you can look around for longer.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The puzzle, its history, and people who stop too soon:** [Secretary problem](https://en.wikipedia.org/wiki/Secretary_problem) on Wikipedia. It became famous in 1960, when Martin Gardner wrote about it in Scientific American.

**Next:** [Dice that beat each other](../../level-2/1_dice_that_beat_each_other/dice_that_beat_each_other.md), the first exercise of level 2.
