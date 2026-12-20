# Secret messages

**Julius Caesar wrote secret letters, by moving every letter three places in the alphabet. Can you do that too? And can you read the secrets of somebody else, without the key?**

![Two rows of letters. The A becomes a D, the B becomes an E, and so on](secret.svg)

- **Level:** 1, from about 13 years old
- **Maths:** counting in a circle, and how often letters occur
- **Java:** `char`, loops, and types that keep a secret
- **You get:** an empty file

At the end, you can read this, and your computer does all the work:

```text
HPWW OZYP! ESP NZXAFEPC YPGPC CPLO
ESTD XPDDLRP, LYO DETWW TE QZFYO ESP
VPJ. PGPCJ WLYRFLRP SLD WPEEPCD ESLE
APZAWP FDP XZCP ZQEPY ESLY ZESPCD. TQ
JZF ZYWJ XZGP ESP WPEEPCD, ESPJ LCP
DETWW PLDJ EZ CPNZRYTKP.
```

## Step 1: the key

The *key* is the number of places that every letter moves. With key 3, the A becomes a D. Make a type for it:

```java
record Key(int places) {
}
```

Which keys make no sense? Let your type refuse them.

<details>
<summary>The answer</summary>

With key 0, nothing happens, so it's not a secret. Key 26 brings every letter back to itself. And 27 does the same as 1. So only the keys from 1 to 25 are useful.

```java
Key {
    if (places < 1 || places >= LETTERS) {
        throw new IllegalArgumentException("Not a useful key: " + places);
    }
}
```

`LETTERS` is a number with a name: write `static final int LETTERS = 26;` at the top of your class.

</details>

## Step 2: move one letter

Write a method `move`, that gets a letter and a key, and gives back the new letter. Work in `exercises/src/main/java/huygens/exercises/level1/SecretMessages.java`.

In Java, a letter is a `char`. You can calculate with it: `'C' - 'A'` is 2, because the C is two places after the A.

And what comes after the Z?

<details>
<summary>Hint: go around in a circle</summary>

After the Z, you start again at the A. It's like a clock: 3 hours after 11 o'clock, it's 2 o'clock. In Java you do that with `%`, the rest of a division: `(11 + 3) % 12` is 2.

</details>

<details>
<summary>The answer</summary>

```java
static char move(char letter, Key key) {
    if (letter < 'A' || letter > 'Z') {
        return letter;
    }
    return (char) ('A' + (letter - 'A' + key.places()) % LETTERS);
}
```

The `if` leaves spaces and commas as they are.

</details>

## Step 3: a whole message

Now you need two methods: `encrypt` makes a secret out of a message, and `decrypt` does the opposite.

But a message and a secret are both a `String`. It would be a disaster if you mixed them up, and sent the wrong one! So give the secret its own type:

```java
record Secret(String text) {
}
```

Let `encrypt` give back a `Secret`, and let `decrypt` accept only a `Secret`.

<details>
<summary>Hint: first make capitals</summary>

`message.toUpperCase()` turns "Hello" into "HELLO". With `text.toCharArray()`, you can go through all letters in a `for` loop. Collect the new letters in a `StringBuilder`.

</details>

<details>
<summary>Hint: how do you get back?</summary>

With key 3, the A became a D. If you move the D 23 places further, you are back at the A: 3 + 23 = 26. So add a method to your `Key`:

```java
/** The key that brings every letter back. */
Key opposite() {
    return new Key(LETTERS - places);
}
```

</details>

Test it: `Hello, how are you?` with key 3 should become `KHOOR, KRZ DUH BRX?`. And back.

Now try to decrypt a normal text: `decrypt("HELLO", key)`. What does Java say?

<details>
<summary>The answer</summary>

*String cannot be converted to Secret.* Your program doesn't even start. If you write a method `send(Secret secret)` one day, nobody can ever send a message that is still readable.

Programmers do this in real life as well, for passwords for example.

</details>

**Try it for real:** send a secret to a friend, and tell them the key.

## Step 4: break it

You found this note, but you don't have the key:

```text
FXXM FX TM MAX HEW PBGWFBEE TM GHHG.
UKBGZ T MHKVA TGW LHFX VAXXLX.
```

How many keys are there? Let your computer try them all.

<details>
<summary>Hint: a text of more than one line</summary>

Put it between three quotes, and start on a new line:

