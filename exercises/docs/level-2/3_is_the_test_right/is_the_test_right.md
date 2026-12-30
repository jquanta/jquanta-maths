# Is the test right?

**1 out of 100 people has an illness. A test finds 80% of them. You do the test, and it says: ill. How likely is it that you really are?**

![A paper from a laboratory with the result: positive. Next to it a person with a question mark](test.svg)

- **Level:** 2, from about 15 years old
- **Maths:** chance, if you know something already
- **Java:** your own type, a simulation and a chart
- **You get:** an empty file

The illness and the test are invented. These are all the numbers:

| | |
|---|---|
| People who are ill | 1% |
| The test finds somebody who is ill | 80% of the time |
| The test gives a false alarm for somebody who is healthy | 10% of the time |

If the test says that you are ill, we call that *positive*, although you may not feel very positive about it.

In a study, doctors got a question with these numbers.

**Guess first:** how likely is it that you are really ill? About **8%**, **50%**, **75%** or **80%**? Write it down.

## Step 1: a good test?

A test has two numbers, and they are easy to mix up. So give them names, in your own type:

```java
record MedicalTest(Probability findsIll, Probability falseAlarm) {
}
```

Use the `Probability` from the library. Work in `exercises/src/main/java/jquanta/maths/exercises/level2/IsTheTestRight.java`.

## Step 2: a million people

Simulate a million random people. Some of them are ill, and all of them do the test. Look only at the people with a *positive* test. Which part of them is really ill?

<details>
<summary>Hint: does it happen?</summary>

`random.nextDouble()` gives you a number from 0 to 1. It's less than 0.8 in 80% of the cases.

```java
static boolean happens(Probability probability, Random random) {
    return random.nextDouble() < probability.value();
}
```

</details>

<details>
<summary>The answer</summary>

Only about **7.5%**! So even with a positive test, you are most likely healthy.

Did you guess something like 75%? So did about 95 out of 100 doctors.

</details>

## Step 3: but why?

Take 1000 people, a pencil and some paper.

1. How many of them are ill? How many of those have a positive test?
2. How many are healthy? How many of those have a positive test?
3. So how many people have a positive test, and how many of those are ill?

<details>
<summary>The answer</summary>

![A thousand dots. 8 are red: ill and positive. 2 are black: ill, but missed. 99 are orange: healthy, with a false alarm. All others are gray](thousand.svg)

1. 10 are ill, and the test finds 8 of them.
2. 990 are healthy, and 99 of them get a false alarm.
3. 107 people have a positive test, and only 8 of them are ill. That's 8 ÷ 107 = 7.5%.

Almost everybody is healthy. So even a few mistakes about *healthy* people give many more alarms than all ill people together.

</details>

Now you see the mistake that almost all the doctors made. These two questions look the same, but they are not:

- You are **ill**. How likely is a **positive** test? 80%.
- Your test is **positive**. How likely is it that you are **ill**? 7.5%.

It's the same with: *you are a goalkeeper, so you probably play football*. Turn it around, and it's no longer true.

## Step 4: for every illness

Write a method `illIfPositive`, that gets how many people are ill, and a test. It gives back a `Probability`, without random numbers.

Then draw a chart with [`SimpleChart`](../../charts_and_drawings.md): from left to right how many people are ill, from 0% to 100%, and upwards how likely it is that you are.

<details>
<summary>Hint: the same as with the 1000 people</summary>

First calculate which part of *all* people is ill and has a positive test. For that, you need `and`. Then do the same for the healthy people. `not()` helps you there.

</details>

<details>
<summary>Hint: the chart</summary>

`import jquanta.common.charts.SimpleChart;`, and then you need `new SimpleChart("My title")`, `chart.addPoint("After one test", x, y)` for every point, and `chart.show()` at the end.

</details>

<details>
<summary>The answer</summary>

```java
static Probability illIfPositive(Probability ill, MedicalTest test) {
    double rightAlarms = ill.and(test.findsIll()).value();
    double falseAlarms = ill.not().and(test.falseAlarm()).value();
    return new Probability(rightAlarms / (rightAlarms + falseAlarms));
}
```

![A line that goes up steeply from 0 to 67% at 20% ill people, and then slowly to 100%](test_chart.png)

If 20% of all people are ill, a positive test is right in 2 out of 3 cases. So the same test is bad for a rare illness, and quite good for a common one.

That's why doctors don't test everybody for everything. First they ask where it hurts. People who already have a problem are more often ill, so the test tells you much more.

</details>

## Step 5: do it again

Your test was positive, so now you know that the chance is 7.5%, not 1%. You do another test, and it's positive again. How likely is it now?

You don't need a new method. Use your answer as the new start!

<details>
<summary>The answer</summary>

| Positive tests | Chance that you are ill |
|---|---|
| 1 | 7.5% |
| 2 | 39% |
| 3 | 84% |
| 4 | 98% |

Every test changes what you know. This way of thinking is called *Bayes' rule*, after Thomas Bayes. Computers use it to recognize spam, for example.

</details>

There is a catch. This is only right if the second test doesn't make the same mistake for the same reason. When could that go wrong?

<details>
<summary>The answer</summary>

Suppose that the test always gives a false alarm if you ate a certain kind of food. Then the second test is wrong as well, and you learn nothing new. That's why doctors often use *another kind* of test the second time.

</details>

## Step 6: and if it says: healthy?

How likely is it that you are ill, if your test is *negative*?

<details>
<summary>The answer</summary>

Only 0.2%: 2 out of 893 people. So this test is bad at telling you that you are ill, but very good at telling you that you are healthy. That can be useful as well!

</details>

## How sure is this?

- **From real sources:** the question for the doctors, and that about 95 out of 100 of them guessed around 75%.
- **Our choice:** the illness and the test. They are invented, but the numbers are the ones of that question.

**Left out:**

- **You.** A doctor doesn't only look at a test. Do you have pain? How old are you? Is somebody at home ill as well? All of that changes the chance.
- **Real tests.** Every real test has its own two numbers, and they are measured with real people. So they are never exact.

With our numbers, 7.5% is exact. For a real illness, it can be much lower or much higher. So if a result ever worries you, talk to a doctor. You know a good question now: *how often is this test wrong?*

## Extra challenges

- **A better test:** you may improve one thing. Either the test finds *everybody* who is ill, or it gives ten times fewer false alarms. Which one helps more?
- **Heads or tails:** with this test, how many people must be ill before a positive test is right exactly half of the time? Look at your chart first, and then find the exact answer.
- **A smoke detector** goes off when there is a fire, and also when you burn your toast. Choose your own numbers. How likely is a real fire, if it goes off? And should you still walk outside?

<details>
<summary>Some answers</summary>

- **A better test:** if it finds everybody, you go from 7.5% to only 9%. With ten times fewer false alarms, you go to 45%.
- **Heads or tails:** 1 out of 9 people, so about 11%. Take 900 people. 100 of them are ill, and the test finds 80. The other 800 are healthy, and 80 of them get a false alarm. So half of the alarms are right.
- **A smoke detector:** a real fire is not very likely, but still walk outside! It's not only about the chance, but also about what happens if you are wrong. A false alarm costs you a minute.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The study with the doctors:** [Confusion of the inverse](https://en.wikipedia.org/wiki/Confusion_of_the_inverse) on Wikipedia. It was about a tumor, with the same numbers.
- **The rule:** [Bayes' theorem](https://en.wikipedia.org/wiki/Bayes%27_theorem) on Wikipedia.

**Next:** [Find pi with random dots](../4_find_pi/find_pi.md)
