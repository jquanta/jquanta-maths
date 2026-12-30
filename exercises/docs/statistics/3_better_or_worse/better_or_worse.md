# Better or worse?

**One treatment is better for people with a small kidney stone. It is also better for people with a large one. But for all people together, it is worse. How is that possible?**

![Two scoreboards. For small stones and for large stones, the operation wins. For everybody together, the keyhole wins](scoreboard.svg)

- **Level:** 2, from about 15 years old
- **Maths:** percentages, weighted averages
- **Java:** a type in a type, `Probability`
- **You get:** an empty file

A kidney stone is a hard little stone in your body, and it can hurt a lot. In 1986, doctors in London compared ways to remove it. We look at two of them:

- **Operation:** the doctor makes a large cut.
- **Keyhole:** the doctor makes a very small cut, and works through that.

These are real patients. "Helped" means that the stone was gone, or almost gone, after three months:

| | Operation | Keyhole |
|---|---|---|
| Small stones | helped 81 of 87 | helped 234 of 270 |
| Large stones | helped 192 of 263 | helped 55 of 80 |

**Guess first:** you have a kidney stone, but you don't know how large it is. You only have the numbers in the picture. What do you choose: **the operation**, **the keyhole**, or **it doesn't matter**?

## Step 1: which one is better?

Make a type `Result`, with how many patients there were and how many of them were helped. Which results are impossible? Give it a method `success`, that gives back a `Probability`.

Which treatment is better for small stones? And for large ones?

Work in `exercises/src/main/java/jquanta/maths/exercises/statistics/BetterOrWorse.java`.

<details>
<summary>The answer</summary>

| | Operation | Keyhole |
|---|---|---|
| Small stones | **93.1%** | 86.7% |
| Large stones | **73.0%** | 68.8% |

The operation is better for both.

</details>

## Step 2: all patients together

Now forget how large the stones were. Give `Result` a method `plus`, and add the small and the large stones together. Which treatment is better now?

<details>
<summary>The answer</summary>

```java
Result plus(Result other) {
    return new Result(helped + other.helped,
            patients + other.patients);
}
```

| | Operation | Keyhole |
|---|---|---|
| Everybody | helped 273 of 350, so 78.0% | helped 289 of 350, so **82.6%** |

Now the keyhole is better! Check your program if you like, but there is no mistake in it.

</details>

## Step 3: who got which treatment?

Make a type `Treatment`, with a `Result` for small stones and one for large stones. Which part of its patients had a *large* stone? Calculate it for both treatments. Do you see now what happened?

<details>
<summary>The answer</summary>

Of the patients with the operation, **75.1%** had a large stone. With the keyhole, that was only **22.9%**.

A large stone is more difficult, whatever you do. The doctors gave most of the difficult patients the operation. So the operation looks bad because it got the difficult work, not because it works badly.

It's like two students who do a test. One gets the difficult questions, and the other one the easy questions. You can't just compare their grades.

</details>

## Step 4: a fair comparison

What if both treatments got the *same* patients? Write a method `successWith`, that gets the part of the patients with a large stone. It tells how often the treatment would help then.

Use the mix of all 700 patients together. Which treatment wins?

<details>
<summary>Hint</summary>

It helps if you have a large stone *and* it works for a large stone, or if you have a small one *and* it works for a small one. `Probability` has `and` and `not`.

</details>

<details>
<summary>The answer</summary>

```java
Probability successWith(Probability largeStones) {
    double large = largeStones.and(this.large.success()).value();
    double small = largeStones.not().and(this.small.success()).value();
    return new Probability(large + small);
}
```

Of all patients, 49.0% had a large stone. With that mix, the operation helps **83.3%** and the keyhole **77.9%**. So in a fair comparison, the operation wins, just as in step 1.

</details>

## Step 5: see it in one picture

Draw a [chart](../../charts_and_drawings.md). From left to right is the part of the patients with a large stone, from 0% to 100%. Upwards is how often it helps. Draw a line for each treatment, and a dot for the real patients.

<details>
<summary>The answer</summary>

![Two lines that go down. The line of the operation is always above the line of the keyhole. But the dot of the operation is far to the right, and lower than the dot of the keyhole on the left](two_lines.png)

The line of the operation is *always* higher. But its dot is far to the right, where all patients are difficult. So the dot is lower than the one of the keyhole.

If you only see the two dots, you choose the wrong treatment.

So what do you choose if you don't know how large your stone is? It's small or it's large, and in both cases **the operation** wins.

</details>

This is called **Simpson's paradox**, after the British statistician Edward Simpson.

## Step 6: always split?

So must you always split people into groups? Look at this example, which we invented. A medicine lowers your blood pressure, and that's how it prevents a heart attack. You split the patients: those with a high and those with a low blood pressure *after* the medicine. In each group, the medicine seems to do nothing. Is it useless?

<details>
<summary>The answer</summary>

No! The medicine works *because* it moves people from the group "high" to the group "low". If you split by that, you hide exactly what it does.

- The size of the stone was there **before** the treatment, and it changed which treatment you got. So split.
- The blood pressure came **after** the medicine, because of it. So don't split.

Numbers alone can't tell you which of the two it is. You have to know how it works.

</details>

## How sure is this?

- **From real sources:** the 700 patients, their stones, and how many of them were helped.
- **Our choice:** the example with the blood pressure.

**Left out:**

- **How the doctors chose.** Maybe the two groups were different in other ways too, that nobody wrote down.
- **Luck.** The difference is small enough to be partly luck.
- **Everything else that matters to a patient.** A large cut hurts more, and heals more slowly.
- **Today.** This was in 1986. Now there are other treatments.

So the paradox is real, but it doesn't prove that the operation is better. If you ever have a kidney stone, ask your doctor, and not this page.

## Extra challenges

- **Your own paradox:** Ann and Ben shoot at a goal, on Saturday and on Sunday. Ann is better on both days, but Ben is better in the whole weekend. Can you find numbers for that, with 10 shots for each of them? Let your program check it.
- **Chance decides:** what would happen if the doctors tossed a coin for every patient? Simulate it, with the four percentages of step 1.
- **Look for it:** in a town, the mean income of people with a diploma goes down, and so does the mean income of people without one. Can the mean of everybody go up?

<details>
<summary>Some answers</summary>

- **Your own paradox:** Ann scores 1 of 1 and 3 of 9, and Ben scores 8 of 9 and 0 of 1. Ann has 4 goals, and Ben has 8.
- **Chance decides:** both treatments get about the same patients. With 700 patients, the operation now wins in about 96% of the studies, also without splitting. That's why good studies let chance decide.
- **Look for it:** yes, if many more people get a diploma.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The patients:** C. R. Charig and others, [Comparison of treatment of renal calculi by open surgery, percutaneous nephrolithotomy, and extracorporeal shockwave lithotripsy](https://pmc.ncbi.nlm.nih.gov/articles/PMC1339981/), British Medical Journal, 1986.
- **The table for small and large stones:** [Simpson's paradox](https://en.wikipedia.org/wiki/Simpson%27s_paradox) on Wikipedia, and Julious and Mullee, [Confounding and Simpson's paradox](https://pmc.ncbi.nlm.nih.gov/articles/PMC2541623/), British Medical Journal, 1994.

**Next:** [The planes that came back](../4_the_planes_that_came_back/the_planes_that_came_back.md)
