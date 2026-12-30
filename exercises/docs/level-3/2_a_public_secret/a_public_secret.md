# A secret that everybody may see

**You want a friend to send you a secret. But everybody can read your messages, also the one with your key. Is that still possible?**

![Anna gives everybody an open lock, and keeps the key. Ben puts a letter in a box and closes it with the lock](locks.svg)

- **Level:** 3, from about 17 years old
- **Maths:** prime numbers, powers, and calculating with the rest
- **Java:** two types that you must not mix up, and very large numbers
- **You get:** an empty file, and fewer hints

In [Secret messages](../../level-1/4_secret_messages/secret_messages.md), you and your friend needed the same key. But how do you give it to each other, if somebody is always listening?

The idea: you don't send a key, but an *open lock*. Everybody can close it. Only you can open it again.

**Guess first:** you ask your friend a question, and they only answer YES or NO. They lock it with your lock, and no computer in the world can open that. Can a thief find out what the answer was? **Never**, in **half** of the cases, or **always**?

## Step 1: only the rest

You need one tool for this: calculating with the *rest* of a division. In Java that's `%`. For example, 17 % 5 is 2, because 17 is 3 × 5 plus 2.

These are your numbers. Everybody may know the lock:

| | |
|---|---|
| The lock | 55 and 3 |
| Your secret key | 55 and 27 |

Your friend wants to send you the number 8. To lock it, they take 8³, and then the rest when you divide that by 55. What do you get? And what happens if you now take *that* number to the power 27, and the rest again?

Work in `exercises/src/main/java/jquanta/maths/exercises/level3/APublicSecret.java`.

<details>
<summary>The answer</summary>

8³ = 512, and 512 % 55 = **17**. That's what your friend sends.

And 17²⁷ % 55 = **8** again!

</details>

Did you get something else, such as 42? Then you probably used `Math.pow`. What went wrong?

<details>
<summary>The answer</summary>

17²⁷ has 34 digits, and a `double` only keeps about 16 of them. The rest of a division depends on the *last* digits, and exactly those are gone. Java gives you an answer without any warning.

Multiply step by step, and take the rest after every step. Then your numbers never get large:

```java
static long powerModulo(long number, int power, long modulo) {
    long result = 1;
    for (int i = 0; i < power; i++) {
        result = Math.multiplyExact(result, number) % modulo;
    }
    return result;
}
```

`multiplyExact` stops if a number doesn't fit in a `long`. A normal `*` doesn't.

</details>

## Step 2: does it always work?

Try all messages from 0 to 54. Do they all come back? And what happens with 55 or more?

<details>
<summary>The answer</summary>

They all come back. But 55 becomes 0, because you only keep the rest. So your message must be smaller than 55. Let your program refuse all others.

</details>

## Step 3: two keys that you can't mix up

Both keys are two numbers. So it's very easy to send the wrong one to everybody! Make two different types, `PublicKey` and `PrivateKey`. Which method does each of them get? And what comes out of it?

From now on, use `BigInteger`. It has a method `modPow`, that does the same as your own method, but much faster.

<details>
<summary>The answer</summary>

```java
record PublicKey(BigInteger product, BigInteger power) {

    Secret lock(BigInteger message) {
        if (message.signum() < 0 || message.compareTo(product) >= 0) {
            throw new IllegalArgumentException("This doesn't fit");
        }
        return new Secret(message.modPow(power, product));
    }
}
```

`PrivateKey` has a method `open`, that gets a `Secret`. Now Java refuses it if you open something that isn't locked, or send your private key by mistake.

</details>

Now print your private key, like you would do to find a mistake. What do you see?

<details>
<summary>The answer</summary>

Your secret! A record prints all its parts. So give `PrivateKey` its own `toString`, that doesn't show them. In real programs, secrets often leak in this way.

</details>

## Step 4: make your own keys

This is how you make the two keys:

1. Choose two different prime numbers, for example 5 and 11. Multiply them: 55. That's the *product*.
2. Make both one smaller, and multiply those: 4 × 10 = 40. Call it the *round*.
3. Choose the public power. It may not share a divisor with the round. For example 3.
4. Find the private power: public × private must be 1 more than a multiple of the round. 3 × 27 = 81 = 2 × 40 + 1.

Write this in a method. What happens if you take 5 as the public power?

<details>
<summary>Hint: the last step</summary>

`power.modInverse(round)` does step 4 for you. For small numbers, you can also just try them all.

</details>

<details>
<summary>The answer</summary>

With 5, it's impossible, because 40 can be divided by 5. `modInverse` then throws an `ArithmeticException`.

