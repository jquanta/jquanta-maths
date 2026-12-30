# A computer that can't add

**0.1 + 0.2 is not 0.3, says Java. Is your computer broken? And can you make numbers that are always right?**

![A calculator that shows 0.1 + 0.2 = 0.30000000000000004](calculator.svg)

- **Level:** 1, from about 13 years old
- **Maths:** fractions
- **Java:** your own type that can calculate
- **You get:** an empty file

**Guess first:** you start with 0, and let Java add 0.1 ten times. Is the result **less** than 1, **exactly** 1, or **more** than 1?

## Step 1: is it broken?

Work in `exercises/src/main/java/jquanta/maths/exercises/level1/ExactNumbers.java`. Print `0.1 + 0.2`.

Then start with 0, and add 0.1 ten times. Was your guess right? Let Java check it as well, with `sum == 1`.

<details>
<summary>The answer</summary>

`0.1 + 0.2` gives 0.30000000000000004. Ten times 0.1 gives 0.9999999999999999. So it's a tiny bit **less** than 1! The first sum was too large, and this one is too small.

</details>

Your computer is not broken. Try to write 1/3 as a decimal number: 0.33333... You can go on forever. If you stop somewhere, it's almost 1/3, but not completely.

You have ten fingers, so you count in tens. A computer counts with only zeros and ones. And then it can't write 1/10 without going on forever! So it stops somewhere, and 0.1 is *almost* 1/10. Most of the time you don't see it, until you add a few of them.

## Step 2: a type for fractions

You know a way to write 1/3 without any mistake: as a fraction! Java doesn't have a type for that. So make it yourself, with two whole numbers:

```java
record Fraction(long numerator, long denominator) {
}
```

The number above the line is the *numerator*, and the number below it is the *denominator*. In 3/10, the numerator is 3 and the denominator is 10. A `long` is an `int` that can become much larger.

One fraction doesn't exist. Which one? Let your type refuse it.

<details>
<summary>The answer</summary>

You can't divide by 0. So check it when somebody makes a `Fraction`:

```java
Fraction {
    if (denominator == 0) {
        throw new IllegalArgumentException("You can't divide by 0");
    }
}
```

</details>

Give it a `toString` as well, so that Java prints `3/10`.

## Step 3: add two fractions

How much is 1/2 + 1/3? Do it on paper first. Then write a method `plus` in your record, that gets another fraction and gives back a new one.

<details>
<summary>Hint: how did that work again?</summary>

You can only add pieces of the same size. Cut the halves in 3 pieces, and the thirds in 2 pieces. Then they are all sixths: 3/6 + 2/6 = 5/6.

It always works if you multiply the denominators. Every numerator must then be multiplied by the *other* denominator.

</details>

<details>
<summary>The answer</summary>

```java
Fraction plus(Fraction other) {
    long n = numerator * other.denominator
            + other.numerator * denominator;
    return new Fraction(n, denominator * other.denominator);
}
```

1/2 + 1/3 = 5/6.

</details>

Now try 1/10 + 2/10. What do you get? Is it right?

## Step 4: two names for the same number

You got 30/100. That's right, but it's not very pretty. And Java thinks it's something else than 3/10. Check it: `equals` compares two records.

```java
System.out.println(new Fraction(2, 4).equals(new Fraction(1, 2)));
```

So make sure that there is only one way to write each number. Let your type make every fraction as simple as possible, as soon as it's made: 30/100 becomes 3/10.

<details>
<summary>Hint: what can you divide by?</summary>

You need the largest number that divides both the numerator and the denominator. For 30 and 100, that's 10. Euclid wrote down a clever way to find it, more than 2000 years ago:

*Divide the first by the second, and keep only the rest. Then do the same with the second and that rest. Go on until the rest is 0.*

100 and 30 → rest 10. 30 and 10 → rest 0. So it's 10.

```java
static long greatestDivisor(long a, long b) {
    while (b != 0) {
        long rest = a % b;
        a = b;
        b = rest;
    }
    return a;
}
```

</details>

<details>
<summary>Hint: where do you do this?</summary>

In the same place where you check for 0. There you can still change `numerator` and `denominator`, before Java keeps them:

```java
numerator = numerator / divisor;
denominator = denominator / divisor;
```

</details>

<details>
<summary>And if there is a minus?</summary>

−1/2 and 1/−2 are the same number as well. Choose one: the minus always goes to the numerator.

```java
// A minus always goes to the numerator
if (denominator / divisor < 0) {
    divisor = -divisor;
}
```

</details>

Now do step 1 again with your own type: add 1/10 ten times. Is it equal to 1?

<details>
<summary>The answer</summary>

Yes, exactly **1**. You made a type that calculates better than Java itself!

</details>

## Step 5: the 17 camels

This is an old story. A man leaves 17 camels to his three children. The oldest gets 1/2 of them, the second 1/3, and the youngest 1/9. But 17 camels divided by 2 is 8 and a half, and nobody wants half a camel.

A wise neighbor comes by, and lends them a camel. Now there are 18. The oldest gets 9, the second 6, and the youngest 2. That's 17 together! So there is one camel left. The neighbor takes it, and goes home.

Everybody got more than they should, and it cost nothing. How is that possible? Use your type to find out what went wrong.

<details>
<summary>The answer</summary>

