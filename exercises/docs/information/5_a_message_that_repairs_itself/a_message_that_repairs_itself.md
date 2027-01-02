# A message that repairs itself

**A QR code with a scratch on it still works. The phone repairs the part that it can't see. But how can you repair something, if you don't know what it was?**

![Three circles that overlap, with the bits of 0110011 in the seven parts. Every circle has an even number of ones](circles.svg)

- **Level:** 3, from about 17 years old
- **Maths:** even and odd, the binary system, and a proof by trying everything
- **Java:** [`Bits`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/information/Bits.java), methods that get a method, a picture made of pixels
- **You get:** an empty file, and fewer hints

In the 1940s, Richard Hamming could use a computer at his work only in the weekend, when nobody was there. The machine could see that something had gone wrong. Then it stopped his calculation, and went on with the next one. On Monday, he had nothing. He said: "Damn it, if the machine can detect an error, why can't it locate the position of the error and correct it?"

Then he found out how. Today, his idea is in the memory of large computers, and its descendants are in every QR code and every phone call.

**Guess first:** you send a picture with a code that can repair mistakes. On the way, a scratch destroys one seventh of all the bits. How much of the picture can you get back: **less than half**, **six sevenths** or **everything**?

## Step 1: even or odd

You want to send four bits: `1011`. If you send each of them three times, the receiver can take the majority. That works, but the message becomes three times as long.

One extra bit is much cheaper. Choose it so that the number of ones is even: `1011` has three ones, so you send `10111`. What does the receiver know if one bit flips? And if two flip?

<details>
<summary>The answer</summary>

If one bit flips, the number of ones is odd. So the receiver knows *that* something is wrong, but not *which* bit it is. This is what Hamming's machine could do. If two bits flip, the number is even again, and nobody notices anything.

</details>

## Step 2: three circles

One question, "is it even?", isn't enough. Ask it three times, about different groups. Look at the picture.

The seven parts have the numbers 1 to 7. Your four bits go to 3, 5, 6 and 7, where the circles overlap. That leaves one empty place in each circle: 1, 2 and 4. Fill those, so that every circle has an even number of ones.

Write `encodeBlock(Bits message)`, that turns 4 bits into 7. `1011` must become `0110011`.

Work in `exercises/src/main/java/jquanta/maths/exercises/information/AMessageThatRepairsItself.java`.

<details>
<summary>Hint: odd or not</summary>

In Java, `^` between two `boolean` values means: they are different. So `a ^ b ^ d` is true if an odd number of the three is true. That is exactly the bit that you need in the circle.

</details>

<details>
<summary>The answer</summary>

```java
static Bits encodeBlock(Bits message) {
    boolean a = message.get(0);
    boolean b = message.get(1);
    boolean c = message.get(2);
    boolean d = message.get(3);
    return Bits.of(a ^ b ^ d, a ^ c ^ d, a,
            b ^ c ^ d, b, c, d);
}
```

</details>

## Step 3: find the wrong bit

Now flip one of the seven bits, and look at the circles again. Which ones are odd? Do it on paper first, for a few different bits. Then write `decodeBlock`, which repairs the block and gives back your four bits.

There is something beautiful about the numbers of the places. Can you find it?

<details>
<summary>The answer</summary>

Every place is in a different combination of circles. So the circles that are odd tell you which bit it was. If only circles 1 and 4 are odd, it's the part that is in those two and not in circle 2.

And that part has number 5, which is 1 + 4! The circles are called 1, 2 and 4, and **the sum of the odd circles is the place of the wrong bit**. If the sum is 0, everything is fine. It works because you can write every number from 1 to 7 in exactly one way as a sum of 1, 2 and 4: the binary system.

```java
static int wrongPlace(Bits block) {
    return (odd(block, 1, 3, 5, 7) ? 1 : 0)
            + (odd(block, 2, 3, 6, 7) ? 2 : 0)
            + (odd(block, 4, 5, 6, 7) ? 4 : 0);
}
```

The extra bits can be wrong as well. Then only one circle is odd, and you find that too.

</details>

Does it *always* work? You don't have to believe it. There are only 16 messages, and each of them can arrive in 8 ways: without a mistake, or with one mistake at 7 places. Try all 128.

## Step 4: a picture with noise

Time for something larger. A picture in black and white is also a row of bits: one for every pixel. This one has 64 by 64 pixels, so 4096 bits:

```java
static Bits face() {
    return Bits.generate(64 * 64, i -> {
        double x = i % 64 - 31.5;
        double y = i / 64 - 31.5;
        double middle = Math.hypot(x, y);
        boolean edge = middle > 26 && middle < 30;
        boolean eyes = Math.hypot(Math.abs(x) - 10, y + 8) < 4;
        boolean mouth = middle > 14 && middle < 18 && y > 5;
        return edge || eyes || mouth;
    });
}
```

Cut it into blocks of 4 bits, and encode every block. The library has a connection that makes mistakes: `new NoisyChannel(new Probability(0.02))`. With `send(bits, random)`, every bit has a chance of 2% to flip.

Which part of the pixels is wrong with your code, and which part without it? Try 1%, 2%, 5%, 10% and 15%. Show the pictures with [`SimplePicture`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/color/SimplePicture.java), from the page about [charts and drawings](../../charts_and_drawings.md).

