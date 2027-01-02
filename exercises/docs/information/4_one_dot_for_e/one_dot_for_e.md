# One dot for E

**You zip a file, and it becomes almost half as large. You unzip it, and every letter is back. If nothing was thrown away, what was it that disappeared?**

![A tree of codes for the letters of "see the three trees". E is at the top, with the code 0. H is at the bottom, with the code 1111](tree.svg)

- **Level:** 2, from about 15 years old
- **Maths:** trees, and codes that you can always read back
- **Java:** a `sealed interface` with records, a `PriorityQueue`, recursion
- **You get:** an empty file, a long text, and the type [`Bits`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/information/Bits.java) from the library

Around 1840, Samuel Morse and Alfred Vail made a code for the telegraph. They say that Vail went to the office of a newspaper, and looked at the boxes with metal letters. Which letters did the printers need most? Those got the shortest codes. In the Morse code of today, E is one dot, and Q is dash, dash, dot, dash.

Your computer does it differently: every letter takes 8 bits, the E as well as the Q. What a waste!

**Guess first:** you zip a file, and it becomes much smaller. Then you zip the zip file *again*. What happens: does it become **half as large again**, **a bit smaller**, or **a bit larger**?

## Step 1: how short can it be?

Take this message: `SEE THE THREE TREES`. It has 19 characters, so your computer uses 19 × 8 = 152 bits.

But there are only 6 different characters in it. Count how often you see each of them. How many bits do you need for every character, if they all get a code of the same length?

Work in `exercises/src/main/java/jquanta/maths/exercises/information/OneDotForE.java`.

<details>
<summary>The answer</summary>

E occurs 7 times, T and the space 3 times, and S, H and R 2 times.

With 2 bits, you have only four codes: 00, 01, 10 and 11. So you need 3 bits, and 19 × 3 = **57 bits**. That's a lot better than 152 already. Now let's use shorter codes for the E.

</details>

## Step 2: where does a letter end?

Let's try it: E becomes `0`, T becomes `1`, and A becomes `01`. Your friend gets the message `01`. What does it say?

<details>
<summary>The answer</summary>

You can't know: it's `ET` or `A`. Morse has the same problem. That's why there is a short pause after every letter. In fact, Morse has a third sign: silence. A computer has only 0 and 1.

It goes wrong because the code of E is the *beginning* of the code of A. If no code is the beginning of another one, you always know where a letter ends.

</details>

Write a method `isReadable(Map<Character, Bits> codes)` that checks this. The library has the type `Bits`: you make one with `Bits.parse("01")`, and `toString()` gives you the zeros and ones.

<details>
<summary>The answer</summary>

```java
static boolean isReadable(Map<Character, Bits> codes) {
    for (char one : codes.keySet()) {
        for (char other : codes.keySet()) {
            String begin = codes.get(one).toString();
            String code = codes.get(other).toString();
            if (one != other && code.startsWith(begin)) {
                return false;
            }
        }
    }
    return true;
}
```

</details>

## Step 3: grow a tree

If you put the letters at the ends of a tree, like in the picture, it always works. Walk from the top to a letter: left is a 0, and right is a 1. You stop at a letter, so no code can be the beginning of another one.

But which tree is the best? In 1951, David Huffman was a student in the United States. His teacher let the class choose: an exam, or an essay about this problem. Not even the teacher knew the best answer. Huffman was about to give up and study for the exam. Then he saw it. You have to start at the *bottom*:

1. Every letter is a small tree by itself. Its number is how often it occurs.
2. Take the two trees with the lowest numbers, and join them. The new tree gets the sum of both.
3. Do that again, until there is only one tree left.

Make these types. A tree is a leaf, or a fork with two trees, and nothing else:

```java
sealed interface Tree {
    int count();
}

record Leaf(char letter, int count) implements Tree {
}

record Fork(Tree left, Tree right) implements Tree {
    public int count() {
        return left.count() + right.count();
    }
}
```

Now write `static Tree grow(String text)`.

<details>
<summary>Hint: always the smallest first</summary>

A `PriorityQueue` always gives you the smallest one, if you tell it how to compare:

```java
PriorityQueue<Tree> trees = new PriorityQueue<>(
        Comparator.comparingInt(Tree::count));
```

`trees.add(tree)` puts a tree in it, and `trees.remove()` takes the smallest one out.

</details>

<details>
<summary>The answer</summary>

After you have added a `Leaf` for every letter:

```java
while (trees.size() > 1) {
    trees.add(new Fork(trees.remove(), trees.remove()));
}
return trees.remove();
```

It's only three lines, and nobody can do it better.

</details>

## Step 4: read the codes

Walk through the whole tree, and collect the code of every letter in a `Map<Character, Bits>`. Then write `encode`, which turns a text into `Bits`. How many bits do the trees need now?

<details>
<summary>Hint: a walk that calls itself</summary>

Because `Tree` is `sealed`, Java knows that there are only two kinds. If you forget one, your program doesn't compile:

```java
static void walk(Tree tree, Bits way,
        Map<Character, Bits> codes) {
    switch (tree) {
        case Leaf(char letter, int count) ->
                codes.put(letter, way);
        case Fork(Tree left, Tree right) -> {
            walk(left, way.plus(Bits.parse("0")), codes);
            walk(right, way.plus(Bits.parse("1")), codes);
        }
    }
}
```

You start with `Bits.of()`, which is empty.

</details>

<details>
<summary>The answer</summary>

It takes **47 bits**, instead of 57 or 152. The E has one bit, and the others have 3 or 4.

Your codes can be different from the ones in the picture, because some letters occur equally often. Then you may choose which one you take first. But the total is always 47.

</details>

