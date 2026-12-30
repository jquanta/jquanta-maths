# Twenty tries

**You test twenty kinds of food. None of them does anything. Still, you have a good chance to find one that "helps you sleep". How?**

![Twenty plates with food. Nineteen are gray, and one has a green star with: it works!](plates.svg)

- **Level:** 3, from about 17 years old
- **Maths:** chance, the p-value, testing many things at once
- **Java:** types with units, shuffling, a simulation
- **You get:** an empty file

"Scientists discover: this food makes you sleep longer!" You see news like that all the time, and sometimes it turns out to be wrong. Nobody has to lie for that. It can come from the way they looked for it. In this exercise, you make that mistake yourself, on purpose.

**Guess first:** you test twenty kinds of food that do nothing. For each of them, the chance that it *seems* to work is only 5%. How large is the chance that at least one of the twenty seems to work: **5%**, **25%**, **65%** or **95%**?

## Step 1: an experiment

Thirty students take part. Chance puts them into two groups of 15. One group eats a banana in the evening, and the other group doesn't. How long do they sleep?

In our world, food does **nothing**. Everybody sleeps 480 minutes, more or less: `480 + 50 * random.nextGaussian()`.

Make a type `Experiment`, with a `Sample<Duration>` for each group. Give it a method `difference`: how much longer did the first group sleep, on average? What type does it give back?

Work in `exercises/src/main/java/jquanta/maths/exercises/statistics/TwentyTries.java`.

<details>
<summary>The answer</summary>

```java
record Experiment(Sample<Duration> withFood,
                  Sample<Duration> without) {

    Duration difference() {
        return withFood.mean().subtract(without.mean());
    }
}
```

It's a `Duration`, because the mean of durations is a duration. The difference is almost never exactly zero. In our first experiment, it was 10 minutes.

</details>

## Step 2: can this be luck?

One group slept 10 minutes longer. Does the banana help, or is it luck? You can find out without a formula.

Suppose that the banana does nothing. Then it doesn't matter who was in which group. So write the 30 nights on cards, shuffle them, and make two new groups of 15. How large is the difference now? Do that 5000 times. How often is it at least as large as in the real experiment, in one direction or the other?

That part is the **p-value**. Write a method `pValue`, that gives back a `Probability`.

<details>
<summary>Hint</summary>

`Collections.shuffle(list, random)` shuffles a list, and `list.subList(0, 15)` gives you the first 15. Compare two durations without their sign: `one.abs().ge(other.abs())`. The name `ge` is short for *greater or equal*.

</details>

<details>
<summary>The answer</summary>

```java
Probability pValue(int times, Random random) {
    int asLarge = 0;
    for (int i = 0; i < times; i++) {
        Duration luck = shuffle(random).difference();
        if (luck.abs().ge(difference().abs())) {
            asLarge++;
        }
    }
    return Probability.of(asLarge, times);
}
```

For the first food, we get 57.5%. So luck alone gives a difference like this more than half of the time. You learned nothing about bananas.

</details>

If the p-value is below **5%**, people call the result *significant*. The British statistician Ronald Fisher suggested that limit a hundred years ago, and many scientists still use it.

## Step 3: twenty foods

A banana does nothing, so try something else. Do your experiment for 20 kinds of food, each with new students. Do you find something?

<details>
<summary>The answer</summary>

We did! With `new Random(11)`, food 18 makes you sleep **53 minutes** longer, with a p-value of only **0.2%**. Nineteen others do nothing.

You could write an article about food 18 now, and it would be nonsense. We know that, because no food does anything here. Your own program may find another food, or two, or none.

</details>

## Step 4: how often does that happen?

If one food does nothing, how often is it significant? And if you try 20 foods, how often is *at least one* of them significant? Do the whole study 5000 times.

Your shuffling is slow for that. The library has a faster way, with a formula: `WelchTest.pValue(one, other)`. Check first if it gives about the same answer as yours.

You can also calculate it. `Probability` has a method that you need.

<details>
<summary>The answer</summary>

One food is significant in about **5%** of the cases. That's what the limit means.

With 20 foods, it's about **64%**! And calculated:

```java
new Probability(0.05).atLeastOnce(20)
```

That's 64.2%, so about **65%**. Most of the time, you find something that isn't there.

</details>

This is called **p-hacking**, if somebody does it on purpose and only tells about the one that worked. Often nobody does it on purpose. Twenty groups of scientists can each try one food. One of them finds something, and only that one is in the news.

