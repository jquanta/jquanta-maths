# The best load

**A van may carry 1000 kg, and there is room for 5.2 m³. You can take heavy potatoes, or light bread that needs much space. With which load can the most people eat?**

![An open van, with two limits: 1000 kg and 5.2 cubic meters. Next to it a small, heavy crate of potatoes and a large, light crate of bread](van.svg)

- **Level:** 2, from about 15 years old
- **Maths:** inequalities, lines in a chart, and why the best answer is in a corner
- **Java:** types with units, loops in loops, lists
- **You get:** an empty file, and a type from the library that finds the best answer

You drive the van of a food bank. In the warehouse are more than enough crates of two kinds:

| | Mass | Volume | Meals |
|---|---|---|---|
| Potatoes | 20 kg | 0.04 m³ | 40 |
| Bread | 8 kg | 0.08 m³ | 30 |

A crate of potatoes gives more meals, and it is smaller. But it's also much heavier.

**Guess first:** which load gives the most meals? **Only potatoes**, **mostly potatoes**, **mostly bread** or **only bread**? Count the crates.

## Step 1: two limits that you can't mix up

Make a type `Crate`, with a `Mass`, a `Volume` and a number of meals. And a type `Load`, with the number of crates of each kind. Give `Load` a method that tells if it fits in the van.

What happens if you compare the volume with the 1000 kg by mistake?

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/TheBestLoad.java`.

<details>
<summary>Hint: calculating with units</summary>

`Mass` and `Volume` are in `org.djunits.quantity`. You can multiply them by a number and add them up:

```java
static final Crate POTATOES = new Crate(
        Mass.of(20, "kg"), Volume.of(0.04, "m3"), 40);

Mass mass = POTATOES.mass().scaleBy(potatoes)
        .add(BREAD.mass().scaleBy(bread));
```

</details>

<details>
<summary>The answer</summary>

Java refuses it: a `Volume` is not a `Mass`. That's useful here, because this whole exercise is about two limits at the same time.

Be careful with exactly 5.2 m³. A computer can't write 0.04 exactly, as you saw in [A computer that can't add](../../level-1/3_a_computer_that_cant_add/a_computer_that_cant_add.md). So allow a very small mistake, or a full van is suddenly too full:

```java
return mass().si() <= 1000 + 1e-9
        && volume().si() <= 5.2 + 1e-9;
```

</details>

## Step 2: only one kind

How many meals do you bring if you take only potatoes? And only bread? What is left over in the van?

<details>
<summary>The answer</summary>

- **Only potatoes:** 50 crates, so **2000** meals. The van is at its 1000 kg, but there is still 3.2 m³ of air in it.
- **Only bread:** 65 crates, so **1950** meals. The van is full, but it could carry 480 kg more.

Each time, you waste the other limit.

</details>

## Step 3: try everything

Let your program try all loads that fit. How many are there? Which one gives the most meals?

<details>
<summary>The answer</summary>

There are 2296 loads, and the best one is **30 crates of potatoes and 50 of bread**. That's **2700** meals, so 700 more than with potatoes only!

So it's **mostly bread**, although one crate of bread gives fewer meals. The load weighs exactly 1000 kg, and it is exactly 5.2 m³. Nothing is wasted.

</details>

## Step 4: look at it

Draw a [chart](../../charts_and_drawings.md), with the crates of potatoes from left to right, and the crates of bread from bottom to top. So every load is a point. Then draw these lines:

- all loads of exactly 1000 kg
- all loads of exactly 5.2 m³
- all loads with exactly 1500 meals, and the same for 2100 and 2700

Where are the loads that fit? And what do you notice about the three lines with the meals?

<details>
<summary>Hint: two points are enough</summary>

These lines are straight, so you need only two points for each. For 1000 kg: 50 potatoes and 0 bread is one of them. With 65 bread, there is 480 kg left, so that is 24 potatoes.

</details>

<details>
<summary>The answer</summary>

![Two lines for the limits, that cross at 30 potatoes and 50 bread. Three parallel lines with the same number of meals. The one with 2700 meals only touches the corner](loads.png)

What fits is below *both* limits. It's a shape with four corners. The lines with the meals are parallel, and more meals is further to the top right.

So push that line to the top right, as far as you can. The last point that it touches is a **corner**. That works for every shape like this, with straight sides. So you don't have to try 2296 loads. You only need to look at four corners: nothing, only potatoes, only bread, and the point where the two limits cross.

</details>

Could the line also touch a whole side at the end, and not only a corner?

<details>
<summary>The answer</summary>

Yes, if the line with the meals is parallel to that side. Then all loads on that side are equally good. But its two corners are too, so it is still enough to look at the corners.

</details>

## Step 5: a warehouse with a hundred kinds

With two kinds of crates, trying everything is easy. With a hundred kinds, it's impossible. But there are still corners, and there is a smart way to walk from one corner to a better one, until there is no better one. It's called the *simplex method*, and the library has it:

```java
LinearProgram.Best best = LinearProgram.most(40, 30)
        .atMost(Mass.of(1000, "kg"),
                POTATOES.mass(), BREAD.mass())
        .atMost(Volume.of(5.2, "m3"),
                POTATOES.volume(), BREAD.volume())
        .solve();
