# How many teeth?

**Christiaan Huygens wants to build a machine that shows the planets. Saturn must turn 29.425 times as slowly as the Earth. But a wheel can't have 0.425 teeth!**

![A small wheel with 7 teeth turns a very large wheel with Saturn on it. How many teeth does the large one have?](gears.svg)

In 1680, Huygens designed a *planetarium*: a box with wheels, in which all planets that were known then go around the Sun. His clockmaker built it a year later. This is a real problem that he had to solve, and he found a beautiful trick for it.

- **Level:** 2, from about 15 years old
- **Maths:** fractions that are almost right, and continued fractions
- **Java:** types that know what is possible, loops and lists
- **You get:** an empty file

**Guess first:** with the best two wheels, how far is Saturn in the wrong place after 100 years? About **0.1**, **1**, **10** or **100** degrees? A whole round is 360 degrees.

## Step 1: two wheels

A long axle turns once a year. On it is a small wheel, the *driver*. It turns a large ring, and Saturn is on that ring.

If the driver has 7 teeth and the ring has 70, then the ring turns 10 times as slowly. So what you need is a fraction: **teeth of the ring ÷ teeth of the driver**.

Huygens had calculated how many years a planet needs for one round. He wrote it as a fraction of two whole numbers:

| Planet | Years for one round | About |
|---|---|---|
| Mercury | 25,335 / 105,190 | 0.24085 |
| Venus | 64,725 / 105,190 | 0.61532 |
| Mars | 197,836 / 105,190 | 1.88075 |
| Jupiter | 1,247,057 / 105,190 | 11.85528 |
| Saturn | 77,708,431 / 2,640,858 | 29.42545 |

Why can't he just make a ring with 77,708,431 teeth?

So we need a rule. Let's say that a wheel has at least **7** and at most **220** teeth. Make a type `Gears` for two wheels, that refuses everything else. For the fractions, use the `Fraction` from the library: `jquanta.common.Fraction`.

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/HowManyTeeth.java`.

<details>
<summary>The answer</summary>

```java
record Gears(int driver, int ring) {

    Gears {
        check(driver);
        check(ring);
    }

    Fraction yearsPerRound() {
        return new Fraction(ring, driver);
    }
}
```

`check` throws an `IllegalArgumentException` if there are fewer than 7 or more than 220 teeth.

</details>

Why do you need two types? Aren't `Gears` just a `Fraction`?

<details>
<summary>The answer</summary>

No. 14 and 166 teeth turn exactly like 7 and 83 teeth, so they give the same fraction. But they are different wheels! A clockmaker needs to know which ones. And 1/3 is a fine fraction, but nobody can make a wheel with 1 tooth.

</details>

## Step 2: how wrong is it?

The easiest is to round: 29 times as slowly. That's a driver with 7 teeth, and a ring with 203.

How many degrees is Saturn in the wrong place after 100 years? Write a method for it. You need it in every step.

<details>
<summary>Hint</summary>

After 100 years, the real Saturn has made 100 ÷ 29.42545 rounds. Yours has made 100 ÷ 29 rounds. Take the difference. One round is 360 degrees.

`fraction.value()` gives you a decimal number.

</details>

<details>
<summary>The answer</summary>

**17.95 degrees.** That's too much: it's 5% of a whole round.

</details>

Now let your program try *all* wheels from 7 to 220 teeth. Which ones are the best for Saturn? And for the other planets?

<details>
<summary>The answer</summary>

| Planet | Driver | Ring | Wrong after 100 years |
|---|---|---|---|
| Mercury | 191 | 46 | 7.57° |
| Venus | 13 | 8 | 6.60° |
| Mars | 109 | 205 | 0.15° |
| Jupiter | 7 | 83 | 0.48° |
| Saturn | 7 | 206 | 0.13° |

There are 45,796 pairs, and your computer needs less than a second.

So with only two wheels, Saturn is about **0.1 degrees** wrong after 100 years. You would never see that. Did you expect that? For Mercury and Venus, two wheels are not good enough.

</details>

## Step 3: without a computer

Huygens couldn't try 45,796 pairs. This is what he did. Follow it with a calculator:

1. Start with 29.42545. The whole part is **29**. Keep the rest: 0.42545.
2. The rest is smaller than 1. So turn it upside down: 1 ÷ 0.42545 = 2.35. The whole part is **2**, and the rest is 0.35.
3. Again: 1 ÷ 0.35 = 2.85. The whole part is **2**.
4. Go on like this.

So the number is built like this:

```text
                 1