## Step 5: a better way

What can you do about it? Try both of these:

1. Be stricter: divide the limit by the number of foods, so 5% ÷ 20 = 0.25%.
2. Do the experiment again with new students, but only for the winner.

<details>
<summary>The answer</summary>

1. The chance to find something that isn't there is **4.9%** again. This is the *Bonferroni correction*.
2. The winner is significant again in only **5%** of the cases. So a second experiment stops most of the nonsense.

![With a limit of 5%, the line goes up to 95% for 60 foods. With the limit divided by the number of foods, the line stays at 5%](tries.png)

But the first one has a price: if a food really does a little bit, you miss it more often. And food 18, with 0.2%, would still pass. That's why it's best to do both.

</details>

## Step 6: stop when you like it

Here is another way to cheat, and it looks completely innocent. You test only *one* food, and it does nothing. After every 10 students in each group, you look at the p-value. Is it below 5%? Then you stop, and you are happy. If not, you ask 10 more, up to 100.

How often do you find something?

<details>
<summary>The answer</summary>

In about **19%** of the cases, almost four times as often as the 5% that you think. Every look is a new chance to be lucky.

So decide *before* you begin how many people you ask. Many scientists now write down their plan first, where everybody can read it.

</details>

## Step 7: chocolate

In 2015, newspapers in many countries wrote that chocolate helps you lose weight. There was a real experiment, with 15 people. The journalist John Bohannon had set it up to show how easy it is to fool everybody. The team measured **18 things**: weight, sleep, cholesterol, and so on.

How large was the chance that at least one of them was significant?

<details>
<summary>The answer</summary>

`atLeastOnce(18)` gives **60.3%**. Bohannon also wrote that he had a 60% chance.

If it hadn't been the weight, the news would have been: chocolate makes you sleep better.

</details>

## How sure is this?

- **Exact:** the 64.2%, the 4.9% and the 60.3%, if the tests have nothing to do with each other.
- **From real sources:** the limit of 5%, and the experiment with chocolate.
- **Our choice:** the foods, the students and how long they sleep.

**Left out:**

- **Tests that belong together.** If you measure 18 things about the *same* people, they are connected. Somebody who sleeps badly may also be tired and eat more. Then the chance is different, but the problem stays.
- **Real nights.** In our world, everybody sleeps equally well on average. Real people are different, and that makes a small group even less sure.
- **Foods that work.** Here, we know that nothing works. A real scientist doesn't know that.

A significant result is not always nonsense! It's a reason to look again. If several experiments with many people all find the same, you can trust it.

## Extra challenges

- **A food that works:** let one food give you 30 minutes extra. How often do you find it, with 15 students in each group? And how many students do you need, to find it 80% of the time?
- **What does it mean?** the p-value of a food is 4%. Is the chance that it works 96%? Think of [Is the test right?](../../level-2/3_is_the_test_right/is_the_test_right.md)
- **How large?** `experiment.withFood().meanInterval(...)` tells more than only *significant* or not. What do you learn from it?

<details>
<summary>Some answers</summary>

- **A food that works:** with 15 students in each group, you find it only 35% of the time. For 80%, you need about 45 in each group. So a small experiment finds things that aren't there, *and* misses things that are.
- **What does it mean?** no! 4% is the chance of a result like this *if the food does nothing*. That's not the chance *that* it does nothing. If almost no food works, then most of the significant results are still luck.
- **How large?** You see how much you don't know. For our food 18, the mean is probably from 483 to 525 minutes with the food, and from 428 to 475 minutes without. Each mean can easily be 20 minutes wrong, so you don't know if the food does a little or a lot. But the truth in our world is 480 for both, and both intervals miss it! You chose the strangest of twenty experiments, so you also got the strangest luck.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The chocolate:** John Bohannon, [I fooled millions into thinking chocolate helps weight loss. Here's how](https://gizmodo.com/i-fooled-millions-into-thinking-chocolate-helps-weight-1707251800), 2015.
- **Trying many things:** [Multiple comparisons problem](https://en.wikipedia.org/wiki/Multiple_comparisons_problem) and [Data dredging](https://en.wikipedia.org/wiki/Data_dredging) on Wikipedia.
- **The limit of 5%:** [Statistical significance](https://en.wikipedia.org/wiki/Statistical_significance) on Wikipedia.