```java
Secret note = new Secret("""
        FXXM FX TM MAX HEW PBGWFBEE TM GHHG.
        UKBGZ T MHKVA TGW LHFX VAXXLX.""");
```

</details>

<details>
<summary>The answer</summary>

There are only 25 keys. So a small loop is enough, and you see at once which line is English. It's key 19:

`MEET ME AT THE OLD WINDMILL AT NOON. BRING A TORCH AND SOME CHEESE.`

A code with only 25 keys is not very safe.

</details>

## Step 5: let the computer read

You had to look at 25 lines yourself. Can your computer find the right one without you? It can't read English. But it can count!

Take the long secret at the top of this page. Count how often every letter is in it. Print a bar for each letter: `"#".repeat(5)` gives you `#####`.

What do you notice?

<details>
<summary>The answer</summary>

```text
N ##
O ####
P ###############################
Q ###
R ####
```

The P is there much more often than all others: 31 times.

</details>

In English, the E is the most common letter. So what is the key? Write a method `guessKey`, that finds it by itself.

<details>
<summary>Hint: calculate the key</summary>

Find the most common letter, and calculate how many places it is after the E. If that letter comes *before* the E, you get a negative number. `%` can't handle that well: `-3 % 26` is −3 in Java. `Math.floorMod(-3, 26)` gives you 23, which is what you want.

```java
return new Key(Math.floorMod(mostCommonLetter(secret) - 'E', LETTERS));
```

</details>

<details>
<summary>The answer</summary>

It's key **11**. Now read the secret yourself!

</details>

In the 9th century, Al-Kindi wrote a book about this trick, in Arabic. It's called *frequency analysis*.

Try it with a message of your own, such as `A ZOO IN TOKYO HAS SIX LIONS` with key 7. What goes wrong?

<details>
<summary>The answer</summary>

There is no E in it at all, so your computer guesses the wrong key: 17. Counting works only if the text is long enough. So short secrets are safer than long ones!

</details>

## Step 6: more keys

You don't have to move all letters by the same number. You can also mix up the whole alphabet: the A becomes a Q, the B becomes an F, and so on. How many different keys are there then?

Suppose that a computer tries a billion keys per second. How many years does it need?

<details>
<summary>Hint</summary>

For the A, you can choose from 26 letters. For the B there are 25 left, then 24, and so on. Multiply them all, in a `double`: the number is much too large for a `long`.

</details>

<details>
<summary>The answer</summary>

There are 26 × 25 × 24 × ... × 1 keys, which is a 4 with 26 zeros. Trying them all takes almost 13 billion years.

So is it safe? No! The E is still the most common letter, whatever you call it. And after "T" and "H" there is often an "E". With paper, a pencil and some patience, you can break it in an evening.

A huge number of keys is not enough. There must be no pattern left either. Modern codes, such as the one for your chat messages, are made to look completely random.

</details>

## Extra challenges

- **Twice as safe?** Encrypt a message with key 3, and then the result with key 5. Is it harder to break now?
- **Your own language:** what is the most common letter in a long text in another language? Count it!
- **Change the key all the time:** use a word as the key. The B is one place after the A, so it's key 1. With the word BED, the first letter moves 1 place, the second 4, the third 3, the fourth 1 again, and so on. Why does counting letters not work anymore?

<details>
<summary>The answers</summary>

- **Twice as safe?** No, it's the same as key 8. (And with 3 and 23, you get your message back!)
- **Your own language:** in Dutch, German and French it's the E as well.
- **Change the key all the time:** the same letter becomes another letter each time. So the E is hidden in different places. It took about 300 years before somebody could break this one.

</details>

## Where this comes from

- **Caesar and his key of 3:** the [Caesar cipher](https://en.wikipedia.org/wiki/Caesar_cipher) on Wikipedia.
- **Al-Kindi:** [Frequency analysis](https://en.wikipedia.org/wiki/Frequency_analysis) on Wikipedia.
- **The most common letters:** [Letter frequency](https://en.wikipedia.org/wiki/Letter_frequency) on Wikipedia.
- **A word as the key:** the [Vigenère cipher](https://en.wikipedia.org/wiki/Vigen%C3%A8re_cipher) on Wikipedia.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

**Next:** [Dice that beat each other](../../level-2/1_dice_that_beat_each_other/dice_that_beat_each_other.md), the first exercise of level 2.
