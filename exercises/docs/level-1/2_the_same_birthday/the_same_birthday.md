# The same birthday

**How many people do you need in a room, until two of them probably have the same birthday?**

![A room full of people. Two of them wear a party hat](birthday.svg)

- **Level:** 1, from about 13 years old
- **Maths:** chance, and counting pairs
- **Java:** a type for birthdays, a `Set`, and a probability from the library
- **You get:** a program with empty methods, and the birthdays of 62 million babies

There are 365 days in a year. So how many people would it take?

**Guess first:** **23**, **50**, **100** or **183** people? Write it down.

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

## Step 7: real birthdays

Until now, every day was equally likely. Is that true? In [`Births.UNITED_STATES`](https://github.com/jquanta/jquanta-maths/blob/master/exercises/src/main/resources/data/united-states/social-security-administration/births_per_day.csv), you find how many babies were born in the United States on every day of the year. It's for 15 years together: 62 million babies!

Guess first: on which days are only a few babies born? Then remove the `//` in front of `drawBirths().show()`, and look for the deepest points. Which days are they?

<details>
<summary>Hint: which day is number 100?</summary>

`LocalDate.ofYearDay(2027, 100)` tells you.

</details>

<details>
<summary>The answer</summary>

![A line that is around 11,000 babies per day for most of the year, and a bit higher in summer and September. It falls to 6400 on day 359, to 7700 on day 1 and to 8800 on day 185](births.png)

- **Day 359** is Christmas, with only 6400 babies. On a normal day, there are 11,350.
- **Day 1** is New Year's Day.
- **Day 185** is 4 July, the national holiday of the United States.

A baby doesn't know that it's Christmas. But some births are [planned](https://en.wikipedia.org/wiki/Caesarean_section): then a doctor takes the baby out on a day that people choose. And not many people choose a holiday.

The busiest day is number 255: 12 September. Count back nine months. When did it start?

Do you like puzzles? Then also find out what happens on day 45 and on day 304.

</details>

<details>
<summary>Day 45 and day 304</summary>

Day 45 is Valentine's Day, with *more* babies than the days around it. Day 304 is Halloween, with fewer.

</details>

So the days are not equal at all. What does that do to the chance for 23 people? Guess first: is it **larger**, **smaller**, or almost **the same**?

Finish `randomRealBirthday`. It chooses one of the 62 million babies, and gives you its birthday. Then use it in `hasSameBirthday`: you only have to change one line.

<details>
<summary>Hint: how do you choose a baby?</summary>

Put all babies in one long row: first the ones of 1 January, then the ones of 2 January, and so on. Take a random number in that row. Then walk along the days:

- Is your number smaller than the number of babies on this day? Then it's one of them.
- If not, subtract the babies of this day, and go to the next day.

First add up all babies, so you know how long the row is.

</details>

<details>
<summary>The answer</summary>

```java
static MonthDay randomRealBirthday(Random random) {
    int baby = random.nextInt(ALL_BABIES);
    for (Births births : Births.UNITED_STATES) {
        if (baby < births.babies()) {
            return births.day();
        }
        baby -= births.babies();
    }
    throw new IllegalStateException("There are not so many babies");
}
```

It's still about **51%**! We also calculated it exactly: 50.79% with real birthdays, and 50.73% if all days are equal. Your simulation can't even see that difference.

So it becomes a tiny bit *larger*. On a busy day, it's easier to find two people with the same birthday.

We started with something that isn't true: *every day is equally likely*. But now you know that it hardly matters. That's what you should always check when you make something simpler.

</details>

## Try it for real

- **Your class:** ask everybody. If you have 30 people, the chance is 71%.
- **Football:** in a match there are 22 players and a referee. That's exactly 23! Look up the birthdays for some matches. You should find a pair in about half of them.

## How sure is this?

- **From real sources:** how many babies were born on every day of the year.
- **Our choice:** in steps 2 to 6, all 365 days are equally likely, and 29 February doesn't exist.

**Left out:**

- **Twins:** they have the same birthday, of course. With twins in a class, the chance is larger.
- **Other countries:** their busy days and holidays are different.
- **Your class:** most of you were born in the same year or two. Then the weekends count as well: on a Saturday or Sunday, about a third fewer babies are born than on another day.

All of these make the chance a bit larger, and never smaller. So with 23 people, you are always above a half.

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

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The question, the 253 pairs, and days that are not equally likely:** the [Birthday problem](https://en.wikipedia.org/wiki/Birthday_problem) on Wikipedia.
- **The 62 million babies:** counted by the Social Security Administration of the United States, and collected by [FiveThirtyEight](https://github.com/fivethirtyeight/data/tree/master/births), with the license CC BY 4.0. We added up the 15 years: [here is how](https://github.com/jquanta/jquanta-maths/blob/master/exercises/src/main/resources/data/united-states/social-security-administration/SOURCE.md).
- **Fewer births on holidays:** [Birthday](https://en.wikipedia.org/wiki/Birthday) on Wikipedia.

**Next:** [A computer that can't add](../3_a_computer_that_cant_add/a_computer_that_cant_add.md)
