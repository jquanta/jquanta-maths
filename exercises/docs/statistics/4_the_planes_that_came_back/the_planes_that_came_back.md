# The planes that came back

**Planes come back from a flight with many holes in their wings, and almost none in their engines. You can make one part stronger. Which one?**

![A plane from above, with many red holes in the wings and the body, and almost none in the two engines](plane.svg)

- **Level:** 2, from about 15 years old
- **Maths:** parts of a whole, and what is missing from your numbers
- **Java:** `enum`, lists, a simulation
- **You get:** an empty file

In the Second World War, many planes of the Allies were shot down. Armor protects a plane, but it's heavy, so you can't put it everywhere. Abraham Wald, a mathematician who had fled to America, thought about the holes in the planes that came back.

Guess first: which part would you make stronger?

## Step 1: a plane

Our plane has four parts. Nobody can aim at one part, so a large part is hit more often. And one hit in an engine is much worse than one in a wing. We invented the numbers:

| Part | Size | One hit here is the end |
|---|---|---|
| Wings | 40% | 2% |
| Body | 35% | 4% |
| Tail | 15% | 6% |
| Engines | 10% | 50% |

Make an `enum` for the parts, with two `Probability` values for each of them.

Work in `exercises/src/main/java/jquanta/maths/exercises/statistics/ThePlanesThatCameBack.java`.

## Step 2: a million flights

Let a million planes fly. Each of them gets from 0 to 5 hits, and every number is equally likely. For every hit, choose a part, and find out if the plane still flies. Remember where all the holes are, and if the plane came back.

Which part of the planes comes back?

<details>
<summary>Hint: choose a part</summary>

Pick a number from 0 to 1, and take away the size of each part, one after the other. Where you get below zero, that's the part.

```java
double place = random.nextDouble();
for (Part part : Part.values()) {
    place -= part.size.value();
    if (place < 0) {
        return part;
    }
}
return Part.ENGINES;
```

The last line is only for a tiny rounding mistake.

</details>

<details>
<summary>The answer</summary>

About **82%** comes back.

</details>

## Step 3: count the holes

Now you are at the airport. You can only see the planes that came *back*. Which part of all their holes is in the wings, the body, the tail and the engines? Compare that with the size of each part.

<details>
<summary>The answer</summary>

| Part | Size | Holes in the planes that came back |
|---|---|---|
| Wings | 40% | 42.7% |
| Body | 35% | 36.5% |
| Tail | 15% | 15.3% |
| Engines | 10% | **5.4%** |

The engines have only half as many holes as you expect. So are they safe? No! The holes *are* there, but in the planes that you don't see. Count the holes in **all** planes, and the engines have 10%, exactly their size.

So make the **engines** stronger. A hole in the wing of a plane that came back tells you: a plane can fly with a hole here.

</details>

## Step 4: calculate what you can't see

Can you find out how dangerous a hit is, with only the planes that came back? You know one more thing: how many planes left, and that every number of hits from 0 to 5 is equally likely.

Look only at the planes that came back with exactly *one* hole. How many planes got one hit in the engines? How many of those do you see?

<details>
<summary>Hint</summary>

Of the million planes, 1 out of 6 got one hit. And 10% of those hits were in the engines. That's about 16,667 planes.

</details>

<details>
<summary>The answer</summary>

| Part | One hit is the end, says your calculation |
|---|---|
| Wings | 1.8% |
| Body | 4.0% |
| Tail | 6.4% |
| Engines | 49.8% |

That's almost exactly the table of step 1! The planes that are missing tell you the most, as long as you know that they are missing.

</details>

This mistake has a name: **survivorship bias**. You only look at the ones that survived.

## Step 5: how good is an investment fund?

It also happens with money. An investment fund buys parts of companies for its customers. An advertisement says: "Our funds made 7% per year, during the last 15 years." Is that good?

Start 1000 funds. They all do the same thing: every year they make 5% on average, plus luck, `0.10 * random.nextGaussian()`. So no fund is better than another one. But every year, the bank closes the worst 5 out of 100, looking at all years until then.

After 15 years, how much did the funds that still exist make per year? And all funds, with the closed ones too?

<details>
<summary>The answer</summary>

The funds that still exist made **7.0%** per year. All funds together made **5.0%**, exactly what we put in.

![The line of the funds that still exist is above the line of all funds in every year. In the first years, the difference is the largest](funds.png)

Nobody lied in the advertisement. But 531 funds are gone, more than half, and it doesn't mention them.

In the chart, the difference is large in the first years. A fund with bad luck at the start didn't live long enough to be in the advertisement.

</details>

## Step 6: find it yourself

What is missing in each of these?

1. "Old buildings are so beautiful. In the past, people built much better."
2. "This famous singer left school at 16, so you don't need school."
3. "All customers in our survey are happy with us."

<details>
<summary>The answer</summary>

1. The ugly and bad buildings, because somebody took them down long ago.
2. All the others who left school to become a singer, and never became famous.
3. The people who were unhappy. They are no longer customers.

Always ask: **who can I not see?**

</details>

## Extra challenges

- **Armor:** it makes the chance that a hit is the end 4 times smaller, for one part. How many planes come back, for each choice?
- **Good luck:** take the 10 best funds of your 15 years. How much do they make in the *next* 5 years?

<details>
<summary>Some answers</summary>

- **Good luck:** about 5% per year, like all others. It was luck, so it doesn't stay. The next exercise is about that.

</details>

## How sure is this?

The story about the holes in the wings is famous, but a part of it is a legend. Wald really wrote about how to find out where planes are weak, using only those that came back. But his texts don't say what the army should do. And the well-known picture of a plane with red dots was made much later. Our numbers are invented, and real planes don't get a neat 0 to 5 hits.

Real funds do disappear, and mostly the bad ones. How much that changes the average is different for every country and time.

## Where this comes from

- **What Wald did, and what we don't know:** [The Legend of Abraham Wald](https://www.ams.org/samplings/feature-column/fc-2016-06) by the American Mathematical Society.
- **The mistake:** [Survivorship bias](https://en.wikipedia.org/wiki/Survivorship_bias) on Wikipedia, also about funds.
- **Our choice:** all numbers of the plane and the funds.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

**Next:** [Does the camera work?](../5_does_the_camera_work/does_the_camera_work.md)
