# The queue that explodes

**Six more customers come to a shop every hour, and suddenly everybody waits more than twice as long. Nobody works slower. How can that happen?**

![Two shops with one cashier. In the first one, 48 customers come in an hour. In the second one, 54 customers come. How long is the queue?](queues.svg)

- **Level:** 3, from about 17 years old
- **Maths:** chance, a balance, and a sum that never ends
- **Java:** a simulation, and types with units: `Frequency` and `Duration`
- **You get:** an empty file, and fewer hints

A small shop has one cashier. Helping a customer takes one minute, on average. So the cashier can help 60 customers in an hour. Only 48 come, on average. That's easy, isn't it?

**Guess first:** how long do you wait, on average? **Not at all**, **15 seconds**, **1 minute** or **4 minutes**? And if 54 customers come?

## Step 1: without any luck

First, suppose that a customer comes exactly every 75 seconds, so 48 in an hour. And everybody needs exactly one minute. How long does somebody wait?

<details>
<summary>The answer</summary>

Nobody ever waits. When you arrive, the last customer left 15 seconds ago.

</details>

So a queue doesn't come from too much work. It comes from *luck*. In real life, nobody makes an appointment to buy bread. Three people come at once, and then nobody for five minutes.

Write a method `randomTime(Duration mean, Random random)`. If customers don't know about each other, the time between two of them is `mean` × −ln(1 − *u*), with a random number *u* between 0 and 1. Most of these times are short, and some are very long.

Work in `exercises/src/main/java/jquanta/maths/exercises/level3/TheQueueThatExplodes.java`.

<details>
<summary>The answer</summary>

```java
static Duration randomTime(Duration mean, Random random) {
    return mean.scaleBy(-Math.log(1 - random.nextDouble()));
}
```

Why 1 − *u*? `nextDouble()` can be exactly 0, but never 1. And the logarithm of 0 doesn't exist.

Where does the formula come from? If nobody has come yet, the chance that somebody comes in the next second is always the same. So the chance that you still wait after a time *t* gets smaller by the same factor every second: it's *e*<sup>−*t* / mean</sup>. Our formula turns that around.

</details>

## Step 2: a day that lasts for years

Now let customers come one by one. The time between them is random, with a mean of 75 seconds. How long it takes to help them is also random, with a mean of one minute. How long do they wait, on average? Take a few million customers.

<details>
<summary>Hint: you need only one number</summary>

You don't need a list of customers. Remember only for how long the cashier is still busy. When the next customer comes, some time has passed, so that number gets smaller, but never less than 0. That is exactly how long this customer waits. Then add the time that it takes to help them.

</details>

<details>
<summary>The answer</summary>

About **4 minutes**! The cashier has nothing to do for 12 minutes of every hour, and still you wait four times as long as it takes to help you.

The free minutes come at the wrong moment. You can't save them for later, when it's busy.

</details>

## Step 3: a little busier

What you need is how *busy* it is: the **load**. Calculate it from a `Frequency` and a `Duration`. What is its unit?

Then do the simulation for 30, 45, 48, 51, 54, 57 and 59 customers in an hour. Do you see a formula for the time that they wait?

<details>
<summary>Hint: 48 in an hour</summary>

`Duration.of(1 / 48.0, "h").reciprocal()` is a `Frequency` of 48 in an hour. And `arrivals.multiply(service)` has no unit left: something per second, times seconds. So Java gives you a `Dimensionless`, and `.si()` is its number.

You don't have to think about hours and minutes. With two plain numbers, 48 × 1 looks fine, and it's wrong.

</details>

<details>
<summary>The answer</summary>

| Customers in an hour | Load | Waiting |
|---|---|---|
| 30 | 50% | 1 minute |
| 45 | 75% | 3 minutes |
| 48 | 80% | 4 minutes |
| 51 | 85% | 5.7 minutes |
| 54 | 90% | **9 minutes** |
| 57 | 95% | 19 minutes |
| 59 | 98% | 59 minutes |

