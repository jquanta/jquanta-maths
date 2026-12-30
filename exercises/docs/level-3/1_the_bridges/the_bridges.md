# The bridges of Königsberg

**A city has a river, two islands and seven bridges. Can you make a walk that crosses every bridge exactly once?**

![A map with a river, two islands and seven bridges, with the letters a to g](map.svg)

- **Level:** 3, from about 17 years old
- **Maths:** networks, and how to be sure without trying everything
- **Java:** types for a network, sets, and a search
- **You get:** an empty file, and fewer hints

The second island is *East*. It's so large that it doesn't fit on the map. You may start and stop wherever you like. You can't swim, and you can't turn around halfway across a bridge. Try it first, with a pencil.

**Guess first:** how many of the seven bridges can you cross in one walk, without crossing one twice? At most **4**, **5**, **6** or all **7**?

## Step 1: what matters?

You need to put this city in your program. But not everything on the map is important. What can you leave out?

<details>
<summary>The answer</summary>

Almost everything! The shape of the islands, the length of the bridges, and how you walk on the land don't matter. You only need four pieces of land, and which bridge connects which two.

</details>

Make types for that, and put the seven bridges in a `Set`. Then print the size of your set. Is it 7?

Work in `exercises/src/main/java/jquanta/maths/exercises/level3/TheBridges.java`.

<details>
<summary>The answer</summary>

If your bridge only knows its two sides, then bridges `a` and `b` are *equal*. A `HashSet` silently keeps one of them, and you have 5 bridges left. `Set.of` is stricter, and throws an exception.

And if you write one of them the other way around, *north–island* instead of *island–north*, they are suddenly different.

In this city, the two are really different bridges. So give each of them a name:

```java
record Land(String name) {
}

record Bridge(String name, Land one, Land two) {
}
```

When are two things the same? That's one of the first questions to ask about every type that you make.

</details>

## Step 2: try every walk

Let your program try *all* walks, from every piece of land. What is the largest number of bridges that you can cross?

<details>
<summary>Hint: a walk is a bridge, and then a shorter walk</summary>

Write a method that gets the place where you are, and the bridges that are left. For every bridge that starts here, it crosses that bridge, and then asks itself the same question, with one bridge less. Use a *new* set each time.

A method `otherSide(Land from)` in `Bridge` is very useful.

</details>

<details>
<summary>The answer</summary>

**6**. You always miss at least one.

</details>

So now you know that it's impossible in Königsberg. But you don't know *why*. And what about a city with 100 bridges? Trying all walks would take far too long.

## Step 3: Euler's idea

In 1735, Leonhard Euler told the answer to the academy of St. Petersburg. He didn't look at the walks, but at the *land*.

Suppose that you walk through a piece of land, in the middle of your walk. You come in over one bridge, and leave over another one. So what do you know about the number of bridges there?

<details>
<summary>The answer</summary>

You use them up two by two. So if you cross them all, that piece of land has an *even* number of bridges.

There are only two exceptions: where you start, and where you stop. So at most **two** pieces of land can have an odd number.

</details>

Let your program count the bridges of each piece of land in Königsberg.

<details>
<summary>The answer</summary>

| Land | Bridges |
|---|---|
| Island | 5 |
| North | 3 |
| South | 3 |
| East | 3 |

Four odd ones, and at most two are allowed. So it's impossible, and you can prove it in one sentence!

</details>

## Step 4: is the rule enough?

Euler's rule tells you when it's *impossible*. But is it always possible if there are at most two odd ones? Find a city where that goes wrong.

<details>
<summary>The answer</summary>

Two islands with two bridges between them, and far away two others with two bridges as well. Every number is even, but you can never get from one part to the other. So you also need to check that you can *reach* every bridge.

With that, the rule is complete: then there is always a walk.

</details>

Write a method `isPossible`, with both parts of the rule. Then test it: make hundreds of small random cities, and compare your method with the search of step 2. Do they always agree?

