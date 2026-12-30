# One wrong digit

**You make one typing mistake in a long number, and the website says at once: "This number is not correct." It didn't look the number up. So how does it know?**

![The number of a book, twice. In the second one, a digit is wrong, and the sum no longer ends in a 0](book.svg)

- **Level:** 1, from about 13 years old
- **Maths:** the remainder of a division, and why 97 is a good number
- **Java:** a loop over a `String`, a `record` that refuses mistakes, a `Set`
- **You get:** an empty file

Look at the back of a book. Next to the barcode is a number of 13 digits, the *ISBN*. The last digit doesn't tell you anything about the book. It is there to catch mistakes. Bank cards and bank accounts have the same kind of digits. But some of them are much better at it than others.

**Guess first:** by accident, you swap two digits next to each other, so you type 54 instead of 45. Which number *always* notices that: the number of **a book**, of **a bank card**, or of **a bank account**?

## Step 1: the number of a book

This is the rule for an ISBN. Go from left to right. The first digit counts once, the second one three times, the third one once, the fourth one three times, and so on. Add everything up. The result must end in a 0.

Write a method `isIsbn(String number)`. Try it with `9780306406157`, and with a book of your own.

Work in `exercises/src/main/java/jquanta/maths/exercises/information/OneWrongDigit.java`.

<details>
<summary>Hint: from a letter to a number</summary>

`number.charAt(i)` gives you a `char`, such as `'7'`. To calculate with it, you need the number 7:

```java
static int digit(String number, int place) {
    return Character.digit(number.charAt(place), 10);
}
```

</details>

<details>
<summary>The answer</summary>

```java
static boolean isIsbn(String number) {
    int sum = 0;
    for (int i = 0; i < number.length(); i++) {
        int digit = digit(number, i);
        sum += i % 2 == 0 ? digit : 3 * digit;
    }
    return sum % 10 == 0;
}
```

For this book, the sum is 100. That ends in a 0, so the number is good.

What if somebody types only 12 digits, or a letter? Begin your method with this, and those are refused as well:

```java
if (!number.matches("[0-9]{13}")) {
    return false;
}
```

</details>

## Step 2: a number that can't be wrong

In your program, the number of a book is a `String`. But so is your name, and so is a wrong number. Make a type `Isbn` that refuses every mistake.

<details>
<summary>The answer</summary>

```java
record Isbn(String digits) {
    Isbn {
        if (!isIsbn(digits)) {
            throw new IllegalArgumentException(
                    "There is a mistake in " + digits);
        }
    }
}
```

From now on, you check the number only once: when you make the `Isbn`. A method that asks for an `Isbn` never has to wonder if it is correct.

</details>

## Step 3: every typing mistake

Now make mistakes on purpose. Take a good number, and change one digit into another one. There are 13 places, and 9 wrong digits for each of them. So there are 117 possible mistakes. How many of them does your check miss?

<details>
<summary>Hint: change one digit</summary>

```java
String typed = number.substring(0, place)
        + wrong + number.substring(place + 1);
```

With `for (char wrong = '0'; wrong <= '9'; wrong++)`, you try all digits. Skip the one that was there already.

</details>

<details>
<summary>The answer</summary>

**None.** It notices all 117.

A digit that counts once changes the sum by 1 to 9, so the last digit of the sum is always different. A digit that counts three times changes it by 3, 6, 9, 12, 15, 18, 21, 24 or 27. None of those ends in a 0 either! That is why they chose 3, and not 2 or 5. If you count a digit five times, you don't see the difference between a 1 and a 3.

</details>

## Step 4: two digits in the wrong order

There is another mistake that people often make: they type 54 instead of 45. Take a thousand good numbers. In each of them, swap two digits next to each other, at every place. Which pairs does the check miss? Collect them in a `Set<String>`.

Two digits that are the same don't count, because then nothing changes.

<details>
<summary>Hint: a random good number</summary>

Make random numbers of 13 digits, until one of them passes your check. About 1 in 10 does. So `while (!isIsbn(number))` is fast enough.

</details>

<details>
<summary>The answer</summary>

It misses 10 of the 90 possible pairs:

`05 50 16 61 27 72 38 83 49 94`

The two digits always differ by 5. If you swap them, one digit counts twice more, and the other one twice less. So the sum changes by 2 × 5 = 10, and the last digit stays the same.

</details>

## Step 5: a card from the bank

A card has another rule. Now you start at the *right*. The last digit counts once, the one before it twice, then once, twice, and so on. If "twice" gives you more than 9, add its two digits: 2 × 8 = 16, and that becomes 1 + 6 = 7. The sum must end in a 0 again.

Hans Peter Luhn, who worked at IBM, invented this in the 1950s. Write `isCard`, and test it with `17893729974`. That is an example, not the card of a real person. Don't use a real card for this: you should never put its number in a program.

Which swaps does it miss?

<details>
<summary>Hint: use your method for another check</summary>

Don't copy your method for the swaps. Give it the check as well, as a `Predicate<String>`. That is a question about a `String` with yes or no as the answer:

```java
static Set<String> missedSwaps(int length,
        Predicate<String> check, Random random) {
    // use check.test(number) here
}
```

Then you call it with `missedSwaps(16, OneWrongDigit::isCard, random)`.

</details>

<details>
<summary>Hint: more than 9</summary>

For 10 to 18, adding the two digits is the same as subtracting 9. So you can write `value > 9 ? value - 9 : value`.

</details>

<details>
<summary>The answer</summary>

Only two pairs: `09` and `90`. Twice 9 is 18, and 1 + 8 is 9 again. So a 9 counts for 9 at every place, and a 0 counts for 0 at every place. All other swaps are noticed.

</details>

## Step 6: a bank account

A mistake with a bank account can cost you a lot of money. In many countries, an account has an *IBAN*. This one is an example from the United Kingdom: `GB82WEST12345698765432`. The 82 are the check digits. This is how a bank checks it:

1. Move the first four characters to the end: `WEST12345698765432GB82`.
2. Turn every letter into a number: A is 10, B is 11, up to Z, which is 35.
3. Now you have one very long number. Divide it by 97. The remainder must be 1.

The number is too long for an `int`, and even for a `long`. How do you do it?

<details>
<summary>Hint: a long division, like on paper</summary>

You need only the remainder. So go through the number from left to right, and keep the remainder all the time. For a digit, it becomes `(10 * rest + digit) % 97`. A letter gives you two digits, so there it is `(100 * rest + value) % 97`.

`Character.digit(c, 36)` works for digits *and* for letters: it turns an A into 10, and a Z into 35.

</details>

Invent accounts from the Netherlands: `NL`, two check digits, `TEST`, and then ten digits. Swap the digits again. And which part of all random numbers is good by luck, for each of the three checks?

<details>
<summary>The answer</summary>

```java
static int remainder(String text) {
    int rest = 0;
    for (char c : text.toCharArray()) {
        int value = Character.digit(c, 36);
        rest = (value > 9 ? 100 * rest + value
                : 10 * rest + value) % 97;
    }
    return rest;
}
```

| | One wrong digit | Pairs of digits that you can swap | Good by luck |
|---|---|---|---|
| Book (ISBN) | always noticed | 10 of the 90 | 1 in 10 |
| Card | always noticed | 2 of the 90 | 1 in 10 |
| Account (IBAN) | always noticed | **0** of the 90 | about 1 in 100 |

So only **a bank account** always notices it. It has two check digits instead of one. And 97 is a prime number, the largest one with two digits. If you swap two digits, the number changes by 9, 18, 27 and so on up to 81, sometimes with zeros behind it. You can never divide that by 97.

</details>

## How sure is this?

- **Exact:** what your program says about one wrong digit. You tried them all, and you know why. For the swaps, you tried only some of the numbers, but every pair at least once. The sums explain the rest.
- **From real sources:** the three rules, and the examples of a card and an account.
- **By chance:** how many random numbers are good by luck. You get something else every time, but it's always close to 1 in 10 or 1 in 100.

**Left out:**

- **Other mistakes,** such as a digit that you forget, or two mistakes at the same time.
- **A good number that is the wrong one.** If you type the account of somebody else without a mistake, every check says that it's fine.
- **People who cheat.** Everybody can calculate a check digit, so it doesn't stop them.

So if the check says "wrong", that is certain. If it says "good", it only means that you probably made no typing mistake.

## Extra challenges

- **Make the last digit yourself:** you know the first 12 digits of a new book. Which digit must come last?
- **A letter and a digit:** for an IBAN, swap a digit with a *letter* next to it. Three pairs are not noticed. Which ones?
- **The old books:** until 2007, an ISBN had 10 digits. The first one counted 10 times, the next one 9 times, down to once for the last one, and you had to be able to divide the sum by 11. Which swaps did it miss? And why did some books have an X at the end?

<details>
<summary>Some answers</summary>

- **Make the last digit yourself:** try the ten digits, until `isIsbn` says yes. Or calculate it: add up the first 12 digits with your rule, and see how much you need to get to the next number that ends in a 0. For `978030640615` you get 93, so the last digit is a **7**.
- **A letter and a digit:** `1B`, `2M` and `3X`. The B is 11, so `1B` becomes 111. And `B1` becomes 111 too! In a real IBAN it's hardly a problem, because every country has fixed places for the letters.
- **The old books:** it missed nothing, because 11 is a prime number as well. But then the last "digit" is sometimes 10. They wrote that as an X, like the Romans did. About 1 in 11 books had one.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Books, and other check digits:** [Check digit](https://en.wikipedia.org/wiki/Check_digit) and [ISBN](https://en.wikipedia.org/wiki/ISBN) on Wikipedia.
- **Cards, and the example:** the [Luhn algorithm](https://en.wikipedia.org/wiki/Luhn_algorithm) on Wikipedia.
- **Bank accounts, and the example:** [International Bank Account Number](https://en.wikipedia.org/wiki/International_Bank_Account_Number) on Wikipedia.

**Next:** [How strong is a password?](../2_how_strong_is_a_password/how_strong_is_a_password.md)
