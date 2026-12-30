# Twenty questions

**"Is it an animal? Is it bigger than a cat?" With twenty questions, you can find one thing out of a million. How many questions do you need for the next letter of this sentence?**

![After a Q, the next letter is always a U. After a T, it's an H in 25% of the cases, an I in 20%, and many others are possible](next_letter.svg)

- **Level:** 2, from about 15 years old
- **Maths:** entropy: how much information there is in something
- **Java:** a `Map` with lists, methods that work for every text, a chart
- **You get:** an empty file, and four texts: one in English, one in Dutch, one in Danish, and one written in DNA

If you read "Thank y", you know what comes next. The last two letters hardly tell you anything. So a text contains less than it seems. How much less? The answer tells you how small a file can become, and it works for every language, even for the one inside your cells.

**Guess first:** you know one letter of an English text, and you want to know the next one. You may only ask questions with yes or no as the answer. How many do you need on average, if you ask them as well as possible: about **1**, about **3** or about **5**?

## Step 1: a number under a million

Your friend thinks of a whole number from 1 to 1,000,000. You may only ask questions with yes or no. What is the best question to begin with?

Let your program play it. Write a method `questions(int secret, int most)` that counts how many questions it needs. How many are enough for every number?

Work in `exercises/src/main/java/jquanta/maths/exercises/information/TwentyQuestions.java`.

<details>
<summary>The answer</summary>

"Is it higher than 500,000?" Then half of the numbers are gone, whatever the answer is. Do that again and again:

```java
while (lowest < highest) {
    int middle = (lowest + highest) / 2;
    questions++;
    if (secret > middle) {
        lowest = middle + 1;
    } else {
        highest = middle;
    }
}
```

**Twenty** questions are always enough, because twenty doublings give you 1,048,576.

One answer with yes or no, where both are equally likely, is one **bit** of information. "Is it 734,912?" is a bad question. The answer is almost certainly no, so you learn almost nothing.

</details>

## Step 2: some letters surprise you more

Now a letter from an English text. There are 26 letters and the space, so 27 possibilities. If they were all equally likely, you would need 4.8 questions on average. But they aren't.

You get a text for this: the Universal Declaration of Human Rights, from 1948. `Text.ENGLISH.letters()` gives you all of it in capitals, without commas. The library counts for you:

```java
Distribution<Character> letters =
        Distribution.ofText(Text.ENGLISH.letters());
```

`letters.probability('E')` is the chance of an E. The *surprise* of a letter is the number of bits that it gives you. If something is half as likely, you get one bit more: `Information.of(chance)`. Do that for the E, the T, the Q and the Z.

<details>
<summary>The answer</summary>

| | Chance | Information |
|---|---|---|
| E | 10.4% | 3.3 bits |
| T | 7.7% | 3.7 bits |
| Q | 0.2% | 9.3 bits |
| Z | less than 0.1% | 11.3 bits |

If somebody is looking for a word and tells you "it has a Z", that helps a lot. "It has an E" hardly helps at all.

</details>

## Step 3: the average surprise

A Z gives you many bits, but you almost never get one. So take the average: multiply the bits of every letter by its chance, and add them all up. This average is called the **entropy** of the text. Write a method `entropy(String text)`.

There are also `Text.DUTCH` and `Text.DANISH`, with the same declaration. Which language gives you the most information in every letter?

<details>
<summary>The answer</summary>

```java
static double entropy(String text) {
    Distribution<Character> letters =
            Distribution.ofText(text);
    double sum = 0;
    for (char letter : letters.symbols()) {
        sum += letters.probability(letter).value()
                * letters.surprise(letter).bits();
    }
    return sum;
}
```

| | Entropy |
|---|---|
| English | 4.08 bits |
| Danish | 4.08 bits |
| Dutch | 4.01 bits |

They are almost the same. Dutch is a bit lower, because it uses the E so often. Now you know how it works, you can also use `letters.entropy()` from the library.

</details>

## Step 4: look at the letter before

After a Q comes a U. And after a space, you never get another space. So if you know the letter before, the next one surprises you less. How much less?

Make a list for every letter, with all letters that come after it in the text. Calculate the entropy of every list. Then take the average, but a letter that occurs often must count more.

Write `entropyAfter(String text, int known)`, for any number of letters that you know already. In this step, `known` is 1.

<details>
<summary>Hint: a list for every beginning</summary>

```java
Map<String, List<Character>> next = new HashMap<>();
for (int i = known; i < text.length(); i++) {
    String before = text.substring(i - known, i);
    next.computeIfAbsent(before, _ -> new ArrayList<>())
            .add(text.charAt(i));
}
```

`Distribution.count(list)` counts the letters in one of the lists.

</details>

<details>
<summary>The answer</summary>

| | Without help | If you know the letter before |
|---|---|---|
| English | 4.08 bits | **3.18 bits** |
| Danish | 4.08 bits | 3.18 bits |
| Dutch | 4.01 bits | 3.02 bits |

So you need about **3** questions. Knowing one letter saves you about one question for every next letter.

</details>

## Step 5: too good to be true

If one letter helps, then two help more, and six must be wonderful! Try 0 to 6 letters, and draw a [chart](../../charts_and_drawings.md).

Then do something strange. Shuffle all letters of the text, with `Collections.shuffle`. Now there is nothing left to predict. Draw a second line for the shuffled text. What do you expect? And what do you get?

<details>
<summary>The answer</summary>

![Two lines that go down. English drops from 4.1 bits to 0.3. The shuffled letters stay above 3 bits until you know two letters. Then they fall to zero, and even below English](next_letter.png)

After 6 letters, English has only 0.34 bits left. That looks great. But for the shuffled letters, it's **0.00**! Your program can predict letters that are completely random?

No. It learned the text by heart. Most groups of 6 letters occur only once in it. So the list has one letter, and "predicting" that one is easy. It would fail for every other text.

So how far can you trust the red line? Up to one letter, the shuffled text stays at about 4 bits, so there the difference is real. After that, a part of it is fake, and from 3 letters on, most of it. For more letters, you need a much longer text. Computers that learn from examples have the same problem, and it's called *overfitting*. That's why they are always tested with something that they haven't seen before.

</details>

How much information is there really in a letter? In 1951, Claude Shannon let *people* guess the next letter, because they know the whole language already. He found that it's between 0.6 and 1.3 bits. **Try it for real:** choose a sentence from a book. Let a friend guess it letter by letter, and count the tries. The first letters of a word are hard, and the rest is easy.

## Step 6: a text that nobody wrote

`Text.PLAGUE.letters()` is DNA of the bacterium that causes the plague: a small ring of 9609 letters. DNA has only four of them: A, C, G and T. What is the most that one letter can tell you? How close does it get?

Then try to make both texts smaller. Java can do the same as a ZIP file, with a `Deflater`:

```java
static byte[] zip(byte[] bytes) {
    try (Deflater deflater =
            new Deflater(Deflater.BEST_COMPRESSION)) {
        deflater.setInput(bytes);
        deflater.finish();
        byte[] result = new byte[2 * bytes.length + 100];
        int size = deflater.deflate(result);
        return Arrays.copyOf(result, size);
    }
}
```

How many bits does it need for every letter, for English and for the plague?

<details>
<summary>The answer</summary>

| | At most | Entropy | If you know the letter before | Zipped |
|---|---|---|---|---|
| English | 4.75 bits | 4.08 bits | 3.18 bits | **2.7 bits** |
| Plague | 2 bits | 1.99 bits | 1.98 bits | **2.5 bits** |

English gets much smaller. ZIP even beats the entropy, because it looks at whole pieces that come back, such as "everyone has the right to".

The DNA doesn't get smaller at all. With 2 bits for every letter, you can simply write A as 00, C as 01, G as 10 and T as 11. ZIP needs *more* than that. If you only look at the letters like this, DNA is almost impossible to predict.

So this is the rule: **what you can predict, you can leave out.** What you can't predict, you have to store.

</details>

## How sure is this?

- **Exact:** the entropy of these four texts.
- **From real sources:** the texts, the DNA, and the people who guessed the next letter.
- **Our choice:** to use only one text for each language. It does help that it's the same text three times.

**Left out:**

- **Other texts.** One text is not a language. The declaration uses the word "right" much more often than you do, and that changes the numbers a little.
- **Everything that you know about the world.** Letter by letter, English has 4.1 bits. If you know the language, it's about 1. Both are true: they are answers to different questions.
- **Longer patterns in DNA.** "You can't predict DNA" is only true for looking at a few letters. Groups of three letters are the recipe for a protein. In [Read the DNA](https://jquanta.dev/biology/docs/read_the_dna.html), you can read those.

So the entropy is not one fixed number for a language. It always depends on what you look at, and on what you know already.

## Extra challenges

- **Your own language:** find a long text in another language. Is its entropy close to that of the other three?
- **An honest test:** make the lists with the first half of the text, and use them to guess the letters of the second half. How often is the most common letter in the list right? Does it still help to know 6 letters?
- **Twenty questions about anything:** suppose that the game had 30 questions instead of 20. How many things can you tell apart?

<details>
<summary>Some answers</summary>

- **Your own language:** it can't be more than log₂ of the number of different characters. With 27 of them, that's 4.75 bits. A language that writes with thousands of different signs, such as Chinese, can go much higher.
- **An honest test:** knowing more letters helps at first, and then it gets worse. This is how often our guess was right for English:

  | Letters that you know | Right | Not in your lists |
  |---|---|---|
  | 0 | 17% | 0% |
  | 1 | 28% | 0% |
  | 2 | 45% | 1% |
  | 3 | **54%** | 11% |
  | 4 | 50% | 26% |
  | 5 | 43% | 39% |
  | 6 | 37% | 50% |

  With 6 letters, half of the groups in the second half are not in your lists at all.
- **Twenty questions about anything:** 2³⁰ = 1,073,741,824, so more than a billion. Ten more questions make it 1024 times more.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **People who guess the next letter:** Claude Shannon, [Prediction and entropy of printed English](https://www.nokia.com/bell-labs/publications-and-media/publications/prediction-and-entropy-of-printed-english/), 1951.
- **The three texts:** the [Universal Declaration of Human Rights](https://www.un.org/en/about-us/universal-declaration-of-human-rights) of the United Nations, from the package [udhr](https://www.npmjs.com/package/udhr).
- **The DNA:** [plasmid pPCP1 of *Yersinia pestis*](https://www.ncbi.nlm.nih.gov/nuccore/NC_005816), from the database of the NCBI.
- **More about it:** [Entropy](https://en.wikipedia.org/wiki/Entropy_(information_theory)) on Wikipedia.

**Next:** [One dot for E](../4_one_dot_for_e/one_dot_for_e.md)
