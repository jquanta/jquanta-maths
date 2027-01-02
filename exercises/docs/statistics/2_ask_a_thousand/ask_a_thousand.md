# Ask a thousand people

**The United States has 340 million people, and Denmark has 6 million. For a good poll, you ask 1000 people. In which of the two?**

![A small pan and a very large pan of soup, each with the same spoon](two_pans.svg)

- **Level:** 2, from about 15 years old
- **Maths:** chance, percentages, the margin of error
- **Java:** your own type, a simulation and a histogram
- **You get:** an empty file

Before an election, the news is full of polls. Somebody asks about 1000 people what they will vote, and says something about a whole country. Can that be right? And if one party is 2 points ahead, is it really winning?

**Guess first:** in Denmark, 1000 people are enough for a good poll. The United States has 57 times as many people. How many must you ask there, for a poll that is just as good: **1000**, **7500** or **57,000**?

## Step 1: one poll

In our country, exactly 40% of the people will vote for the Green party. In real life, nobody knows that number before the election. But we do, so we can check how good a poll is.

Make a type `Poll`, with how many people said yes and how many you asked. Give it a method `share`, that gives back a `Probability` from the library. Then write a method `ask`, that asks 1000 random people.

You don't ask anybody twice. So after every person, there is one less left.

Work in `exercises/src/main/java/jquanta/maths/exercises/statistics/AskAThousand.java`. Do the poll five times.

<details>
<summary>Hint: nobody twice</summary>

Remember how many people are left, and how many of *them* would say yes. The chance that the next one says yes is `yesLeft / left`.

```java
if (random.nextDouble() * left < yesLeft) {
    yes++;
    yesLeft--;
}
left--;
```

</details>

<details>
<summary>The answer</summary>

Our five polls say 40.3%, 39.5%, 37.7%, 40.3% and 38.9%. Yours are different. They are all a little bit wrong, and nobody made a mistake. It's only luck.

</details>

## Step 2: a small and a large country

How often is a poll good enough? Let's say: at most 3 points away from the truth, so from 37% to 43%. Do 10,000 polls of 1000 people, in each of these places:

- a village of 2000 people
- Denmark, with 6 million people
- the United States, with 340 million people

<details>
<summary>The answer</summary>

| | At most 3 points away |
|---|---|
| The village | 99.5% |
| Denmark | 95% |
| The United States | 95% |

There is **no difference** between Denmark and the United States, so **1000** is enough in both! Only the village is better, because there you ask half of all people.

</details>

Why? Think of soup. To know if it needs salt, you taste one spoon. It doesn't matter if the pan is small or large, as long as you *stir* well. For a poll, stirring means that everybody has the same chance to be asked.

Watch it happen with a `HistogramAnimation`, which shows your polls one by one:

```java
HistogramAnimation polls = new HistogramAnimation("Many polls");
polls.setBins(34, 46, 24);
polls.setExperiment(() -> 100 * ask(1000, DENMARK, TRUTH, random)
        .share().value());
polls.show();
```

## Step 3: the margin of error

You don't need 10,000 polls to know how good one poll is. There is a formula. In 95 out of 100 polls, the truth is at most this far away:

margin = 1.96 × √(share × (1 − share) ÷ asked)

The size of the country is not in it! Add a method `margin` to your `Poll`. How large is it for 100, 1000 and 10,000 people, if 40% say yes?

<details>
<summary>The answer</summary>

| People | Margin |
|---|---|
| 100 | 9.6 points |
| 1000 | 3.0 points |
| 10,000 | 1.0 points |

![A line that goes down steeply until about 1000 people, and then hardly at all](margin.png)

For a margin that is about 3 times smaller, you must ask 10 times as many people. That costs 10 times as much. So that's why so many polls stop at about 1000.

</details>

The library can do this for all kinds of measurements. Make a [`Sample`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/stats/Sample.java) with a 1 for every yes and a 0 for every no, and ask for `meanInterval(new Probability(0.95))`. Do you get the same?

<details>
<summary>The answer</summary>

Yes: from 0.370 to 0.430. You get a [`ConfidenceInterval`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/stats/ConfidenceInterval.java): two values, with the truth *probably* between them. The confidence is a `Probability`, so if you write 95 instead of 0.95, Java tells you.

</details>

## Step 4: a lead of 2 points

There are only two candidates now, and the race is exactly equal: 50% and 50%. How often does a poll of 1000 people say that one of them leads by 2 points or more, such as 51% against 49%?

<details>
<summary>The answer</summary>

In **55%** of the polls! So more often than not, the news can say that somebody leads, while nobody does.

If one candidate gets a point too much, the other one gets a point too little. So the margin of the *lead* is twice as large: about 6 points, and not 3.

</details>

## Step 5: a large poll that is wrong

Back to the Greens, who have 40%. You call a million people. But the voters of the Greens don't like to talk about it: only 8 out of 10 answer. All others do answer. What does your poll say?

<details>
<summary>The answer</summary>

About **35%**, and that is 5 points wrong. The margin for so many people is only 0.1 point, so it *looks* very precise.

More people don't help. You didn't stir the soup, and a larger spoon doesn't change that.

This really happened. In 1936, an American magazine got answers from 2.4 million people, and said that Alf Landon would win with 57%. But Franklin Roosevelt won, with more than 60%. The magazine had asked people with a car or a telephone, who were richer than most. And people who didn't like Roosevelt answered more often.

</details>

## How sure is this?

- **From real sources:** the formula for the margin, the poll of 1936, and how many people live in the two countries (rounded).
- **Our choice:** the village, the Greens, their 40%, and how many of them answer.

**Left out:**

- **The question.** How you ask it can push people to an answer.
- **People who don't tell the truth,** and people who change their mind before the election.
- **Repairs.** If too few young people answer, the makers of a poll can count each of them double. That helps, but only if they know what went wrong.

A margin of error only tells you about luck. So a real poll is less precise than its margin says.

## Extra challenges

- **A small party:** a party has 5% of the votes. How large is the margin for it, with 1000 people? Is that a lot?
- **Many polls:** take the mean of ten polls of 1000 people. How far away is that from the truth, usually? And does it help against step 5?
- **Your school:** how many of the 800 students must you ask, if your margin may be 5 points?

<details>
<summary>Some answers</summary>

- **A small party:** 1.4 points. That sounds small, but the party can have 3.6% or 6.4%, and that is almost twice as much.
- **Many polls:** it's as good as one poll of 10,000 people, so about 1 point. It doesn't help if all of them make the same mistake.
- **Your school:** 260 students, if about half of them say yes. For a whole country, you need 385. In a small school, every student that you ask is also one less that you don't know. So you may multiply the margin by √((people − asked) ÷ (people − 1)). For a country, that is almost exactly 1, so it changes nothing.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The margin of a lead:** [5 key things to know about the margin of error in election polls](https://www.pewresearch.org/short-read/2016/09/08/understanding-the-margin-of-error-in-election-polls/) by Pew Research Center.
- **The poll of 1936:** [The Literary Digest](https://en.wikipedia.org/wiki/The_Literary_Digest) on Wikipedia.
- **The formula:** [Margin of error](https://en.wikipedia.org/wiki/Margin_of_error) on Wikipedia.

**Next:** [Better or worse?](../3_better_or_worse/better_or_worse.md)
