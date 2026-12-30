# Draw a star

**You can draw a star with five points without lifting your pen. Can you teach that to your computer? And which other stars can it draw?**

![A turtle that draws a star with five points](star.svg)

- **Level:** 1, from about 13 years old
- **Maths:** angles, and dividing
- **Java:** your own type, a loop, and degrees that can't be mixed up
- **You get:** an empty file, and `SimpleDrawing` to draw with

First draw a star on paper, in one go. Look at what your pen does: it goes straight ahead, it turns, it goes straight ahead again...

**Guess first:** how far does it turn at each point? **36**, **72**, **108** or **144** degrees?

## Step 1: a turtle

Imagine a small turtle on the paper, that pulls a pen behind it. It only knows where it is, and in which direction it looks. And it can do two things: walk forward, and turn left.

Make a type `Turtle` for it. For the direction, use an `Angle` from DJUnits. Then you can write `new Angle(90, Angle.Unit.deg)`, and nobody has to guess if you mean degrees.

Work in `exercises/src/main/java/jquanta/maths/exercises/level1/DrawAStar.java`.

<details>
<summary>Hint: how does it walk?</summary>

The cosine tells you how far you go to the right, and the sine how far you go up:

```java
record Turtle(double x, double y, Angle heading) {

    Turtle forward(double distance) {
        double newX = x + distance * Math.cos(heading.si);
        double newY = y + distance * Math.sin(heading.si);
        return new Turtle(newX, newY, heading);
    }
}
```

You don't know sines and cosines yet? No problem, you can just use this. You need `import org.djunits.quantity.Angle;`.

</details>

<details>
<summary>Hint: how does it turn?</summary>

It stays where it is, but gets a new heading. You can add up angles with `heading.add(angle)`.

</details>

## Step 2: why not just a number?

Let Java print `Math.sin(90)`. With your calculator on degrees, the sine of 90 is 1. What does Java say?

<details>
<summary>The answer</summary>

0.894. Java doesn't use degrees, but *radians*. Then a full circle is not 360, but 2 × π, about 6.28. Java doesn't warn you, because 90 is just a number.

An `Angle` knows its own unit. You make it in degrees, and `heading.si` gives you the radians that `Math.sin` needs. So your turtle never turns the wrong way because of this.

</details>

## Step 3: a square

Let your turtle walk around a square. How far does it turn at each corner?

<details>
<summary>Hint: how do you draw?</summary>

```java
SimpleDrawing drawing = new SimpleDrawing("My square");
drawing.addPoint("Square", turtle.x(), turtle.y());
drawing.show();
```

Add a point every time that your turtle has arrived somewhere. Points with the same name are connected. You need `import jquanta.common.charts.SimpleDrawing;`. There is more about it in [Charts and drawings](../../charts_and_drawings.md).

</details>

<details>
<summary>The answer</summary>

90 degrees, 4 times. Together, that's 360 degrees: at the end, your turtle has turned around exactly once, and looks in the same direction as before.

</details>

Now draw a triangle. Be careful: 60 degrees is wrong! Do you see why?

<details>
<summary>The answer</summary>

The corner *inside* the triangle is 60 degrees. But the turtle turns on the *outside*: 120 degrees. And 3 × 120 = 360 again.

</details>

## Step 4: the star

Now the star with five points. How far does the turtle turn at each point? Try it out, or think about this first: look at your pen again. How many times does it go around before you are back?

<details>
<summary>The answer</summary>

*Twice*. So it turns 2 × 360 = 720 degrees in total, in 5 parts. That's **144 degrees** for each point.

Did you guess 36? That's the sharp corner *inside* a point. The turtle turns on the outside again, and 180 − 36 = 144.

</details>

Write a method that draws a star with any number of points, and any number of rounds.

<details>
<summary>The answer</summary>