Why is this a good test? And why isn't it a proof?

<details>
<summary>The answer</summary>

The two methods work in completely different ways, so it's unlikely that they make the same mistake. But you only test small cities, and only some of them. For *all* cities, you need to think, like Euler.

</details>

## Step 5: other cities

- **Today:** bridges `b` and `d` don't exist anymore, so there are five left. The city is now called Kaliningrad. Is the walk possible now? Where must you start?
- **One more bridge:** you may build an eighth bridge in the old city. Where do you put it?
- **A house:** you can draw this in one go as well. Why is that the same question? Where do you start, and how many ways are there?

![A house: a square with a cross inside, and a roof](house.svg)

<details>
<summary>The answers</summary>

- **Today:** yes! The island in the middle and the east have 3 bridges, the others have 2. You start at one of those odd ones, and stop at the other. There are 12 of these walks.
- **One more bridge:** between *any* two pieces of land! Both get one bridge more, so only two odd ones are left.
- **A house:** the corners are the land, and the lines are the bridges. The two corners at the bottom have 3 lines, so you start at one of them, and stop at the other. There are 44 ways from each, so 88 together.

</details>

## Step 6: find the walk, fast

Now you know *if* there is a walk. Can you also find one, in a city with 5050 bridges? Think of a way that never tries a bridge twice.

<details>
<summary>Hint: make a detour</summary>

Start at an odd piece of land, and just walk until you are stuck. Did you miss a few bridges? Then go back along your walk, until you are at a place where a bridge is left. Make a detour from there. Where will that detour end?

</details>

<details>
<summary>The answer</summary>

The detour always ends where it started, because all other numbers are even. So you can put it into your walk at that place. Repeat this until no bridge is left.

Our solution crosses 5050 bridges in less than a second. It's in the method `findWalk`.

</details>

There is a strange twin of this question: visit every *piece of land* exactly once. It looks just as easy. But nobody knows a fast way to do that for every large city, and nobody has proved that there is none!

## How sure is this?

- **Exact:** the walk is impossible. Your program tried every walk, and Euler's rule proves it as well.
- **From real sources:** the map with the seven bridges, the bridges of today, and the history of Euler.

**Left out:**

- **Almost everything about the city.** That's not a mistake here, it's the trick. The answer only depends on which bridge goes where.
- **Going around.** Somebody who may leave the city can walk around the river, far away. Then it's another question.

In many exercises, the answer is only close to the truth. This one is completely true, also in a thousand years. Only the map can change: with one bridge more, or less, there is another answer.

## Extra challenges

- **Back home:** when can you cross every bridge once, *and* end where you started?
- **The postman:** a postman must cross every bridge of Königsberg *at least* once, and end at home. How many times do they cross a bridge? And if they may end somewhere else?
- **Your own city:** look at a map of a city with many bridges. Is there a walk?

<details>
<summary>Some answers</summary>

- **Back home:** then the start needs an even number as well. So there may be no odd ones at all.
- **The postman:** 9 times, so two of the bridges twice. To cross a bridge again is the same as a second bridge next to it. You have four odd pieces of land, and one extra bridge repairs two of them. So you need two extra bridges, for example one from the island to the north and one from the south to the east. If they may end somewhere else, one extra is enough: 8 times.
- **Your own city:** count the bridges for each piece of land. If it's impossible, which bridge would you build? In Bristol, in England, there is a walk over all 45 large bridges, and people really do it.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The history, and the bridges of today:** [Seven Bridges of Königsberg](https://en.wikipedia.org/wiki/Seven_Bridges_of_K%C3%B6nigsberg) on Wikipedia.
- **The twin:** [Hamiltonian path problem](https://en.wikipedia.org/wiki/Hamiltonian_path_problem) on Wikipedia.

**Next:** [A secret that everybody may see](../2_a_public_secret/a_public_secret.md)
