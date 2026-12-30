# Find pi with random dots

**You throw thousands of dots on a square, without aiming. Can that tell you how large pi is?**

![A square with thousands of dots. The ones inside the circle are red, the others are blue](dots.png)

- **Level:** 2, from about 15 years old
- **Maths:** pi, area, and how fast an answer gets better
- **Java:** an interface with one method, and random numbers
- **You get:** an empty file, and `SimpleDrawing` to draw with

The square has sides of 2, and the circle just fits inside. So its radius is 1, and its area is π × 1 × 1 = π. How can you find that area, if you only throw dots? Think about it first.

**Guess first:** after a while, you throw 100 times more dots. How much better does your answer get: **100 times**, **10 times**, **twice**, or **not at all**?

## Step 1: dots in a square

Make a type `Point`, with a method that makes a random one in the square. Put the middle of the square at 0, 0. Between which numbers are x and y then?

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/FindPi.java`.

<details>
<summary>The answer</summary>

Between -1 and 1. `random.nextDouble()` gives you a number from 0 to 1. So first subtract 0.5, and then multiply by 2.

</details>

When is a point inside the circle?

<details>
<summary>The answer</summary>

If it's at most 1 away from the middle. With Pythagoras: `x * x + y * y <= 1`. You don't need the square root, because the root of 1 is 1.

</details>

## Step 2: look at them

Draw 5000 dots. Give the ones inside the circle another color.

<details>
<summary>Hint: how do you draw dots?</summary>

```java
SimpleDrawing drawing = new SimpleDrawing("Circle");
drawing.addDot("Inside", point.x(), point.y());
drawing.show();
```

Every name gets its own color: the first name that you use is red, the second blue. You need `import jquanta.common.charts.SimpleDrawing;`. There is more about it in [Charts and drawings](../../charts_and_drawings.md).

</details>

## Step 3: find pi

Now count. Which part of the dots is inside? And how do you get π from that?

<details>
<summary>The answer</summary>

The area of the square is 2 × 2 = 4. If 78.5% of the dots is inside, then the circle has about 78.5% of that area: 0.785 × 4 = 3.14.

</details>

Run it a few times, with 100 dots, with 10,000 and with a million. How good is your answer?

## Step 4: how fast does it get better?

Your answer is different every time. So measure how wrong it *usually* is: do it 20 times, and take the average distance to `Math.PI`. How much better does it get if you take 100 times more dots?

<details>
<summary>The answer</summary>

| Dots | Usual mistake, about |
|---|---|
| 100 | 0.13 |
| 10,000 | 0.013 |
| 1,000,000 | 0.0013 |

With 100 times more dots, it's only **10** times better. So for one more digit of π, you must wait 100 times longer!

</details>

You have seen this before, although it was hidden. It's true for every simulation, also for the ones with doors, birthdays and dice.

## Step 5: why would anybody do this?

You know π already. But what is the area of this heart?

![A heart, made of red dots](heart.png)

A point is inside the heart if (x² + y² − 1)³ is at most x² × y³. It fits in a square with sides of 3.

You won't find a formula for its area at school. But your program doesn't need one! It only has to know if a point is *inside*. So make a type for exactly that question, and let the circle and the heart both be one.

<details>
<summary>Hint: what is a shape?</summary>

```java
interface Shape {
    boolean contains(Point point);
}
```

An interface with one method can be written as a *lambda*:

```java
static final Shape CIRCLE =
        point -> point.x() * point.x() + point.y() * point.y() <= 1;
```

Now write one method `area`, that works for *every* `Shape`.

</details>

<details>
<summary>The answer</summary>

About **3.66**, so it's a bit larger than the circle.

This is called a *Monte Carlo method*, after the casino. People use it if a question is too difficult for a formula, but it's easy to check a single case.

</details>

## Step 6: a better idea

In the 3rd century BC, Archimedes did something else. He drew a shape with 6 equal sides *inside* a circle, and one *around* it. The circle must be in between. Then he took 12 sides, 24, 48 and 96.

For a circle with a diameter of 1, the distance around it is π. With 6 sides, it's 3 inside, and 2 × √3 = 3.46 outside. With twice as many sides, you get:

- new outside = 2 × inside × outside ÷ (inside + outside)
- new inside = √(inside × *new* outside)

Between which two numbers is π, if you go on until 96 sides?

<details>
<summary>The answer</summary>

| Sides | Inside | Outside |
|---|---|---|
| 6 | 3.00000 | 3.46410 |
| 12 | 3.10583 | 3.21539 |
| 24 | 3.13263 | 3.15966 |
| 48 | 3.13935 | 3.14609 |
| 96 | 3.14103 | 3.14271 |

After only 4 steps, you know that π starts with 3.14. And you know it *for sure*, which your dots can never tell you!

</details>

In 1654, Christiaan Huygens proved that the inside one gets closer to the circle *twice as fast* as the outside one. He was about 25 years old. How can you use that, to get much closer to π without more sides?

<details>
<summary>The answer</summary>

Don't take the middle of the two. Let the inside one count twice:

(2 × 3.14103195 + 3.14271460) ÷ 3 = 3.1415928

The real one is 3.1415927. Only the last digit is wrong!

So 4 small steps and a good idea give you a much better answer than a million dots.

</details>

## How sure is this?

- **Exact:** the borders of Archimedes. The real π is always between them.
- **From real sources:** what Archimedes and Huygens found.
- **Our choice:** the heart, and the number of dots.

**Left out:**

- **Real luck:** your computer doesn't throw anything. It calculates its random numbers, with a trick that looks like luck. For this exercise, that's good enough.

With dots, you are never sure. A million dots give you two or three good digits. And ten digits? If you throw 100 million dots every second, you have to wait about **54,000 years**.

## Extra challenges

- **Your own shape:** a ring, an egg or a letter. What is its area?
- **A ball in a cube:** now a point has three numbers. Which part of the cube is filled by the ball?

<details>
<summary>Some answers</summary>

- **Your own shape:** test it with a shape that you can calculate, such as a ring. Then you know if your program is right.
- **A ball in a cube:** about 52%. Exactly, it's π ÷ 6. So you can find π like this as well.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Archimedes and Huygens:** [Approximations of π](https://en.wikipedia.org/wiki/Approximations_of_%CF%80) on Wikipedia.
- **The method:** [Monte Carlo method](https://en.wikipedia.org/wiki/Monte_Carlo_method) on Wikipedia.

**Next:** [Shuffle the cards](../5_shuffle_the_cards/shuffle_the_cards.md)