Now write `decode`, that turns the bits into the text again. Start at the top of the tree. Every bit tells you to go left or right. If you're at a leaf, write down its letter, and go back to the top.

<details>
<summary>The answer</summary>

```java
static String decode(Bits bits, Tree tree) {
    StringBuilder text = new StringBuilder();
    Tree here = tree;
    for (int i = 0; i < bits.size(); i++) {
        if (here instanceof Fork(Tree left, Tree right)) {
            here = bits.get(i) ? right : left;
        }
        if (here instanceof Leaf(char letter, int count)) {
            text.append(letter);
            here = tree;
        }
    }
    return text.toString();
}
```

You never have to guess where a letter ends: that's where you reach a leaf.

</details>

## Step 5: a whole text

`Text.ENGLISH.read()` gives you the Universal Declaration of Human Rights, with all its capitals, commas and new lines. How many bytes does it have? And how many are left with your code? A byte is 8 bits.

Compare it with two others:

- The *entropy* of [Twenty questions](../3_twenty_questions/twenty_questions.md): `Distribution.ofText(text).entropy()`.
- A real ZIP. In step 6 of that exercise is a method for it.

<details>
<summary>The answer</summary>

| | Bytes | Bits for each character |
|---|---|---|
| Normal | 10,638 | 8 |
| Your code | **5775** | 4.34 |
| The entropy | | 4.32 |
| ZIP | about 3800 | 2.8 |

It's 54% of what it was. The `e` takes 3 bits, and the `q` takes 9.

You're almost at the entropy, and no code can go below it, if it gives every letter its own code. You lose a tiny bit, because a code can't be 3.3 bits long.

But ZIP is much better. It does something else first: it looks for pieces that it has seen before. When "Everyone has the right to" comes back, it only writes "the same 25 characters as before". And after that, it uses the trick of Huffman as well.

</details>

## Step 6: it isn't free

Your friend can't read your message without the tree. So you have to send that too. Suppose it costs 12 bits for every letter in it: 8 for the letter, and 4 for the length of its code. What does that mean for the declaration? And for `SEE THE THREE TREES`?

And if zipping is so good, why not zip a file twice? Try it.

<details>
<summary>The answer</summary>

| | Without the tree | With the tree | All letters in 8 bits |
|---|---|---|---|
| The declaration | 5775 bytes | 5862 bytes | 10,638 bytes |
| The trees | 47 bits | 119 bits | 152 bits |

For a long text, the tree costs almost nothing. For a short message, it's more than the message itself. With fewer letters, you soon lose more than you win.

Zipping twice doesn't help: the second time, it even gets **a bit larger**. For us, it was 11 bytes. After the first time, all patterns are gone, and the bits look random. If zipping always made a file smaller, you could do it again and again, until nothing was left. And you can't get a whole book back from nothing.

So what was it that disappeared? Only what you could have predicted.

</details>

## How sure is this?

- **Exact:** Huffman's code is the best one, if every character gets its own code and you know how often each one occurs. That is proved.
- **From real sources:** the text, and what ZIP does.
- **Our choice:** 12 bits for every letter of the tree. Some codes in the declaration are 13 bits long, and that just fits in 4 bits. ZIP stores its tree in a smarter way.

**Left out:**

- **Looking at more than one character at a time.** Then you can do better, as ZIP does.
- **Who really invented it.** The story about Vail and the newspaper is told often. But Morse and Vail didn't agree about who invented what, and historians still don't.

With another text, you get other codes and other sizes. But the entropy stays the limit for every code that gives each letter its own row of bits.

## Extra challenges

- **Another language:** make a code for English, and use it for the text in Dutch or Danish. What goes wrong first? And if you repair that, how much longer is it than with its own code?
- **The worst text:** which text doesn't get smaller at all with your code?
- **A photo:** in [A smaller photo](../../color/7_a_smaller_photo/a_smaller_photo.md), you zip the numbers at the end. A real JPEG uses the codes of Huffman there. Try your own code instead of the zip.

<details>
<summary>Some answers</summary>

- **Another language:** some letters are missing, such as the ø and the å of Danish. They have no code at all. Danish has 9 of such characters, and Dutch has 7. So give every character that can occur a code, even if you have never seen it: count it once. With that code for English, the text in Dutch takes 7181 bytes instead of 6853, and the one in Danish 6330 instead of 5987. That's only 5% or 6% longer, because many letters are common in all three languages.
- **The worst text:** one where every character occurs equally often, such as random bytes. If there are 256 different ones, your tree is completely flat: 8 bits for each.
- **A photo:** give every *number* a code, not every letter. For a strength of 3, there are 270,336 numbers, and 85% of them is 0. Your code takes 54,110 bytes, without the tree. The zip was smaller, with 50,461! Even a 0 costs you one bit, and there are so many of them. A real JPEG has a trick for that: it uses one code for a whole row of zeros. If we do that, it takes only **33,377** bytes.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Huffman and his exam:** [Huffman coding](https://en.wikipedia.org/wiki/Huffman_coding) on Wikipedia.
- **Vail at the newspaper:** [Alfred Vail and Morse code](https://www.cs4fn.org/communications/alfredvail-morsecode.php) by cs4fn. Who did what: [Alfred Vail](https://en.wikipedia.org/wiki/Alfred_Vail) on Wikipedia.
- **What ZIP does:** [Deflate](https://en.wikipedia.org/wiki/Deflate) on Wikipedia.
- **The text:** the [Universal Declaration of Human Rights](https://www.un.org/en/about-us/universal-declaration-of-human-rights) of the United Nations, from the package [udhr](https://www.npmjs.com/package/udhr).

**Next:** [A message that repairs itself](../5_a_message_that_repairs_itself/a_message_that_repairs_itself.md)
