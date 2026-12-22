# Rabbits and foxes

**Foxes eat rabbits. So why don't the rabbits just disappear? And why do the numbers of both animals go up and down in waves?**

![A rabbit and a fox, with two waves behind them. The red wave of the rabbits goes up first, and the blue wave of the foxes follows a bit later](rabbits_foxes.svg)

In Canada, a company wrote down for almost 200 years how many furs hunters sold. That's a strange way to count wild animals, but it worked. Every 10 years or so, there were suddenly a lot of hares, and then a lot of lynxes, the wild cats that eat them. Then both went down again. In this exercise, you build a small world with rabbits and foxes, and you find out where these waves come from.

- **Level:** 2, from about 15 years old
- **Maths:** how fast things change, small steps in time, and how small mistakes can grow
- **Java:** your own type, loops, lists and charts
- **You get:** an empty file

## Step 1: the rules

There is a large field with a lot of grass. We count the animals in **thousands**, so 6 means 6000 rabbits. Every day:

- **Rabbits are born.** That's 1.1 times the number of rabbits.
- **Foxes catch rabbits.** That's 0.4 times the rabbits times the foxes.
- **Foxes are born.** That's 0.1 times the rabbits times the foxes.
- **Foxes die.** That's 0.4 times the number of foxes.

Why *the rabbits times the foxes*? The more rabbits and the more foxes there are, the more often they meet. Twice as many foxes catch twice as many rabbits. And if there are also twice as many rabbits, it's four times as many.

On the first day, there are 6000 rabbits and 4000 foxes. How fast do the rabbits change, and how fast do the foxes change?

Make your own type `Animals`, with a number of rabbits and a number of foxes. Then write a method `change` that gets the animals of now, and gives back how fast they change per day. That's an `Animals` as well!

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/RabbitsAndFoxes.java`.

<details>
<summary>The answer</summary>

```java
record Animals(double rabbits, double foxes) {
}