1/2 + 1/3 + 1/9 = **17/18**. That's not 1! The father made a mistake: he didn't give away all his camels. There was 1/18 left, and the children shared that as well.

</details>

## Step 6: your own type goes wrong

Add 1 + 1/2 + 1/3 + 1/4 and so on, until 1/50. Print the sum after each step, also as a decimal number. Look carefully. What happens?

<details>
<summary>Hint: as a decimal number</summary>

```java
double value() {
    return (double) numerator / denominator;
}
```

</details>

<details>
<summary>The answer</summary>

Until 1/43, everything is fine: 4.35. Then you add 1/44, and suddenly the sum is **0.95**. Two steps later, it's even negative!

The numerator and the denominator get longer and longer. At 1/43, they have 18 digits. Then they don't fit in a `long` anymore. And Java doesn't tell you: it just goes on with a wrong number.

</details>

A wrong answer that looks normal is the worst kind of mistake. Your type should stop instead. Java has methods that check this for you: `Math.multiplyExact(a, b)` and `Math.addExact(a, b)`. Use them in `plus`.

<details>
<summary>The answer</summary>

```java
Fraction plus(Fraction other) {
    long d = other.denominator;
    long mine = Math.multiplyExact(numerator, d);
    long theirs = Math.multiplyExact(other.numerator, denominator);
    long n = Math.addExact(mine, theirs);
    return new Fraction(n, Math.multiplyExact(denominator, d));
}
```

Now your program stops at 1/44, with the message *long overflow*. It still can't do it, but at least it's honest.

</details>

## Step 7: the points that disappeared

This really happened. In 1982, the stock exchange of Vancouver started a new *index*. That's one number that tells if all prices together go up or down. It began at 1000 points.

About 3000 times per day, the index changed a little bit. After each change, the computer kept only three decimals, and threw the rest away. So 1000.4567 became 1000.456. Who cares about such a small piece?

How much do you lose with one change, on average? And in one day?

<details>
<summary>The answer</summary>

You lose something between 0 and 0.001. So on average it's 0.0005. Times 3000, that's **1.5 points per day**. And it always goes down, never up!

</details>

The index ran like this until November 1983. That's about 475 days on which people could buy and sell. Play it yourself. Each change is a random number between −0.05 and 0.05. Keep two indexes, with the same changes: one with all decimals, and one that throws the rest away. How far apart are they in the end?

<details>
<summary>Hint: throw the rest away</summary>

`Math.floor` makes a whole number out of a `double`, and throws the rest away. To keep three decimals, first multiply by 1000:

```java
index = Math.floor((index + change) * 1000) / 1000;
```

</details>

<details>
<summary>The answer</summary>

About **710 points** apart, and they started at 1000!

The real mistake was almost as large. One Friday, the index was at 524.811. That weekend, they repaired it, and it became 1098.892. So 574 points had disappeared. That's less than ours, so on most days there were probably fewer than 3000 changes.

</details>

How can you repair it, and still keep only three decimals?

<details>
<summary>The answer</summary>

*Round* it: 1000.4567 becomes 1000.457. Use `Math.round` in place of `Math.floor`. Now you are sometimes too high and sometimes too low, and that evens out. After 475 days, the mistake is less than 2 points, and usually less than 1.

</details>

## So which one should you use?

- **Something that you measure**, such as a length or a temperature: a `double`. You never measure with 16 digits, so you don't notice the mistake.
- **Something that you count or share**, such as money: an exact type. A bank doesn't want to lose a cent.

## How sure is this?

- **From real sources:** the camels are an old puzzle. The 3000 changes per day and the two numbers of the index are real.
- **Our choice:** the 475 days are our own estimate, and the size of the changes too. That size hardly matters for the points that you lose.

**Left out:**

- **How the index really worked:** it was calculated from the prices of many companies. We only added random changes.

What Java does with 0.1 is not random at all: you get exactly the same digits on every computer. And don't be too afraid of a `double`. If you add 0.1 a million times, you get 100000.0000013. That's good enough for almost everything.

## Extra challenges

- **Times:** add a method `times`, and let your program divide 18 camels.
- **Lucky numbers:** `0.5 + 0.25` is exactly right. Which other fractions can a computer write without a mistake?
- **Like in Egypt:** in ancient Egypt, people wrote fractions as a sum of different fractions with 1 as the numerator. So 3/4 was 1/2 + 1/4. How would they write 4/5? Let your program search.
- **No limit:** Java has a type `BigInteger`, for whole numbers of any length. Use it in your `Fraction`. How far do you get now?

<details>
<summary>Some answers</summary>

- **Lucky numbers:** a computer halves everything. So it can write halves, quarters, eighths, sixteenths, and everything that you can add up from those.
- **Like in Egypt:** for example 1/2 + 1/4 + 1/20. Take the largest one that fits each time.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The camels:** the [17-animal inheritance puzzle](https://en.wikipedia.org/wiki/17-animal_inheritance_puzzle) on Wikipedia.
- **The index:** the [Vancouver Stock Exchange](https://en.wikipedia.org/wiki/Vancouver_Stock_Exchange) on Wikipedia.

The library, JQuanta Common, has a `Fraction` as well: `jquanta.common.Fraction`. Compare it with yours. It can go a bit further, because it looks for the *smallest* denominator that fits both. In level 2, you can use it.

**Next:** [Secret messages](../4_secret_messages/secret_messages.md)