<details>
<summary>The answer</summary>

| Bits that flip | Wrong without the code | Wrong with the code |
|---|---|---|
| 1% | 1% | 0.1% |
| 2% | 2% | 0.3% |
| 5% | 5% | 1.9% |
| 10% | 10% | 6.7% |
| 15% | 15% | 13% |

If mistakes are rare, it works very well. If there are many, it hardly helps, although you send 7168 bits instead of 4096.

That's because two mistakes in the same block are too many. Then the sum of the circles points to a *third* bit, that was fine. The receiver "repairs" that one, and now there are three mistakes. The worst thing is that nobody notices.

</details>

## Step 5: a scratch

A scratch is not like noise. It destroys many bits next to each other. Flip 1024 bits in a row, in the middle of what you send. That's one seventh of everything. What is left of the face?

Then look for a way to survive it, *without* sending one more bit. You may only change something about the order.

<details>
<summary>Hint</summary>

Every block can survive one mistake. There are 1024 blocks. How do you make sure that the scratch hits every block only once?

</details>

<details>
<summary>The answer</summary>

Don't send the blocks one after the other. First send the first bit of all blocks, then the second bit of all blocks, and so on. The receiver puts them back in the right order, and then repairs the blocks.

```java
static Bits spread(Bits bits) {
    int blocks = bits.size() / 7;
    return Bits.generate(bits.size(),
            i -> bits.get(i % blocks * 7 + i / blocks));
}
```

![Four faces. With 2% noise there are many wrong dots, and after the repair only a few. A scratch makes a wide black bar through the face, but if the bits are spread out, the face is perfect](four_faces.png)

Without this, 584 pixels are wrong. With it, there are **0**! One seventh of all bits was wrong, and you get **everything** back.

This is called *interleaving*. A CD does it too: that's why it still plays with a scratch.

</details>

## Step 6: is 7 the best?

You need 3 extra bits for 4 bits of your message. Could somebody smarter do it with 2? Count: how many different things can happen to a block of 6 bits, and how many rows of 6 bits are there?

<details>
<summary>The answer</summary>

There are 16 messages. In a block of 6, each of them can arrive in 7 ways: without a mistake, or with one of the 6 bits wrong. All of those must be different, because otherwise you can't repair them. So you need 16 × 7 = 112 different rows. But 6 bits give you only 2⁶ = 64. It's impossible.

With 7 bits, you need 16 × 8 = 128 rows, and there are 2⁷ = 128. It fits exactly, without one single row to spare! That's why it's called a *perfect* code. It's also the reason that it can't warn you about two mistakes: every row already means something else.

</details>

## How sure is this?

- **Exact:** one mistake in a block is always repaired. You tried all 128 cases, and all blocks are one of those.
- **From real sources:** the story of Hamming, and how much a QR code can lose. Its makers say that the strength most people choose can lose about 15%.
- **By chance:** the percentages in step 4. They are from a simulation, so yours are a little different.

**Left out:**

- **A real scratch.** It doesn't flip every bit. It makes them all black or white, so about half of them stay right by luck. Ours is worse than that.
- **A stronger code.** A QR code uses *Reed-Solomon*. It works with groups of 8 bits, and can repair more than one of them.

So the scratch of one seventh is exactly the limit of our code. One bit more, and the first mistake in the picture is there.

## Extra challenges

- **An eighth bit:** add one more bit, that makes the whole block even. Now you can still repair one mistake, but you can also *notice* two. How? The memory of large computers does this.
- **Longer blocks:** with four extra bits, you have the places 1 to 15, and 11 of them are for your message. Make it, and compare it with `new HammingCode(4)` from the library. When is it better, and when is it worse?
- **A real QR code:** make one on a website, print it, and cover a part of it with a piece of paper. How much can you cover, until your phone gives up? Try different places.

<details>
<summary>Some answers</summary>

- **An eighth bit:** with one mistake, the block is odd. With two, the block is even, but some circles are odd. That can't happen with one mistake, so you know that there are two. But you don't know which two, so you can't repair them.
- **Longer blocks:** you send 1.36 bits for every bit, instead of 1.75. But a long block has two mistakes more often, and then the repair goes wrong:

  | Noise | Wrong with 7 bits | Wrong with 15 bits |
  |---|---|---|
  | 1% | 870 in a million | 1950 in a million |
  | 5% | 19,400 in a million | 36,600 in a million |

  So longer is cheaper, but not better. If mistakes are rare, it's still a good choice, because few of them are left in both.
- **A real QR code:** that depends on the code, because its maker can choose from four strengths. Don't cover the three large squares in the corners: your phone needs those to find the code.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Hamming, his weekends and his code:** [Hamming code](https://en.wikipedia.org/wiki/Hamming_code) on Wikipedia.
- **QR codes:** [Error correction feature](https://www.qrcode.com/en/about/error_correction.html), by Denso Wave, who invented them.
- **Spreading the bits, and CDs:** [Burst error-correcting code](https://en.wikipedia.org/wiki/Burst_error-correcting_code) on Wikipedia.

**Next:** [Whispers from Voyager](../6_whispers_from_voyager/whispers_from_voyager.md)