Why does all of this work? The powers of a number go around in a circle. After 40 steps (or sometimes earlier), you are back where you were. So 81 steps is twice around, plus 1: that's the number that you started with.

</details>

## Step 5: be the thief

You only know the public key: 55 and 3. How can you find the private one?

<details>
<summary>The answer</summary>

Find the two prime numbers! 55 = 5 × 11. With those, you can do steps 2, 3 and 4 yourself.

</details>

So write a method `crack`. Then use it on larger keys. `BigInteger.probablePrime(bits, new SecureRandom())` gives you large prime numbers. A good public power for these is 65537. How does the time grow if your product gets longer?

<details>
<summary>The answer</summary>

If you try all possible divisors, every 2 digits more take about 10 times as long. On our computer, 18 digits took less than a second.

In real keys, the product often has about 617 digits. With this method, the whole age of the universe is far too short. There are much smarter methods. With those, people have cracked numbers of 270 digits, in 2026. But for 617 digits, nobody has found a method that is fast enough.

</details>

And that's the trick: multiplying two prime numbers is easy, but going back is hard.

## Step 6: send a text

Make a key of 2048 bits, so two prime numbers of 1024 bits. That's the size with about 617 digits. How do you lock a *text* with it? And does it come back?

<details>
<summary>Hint: a text is a number</summary>

A text is a row of bytes, and `new BigInteger(1, bytes)` turns those into one large number. The 1 means that it's not negative.

Don't lock each letter separately. Then every E becomes the same number, and you can find it by counting, like in *Secret messages*.

</details>

<details>
<summary>The answer</summary>

`text.getBytes(StandardCharsets.UTF_8)` gives you the bytes. And this is the way back:

```java
static String toText(BigInteger number) {
    byte[] bytes = number.toByteArray();
    // Java sometimes puts an extra 0 in front,
    // to show that the number isn't negative
    int start = bytes[0] == 0 ? 1 : 0;
    int length = bytes.length - start;
    return new String(bytes, start, length, StandardCharsets.UTF_8);
}
```

Without that extra step, *Meet me* comes back correctly, but *één* doesn't. So always test with strange texts as well!

</details>

## Step 7: the thief is back

Your friend only sends you YES or NO, with your large key. The thief can't crack it. But they can still find the answer! How?

<details>
<summary>The answer</summary>

**Always!** The lock is public. So the thief locks YES and NO themselves, and looks which one is the same as the message of your friend. They never opened your lock, and they never needed to.

That's why real programs add something random to the message. It's called *padding*.

</details>

So **never use your own program for a real secret**. It works, and you understand it, but there are many more traps like this one. Real programs use a library that many experts have checked.

## A secret about this secret

Ron Rivest, Adi Shamir and Leonard Adleman published this idea in 1977. It's called RSA, after their names. But Clifford Cocks had already found it in 1973! Cocks worked for a British intelligence service, so it stayed a secret. It only came out in 1997.

## How sure is this?

- **Exact:** every message comes back. Mathematicians have proved that, for every two different prime numbers.
- **From real sources:** the history, the size of real keys, and the largest number that people have cracked.
- **Our choice:** the small numbers 55, 3 and 27.

**Left out:**

- **A proof that it's safe.** There is none! Nobody knows a fast way to find the two prime numbers. But nobody has proved that there is no such way.
- **Quantum computers.** A quantum computer that is large enough could find them fast. So people are already changing to [other kinds of locks](https://en.wikipedia.org/wiki/Post-quantum_cryptography).
- **Padding,** and many other things that a real program needs.

So the maths is sure, but the secret is not. It's safe as long as nobody finds something better. And a mistake like the one in step 7 breaks it today.

## Extra challenges

- **Not hidden at all:** lock the number 10 with 55 and 3. What do you see? How many of the 55 messages have this problem?
- **A signature:** you can also use your keys the other way around. What do you know if somebody locks a message with their *private* key?

<details>
<summary>Some answers</summary>

- **Not hidden at all:** 10 stays 10! It's the same for 9 of the 55 messages: 0, 1, 10, 11, 21, 34, 44, 45 and 54. A large key has such numbers too, but they are so rare that you never meet one by accident. Only 0 and 1 are easy to find. That's one more reason to add something random.
- **A signature:** everybody can open it, so it isn't secret. But only that person could have made it. So you know who it comes from!

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The idea and its history:** [RSA cryptosystem](https://en.wikipedia.org/wiki/RSA_cryptosystem) on Wikipedia.
- **The largest numbers that people have cracked:** [RSA numbers](https://en.wikipedia.org/wiki/RSA_numbers) on Wikipedia.

**Next:** [The queue that explodes](../3_the_queue_that_explodes/the_queue_that_explodes.md)
