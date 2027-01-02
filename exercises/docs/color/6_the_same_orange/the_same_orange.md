# The same orange

**A safety vest from Poland, and one from Vietnam. Both must have exactly the same orange. But no machine makes the same color twice. So when is it good enough?**

![Three factories, each with an orange vest. The three colors of orange are almost the same. Below them is one question: which one do we send back?](three_vests.svg)

- **Level:** 3, from about 17 years old
- **Maths:** distances in three directions, chance, and why "looks the same" isn't the same as "equal"
- **Java:** a type for a difference, a list of samples, and testing with random numbers
- **You get:** an empty file, and fewer hints

Drivers must see somebody who works on the road from far away. So the orange of a vest isn't a matter of taste. A company with a famous color doesn't want a pale box in the store either. "A bit more orange, please" doesn't help a factory. They need a number.

**Guess first:** a machine makes 100 batches of orange vests, one after the other. Each time, it copies the color of the batch before, with a tiny mistake that you can't see. How many batches are too far away from the very first orange: **none**, **about ten** or **about ninety**?

## Step 1: a color as a number

A hundred years ago, everybody described colors with words. The painter Albert Munsell, from Boston, wanted something better for his students. In 1905, he wrote a book in which every color has three properties: which color it is, how light it is, and how strong it is. His idea is still used, for example to describe the color of soil.

Factories now measure colors with a device. It gives you three numbers. This system is from 1976, and it's called **Lab**:

- **Lightness** goes from 0 (black) to 100 (white).
- **a** goes from green (below 0) to red (above 0).
- **b** goes from blue (below 0) to yellow (above 0).

It's the older sister of the Oklab in [The map that lies](../4_the_map_that_lies/the_map_that_lies.md). Our standard for orange is `new Lab(65, 48, 64)`. You find [`Lab`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/color/Lab.java) in the library.

Three factories send a sample. How large are the differences? Make a type `Difference` for it, with a method `isWithin`. A difference of 2 is allowed. Which samples do you send back?

| Factory | Lightness | a | b |
|---|---|---|---|
| Too strong | 65 | 49.8 | 66.4 |
| Too yellow | 65 | 46 | 65.5 |
| Too light | 66.9 | 48 | 64 |

Work in `exercises/src/main/java/jquanta/maths/exercises/color/TheSameOrange.java`.

<details>
<summary>The answer</summary>

With Pythagoras:

| Factory | Difference | Good enough? |
|---|---|---|
| Too strong | 3.00 | No |
| Too yellow | 2.50 | No |
| Too light | 1.90 | Yes |

Factories write this as **ΔE**, and say "delta E". The E comes from the German word *Empfindung*: what you feel, or notice.

</details>

## Step 2: now look

Draw each sample right next to the standard. Do you agree with your formula?

<details>
<summary>The answer</summary>

![Three rectangles. The left half of each is the standard, and the right half is a sample. The differences are very hard to see](samples.png)

It's really hard to see. That's why factories measure!

</details>

But later, scientists did many tests like this. They found that the formula of 1976 isn't right for strong colors. There, you hardly notice if a color is a bit stronger still. So there is a new formula from the year 2000. It's very long. You find it in the library: `DeltaE.ciede2000(one, other)`.

What does the new formula say?

<details>
<summary>The answer</summary>

| Factory | In 1976 | In 2000 |
|---|---|---|
| Too strong | 3.00 | **0.64** |
| Too yellow | 2.50 | 1.42 |
| Too light | **1.90** | 1.54 |

It's exactly the other way around! The one that you sent back first is now the *best* one.

So a tolerance of 2 means nothing, if you don't say which formula you use. That belongs in the contract.

</details>

For the next steps, use your own formula of 1976 again. It's simple, and good enough to see what happens.

## Step 3: a chain of colors

Make ten colors. Begin with the standard. Every next one has a lightness that is 0.8 lower, an *a* that is 0.8 higher, and a *b* that is 1.6 lower.

Do all neighbors match, with a tolerance of 2? What about the first and the last one?

<details>
<summary>The answer</summary>

![Ten bands of orange next to each other, with hardly any borders. Below them, the first and the last one are next to each other, and you see a clear border](chain.png)

All neighbors match: 1.96. But the first and the last are **17.64** apart. One is orange, and the other is almost red!

</details>

You could write your own `equals` for a color, that says yes if the difference is less than 2. Why is that a bad idea?

<details>
<summary>The answer</summary>

`equals` makes a promise: if A equals B, and B equals C, then A equals C. In maths, that's called *transitive*. The chain shows that "looks the same" isn't like that. A `HashSet` with colors like these would give you strange answers. So give your method another name, such as `isWithin`.

