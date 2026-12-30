# Whispers from Voyager

**A spacecraft is so far away that its radio is only a whisper in the noise. You can't ask it to repeat something, because the answer takes two days. How do you still get a perfect picture?**

![A spacecraft sends 1011. The radio wave gets weaker and disappears in the noise. The Earth hears 1001](voyager.svg)

- **Level:** 3, from about 17 years old
- **Maths:** chance, what reliability costs, and the limit of Shannon
- **Java:** an `interface` with different codes behind it, a simulation, a chart
- **You get:** an empty file, and fewer hints

Voyager 1 left the Earth in 1977. In November 2026, it was the first thing made by people that was one light-day away: 25.9 billion kilometers. In [Steal speed from Jupiter](https://jquanta.dev/physics/exercises/docs/level-3/16_steal_speed_from_jupiter/steal_speed_from_jupiter.html), you can calculate how it got so fast. This exercise is about how it talks to us.

Do [A message that repairs itself](../5_a_message_that_repairs_itself/a_message_that_repairs_itself.md) first. Here, you use that code again, and it comes from the library.

**Guess first:** on the way to you, 5 of every 100 bits arrive wrong. You want almost no mistakes at all. How many bits do you have to send at least, for every bit of your message: **1.4**, **7** or **100**?

## Step 1: how long does it take?

One picture of Voyager has 800 by 800 dots, and 8 bits for each dot. From far away, it usually sends 160 bits per second. In types with units, that is a `Frequency` of 160 Hz.

How long does one picture take? And how long is the radio signal on its way? It goes with the speed of light, 299,792 km/s. What happens to these times if you say everything three times?

Work in `exercises/src/main/java/jquanta/maths/exercises/information/WhispersFromVoyager.java`.

<details>
<summary>The answer</summary>

| | |
|---|---|
| Bits in one picture | 5,120,000 |
| To send it | 8.9 hours |
| To send it three times | 26.7 hours |
| On its way | 24.0 hours |

"Sorry, can you say that again?" takes 24 hours to get there, and the answer takes 24 hours to come back. So Voyager has to send enough the first time. But every extra bit costs time. That's what this exercise is about: how do you get the most out of every extra bit?

</details>

## Step 2: how much is wrong?

The library has the connection, and two codes:

```java
NoisyChannel channel =
        new NoisyChannel(new Probability(0.05));
ErrorCorrection three = new RepetitionCode(3);
ErrorCorrection hamming = HammingCode.SEVEN_FOUR;
```

In our model, 5% of all bits arrive wrong. Every [`ErrorCorrection`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/information/ErrorCorrection.java) can `encode` and `decode`. And `bandwidth()` tells how many bits you send for each bit of the message.

Write a method `wrong(ErrorCorrection code, NoisyChannel channel, Random random)`. It sends about a million random bits, and tells which part of them is still wrong after the repair. Try it with 1, 3, 5 and 7 times.

<details>
<summary>Hint: the size of your message</summary>

Hamming(7,4) needs a message that you can divide by 4. For the codes in the next step, you also need 11 and 26. So take 4 × 11 × 26 × 1000 bits.

</details>

<details>
<summary>The answer</summary>

| Said | Wrong, in a million bits |
|---|---|
| Once | 50,000 |
| 3 times | 7200 |
| 5 times | 1160 |
| 7 times | 190 |

You can check the second one on paper. With three times, it goes wrong if two or three of them are wrong: 3 × 0.05² × 0.95 + 0.05³ = 0.00725.

</details>

## Step 3: longer blocks

`new HammingCode(3)` is the code with 7 bits. With `new HammingCode(4)`, you send 15 bits for every 11, and with 5, you send 31 for every 26. So they cost less and less. Are they also better? Put them all in one table, with their `bandwidth()`. Try it with noise of 1% too.

<details>
<summary>The answer</summary>

| Code | Bits that you send | Wrong with 5% noise | Wrong with 1% noise |
|---|---|---|---|
| None | 1 | 50,000 | 10,000 |
| Hamming(31,26) | 1.19 | **53,000** | 3700 |
| Hamming(15,11) | 1.36 | 37,000 | 2000 |
| Hamming(7,4) | 1.75 | 20,000 | 870 |
| 3 times | 3 | 7200 | 300 |

Look at the second row. With 5% noise, this code makes it *worse* than doing nothing! A block of 31 bits then has 1.6 mistakes on average, and it can repair only one. With 1% noise, it's a bargain: 19% more bits, and only a third of the mistakes.

So there is no best code. First you have to know how much noise there is.

</details>

## Step 4: two codes together

Hamming is good if there is little noise. Saying it three times also works if there is a lot. Can you use both? First encode with Hamming, and then say every bit of the result three times. The receiver goes the other way around.

Make a type for it, that is an `ErrorCorrection` itself:

```java
record Both(ErrorCorrection outer, ErrorCorrection inner)
        implements ErrorCorrection {
```

Then your method `wrong` works for it, without any change. Compare it with saying it 5 times.

<details>
<summary>The answer</summary>

```java
public Bits encode(Bits message) {
    return inner.encode(outer.encode(message));
}

public Bits decode(Bits received) {
    return outer.decode(inner.decode(received));
}
```

| Code | Bits that you send | Wrong with 5% noise |
|---|---|---|
| 5 times | 5 | 1160 |
| Hamming(7,4) and 3 times | 5.25 | **450** |

For almost the same price, you have less than half of the mistakes. The inner code brings the noise down from 5% to 0.7%, and there Hamming is at its best.

This is what Voyager does too. It uses two codes, one inside the other.

</details>

## Step 5: the limit

To get fewer mistakes, you had to send more and more. So for *no* mistakes, you would have to send forever. Everybody thought so. In 1948, Claude Shannon proved that they were wrong.

Every connection has a **capacity**: the information that one bit can carry. If you stay below it, there is a code that makes as few mistakes as you want. The capacity depends only on the noise. For a chance *p* that a bit flips, it is 1 minus the entropy of a coin that lands on heads with that chance. The library can do it: `channel.capacity()`.

How many bits do you need at least for every bit of your message, with noise of 1%, 5% and 10%? Draw a [chart](../../charts_and_drawings.md) with all your codes for 5%, and this limit as a vertical line.

<details>
<summary>Hint: a chart from 50,000 to 190</summary>

On a normal axis, you only see the largest numbers. Take the power of ten: `Math.log10`. Then 5 is a hundred thousand mistakes in a million bits, 4 is ten thousand, and 3 is a thousand.

</details>

<details>
<summary>The answer</summary>

The limit is 1 divided by the capacity:

| Noise | Bits that you need for every bit |
|---|---|
| 1% | 1.09 |
| 5% | **1.40** |
| 10% | 1.88 |

![A chart with the number of bits on one axis, and the mistakes on the other. Saying it again is a long line that goes down slowly. Two codes together are a bit lower. The limit of Shannon is a vertical line at 1.4, far to the left of the best codes](price.png)

You sent 7 bits for every bit, and still had 190 mistakes in a million. Shannon says that **1.4** bits are enough for *almost none at all*. All our codes are very far from what is possible.

Shannon proved that such codes exist, but he didn't say how to make them. It took people until the 1990s to get really close. The trick is to use very long blocks. The codes in your phone and your wifi do that.

</details>

## Step 6: choose for Voyager

You are the engineer. Suppose that in a picture of 5,120,000 bits, at most 1000 bits may be wrong. The noise is 1%. Which of your codes do you take, and how long does one picture take?

<details>
<summary>The answer</summary>

1000 in 5,120,000 is about 195 in a million. Hamming(7,4) is not good enough, with 870. Saying it three times isn't either, with 300. Two that are:

| Code | Bits that you send | Wrong, in a million | One picture |
|---|---|---|---|
| 5 times | 5 | 10 | 44 hours |
| Hamming(15,11) and 3 times | 4.09 | 2 | 36 hours |

So the two codes together win again: fewer mistakes, and you save 8 hours for every picture.

Did you find other numbers? In a million bits, there are only a few mistakes left, and they often come in small groups. So your simulation gives something else every time. We calculated these two: try all 2¹⁵ ways in which a block can arrive, and multiply the mistakes of each by its chance.

The real engineers had this problem as well. At Jupiter and Saturn, Voyager used a code with one extra bit for every bit of the message. On the way to Uranus, Voyager 2 switched to a better one, Reed-Solomon, that needs only one extra bit for every five. It was already on board, as an experiment. They also taught the spacecraft to make the pictures smaller first, by sending only the *difference* between two dots next to each other. So they first took out what you can predict, as in [One dot for E](../4_one_dot_for_e/one_dot_for_e.md), and then put in something that protects.

</details>

## How sure is this?

- **Exact:** the limit of Shannon, for this kind of noise. That is proved.
- **From real sources:** the distance, the speeds, and the codes that Voyager used.
- **Our choice:** noise of 1%, 5% and 10%, and the 1000 wrong bits in a picture. They are not measurements of Voyager.

**Left out:**

- **How sure you are about a bit.** Our noise is simple: every bit has the same chance to flip. A real receiver also knows which bits it doubts, and uses that. So a real code is better than ours.
- **The first code of Voyager,** on the inside. It's a *convolutional* code. It sends two bits for every bit, and always looks at the last seven.
- **Other speeds.** Near Jupiter, it was more than 100,000 bits per second, and far away it's 160. So Voyager 1 never sent a picture at that speed. Its cameras have been off since 1990.

So our hours for one picture are only good for comparing codes. And Voyager itself still surprises everybody. In November 2026, it suddenly sent a signal without data. In December, the data came back.

## Extra challenges

- **Nested:** can you put a code inside `Both` that is a `Both` itself? What do you get?
- **What does a bit cost?** For noise from 0% to 50%, draw a chart of the limit. What happens at 50%, and why?
- **More than half:** what is the capacity if 90% of the bits arrive wrong? Think first.

<details>
<summary>Some answers</summary>

- **Nested:** yes, because `Both` is an `ErrorCorrection` too. But it isn't always a good idea. Say every bit three times, and the result three times again. That's 9 bits for every bit, with 157 mistakes in a million for 5% noise. If you simply say it 9 times, you have only 33! With 9 votes, you need 5 wrong ones to lose. With three groups of three, 4 can be enough: two in one group, and two in another.
- **What does a bit cost?** With 40% noise, you need at least 34 bits for every bit, and with 45% it's 138. The line goes up without an end. If every bit is wrong half of the time, you could as well toss a coin. Then nothing helps.
- **More than half:** the same as for 10%: 0.53. If you know that 90% is wrong, simply flip everything.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **One light-day away:** [NASA's Voyager 1 makes history, reaching one light-day from Earth](https://www.jpl.nasa.gov/news/nasas-voyager-1-makes-history-reaching-one-light-day-from-earth/), by NASA, 2026.
- **The radio, the pictures and the codes:** Roger Ludwig and Jim Taylor, [Voyager telecommunications](https://csclub.uwaterloo.ca/~pbarfuss/Descanso4--Voyager.pdf), by JPL.
- **The limit:** [Noisy-channel coding theorem](https://en.wikipedia.org/wiki/Noisy-channel_coding_theorem) on Wikipedia.
- **The weeks without data:** [NASA's Voyager 1 sending data to Earth again](https://science.nasa.gov/blogs/voyager/2026/12/10/nasas-voyager-1-sending-data-to-earth-again/) and [NASA's Voyager 1 returns science data to Earth again](https://science.nasa.gov/blogs/voyager/2026/12/22/nasas-voyager-1-returns-science-data-to-earth-again/), by NASA, December 2026.

This was the last exercise about information. [Go back to all exercises](../../../../index.html).
