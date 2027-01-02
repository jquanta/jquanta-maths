# Does the camera work?

**A town puts speed cameras at the 50 most dangerous roads. One year later, there are half as many accidents. So the cameras work. Or do they?**

![A road with a speed camera. Above it, a tall bar for last year and a bar that is half as high for this year](camera.svg)

- **Level:** 2, from about 15 years old
- **Maths:** averages, luck, a line through points
- **Java:** a simulation, sorting, [`Sample`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/stats/Sample.java) and `LinearFit` from the library
- **You get:** an empty file

**Guess first:** at the 50 roads with the most accidents, somebody puts a camera that is *broken*. It does nothing at all. How many accidents are there in the next year: **about the same**, **a bit fewer** or **about half as many**?

## Step 1: a road

Some roads are more dangerous than others. So every road has a number that you can't see: how many accidents there are per year, *on average*. But one year is never exactly average. A road with 2 per year sometimes has 0, and sometimes 5.

Make a type `Danger` for the hidden number. Give it a method `year`, that gives the accidents of one year.

Work in `exercises/src/main/java/jquanta/maths/exercises/statistics/DoesTheCameraWork.java`.

<details>
<summary>Hint: the accidents of one year</summary>

There are many cars, and each of them has a tiny chance of an accident. The result is called a *Poisson distribution*. Donald Knuth found a short way to pick a number from it:

```java
int year(Random random) {
    double limit = Math.exp(-perYear);
    double product = random.nextDouble();
    int accidents = 0;
    while (product > limit) {
        product *= random.nextDouble();
        accidents++;
    }
    return accidents;
}
```

Test it: pick 100,000 years for one road. Is their mean the number that you put in?

</details>

## Step 2: the worst roads

Make 1000 roads, with a danger from 0 to 4 accidents per year: `4 * random.nextDouble()`. Let one year pass. Then sort the roads, and take the 50 with the most accidents.

How many accidents did they have on average? And how many do they *really* have per year? You made the roads, so you can look.

<details>
<summary>The answer</summary>

They had **6.5** accidents on average. But their real number is only **3.3** per year!

No road has more than 4 per year. So a road with 6 or 7 accidents had bad luck. You looked for the roads with the most accidents, and so you found the roads with danger **and** bad luck.

</details>

## Step 3: a camera that does nothing

Put a broken camera at those 50 roads. It changes nothing. Let another year pass. How many accidents are gone? Do this for 1000 towns, and take the mean.

<details>
<summary>The answer</summary>

**50%** of the accidents are gone, so **half**! And the camera did nothing.

The danger stays the same, but bad luck doesn't come back every year. This is called **regression to the mean**: after something extreme, something more normal usually follows.

</details>

Now use cameras that work, and take away 20% of the danger. What do you see?

<details>
<summary>The answer</summary>

**60%** of the accidents are gone. If you don't know about luck, you say that the cameras take away 60%, and that is three times too much.

</details>

## Step 4: a fair test

How can you find out what the cameras *really* do, if you can't see the hidden number? Think about it before you look.

<details>
<summary>The answer</summary>

Take the 100 worst roads, and toss a coin. Half of them get a camera, and the others don't. Both groups had about the same bad luck, so the only difference is the camera.

</details>

Try it, with cameras that take away 20%.

<details>
<summary>The answer</summary>

| | Fewer accidents |
|---|---|
| 50 roads with a camera | 56% |
| 50 roads without a camera | 45% |

So of every 100 accidents, 55 are left without a camera, and 44 with one. That's 44 ÷ 55 = 80%. So the camera took away **20%**, exactly right! And with broken cameras, you find 0%.

The group without a camera is called the **control group**. Without it, you can't know what would have happened anyway.

</details>

## Step 5: a line that predicts

Now without any cameras. Let two years pass for all 1000 roads. Can you predict this year from last year?

[`LinearFit`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/stats/LinearFit.java) finds the straight line that fits best:

```java
LinearFit<Dimensionless, Dimensionless> line = LinearFit.of(
        Sample.ofNumbers(lastYear), Sample.ofNumbers(thisYear));
System.out.println(line.predict(Dimensionless.ofSi(6)));
```

Here, `lastYear` and `thisYear` are arrays of `double`. Which number do you expect after a year with 0, with 2 and with 6 accidents?

<details>
<summary>The answer</summary>

| Last year | Expect this year |
|---|---|
| 0 | 1.3 |
| 2 | 2.1 |
| 6 | 3.7 |

![Two lines. If nothing were luck, 9 accidents would be followed by 9. The real line is much flatter: it goes from 1.3 to 4.9](next_year.png)

One accident more last year is only 0.40 more this year. The other 0.60 is luck.

It works in both directions. A road without accidents is *not* safe: next year, there is about one.

</details>

## Step 6: not only roads

What really happens here?

1. A football player has the best season of the whole league. The next season is worse. "Success made this player lazy!"
2. A pilot gets angry words after a terrible landing, and the next landing is better. "Angry words help!"
3. You feel terrible, so you take a homemade drink. The next day, you feel better.

<details>
<summary>The answer</summary>

They all start with something extreme, and then something more normal follows.

1. The best season was talent *and* luck.
2. After a terrible landing, the next one is usually better, also without angry words. And after a perfect landing, the next one is usually worse, also if you say something nice.
3. You take the drink when you feel at your worst. After that, you usually get better anyway.

Maybe the drink does help! But you can only know that with a control group.

</details>

## How sure is this?

- **From real sources:** what real cameras do, and the way to pick the accidents of one year.
- **Our choice:** the 1000 roads, from 0 to 4 accidents per year, and cameras that take away 20%.

**Left out:**

- **Busy roads.** On a road with 100 accidents per year, luck counts much less than on ours.
- **Drivers who choose another road.** Then the accidents don't disappear, but move.
- **Everything else that changes.** Cars get safer, and one winter has more ice than another.

And real speed cameras? They do help. Researchers know about regression to the mean, and corrected for it. On British roads where you may drive 30 miles per hour, one study found **22%** fewer accidents with injuries. For 77 cameras in London, it was **12%**. So the cameras work, but less than you think if you only compare before and after.

## Extra challenges

- **Wait longer:** choose the 50 worst roads after counting for 3 years, or for 10. How much do the accidents go down by themselves now?
- **The safest roads:** take the 50 roads with the fewest accidents. What happens the next year?
- **More units:** a `LinearFit` can also predict a `Mass` from a `Length`. Measure a few books, and predict how heavy the next one is.

<details>
<summary>Some answers</summary>

- **Wait longer:** much less. After 1 year of counting, 50% disappears by itself. After 3 years, it's 33%, and after 10 years, 18%. In more years, good and bad luck cancel each other out, so you find the roads that are really dangerous.
- **The safest roads:** they had no accidents at all, so it can only get worse. The next year, they have about 0.9 each. The line of step 5 says 1.3, because one straight line can't be right everywhere.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Speed cameras:** Mountain, Hirst and Maher, [Are speed enforcement cameras more effective than other speed management measures?](https://eprints.whiterose.ac.uk/2461/), 2005.
- **Why you must correct for luck, and the cameras in London:** [Regression to the mean](https://road-safety.transport.ec.europa.eu/eu-road-safety-policy/priorities/safe-road-use/safe-speed/archive/regression-mean_en) by the European Commission.
- **The pilots:** a story of Daniel Kahneman. See [Regression toward the mean](https://en.wikipedia.org/wiki/Regression_toward_the_mean) on Wikipedia.
- **Picking the accidents of a year:** [Poisson distribution](https://en.wikipedia.org/wiki/Poisson_distribution) on Wikipedia.

**Next:** [Twenty tries](../6_twenty_tries/twenty_tries.md)