</details>

## Step 4: a copy of a copy

A machine never makes exactly the color that you want. Each of the three numbers is a little bit off, by chance. Use `random.nextGaussian()` times 0.4.

The factory makes 100 batches. There are two ways to do it:

1. Hold the *previous batch* next to the machine, and copy that.
2. Keep one *standard* in a dark drawer, and copy that every time.

How many batches are too far away from the previous one? And how many from the standard?

<details>
<summary>The answer</summary>

| | Too far from the previous one | Too far from the standard |
|---|---|---|
| Copy the previous one | 0 | **92** |
| Copy the standard | | **0** |

![A chart of 100 batches. If you copy the previous batch, the difference from the standard goes up and down, and reaches almost 7. If you copy the standard, it stays around 0.6](drift.png)

So it's **about ninety**. These are the numbers of our run. Yours are different, because of the chance.

If you copy the previous one, nobody ever sees a problem. Every day looks just like the day before. Still, after 100 batches, you are usually about 6.5 away. That's why there is a master sample, and why all factories in the world get the same one.

</details>

## Step 5: how good must the machine be?

A batch that is too far off goes into the trash. Try mistakes of 0.4, 0.6, 0.8 and 1.0, and copy the standard each time. Which part do you throw away? Use at least 100,000 batches.

<details>
<summary>The answer</summary>

| Mistake of the machine | In the trash |
|---|---|
| 0.4 | 0.0% |
| 0.6 | 1.1% |
| 0.8 | 10.0% |
| 1.0 | 26.2% |

A mistake of 1.0 is only half of the tolerance. Still, one in four batches is wrong! There are three directions in which it can go wrong, and they add up. So you need a machine that is much more precise than your tolerance.

</details>

**Try it for real:** find two things that should have the same color, such as two socks, or two books of one series. Compare them in the sun, and under a lamp. Do they still match? In [A cozy lamp](../5_a_cozy_lamp/a_cozy_lamp.md), you found out why that can change.

## How sure is this?

- **Exact:** the differences between two colors, with the two formulas.
- **From real sources:** the formulas of 1976 and 2000.
- **Our choice:** the standard, the samples, and the mistakes of the machine.

**Left out:**

- **Light that you can't see.** A real vest is *fluorescent*: it turns some of that into light that you can see. Our three numbers don't tell you that, so there are extra rules for vests.
- **You.** The formula of 2000 is the one that most factories should use, but it's still an average of many people.
- **A book with colors.** Many companies don't send a sample. They use a number from a book, such as the one from Pantone, and every printer has the same book. It's the same idea: everybody copies the standard, and nobody copies a copy.

With another machine, you get other numbers than 92. But if every copy has a mistake, and you copy the copies, you always drift away in the end.

## Extra challenges

- **Munsell's idea:** calculate how *strong* our orange is, and which color it is, as an angle. You have *a* and *b*, so what do you need?
- **Washing:** each time that you wash a vest, its orange loses 1% of its strength. After how many times is the difference more than 10?
- **A better chain:** what is the longest chain that you can make from orange to blue, in which all neighbors match?

<details>
<summary>Some answers</summary>

- **Munsell's idea:** it's a right triangle again. The strength is √(48² + 64²) = **80**. The angle is **53.1°**, from `Math.atan2(b, a)`: between red (around 0°) and yellow (around 90°).
- **Washing:** after **14** times. That's why the rules for real vests also have a test for washing and for sunlight.
- **A better chain:** there is no longest one! You can always make smaller steps. The *shortest* one is a better question.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The painter with the numbers:** [A Color Notation](https://www.gutenberg.org/ebooks/26054), by Albert H. Munsell, 1905. You can read the whole book. And [Munsell color system](https://en.wikipedia.org/wiki/Munsell_color_system) on Wikipedia.
- **The formula of 1976, and the E in ΔE:** [Color difference](https://en.wikipedia.org/wiki/Color_difference) on Wikipedia.
- **The formula of 2000:** [The CIEDE2000 Color-Difference Formula](https://hajim.rochester.edu/ece/sites/gsharma/ciede2000/), by Gaurav Sharma, Wencheng Wu and Edul Dalal, 2005.
- **Safety vests:** [High-visibility clothing according to EN ISO 20471](https://www.centexbel.be/en/problem-solving/testing/high-visibility-clothing-according-en-iso-204712013a12016), from the Belgian test center Centexbel.
- **A book with numbers:** [Pantone](https://en.wikipedia.org/wiki/Pantone) on Wikipedia.

**Next:** [A smaller photo](../7_a_smaller_photo/a_smaller_photo.md)
