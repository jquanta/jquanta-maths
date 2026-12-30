# Three doors

**Behind one of three doors is a car. You choose a door, and then the host of the show opens another one: a goat! You may still switch to the last door. Should you?**

![Three closed doors. You chose the left one. The host opened the middle one, with a goat behind it. The right one has a question mark](three_doors.svg)

- **Level:** 1, from about 13 years old
- **Maths:** chance
- **Java:** your own types, with `enum` and `record`
- **You get:** an empty file

These are the rules of the show:

1. The car is behind one of the doors, and every door is equally likely. Behind the other two is a goat.
2. You choose a door. It stays closed.
3. The host knows where the car is. He *always* opens another door, and *always* one with a goat.
4. You may stay with your door, or switch to the other closed one. Then you get what is behind it.

**Guess first:** is it better to **stay**, better to **switch**, or does it make **no difference**? Write it down.

**Try it for real:** take three cups and a sweet. Somebody else is the host. Play 10 times and always stay. Then play 10 times and always switch.

## Step 1: a door is not a number

You could number the doors 1, 2 and 3. But then Java also accepts door 7. And it lets you mix up a door with the number of games that you played, because both are just an `int`.

So make your own type, that can only be one of three doors:

```java
enum Door { LEFT, MIDDLE, RIGHT }
```

Now door 7 doesn't exist. If you make a mistake, Java tells you before your program even starts.

Write a method `randomDoor`, that gives you one of the three. Work in `exercises/src/main/java/jquanta/maths/exercises/level1/ThreeDoors.java`. Call it a few times, and print the doors.

<details>
<summary>Hint</summary>

`Door.values()` gives you all doors, and `random.nextInt(3)` gives 0, 1 or 2.

```java
static Door randomDoor(Random random) {
    return Door.values()[random.nextInt(3)];
}
```

In `main`, make one `Random` with `Random random = new Random();` and give it to your methods. It needs `import java.util.Random;` at the top of your file.

</details>

## Step 2: the host

Write a method `hostOpens`. It gets the door with the car and the door that you chose. It gives back the door that the host opens.

Look at the rules again. Which doors can he never open?

<details>
<summary>Hint</summary>

Take a random door. *While* it's your door, or the door with the car, take another one.

</details>

<details>
<summary>The answer</summary>

```java
static Door hostOpens(Door car, Door choice, Random random) {
    Door door = randomDoor(random);
    while (door == choice || door == car) {
        door = randomDoor(random);
    }
    return door;
}
```

</details>

## Step 3: stay or switch

There are two ways to play. That's another type:

```java
enum Strategy { STAY, SWITCH }
```

Write a method `wins`, that gets a strategy and the three doors: the car, your choice, and the opened one. It tells you if you win the car.

<details>
<summary>Hint: which door do you switch to?</summary>

To the only one that is not your choice, and not opened. Look at all doors, until you find it:

```java
static Door otherDoor(Door choice, Door opened) {
    for (Door door : Door.values()) {
        if (door != choice && door != opened) {
            return door;
        }
    }
    throw new IllegalStateException("There is always another door");
}
```

</details>

## Step 4: a chance that can't be wrong

A chance is also called a *probability*. It's a number from 0 (it never happens) to 1 (it always happens). So 0.5 is half of the time. A probability of 1.2 makes no sense.

A `double` doesn't know that. Your own type does:

```java
record Probability(double value) {

    Probability {
        if (!(value >= 0 && value <= 1)) {
            throw new IllegalArgumentException(
                    "Not between 0 and 1: " + value);
        }
    }
}
```

The part between the inner `{` and `}` runs each time that somebody makes a `Probability`. So a wrong one can't exist, anywhere in your program.

Add a method `of` to your record, that makes a probability out of the number of wins and the number of games. Try it with 1 win in 4 games. Then change the order, as if you made a mistake: 4 wins in 1 game.

<details>
<summary>Is your probability always 0?</summary>

`1 / 4` is 0 in Java! If you divide two whole numbers, Java throws away everything behind the decimal point. Change one of them into a `double` first:

```java
static Probability of(int wins, int games) {
    return new Probability((double) wins / games);
}
```

You have to solve this only once. After that, everybody who uses `Probability.of` does it right.

</details>

<details>
<summary>The answer</summary>

`Probability.of(1, 4)` is 0.25. And `Probability.of(4, 1)` stops your program, with your own message: *Not between 0 and 1: 4.0*. With a `double`, you would just have a strange number, and perhaps you would never notice.

</details>

## Step 5: play 100,000 times

Write a method `play`, that plays many games with one strategy, and gives back a `Probability`. Try 10, 100, 1000, 10,000 and 100,000 games for both strategies. Run your program a few times.

What do you notice? And was your guess right?

<details>
<summary>Hint: print it as a percentage</summary>

Java prints `Probability[value=0.4]`. You can choose yourself how your type looks. Add this to your record:

```java
@Override
public String toString() {
    return String.format("%.1f%%", 100 * value);
}
```

</details>

<details>
<summary>What it could look like</summary>

| Games | Stay | Switch |
|---|---|---|
| 10 | 40.0% | 70.0% |
| 100 | 36.0% | 73.0% |
| 1000 | 33.5% | 68.8% |
| 10,000 | 33.0% | 66.7% |
| 100,000 | 33.3% | 66.6% |