Waiting = service × load ÷ (1 − load)

The last part, 1 − load, is the part of the time in which nothing happens. Go from 80% to 90%, and you *halve* it. So the wait about doubles. The free time of the cashier looks like a waste of money, but it is what keeps the queue short.

Your simulation is probably not exact for 59 customers. The queue goes up and down so slowly there that even a million customers are too few.

</details>

## Step 4: why?

Now without a simulation. Take *n* as the number of customers inside: waiting, or being helped. If you look at a random moment, what is the chance of 0, 1, 2 and more customers?

Look at the step between *n* and *n* + 1 customers. How often does it go up, and how often down? In the long run, that must be equally often.

<details>
<summary>Hint</summary>

It goes up if somebody comes while there are *n*. It goes down if somebody leaves while there are *n* + 1. Call the chances *p*<sub>*n*</sub> and *p*<sub>*n* + 1</sub>:

arrivals × *p*<sub>*n*</sub> = *p*<sub>*n* + 1</sub> ÷ service

</details>

<details>
<summary>The answer</summary>

So *p*<sub>*n* + 1</sub> = load × *p*<sub>*n*</sub>. Every next chance is smaller by the same factor. All chances together must be 1, so *p*<sub>0</sub> = 1 − load.

The average number of customers inside is then 0 × *p*<sub>0</sub> + 1 × *p*<sub>1</sub> + 2 × *p*<sub>2</sub> + … This sum never ends, but it has an answer: **load ÷ (1 − load)**. With 80%, that's exactly 4 customers.

</details>

And how do you get from customers to minutes? With a law that is almost too simple:

customers inside = arrivals × time inside

Check the units! Why must this be true? And how long are customers inside, with 48 in an hour?

<details>
<summary>The answer</summary>

Suppose that everybody pays one euro for every minute that they are inside. You can count that money in two ways. Every minute, you get one euro from each customer who is inside. Or you let everybody pay at the end: then you get, for every customer who comes, their whole time in euros. In the long run, it's the same money.

It's **Little's law**. John Little proved it in 1961, and it works for every shop, every hospital and every website, whatever the luck looks like.

There are 4 customers inside, and 0.8 come in a minute. So they are inside for 4 ÷ 0.8 = 5 minutes: 4 minutes waiting, and 1 minute at the cashier. That is the same as your simulation.

</details>

## Step 5: one line or two?

The shop gets twice as many customers, 96 in an hour, and a second cashier. Which one is better?

- **Two lines:** each cashier has their own line, and half of the customers
- **One line:** everybody stands in one long line, and the first one goes to the cashier who is free

One line looks much longer. How long do you wait in both shops? Change your simulation, so that it works for more cashiers.

<details>
<summary>The answer</summary>

- **Two lines:** 4 minutes, because each of them is just the shop of step 2.
- **One line:** **1.8 minutes**. That's less than half!

Both cashiers work as hard as before. But with two lines, it can happen that one cashier has nothing to do, while people are waiting for the other one. With one line, that never happens. Also nobody is unlucky behind a customer who is looking for coins.

In a real shop with two lines, people change to the other line if it's empty, so the difference is smaller.

</details>

## Step 6: a hospital that is 85% full

You sometimes read that a hospital should never be more than 85% full. Is there something special about that number?

For more servers, the formula is much longer. The Danish mathematician Agner Krarup Erlang found it for a telephone company in Copenhagen, and published it in 1917. Then it was about operators who connected calls. The library has it, and it doesn't care if a server is a cashier, an operator or a bed. You need the import `jquanta.maths.queues.WaitingLine`:

```java
Duration stay = Duration.of(7, "day");
Frequency patients = stay.reciprocal()
        .scaleBy(0.85 * beds);
WaitingLine line = new WaitingLine(patients, stay, beds);
```

