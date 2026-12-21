# The same birthday

**How many people do you need in a room, until two of them probably have the same birthday?**

![A room with 23 people. Two of them wear a party hat](birthday.svg)

- **Level:** 1, from about 13 years old
- **Maths:** chance, and counting pairs
- **Java:** a type for birthdays, a `Set`, and a probability from the library
- **You get:** a program with empty methods

There are 365 days in a year. So how many people would it take? Guess first, and write it down: 23, 50, 100 or 183?

## Step 1: a birthday is not a number

You could number the days from 1 to 365. But who knows when day 217 is? Java has a type for this already: `MonthDay`. It's a day without a year, just like your birthday.

Try these four, and print them. What happens? Guess first!

```java
MonthDay.of(4, 5)
MonthDay.of(2, 30)
MonthDay.of(31, 12)
MonthDay.of(Month.APRIL, 5)
```

Work in `exercises/src/main/java/jquanta/maths/exercises/level1/TheSameBirthday.java`. For `Month`, you need `import java.time.Month;` at the top.

<details>
<summary>The answer</summary>

- The first one works, and Java prints it as `--04-05`. But is that the 4th of May, or the 5th of April? In some countries, people write the month first. Java does that as well, so it's the 5th of April.
- 30 February doesn't exist, so your program stops: *value 30 is not valid for month FEBRUARY*.
- Month 31 doesn't exist either.
- The last one is the best. Nobody can misunderstand it. And if you swap the day and the month, Java doesn't even start.

So before you make your own type, look if somebody else has made it already.

</details>

## Step 2: a random birthday

Finish the method `randomBirthday`. Let every day be equally likely, and forget about 29 February.

<details>
<summary>Hint</summary>

`LocalDate.ofYearDay(2027, 217)` gives you day 217 of the year 2027, and `MonthDay.from(...)` throws away the year. So you only need a random number from 1 to 365.

```java
static MonthDay randomBirthday(Random random) {
    int day = 1 + random.nextInt(DAYS);
    return MonthDay.from(LocalDate.ofYearDay(2027, day));
}
```

It needs `import java.time.LocalDate;`.

</details>

## Step 3: one group

Finish `hasSameBirthday`. It makes a group of people with random birthdays, and tells you if two of them have the same one.

<details>
<summary>Hint: a collection without doubles</summary>

A `Set` never keeps the same thing twice. If you add something that is in it already, `add` gives you `false`. So this is all you need to check the next person:

```java
if (!birthdays.add(randomBirthday(random))) {
    return true;
}
```

You make an empty one with `Set<MonthDay> birthdays = new HashSet<>();`. It needs `import java.util.HashSet;` and `import java.util.Set;`.

</details>

## Step 4: 100,000 groups

Finish `simulate`. It makes many groups, and gives back a `Probability`.

In [Three doors](../1_three_doors/three_doors.md), you made that type yourself. From now on, you can use the one in the library. It works in the same way, with `Probability.of(...)`, and it can do a bit more.

Try 10, 20, 23, 30 and 50 people.

<details>
<summary>The answer</summary>

| People | Chance, about |
|---|---|
| 10 | 12% |
| 20 | 41% |
| **23** | **51%** |
| 30 | 71% |
| 50 | 97% |

With only **23 people**, the chance is more than a half already! So in about half of all school classes of that size, two people have the same birthday.

</details>

## Step 5: why so few?

In a group of 23 people, how many different *pairs* can you make?

<details>
<summary>The answer</summary>

Each of the 23 can make a pair with 22 others. But then you count every pair twice, so it's 23 × 22 ÷ 2 = **253** pairs. Each of them could have the same birthday. That's a lot of chances!

</details>

Now calculate the exact chance. It's easier to start with the *opposite*: that all birthdays are different. Let the people come into the room one by one:

- The first one can have any birthday: 365 out of 365 days are fine.
- The second one must have another birthday: 364 out of 365.
- The third one: 363 out of 365, if the first two are different.
- And so on.

*All* of this must happen. For that, the library has `and`. Finish the method `exact`.

<details>
<summary>Hint</summary>

Start with `new Probability(1)`, because in an empty room nothing can go wrong.

```java
allDifferent = allDifferent.and(Probability.of(DAYS - i, DAYS));
```

At the end, you want the opposite. That's `not()`, just like with the doors.

</details>

<details>
<summary>The answer</summary>

For 23 people, it's 50.7%. For 22 people it's 47.6%, so 23 is the first time that it's more than a half. Your simulation was right.

</details>

## Step 6: but not *your* birthday

You are in a room with 23 others. What is the chance that one of them has the same birthday as *you*? And how many others do you need for a chance of more than a half? Guess first!

<details>
<summary>Hint</summary>

Each of the others has a chance of 1 out of 365. The library has a method for this: `atLeastOnce(tries)`.

</details>

<details>
<summary>The answer</summary>

Only **6%**. And you need **253** others!

Did you guess 183, which is half of 365? That's not enough, because many of these others share a birthday with each other. And did you recognize 253? That was also the number of pairs in a group of 23.

That's why it surprises so many people. They think of their own birthday, but the question is about *any* two people.

</details>

Now remove the `//` in `main`, and look at both chances in one chart.

<details>
<summary>What the chart should look like</summary>

![One line goes up steeply, to 50% at 23 people and almost 100% at 60. The other line goes up slowly, to 20% at 80 people](birthday_chart.png)

</details>

## Try it for real

- **Your class:** ask everybody. If you have 30 people, the chance is 71%.
- **Football:** in a match there are 22 players and a referee. That's exactly 23! Look up the birthdays for some matches. You should find a pair in about half of them.

## How sure is this?

In real life, some days have more birthdays than others. Does that make the chance smaller? No, it makes it a little bit *larger*. If many birthdays are in the same weeks, it's easier to find two that are the same. Twins help as well. And we left out 29 February, which hardly matters.

## Extra challenges

- **367 people:** try that with your method `exact`. Your program stops. Why? And what is the right answer?
- **The same month:** how many people do you need, until two of them probably have their birthday in the same *month*?
- **The same code:** a phone has a code of 4 digits, so there are 10,000 of them. If everybody chose one at random, how many people do you need, until two of them probably have the same code?

<details>
<summary>The answers</summary>

- **367 people:** for the last person, there is less than zero room left: −1 out of 365. The type `Probability` refuses that, and it's right. With 366 people, all 365 days are full, so it's 100% sure. With more people as well.
- **The same month:** 5 people, with a chance of 62%.
- **The same code:** about 120 people. In real life, you need fewer, because many people choose 1234.

</details>

## Where this comes from

- **The question, the 253 pairs, and days that are not equally likely:** the [Birthday problem](https://en.wikipedia.org/wiki/Birthday_problem) on Wikipedia.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

**Next:** [A computer that can't add](../3_a_computer_that_cant_add/a_computer_that_cant_add.md)