static Animals change(Animals now) {
    double meet = now.rabbits() * now.foxes();
    return new Animals(
            RABBIT_BIRTHS * now.rabbits() - CATCHES * meet,
            FOX_BIRTHS * meet - FOX_DEATHS * now.foxes());
}
```

`RABBIT_BIRTHS` is 1.1, `CATCHES` is 0.4, `FOX_BIRTHS` is 0.1 and `FOX_DEATHS` is 0.4.

The rabbits go down by **3000 per day**: 6.6 thousand are born, and 9.6 thousand are caught. The foxes go up by **800 per day**.

</details>

## Step 2: nothing changes

Is there a number of rabbits and foxes where nothing changes at all? Not zero, that's too easy.

<details>
<summary>Hint</summary>

Look at the foxes first. Each fox has 0.1 times the rabbits as babies, and the chance to die is 0.4. When are those the same? Then do the same for the rabbits.

</details>

<details>
<summary>The answer</summary>

**4000 rabbits and 2750 foxes.** With 4000 rabbits, the foxes get exactly as many babies as there are foxes that die (0.1 × 4 = 0.4). With 2750 foxes, they catch exactly as many rabbits as are born (0.4 × 2.75 = 1.1).

We call this the *balance*. Check it with your method `change`: you get 0 and 0.

</details>

## Step 3: small steps in time

Now let the time go. At the start, the rabbits go down by 3000 per day. But you can't just say: after one day, there are 3000 fewer. As soon as there are fewer rabbits, the foxes catch fewer of them, so the change is different again.

The trick is to take **small steps**. In a step of 0.05 day, the rabbits go down by 3000 × 0.05 = 150. Then you calculate the change again, with the new numbers, and take the next step.

Give `Animals` a method `after(change, days)`, that gives the animals after a short time. Then let your program take steps of 0.05 day for 100 days. Keep all the animals in a list, and draw them with [`SimpleChart`](../../charts_and_drawings.md): from left to right the day, and upwards the thousands of rabbits and foxes.

<details>
<summary>Hint: the step</summary>

```java
Animals after(Animals changePerDay, double days) {
    return new Animals(
            rabbits + changePerDay.rabbits() * days,
            foxes + changePerDay.foxes() * days);
}
```

After the first step, there are 5850 rabbits and 4040 foxes.

</details>

<details>
<summary>Hint: the loop</summary>

100 days in steps of 0.05 day is 2000 steps. Count the steps with an `int`. If you add 0.05 to a `double` 2000 times, you may not get exactly 100.

```java
Animals now = START;
all.add(now);
for (int i = 0; i < 2000; i++) {
    now = now.after(change(now), 0.05);
    all.add(now);
}
```

</details>

<details>
<summary>The answer</summary>

![Two waves. The red rabbits go up and down 9 times, and the blue foxes follow a bit later. Every wave is higher than the one before. The rabbits go from 8.5 thousand at the top of the first wave to 19 thousand at the last](waves_chart.png)

There are the waves! First there are many foxes, so the rabbits go down. Then the foxes don't find enough food, so they go down as well. With fewer foxes, the rabbits can grow again, and then the foxes get more food. And so on, and so on.

The foxes always come a bit later than the rabbits. That's also what people saw in Canada.

But look at the tops of the rabbits: 8.53 thousand in the first wave, and **18.97 thousand** in the last. The waves keep growing.

</details>

## Step 4: is it real?

Do the waves really grow, or is it a mistake? Try steps of 0.01 day, and of 0.001 day. Write a method that finds the tops of the rabbits in your list. How high is the first wave, and how high is the last?

<details>
<summary>Hint: a top</summary>

A top is a place in the list where the rabbits are higher than just before, and not lower than just after.

</details>

<details>
<summary>The answer</summary>

| Step | Steps for 100 days | First wave | Last wave |
|---|---|---|---|
| 0.05 day | 2,000 | 8.53 | 18.97 |
| 0.01 day | 10,000 | 8.15 | 9.27 |
| 0.001 day | 100,000 | 8.07 | 8.16 |

The smaller the steps, the less the waves grow. So the growing is a **mistake of the computer**, not of the rabbits.

</details>

Why does that happen? Draw another chart: from left to right the rabbits, and upwards the foxes. Every point is one moment. Draw it for steps of 0.05 day and of 0.001 day.

<details>
<summary>The answer</summary>

![The foxes against the rabbits. With steps of 0.001 day, the blue line goes around in a loop, and comes back to the same place every time. With steps of 0.05 day, the red line goes around in larger and larger circles](circles_chart.png)

Every wave is one round. With tiny steps, the line comes back to the same place every time, so all the waves are the same. You get:

- the rabbits go up and down between **1.6 and 8.2 thousand**,
- the foxes between **1.6 and 4.3 thousand**,
- and there is a new wave every **9.8 days**.

The balance of step 2, 4000 rabbits and 2750 foxes, is inside the loop.

With big steps, the line goes outside the loop, a little bit in every step. Think of a car on a round track, where the driver may only turn the wheel every few seconds. In between, it drives straight on, so it ends up outside the curve. Each step follows a straight line, but the real path is curved.

</details>

## Step 5: a better step

Steps of 0.001 day work, but you need 100,000 of them. Can you do better?

Here's an idea. Don't use the change of *now* for the whole step. First go half a step ahead. Calculate the change there, and take the whole step with *that* change.

Write a method `betterStep`, and try it with steps of 0.05 day again.

<details>
<summary>The answer</summary>

```java
static Animals betterStep(Animals now, double step) {
    Animals halfway = now.after(change(now), step / 2);
    return now.after(change(halfway), step);
}
```

The first wave goes up to **8.06 thousand** rabbits, and the last as well. The waves don't grow anymore, with only 2000 steps. That's 50 times fewer steps than with 0.001 day. And it's even better: with 0.001 day, the waves still grew a tiny bit, from 8.07 to 8.16.

This is called the *midpoint method*: the change in the middle of a step tells you more than the change at the start. The simple steps of step 3 are called the *Euler method*, after Leonhard Euler.

</details>

## Step 6: real animals

For a very long time, the Hudson's Bay Company bought furs from hunters in Canada, and wrote down how many. In 1942, Charles Elton and Mary Nicholson looked at the furs of the lynx. Between the tops of 1752 and 1935, there were 19 waves, so on average a new wave every **9.6 years**.

Our waves come every 9.8 *days*. What happens if every number in the rules is per year instead of per day?

<details>
<summary>The answer</summary>

Then there is a new wave every **9.8 years**. That's very close to the real lynx!

But careful: we chose the numbers ourselves, so we could have made it any number of years. Our simple rules show that waves *can* happen. They don't prove that this is the reason for the real waves. Read on in *How sure is this?*

</details>

## Extra challenges

- **A disease:** on day 40, a disease kills half of the foxes. Use the better steps. Do you get more rabbits at the top of the waves after that, or fewer?
- **Big steps:** the better step works well with steps of 0.05 day. And with steps of 0.5 day?
- **Small waves:** start with 4100 rabbits and 2750 foxes, close to the balance. How long does one wave take now? Compare it with 2π ÷ √(1.1 × 0.4): the births of the rabbits, and the deaths of the foxes.

<details>
<summary>Some answers</summary>

- **A disease:** fewer! After day 40, the rabbits only go up and down between **2.6 and 5.8 thousand**. On day 40, the foxes were at the top of their wave. With half of them gone, the animals are much closer to the balance, so the waves are smaller.
- **Big steps:** then the waves grow again, from 8.09 to 9.05 thousand rabbits. Even a better step needs steps that are small enough.
- **Small waves:** a new wave every **9.47 days**, and the formula also gives 9.47. Small waves are a bit faster than large ones. Mathematicians can find this formula without a computer, but only for very small waves.

</details>

## How sure is this?

The computer part is sure. Tiny steps and better steps give almost the same waves, so the numbers on this page are what these rules really do.

The rules themselves are very simple. Real rabbits are not born that fast, the grass is not endless, there are winters, and foxes also eat mice. So this is not how real rabbits and foxes behave, only how waves can start.

The numbers from Canada are not counts of animals, but furs that hunters sold. When furs paid more, people hunted more. And hares also go up and down in places where there are no lynxes, so their food matters as well. Scientists still discuss what causes the waves. The simple rules don't fit the real numbers perfectly.

## Where this comes from

- **The rules:** [Lotka–Volterra equations](https://en.wikipedia.org/wiki/Lotka%E2%80%93Volterra_equations) on Wikipedia. Alfred Lotka (1925) and Vito Volterra (1926) found them, each on their own.
- **The lynx in Canada:** Charles Elton and Mary Nicholson, [The Ten-Year Cycle in Numbers of the Lynx in Canada](https://www.jstor.org/stable/1358), Journal of Animal Ecology 11 (1942). The 19 waves and the 9.63 years are from there.
- **The furs of the Hudson's Bay Company:** [Hudson Bay population cycles](https://www.mun.ca/biology/scarr/Hudson_Bay_population_cycles.htm) by Steven M. Carr, Memorial University of Newfoundland. Also that the lynx come a bit later than the hares, and that hares also go up and down without lynxes.
- **Our choice:** the numbers in the rules, and 6000 rabbits and 4000 foxes at the start. They are invented, to give clear waves.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

**Next:** [The bridges of Königsberg](../../level-3/1_the_bridges/the_bridges.md), the first exercise of level 3.