Calculate `line.chanceToWait()` for 5, 10, 50 and 200 beds. All of them are 85% full. Then draw how long you wait in a shop with 1, 2 and 10 cashiers, for every load.

<details>
<summary>The answer</summary>

| Beds | Chance that there is no free bed |
|---|---|
| 5 | 65% |
| 10 | 53% |
| 50 | 19% |
| 200 | 1.5% |

![Three lines that stay low for a long time, and then go up steeply. With 1 cashier, that starts at about 70%, with 2 at about 80%, and with 10 only after 90%](load.png)

So 85% is fine for 200 beds, and terrible for 10. In a large group, good and bad luck cancel out.

The number comes from a study of 1999. The scientists built a hospital in the computer, just like you, and looked at its beds for emergencies. Under about 85%, there was little risk. Later, other scientists warned that you can't use that number for every hospital. You just saw why.

What is always the same is the *shape*. For a long time, nothing seems to happen, and then it goes up like a wall. So whoever says "last year we were 5% busier, and it was no problem" can be very wrong about this year.

</details>

## How sure is this?

- **From real sources:** the formulas, the law of Little, and the 85% of the hospital.
- **Our choice:** the shop, one minute for every customer, and patients who stay for a week.

**Left out:**

- **Busy hours.** Our shop is always equally busy. In a real shop, more people come at five o'clock than at ten.
- **Time to grow.** With a load of 98%, it takes many hours before the queue reaches its average. The shop closes before that.
- **People who leave.** If the line is too long, some people go home.
- **Real customers.** In our shop, some need only a second, and some need five minutes. In a real shop, there are probably fewer of those. Then you wait less: between 2 minutes, as in the extra challenge, and our 4.
- **Patients who can wait.** An operation can sometimes wait for a day. An accident can't.

For our shop, the formulas are exact. For a real shop, the minutes can be very different. But the shape stays the same: the last few percent cost the most time.

## Extra challenges

- **More than 100%:** what does `WaitingLine` do if 61 customers come in an hour, for one cashier? Why?
- **Only half of the luck:** customers come at random, but helping them always takes exactly one minute. How long do they wait now, with 48 in an hour?
- **Two slow ones, or a fast one:** what is better for 96 customers in an hour, two cashiers, or one who works twice as fast? Look at the wait, and also at the whole time inside.
- **Not the mean:** how many of the customers in the shop with 48 in an hour wait longer than 10 minutes? Use `chanceToWaitLongerThan`.

<details>
<summary>Some answers</summary>

- **More than 100%:** it refuses. The queue would grow forever, so there is no average.
- **Only half of the luck:** 2 minutes, so exactly half.
- **Two slow ones, or a fast one:** you wait a bit longer for the fast one, 2 minutes and not 1.8. But then you are helped in half a minute, so together it's 2.5 minutes and not 2.8.
- **Not the mean:** 11%.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Erlang and the telephones:** [Agner Krarup Erlang](https://en.wikipedia.org/wiki/Agner_Krarup_Erlang) on Wikipedia.
- **The formulas:** [M/M/1 queue](https://en.wikipedia.org/wiki/M/M/1_queue) and [M/M/c queue](https://en.wikipedia.org/wiki/M/M/c_queue) on Wikipedia. That is how they are called in books.
- **Little's law:** [Little's law](https://en.wikipedia.org/wiki/Little%27s_law) on Wikipedia.
- **85%:** Adrian Bagust, Michael Place and John Posnett, [Dynamics of bed use in accommodating emergency admissions](https://pmc.ncbi.nlm.nih.gov/articles/PMC28163), in the British Medical Journal, 1999. And the warning: [Myths of ideal hospital occupancy](https://www.mja.com.au/journal/2010/192/1/myths-ideal-hospital-occupancy), in the Medical Journal of Australia, 2010.

This was the last exercise of level 3. You've come a long way! There is more on the tab [Themes](../../../../index.html#themes): color, statistics, networks and information.
