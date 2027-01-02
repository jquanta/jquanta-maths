# The best room

**Three friends rent a house for 1200 euros a month. One room has a balcony, one is next to the garden, and one is a small attic. Can you share the rent so that nobody wants to change?**

![A house with three rooms: an attic under the roof, a room with a balcony, and a room next to the garden, each with a price tag with a question mark](house.svg)

- **Level:** 2, from about 15 years old
- **Maths:** what "fair" means, inequalities, trying all possibilities
- **Java:** your own types that refuse mistakes, an `enum`, loops in loops
- **You get:** an empty file

If everybody pays 400 euros, there is a problem: all three want the balcony. They can draw lots, but then two of them are jealous for a year.

So they do something smart. Each of them divides the 1200 euros over the rooms, and tells what every room is worth to *them*:

| | Balcony | Garden | Attic |
|---|---|---|---|
| Ann | 600 | 350 | 250 |
| Bob | 550 | 400 | 250 |
| Cas | 500 | 350 | 350 |

**Guess first:** what is a fair price for the attic: **150**, **200**, **300** or **400** euros? And who should live there?

## Step 1: wishes and prices

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/TheBestRoom.java`. Make an `enum Room`, and two types:

- `Wishes`: a name, and what every room is worth to this person
- `Prices`: the price of every room

Both must add up to 1200 euros. Let your types refuse anything else.

Your **gain** is what a room is worth to you, minus its price. If Ann gets the balcony for 400 euros, she gains 200. Write a method `favorite`, that gives the room with the largest gain. Which room does everybody want, if all rooms cost 400 euros?

<details>
<summary>The answer</summary>

The balcony, all three. Ann gains 200, Bob 150 and Cas 100. In every other room, they gain nothing or lose something.

</details>

## Step 2: who gets which room?

Forget the prices for a moment. In how many ways can three people take three rooms? For each way, add up what the rooms are worth to the people who live in them. Which way gives the most?

<details>
<summary>The answer</summary>

There are 3 × 2 × 1 = 6 ways.

| Balcony | Garden | Attic | Together |
|---|---|---|---|
| Ann | Bob | Cas | **1350** |
| Bob | Ann | Cas | 1250 |
| Ann | Cas | Bob | 1200 |
| Bob | Cas | Ann | 1150 |
| Cas | Bob | Ann | 1150 |
| Cas | Ann | Bob | 1100 |

In the best way, the rooms are worth 1350 euros to them, and they pay only 1200. So there are 150 euros of happiness to share.

</details>

## Step 3: is anybody jealous?

You are **jealous** if another room, for its own price, gives you a larger gain than your own room. Write a method `nobodyJealous`. It gets the wishes, who has which room, and the prices.

Take the best way of step 2. Is anybody jealous if they pay 400 euros each? And if everybody pays what they said, so 600, 400 and 350 euros, what goes wrong then?

<details>
<summary>The answer</summary>

With 400 euros each, Bob and Cas are both jealous of Ann.

With 600, 400 and 350 euros, nobody gains anything, so nobody is jealous. But together, that is 1350 euros: 150 euros too much. Your type `Prices` refuses it. If they take off 50 euros each, is that fair? Try it: 550, 350 and 300.

It works! Each of them gains 50 euros, and nobody wants to change. But is it the only answer?

</details>

## Step 4: all fair prices

Let your program try all prices, in steps of 10 euros. The prices of two rooms give you the third one. How many lists of prices are there where nobody is jealous? What is the lowest price for the balcony, and what is the highest?

Then try the same with another way of step 2. For example, Bob gets the balcony, and Ann the garden.

<details>
<summary>The answer</summary>

There are **54** lists. The balcony costs 500 to 600 euros, the garden 320 to 400, and the attic 240 to 350.

So if you guessed **300** for the attic, you were right. For 200 euros, it's so cheap that somebody else wants it as well. For 400 euros, Cas doesn't want it anymore.

![Two lines that make a shape like a leaf: the lowest and the highest fair price of the garden room, for every price of the balcony. The answer of the library is a dot in the middle](fair_prices.png)

With any other way, there is **no** fair list at all. So the way that is worth the most is the only way that can be fair.

</details>

<details>
<summary>Why is that?</summary>

Take two people who are both not jealous. Ann doesn't want Bob's room, and Bob doesn't want Ann's room:

- Ann: my value − my price ≥ Bob's room to me − his price
- Bob: my value − my price ≥ Ann's room to me − her price

Add them up. All prices are on both sides, so they disappear. What is left: both rooms together are worth at least as much as when they change. The same works for three people, or for ten. So if nobody is jealous, no other way can be worth more.

And it also works the other way around: for the best way, there are *always* fair prices. That's harder to prove.

</details>

## Step 5: one answer

54 lists are too many. Bob likes the lists where he pays 320 euros, and Ann the ones where she pays 500. The library chooses a list in the middle:

```java
RentDivision<String, Room> rent = RentDivision.of(
        Map.of("Ann", ANN.worth(), "Bob", BOB.worth(),
                "Cas", CAS.worth()), 1200);