```java
static Angle turn(int points, int rounds) {
    return degrees(360.0 * rounds / points);
}

static SimpleDrawing star(int points, int rounds) {
    String title = points + " points, " + rounds + " rounds";
    SimpleDrawing drawing = new SimpleDrawing(title);
    Turtle turtle = START;
    drawing.addPoint("Star", turtle.x(), turtle.y());
    for (int i = 0; i < points; i++) {
        turtle = turtle.forward(1).turnLeft(turn(points, rounds));
        drawing.addPoint("Star", turtle.x(), turtle.y());
    }
    return drawing;
}
```

`START` is a turtle at 0, 0 that looks to the right. `degrees` is a small method that makes an `Angle`.

</details>

## Step 5: which stars are possible?

Draw a star with 7 points and 2 rounds. And one with 3 rounds. Then try 6 points and 2 rounds. What happens?

<details>
<summary>The answer</summary>

![Four drawings: 7 points with 2 rounds and with 3 rounds are stars. 6 points with 2 rounds is only a triangle. 8 points with 3 rounds is a star](stars.svg)

With 7 points, you get two different stars. But with 6 points and 2 rounds, you get a triangle! After 3 lines, the turtle is back, and then it does the same again.

</details>

How can you know this *without* drawing? And for how many points is there no star at all? Let your program count the different stars for 5 to 12 points.

<details>
<summary>Hint: look at a fraction</summary>

6 points and 2 rounds: that's 2/6 of a circle. Can you make that fraction simpler?

</details>

<details>
<summary>Hint: when can you stop counting?</summary>

With 7 points, 4 rounds gives you the same star as 3 rounds, but the turtle walks in the other direction. So you only need less than half of the points. And 1 round is never a star.

</details>

<details>
<summary>The answer</summary>

2/6 is the same as 1/3, so it's a triangle. You only get a star with all your points if you *can't* make the fraction simpler.

| Points | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 |
|---|---|---|---|---|---|---|---|---|
| Different stars | 1 | **0** | 2 | 1 | 2 | 1 | 4 | 1 |

Only 6 has no star that you can draw in one go. You know the star with six points, of course. But that one is made of *two* triangles, so you have to lift your pen.

</details>

## How sure is this?

- **Exact:** the angles, and the number of different stars. That's geometry, so it's true for every star, on paper and on Mars.
- **Our choice:** the turtle, and lines with a length of 1.

**Left out:**

- **Rounding:** your computer can't write every number exactly. So your turtle doesn't come back at 0, but at something like 0.0000000000000001. You can't see that in a drawing, but `x == 0` can be `false`.
- **Real robots:** their wheels slip, and they never turn exactly 144 degrees. In the extra challenges, you find out how much that matters.

## Extra challenges

- **A spiral:** let each line be a bit longer than the one before, and turn 91 degrees each time. Then try 89, 119 and 144.
- **A circle:** your turtle can't walk in a curve. Can you still draw a circle?
- **A robot with a mistake:** a real robot draws your star with lines of 1 meter. But it always turns 1 degree too far: 145 degrees. How far from the start is it after 5 lines? And what do you see if it never stops?
- **Your own drawing:** a house, your name, or a snowflake. Use a new name in `addPoint` for another color.

<details>
<summary>Some answers</summary>

- **A spiral:** with 90 degrees it would be a tidy square spiral. That one degree more makes the whole drawing turn slowly.
- **A circle:** take 360 very small steps, and turn 1 degree each time. It's really a shape with 360 sides, but nobody sees that.
- **A robot with a mistake:** it's 4.6 centimeters from the start, so the star doesn't close. If it goes on, it draws a beautiful star with 72 points! That's because 145/360 is the same as 29/72: 72 points in 29 rounds.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Stars like these:** [Star polygon](https://en.wikipedia.org/wiki/Star_polygon) on Wikipedia.
- **The turtle:** [Turtle graphics](https://en.wikipedia.org/wiki/Turtle_graphics) on Wikipedia.

**Next:** [When do you stop looking?](../6_when_do_you_stop_looking/when_do_you_stop_looking.md)
