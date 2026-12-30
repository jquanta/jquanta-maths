# How strong is a password?

**One password has capitals, digits and a strange sign. Another one is just six normal words. Which one takes longer to guess?**

![Three passwords: Summer2026!, x7#Kq!2v, and the six words river candle orbit mango fence quiet. Next to each of them is a question mark](three_passwords.svg)

- **Level:** 1, from about 13 years old
- **Maths:** how many possibilities there are, and doubling
- **Java:** methods, a loop, and types with units: `Information`, `Frequency` and `Duration`
- **You get:** an empty file, and a type for information from the library

"Your password must have a capital, a digit and a special character." You have probably seen that. But does it help? You can calculate it. You need to know only two things: how many passwords somebody has to try, and how fast they can do that.

**First a rule:** never use your real passwords in this exercise. You don't need them. You will see that it's not about the password itself, but about how you *chose* it.

**Guess first:** which one of the three in the picture takes the longest to guess: **`Summer2026!`**, **`x7#Kq!2v`** or **the six words**?

## Step 1: count in coins

A PIN has four digits, so there are 10,000 of them. Is that a lot? Let's compare it with a coin.

One toss has 2 possible results. Two tosses have 4, and three tosses have 8. How often must you toss, until there are at least 10,000 possible results? Write a method `doublings` with a loop.

Work in `exercises/src/main/java/jquanta/maths/exercises/information/HowStrongIsAPassword.java`.

<details>
<summary>The answer</summary>

```java
static int doublings(double choices) {
    int times = 0;
    for (double reached = 1; reached < choices; reached *= 2) {
        times++;
    }
    return times;
}
```

It's **14**. With 13 tosses, you get to 8192, and with 14 to 16,384. So the exact answer is somewhere between 13 and 14.

</details>

The result of one toss is one **bit** of information. The library has a type for that. You need the import `jquanta.maths.information.Information`:

```java
Information pin = Information.ofChoices(10_000);
System.out.println(pin);    // 13.3 bits
```

If you must try twice as many passwords, that's exactly one bit more. So bits tell you how strong something is.

## Step 2: random characters

A computer can make a random password, such as `x7#Kq!2v`. Your keyboard has 26 small letters, 26 capitals, 10 digits and 32 other signs.

How many bits is one random character? And 8 of them? What if you only use small letters? If you choose more than once, add the bits, or use `times`: `Information.ofChoices(26).times(8)`.

<details>
<summary>The answer</summary>

| | One character | Eight characters |
|---|---|---|
| Small letters | 4.7 bits | 37.6 bits |
| All 94 characters | 6.6 bits | 52.4 bits |

Why do you *add* the bits? With two characters, there are 94 × 94 passwords. Bits count how often you double. And if you first double 6.6 times, and then 6.6 times more, you doubled 13.1 times.

</details>

## Step 3: how long does it take?

Sometimes, thieves steal the list of passwords from a website. The list is scrambled: you can't read a password, but you can try one, and see if it's the same. If the website scrambles them in a fast, old way (called MD5), one graphics card for games can try **164 billion** passwords per second.

That is a `Frequency`, and the answer is a `Duration`. Both have a unit, so you can't mix them up:

```java
static final Frequency FAST =
        new Frequency(164.1, Frequency.Unit.GHz);
```

Write a method `timeToTryAll(Information strength, Frequency tries)`. `strength.choices()` gives you back the number of possibilities. How long does it take to try all passwords of 8 small letters? And of 8 and 12 random characters?

<details>
<summary>Hint: a duration</summary>

A frequency in Hz tells how many there are in a second. `tries.si()` gives you that number. So:

```java
double seconds = strength.choices() / tries.si();
return new Duration(seconds, Duration.Unit.s);
```

With `time.getInUnit(Duration.Unit.h)`, you see it in hours. And `Duration.Unit.day` gives you days: divide that by 365.25 for the years.

</details>

<details>
<summary>The answer</summary>

| | Strength | Try them all |
|---|---|---|
| 8 small letters | 37.6 bits | 1.3 seconds |
| 8 random characters | 52.4 bits | 10.3 hours |
| 12 random characters | 78.7 bits | 92,000 years |

On average, they find it after half of that time. Four more characters make a huge difference. But who can remember `x7#Kq!2vR&9b`?

The library can do this too: `strength.timeToTryAll(FAST)`.

</details>

## Step 4: normal words

Take a list of 7776 easy words, and choose some of them *with dice*. Why 7776? That's 6 × 6 × 6 × 6 × 6: with five dice, every throw is one word. You get something like `river candle orbit mango fence quiet`.

How strong are 4, 5 and 6 of these words? Don't forget: the thief knows your list, and knows that you did this.

<details>
<summary>The answer</summary>

| | Strength | Try them all |
|---|---|---|
| 4 words | 51.7 bits | 6.2 hours |
| 5 words | 64.6 bits | 5 years |
| 6 words | 77.5 bits | 43,000 years |

So **the six words** win. Four words are almost as strong as 8 random characters. Six words are almost as strong as 12 of them, and much easier to remember. Every word gives you 12.9 bits, without one single strange sign.

</details>

## Step 5: a password that only looks strong

`Summer2026!` has 11 characters, with a capital, digits and a special sign. Many websites say that it's strong. If all 11 characters were random, it would have 72.1 bits, and it would take almost a thousand years.

But it isn't random. Many people do it like this: a word with a capital, then a year, then a sign. Thieves know that. Suppose they try 7776 words, 100 years and 10 signs. How long does it take?

<details>
<summary>The answer</summary>

```java
Information summer = Information.ofChoices(7776)
        .plus(Information.ofChoices(100))
        .plus(Information.ofChoices(10));
```

That's only **22.9 bits**. The computer tries all of them in 0.00005 seconds.

So you can't see how strong a password is by *looking* at it. You have to know how it was chosen. An `a` that becomes an `@` helps only a little too, because everybody does that.

</details>

## Step 6: what everybody chooses

In 2012, somebody counted 3.4 million PINs that had leaked. Of those, 10.7% were the same: 1234.

If something happens often, it doesn't surprise you, and it gives you little information. You can calculate that too, with a `Probability`:

```java
Information.of(new Probability(0.107))
```

How many bits do you get? And how many should a PIN have?

<details>
<summary>The answer</summary>

It's **3.2 bits**, instead of 13.3. For a thief, somebody with 1234 is as easy as somebody whose PIN has only 9 or 10 possibilities. And you get three tries!

This is the general rule, found by Claude Shannon in 1948: the information of something is how much it surprises you. If all 10,000 PINs were equally popular, the chance of each would be 1 in 10,000, and you would get 13.3 bits again.

</details>

## Step 7: help from the website

A good website stores passwords in a slow way, on purpose. With *bcrypt*, the same graphics card can try only 184,000 per second. How much does that help for 8 random characters? And for `Summer2026!`?

<details>
<summary>The answer</summary>

| | Fast | Slow |
|---|---|---|
| 8 random characters | 10.3 hours | 1050 years |
| `Summer2026!` | 0.00005 seconds | 42 seconds |

It's almost 900,000 times slower. For you, that doesn't matter: you log in only once. But even a slow website can't save a bad password. And you can't see from the outside how a website does it.

</details>

## So what should you do?

- **Choose with dice or a computer, not with your head.** People are bad at choosing randomly.
- **Longer is better than stranger.** One more word helps more than one more sign.
- **Use a different one for every website.** Otherwise, one stolen list opens all your doors.
- **You can't remember all of them?** Nobody can. A *password manager* makes them and remembers them for you. Then you need only one strong password, such as six words.

## How sure is this?

- **Exact:** the number of bits, *if* the choice was really random.
- **From real sources:** the speed, the list of words and the PINs. The speed is a measurement of one graphics card that came out in 2022.
- **Our choice:** the recipe for `Summer2026!`. It's our guess of what a thief tries.

**Left out:**

- **Lists of leaked passwords.** Real thieves begin with those, and that's often faster still.
- **Faster thieves.** Newer cards are faster, and somebody with money buys a hundred of them.
- **A website that blocks you.** Here, the thief could try as often as they wanted. On the website itself, you're often blocked after a few tries. That's why a PIN with only 13 bits can still be good enough for a bank card.
- **The PINs of a bank.** Nobody knows for sure if people choose the same ones there, because the list came from other places.

So the times are only good for comparing. "43,000 years" can be 430 years for somebody with a hundred cards. But the order of the three doesn't change.

## Extra challenges

- **A chart:** draw the strength for 1 to 16 random characters, and for 1 to 8 words. Why are both lines straight?
- **A thousand graphics cards:** how many bits stronger must your password be to make up for that?
- **Make one for real:** get a list with 7776 words from the [EFF](https://www.eff.org/dice), and throw five dice for every word.

<details>
<summary>Some answers</summary>

- **A chart:** every character adds the same number of bits, and so does every word. The *time* doubles with every bit, so that line would go up like a wall.
- **A thousand graphics cards:** 10 bits, because ten doublings are 1024. One word gives you 12.9 bits, so one word more is enough.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **How fast it goes:** [measurements of one RTX 4090](https://gist.github.com/Chick3nman/32e662a5bb63bc4f51b847bb422222fd), by Chick3nman, with the program hashcat.
- **The words and the dice:** [EFF's new wordlists for random passphrases](https://www.eff.org/deeplinks/2016/07/new-wordlists-random-passphrases), 2016. It also advises six words.
- **The PINs:** [Analysis of PIN data](https://www.schneier.com/blog/archives/2012/09/analysis_of_pin.html), by Bruce Schneier, 2012.
- **Surprise as information:** [Information content](https://en.wikipedia.org/wiki/Information_content) on Wikipedia.

**Next:** [Twenty questions](../3_twenty_questions/twenty_questions.md)