Your numbers will be a bit different, because it's random.

</details>

<details>
<summary>The answer</summary>

**Switch!** You win about 2 out of 3 times. If you stay, it's only about 1 out of 3.

With 10 games, almost anything can happen. The more you play, the closer you get to the real probability. So your ten games with the cups were not enough to be sure.

Was your guess wrong? Then you're in good company. In 1990, Marilyn vos Savant gave the right answer in an American magazine. She got about 10,000 letters, most of them to say that she was wrong. Nearly 1000 came from people with a doctor's degree.

</details>

## Step 6: but why?

A simulation tells you *that* it's true, but not *why*.

There are 3 places for the car, and you can choose 3 doors. So there are only 9 different cases, and all are equally likely. You don't need `Random` to choose them: let two loops go through all of them. How many do you win if you stay? And if you switch?

<details>
<summary>The answer</summary>

Stay: 3 of the 9. Switch: 6 of the 9. So the probability of winning is exactly 1/3 or 2/3.

</details>

Now explain it without a computer. When do you *lose*, if you switch?

<details>
<summary>The answer</summary>

Only if your first choice was the car. And that happens 1 out of 3 times. In all other cases, the host has no choice: he must open the only other door with a goat. So he shows you where the car is!

Switching wins exactly when staying loses. One is the *opposite* of the other. You can add that to your type:

```java
/** The chance that it does not happen. */
Probability not() {
    return new Probability(1 - value);
}
```

Do you still not believe it? Think of a million doors. You choose one, and the host opens 999,998 doors with goats. Do you stay with your door, or do you take the only one that he left closed?

</details>

## Step 7: a host who forgot

One evening, the host forgot where the car is. He just opens one of the two other doors. If he finds the car, the game is over, and it doesn't count. But tonight, he is lucky: you see a goat.

You see exactly the same as before: your door, a goat, and another closed door. Is it still better to switch? Guess first, and then change your program.

<details>
<summary>Hint: games that don't count</summary>

Count the games in which he opens a door with a goat. Divide your wins by *that* number, not by all games.

</details>

<details>
<summary>The answer</summary>

Now it makes **no difference**: both are about 50%.

This host doesn't know anything, so he can't tell you anything. Count 6 games. In 2 of them, you chose the car, so staying wins. In the other 4, you chose a goat, so switching would win. But in half of those, he opens the door with the car, and these games don't count. So 2 games are left for staying, and 2 for switching.

So a probability is not only about what you see. It's also about *how you got to see it*. That's why the rules at the top of this page are so precise.

</details>

## How sure is this?

- **From real sources:** the question, the story of the 10,000 letters, and what happened in the real show.
- **Our choice:** the four rules at the top of this page. They are the usual rules of this puzzle.

**Left out:**

- **The real show.** Monty Hall was the host, and he said that he didn't have to follow these rules. Sometimes he opened your own door at once, or he offered you money to stop. Then nobody can calculate your chance, unless you know how the host thinks.

With our rules, 1/3 and 2/3 are exact. A simulation is only close: after 100,000 games, you are usually less than 0.3 percentage points away.

## Extra challenges

- **A hundred doors.** The host opens 98 of them. Can you still use an `enum` for `Door`? Which type would you make now, and which doors must it refuse?
- **A coin decides.** You throw a coin to stay or to switch. How often do you win? Try to find it without your program first.
- **A mean host.** He doesn't want to lose the car. So he only opens a door if you chose the car. If you chose a goat, the game is over at once. Tonight he opens a door for you, and you see a goat. Do you switch?
- **A lazy host.** He knows where the car is. If he can choose between two goats, he always opens the door that is most to the left. Do you still win 2 out of 3 times by switching? And what do you know if he does *not* open the most left one that he could?

<details>
<summary>The answers</summary>

- **A hundred doors:** an `enum` with a hundred names is no fun. A `record Door(int number)` is better, if it refuses numbers below 1 and above 100. Switching wins 99 out of 100 times.
- **A coin decides:** 1 out of 2 times. Half of the time you have a chance of 1/3, and half of the time 2/3.
- **A mean host:** never! He only lets you switch if you have the car already. Then switching wins 0 out of 100 times.
- **A lazy host:** yes, over all games it's still 2 out of 3. But if he skips a door, the car must be behind it. So sometimes you are completely sure!

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The question:** Steve Selvin wrote about it in 1975. It's called the [Monty Hall problem](https://en.wikipedia.org/wiki/Monty_Hall_problem), after the host of an American show. The story of the 10,000 letters, the million doors and what Monty Hall said about his show are there as well.
- **An old book about chance:** [Christiaan Huygens](https://en.wikipedia.org/wiki/Christiaan_Huygens) from The Hague wrote a small book about games of chance, which was published in 1657. Around the same time, he also invented the [pendulum clock](https://en.wikipedia.org/wiki/Pendulum_clock).

The library, JQuanta Common, has a `Probability` as well: `jquanta.common.Probability`. Compare it with yours. In the next exercises, you can use it.

**Next:** [The same birthday](../2_the_same_birthday/the_same_birthday.md)