```

What does everybody pay? And why does the library give you a `Fraction`, and not a `double`?

<details>
<summary>The answer</summary>

Ann pays 550 euros, Bob 366⅔ and Cas 283⅓. With fractions, that is *exactly* 1200 euros together. With rounded numbers, a cent can get lost.

</details>

## Step 6: a small lie

Ann hears how it works. She really wants the balcony, but she would like to pay less. So she says that the rooms are worth 560, 370 and 270 euros to her. What does she pay now?

And then she tries 500, 400 and 300 euros. What happens?

<details>
<summary>The answer</summary>

- With the small lie, she still gets the balcony, and pays 535.56 euros. So she saves 14 euros a month, and Bob and Cas pay them.
- With the large lie, **Bob** gets the balcony. Ann gets the garden for 377.78 euros, and it's really worth only 350 euros to her. She loses 28 euros, and with the truth, she would gain 50.

So a lie can help, but you must know what the others say. If you don't, the truth is a safe choice: whatever the others say, you're never jealous. Is there a way where lying never helps? Not if you also want that nobody is jealous, and that the prices are exactly the rent.

</details>

## Step 7: the things of grandmother

Eva and Finn inherit four things from their grandmother. They don't want to sell them. Each of them has 100 points to divide:

| | Piano | Painting | Boat | Clock |
|---|---|---|---|---|
| Eva | 50 | 20 | 20 | 10 |
| Finn | 30 | 10 | 40 | 20 |

First, give everything to the one who wants it the most. Is that fair? Then use [`AdjustedWinner`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/voting/AdjustedWinner.java) from the library. What does it do with the piano?

<details>
<summary>The answer</summary>

Eva gets the piano and the painting, so 70 points. Finn gets the boat and the clock, so 60 points. Both have more than half of their own points! But Eva has more than Finn.

The library moves a small part of the piano: Eva gets ⅞ of it, and Finn ⅛. Now both have exactly **63.75 points**. Of course, you don't use a saw. The piano can stay with Finn for one and a half months a year, or Eva pays him for his part.

There is always at most *one* thing that has to be shared like this.

</details>

## How sure is this?

- **Exact:** with these prices, nobody is jealous. That is a proof, not a guess.
- **Our choice:** the friends, the house, the things of grandmother, and all numbers. And what we call *fair*.

**Left out:**

- **Money.** The program doesn't know how much money somebody has. If Cas has little money, 283 euros can still be a lot.
- **Lies.** It believes everything that people say.
- **Other ideas of fair.** "Everybody pays the same" and "who earns more, pays more" are good ideas too.

So the numbers are right, but maths can't choose what is fair. It can only tell you what each idea leads to.

## Extra challenges

- **Four friends.** Dan moves in as well, and there is a fourth room. In how many ways can they take the rooms now? And ten friends? Does your program still work?
- **A terrible attic.** The rent is still 1200 euros. For Ann, the rooms are worth 1000, 200 and 0 euros, for Bob 900, 300 and 0, and for Cas 1200, 0 and 0. What does the library say? Look at the price of the attic.
- **Only two people.** For a cake, there is a very old way: one cuts, and the other one chooses. Which of the two would you like to be?

<details>
<summary>Some answers</summary>

- **Four friends:** 24 ways, and with ten friends 3,628,800. The library doesn't try them all, but it remembers the best way for every group of rooms.
- **A terrible attic:** its price is below 0. The others *pay* somebody to live there. Strange, but nobody is jealous.
- **Only two people:** the one who chooses never gets less than the one who cuts. If you cut, you can make sure of half. If you choose, you may get lucky.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Rooms and rent:** [Rental harmony](https://en.wikipedia.org/wiki/Rental_harmony) on Wikipedia.
- **A list in the middle, and what people think about it:** [Which is the fairest (rent division) of them all?](https://people.cs.umass.edu/~yzick/papers/rent.ec16.pdf) by Kobi Gal, Moshe Mash, Ariel Procaccia and Yair Zick. They choose in another way than our library.
- **The things of grandmother:** [Adjusted winner procedure](https://en.wikipedia.org/wiki/Adjusted_winner_procedure) on Wikipedia. Steven Brams and Alan Taylor thought of it.

**Next:** [The best load](../10_the_best_load/the_best_load.md)