```

It needs the import `jquanta.maths.optimization.LinearProgram`. Does it find the same load? What changes if there are only 40 crates of bread? Add `.noMoreThan(40, 1)` for that. The things are numbered from 0, so bread is number 1.

<details>
<summary>The answer</summary>

It's the same: 30 and 50. With at most 40 crates of bread, you take 34 crates of potatoes, and you get **2560** meals. The corner moved: now the van is still at its 1000 kg, but it isn't full anymore.

</details>

In 1945, the American economist George Stigler asked: what is the cheapest food for a year, with enough of everything that your body needs? He chose from 77 foods, but there was no good method yet. With clever guessing, he came to $39.93 for a whole year, mostly for flour and beans. Two years later, George Dantzig invented the simplex method. A team used it to find the real answer: $39.69. Stigler was only 24 cents off. But nobody could know that before.

## Step 6: parcels

The next day, you get eleven parcels, and cargo bikes that can carry 100 kg each. How many bikes do you need? The parcels come in like this, in kilograms:

37, 50, 23, 29, 17, 20, 16, 47, 50, 57, 54

Do it in the simple way first: put every parcel on the first bike that still has room for it. If there is none, take a new bike. Then sort the parcels, and begin with the heaviest one. Is that better?

<details>
<summary>Hint: a list of lists</summary>

A bike is a `List<Mass>`, so all bikes together are a `List<List<Mass>>`. `a.le(b)` tells if a mass is less than another one, or equal.

You sort a list with the heaviest first like this:

```java
parcels.stream()
        .sorted(Comparator.<Mass>naturalOrder().reversed())
        .toList()
```

</details>

<details>
<summary>The answer</summary>

- **As they come in:** 6 bikes.
- **The heaviest first:** 5 bikes. The large parcels are the difficult ones, and small ones still fit in the gaps that are left.

You know this from packing a suitcase: shoes first, socks last.

</details>

## Step 7: is 5 the best?

Together, the parcels are 400 kg. So you need at least 4 bikes. Is that possible? Try it by hand, or let your program try everything.

<details>
<summary>Hint: try everything</summary>

Write a method that puts parcel number `next` on each of the bikes, one after the other. If it fits, the method calls itself for `next + 1`. If that doesn't work out, take the parcel off again, and try the next bike.

</details>

<details>
<summary>The answer</summary>

Yes, and then all four are completely full:

- 57 + 23 + 20
- 54 + 29 + 17
- 50 + 50
- 47 + 37 + 16

With the heaviest first, 57 and 37 went on one bike. That looked good, but the last 6 kg were useless.

</details>

So the two puzzles look the same, but they are not. For the van, you can walk from corner to corner, and you are sure of the answer. Parcels can't be cut into pieces, so there are no corners to walk along. For puzzles like this, nobody knows a method that is always right *and* always fast. Most experts think that there is none.

But "the heaviest first" is never very bad. In 2007, György Dósa proved exactly how bad it can get. If the best answer is 9 bikes, for example, it never needs more than 11.

## How sure is this?

- **From real sources:** the story of the cheapest food, and how bad "the heaviest first" can get.
- **Our choice:** the van, the crates, the meals, the parcels and the bars.

**Left out:**

- **Air.** Real crates never fill a van completely. There is always some space between them.
- **What people like.** Nobody wants to eat only potatoes for a week, however good that looks in a chart.
- **What is healthy.** A meal is more than filling your stomach.

For these numbers, 30 and 50 is exactly the best load: your program tried them all. But it only knows the limits that you give it. If something is important to you, you have to make it a rule.

## Extra challenges

- **A roof box:** you can put 0.1 m³ on the roof, so now there is room for 5.3 m³. What does the library say? And what is the best load with whole crates? Can you simply round?
- **What is more useful:** a van that can carry 100 kg more, or a van with 1 m³ more room?
- **As cheap as possible:** for a day of walking, you need at least 4200 kJ and 45 g of protein. One bar has 1000 kJ and 5 g of protein, and costs 50 cents. The other one has 600 kJ and 15 g, and costs 75 cents. How many of each do you buy? Use `LinearProgram.least` and `atLeast`.

<details>
<summary>Some answers</summary>

- **A roof box:** the library says 29.4 crates of potatoes and 51.6 of bread, and 2721.9 meals. If you round those to 29 and 52, it doesn't fit. If you round them down, to 29 and 51, you get 2690 meals. But the old load, 30 and 50, still gives 2700, and that's the best one! So with whole numbers, the roof box doesn't help at all.
- **What is more useful:** 100 kg more gives about 156 meals more, and 1 m³ more gives about 219. So the room, if both cost the same.
- **As cheap as possible:** 3 of the first and 2 of the second, for 3 euros.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The corners:** [Linear programming](https://en.wikipedia.org/wiki/Linear_programming) and the [Simplex algorithm](https://en.wikipedia.org/wiki/Simplex_algorithm) on Wikipedia.
- **The cheapest food:** [Stigler diet](https://en.wikipedia.org/wiki/Stigler_diet) on Wikipedia.
- **The parcels:** [Bin packing problem](https://en.wikipedia.org/wiki/Bin_packing_problem) and [First-fit-decreasing bin packing](https://en.wikipedia.org/wiki/First-fit-decreasing_bin_packing) on Wikipedia.

**Next:** [The bridges of Königsberg](../../level-3/1_the_bridges/the_bridges.md), the first exercise of level 3.