29.42545 = 29 + -------------
                     1
                2 + ---------
                         1
                    2 + -----
                        1 + ...
```

This is called a *continued fraction*. Write a method that gives a list of these whole numbers. Use the exact fraction of Huygens. With a `double`, the small mistakes grow in every step.

<details>
<summary>Hint: you can stay with whole numbers</summary>

Call the numerator `n` and the denominator `d`. The whole part is `n / d`, and the rest is `n % d`. Turning it upside down means that `d` becomes the new `n`, and the rest becomes the new `d`. Stop when the rest is 0.

</details>

<details>
<summary>The answer</summary>

```java
long n = number.numerator();
long d = number.denominator();
while (d != 0) {
    parts.add(n / d);
    long rest = n % d;
    n = d;
    d = rest;
}
```

You get 29, 2, 2, 1, 5, 1, 4, 1, 1, 2, 1, 6, 1, 10, 2, 2, 3.

Have you seen this loop before? It's the same one that makes a fraction simple, in [A computer that can't add](../../level-1/3_a_computer_that_cant_add/a_computer_that_cant_add.md). Euclid already knew it. He was only interested in the end, and Huygens in what you find on the way.

</details>

## Step 4: stop early

If you use the whole list, you get back the fraction that you started with. But what happens if you stop early, and forget the rest?

Write a method that makes one fraction of a list. Try it with the first number, the first two, the first three, and so on. How many degrees are they wrong?

<details>
<summary>Hint: begin at the end</summary>

For 29, 2, 2: begin with the last 2. Turn it upside down, and add it to the number before: 2 + 1/2 = 5/2. Again: 29 + 2/5 = 147/5.

`Fraction` has a method `plus`. Turning it upside down is a new `Fraction` with the numerator and the denominator swapped.

</details>

<details>
<summary>The answer</summary>

| List | Fraction | Wrong after 100 years |
|---|---|---|
| 29 | 29 | 17.95° |
| 29, 2 | 59/2 | 3.09° |
| 29, 2, 2 | 147/5 | 1.06° |
| 29, 2, 2, 1 | **206/7** | 0.13° |
| 29, 2, 2, 1, 5 | 1177/40 | 0.02° |

There it is: a driver with 7 teeth and a ring with **206**! These are the wheels that Huygens chose. He found them with a few divisions, and your computer needed 45,796 tries.

</details>

Is that luck? Let your program check it: is there any fraction with a smaller denominator than 206/7, that is closer to the real number? And for 147/5 and 1177/40?

<details>
<summary>The answer</summary>

No, never. If you stop early, you always get the best fraction for its size. You have seen it for these three, and mathematicians have proved it for every number.

</details>

And when is it a good moment to stop?

<details>
<summary>Hint: look at the next number</summary>

Do the same for Venus. The list is 0, 1, 1, 1, 1, 2, **84**, 1, 3, 1, 3. What is special if you stop just before the 84?

</details>

<details>
<summary>The answer</summary>

Then you get 8/13, and that's a very good one: the part that you forget is only 1/84. So **stop just before a large number**.

</details>

## Step 5: the problem with Mercury

Mercury is fast. It goes around the Sun more than 4 times a year, so a small mistake grows quickly. With two wheels, you can't do better than 7.57 degrees in 100 years.

The list of Mercury gives a much better one, 204/847. But nobody can make a wheel with 847 teeth. What would you do?

<details>
<summary>Hint</summary>

204 = 12 × 17, and 847 = 7 × 121.

</details>

<details>
<summary>The answer</summary>

Use **two pairs** of wheels, one after the other. The first driver has 121 teeth, and turns a wheel with 12. On the same axle as that 12 is a wheel with 7 teeth, and that turns the ring with 17.

What the pairs do is multiplied: 12/121 × 17/7 = 204/847. After 100 years, Mercury is only **0.10 degrees** wrong. This is what Huygens really did.

</details>

Can you beat Huygens? Find two pairs of wheels that are even better, with at most 121 teeth, like his.

<details>
<summary>Hint: that's a lot of wheels</summary>

With four wheels, there are 115 × 115 × 115 × 115 = 175 million cases. You can try them all, but there is a smarter way. Only the *products* matter: first driver × second driver, and first ring × second ring.

So first make a list of all products that are possible. Then you know for each product of the drivers which product of the rings you would like to have. Is it in your list?

</details>

<details>
<summary>The answer</summary>

Drivers with 69 and 118 teeth, and rings with 37 and 53. Then Mercury is 0.014 degrees wrong after 100 years. That's seven times as good!

But that only helps if you know the year of Mercury just as precisely. If your measurement isn't perfect, perfect wheels don't help.

</details>

## How sure is this?

- **From real sources:** the years of the planets as Huygens wrote them down, and the wheels that he chose for Saturn and Mercury.
- **Our choice:** a wheel has at least 7 and at most 220 teeth. The smallest wheel of Huygens has 7 teeth, and the largest has 206.

**Left out:**

- **The real planets.** We compare the wheels with the numbers of *Huygens*, not with the sky. If his numbers were a bit wrong, his planets were as well.
- **Fast and slow.** A real planet goes [a bit faster when it is closer to the Sun](https://en.wikipedia.org/wiki/Kepler%27s_laws_of_planetary_motion). Our wheels always turn at the same speed.
- **Real wheels.** There is always a little space between the teeth, and no wheel is perfectly round.

The numbers of teeth are exact, because the computer tried every pair. The place of Saturn in the real sky can be off by much more than 0.1 degrees.

## Extra challenges

- **Pi:** the list of pi begins with 3, 7, 15, 1, 292. Where do you stop, and which famous fractions do you get?
- **Leap years:** a year has about 365.2422 days. So how often do you need an extra day? The calendar now has 97 leap years in every 400 years. Can you find a better one with smaller numbers?
- **The most difficult number:** for which number does this trick work the worst? (What must the list look like?)

<details>
<summary>Some answers</summary>

- **Pi:** 22/7 and 333/106. Stop before the 292, and you get 355/113. That's right up to 6 decimals.
- **Leap years:** the list is 365, 4, 7, 1, 3 and so on. You get 1 leap day in 4 years, then 7 in 29, and 8 in 33. The last one is a bit better than 97 in 400, but not easy to remember.
- **The most difficult number:** 1, 1, 1, 1, and so on, forever. There is never a good moment to stop. This is the golden ratio, about 1.618.

</details>

**Do you want to see the planets move?** Build them without wheels in [Build the solar system](https://jquanta.dev/physics/exercises/docs/level-2/11_build_the_solar_system/build_the_solar_system.html) of JQuanta Physics.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The numbers and the wheels of Huygens:** [The application of continued fractions in Christiaan Huygens' planetarium](https://web.archive.org/web/20210413204446/https://repository.tudelft.nl/islandora/object/uuid:34d16f38-51f4-4f55-854a-5f317a5e79af/datastream/OBJ/download) by Dominique van den Bosch, Delft University of Technology (2018). We calculated the mistakes ourselves.
- **The planetarium:** [Christiaan Huygens](https://en.wikipedia.org/wiki/Christiaan_Huygens) on Wikipedia.
- **The trick:** [Simple continued fraction](https://en.wikipedia.org/wiki/Simple_continued_fraction) on Wikipedia, also for pi and the golden ratio.

**Next:** [Rabbits and foxes](../7_rabbits_and_foxes/rabbits_and_foxes.md)
