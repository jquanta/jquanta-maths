# Charts and drawings

**A picture often shows you more than a list of numbers. There are two ways to make one, and both take three steps: create it, add points, show it.**

| | `SimpleChart` | `SimpleDrawing` |
|---|---|---|
| **Use it for** | Numbers that you want to compare | Shapes |
| **Example** | How a chance grows with the number of people | A star, or thousands of dots |
| **You see** | Two axes with numbers | Only your lines and dots |
| **Scale** | Fills the window, so a circle can look like an egg | The same in both directions, so a circle stays round |

## A chart

You may choose your pocket money. Either you get 20 coins every week, or you get 1 coin in the first week, 2 in the second, then 4, and so on. Which one is better?

Make a new class `ChartExample` in `exercises/src/main/java/jquanta/maths/exercises`, copy this into it, and run it:

```java
package jquanta.maths.exercises;

import jquanta.common.charts.SimpleChart;

public class ChartExample {

    public static void main(String[] args) {
        // 1. Create the chart
        SimpleChart chart = new SimpleChart("Which pocket money?");
        chart.setXAxis("Week");
        chart.setYAxis("Coins in that week");

        // 2. Add points: one for every week
        int coins = 1;
        for (int week = 1; week <= 7; week++) {
            chart.addPoint("Always the same", week, 20);
            chart.addPoint("Twice as many", week, coins);
            coins = coins * 2;
        }

        // 3. Show the chart
        chart.show();
    }
}
```

This window opens:

![A chart with a flat line at 20 coins, and a line that goes up faster and faster, to 64 coins in week 7](chart_example.png)

- Points with the **same name** become a line, in the order in which you add them.
- A name with **only one point** becomes a dot.
- `setXAxis` and `setYAxis` tell what your numbers mean. Without them, it only says *Number*.

**Your turn:** change the chart, so that it shows all coins *together*. Which one is better after 7 weeks? And after 8?

<details>
<summary>The answer</summary>

After 7 weeks, you have 140 coins if you always get the same, and 127 with the other one. After 8 weeks, it's 160 against 255!

</details>

Do your numbers have a unit, such as meters or seconds? `SimpleChart` can do that as well. Stevin Physics has [a page about that](https://markhm.github.io/stevin-physics/exercises/docs/drawing_a_chart.html).

## A drawing

Now the same three steps with `SimpleDrawing`. Call this class `DrawingExample`:

```java
package jquanta.maths.exercises;

import jquanta.common.charts.SimpleDrawing;

import java.util.Random;

public class DrawingExample {

    public static void main(String[] args) {
        // 1. Create the drawing
        SimpleDrawing drawing = new SimpleDrawing("Snow on the stairs");

        // 2. Add points, and loose dots
        for (int step = 0; step < 5; step++) {
            drawing.addPoint("Stairs", step, step);
            drawing.addPoint("Stairs", step, step + 1);
        }
        drawing.addPoint("Stairs", 5, 5);

        Random random = new Random();
        for (int i = 0; i < 300; i++) {
            double x = 5 * random.nextDouble();
            double y = 7 * random.nextDouble();
            if (y > x + 1) {
                drawing.addDot("Snow", x, y);
            }
        }

        // 3. Show the drawing
        drawing.show();
    }
}
```

![Red stairs with five steps, and blue dots above them](drawing_example.png)

- `addPoint` makes a line, and `addDot` makes a loose dot.
- The first number is how far to the right, and the second is how high.
- Every name gets its own color. The first one is red, then blue, green, purple and orange.
- You don't choose how large it is. Your drawing always fits in the window.

## It doesn't work!

<details>
<summary>No window opens</summary>

Did you call `show()` at the end?

</details>

<details>
<summary>I get lots of windows</summary>

Then `show()` is inside your loop. Put it below the loop.

</details>

<details>
<summary>I see almost nothing</summary>

Then you probably create the chart or the drawing inside the loop, so you start with an empty one every time. Put `new SimpleChart(...)` or `new SimpleDrawing(...)` above the loop.

</details>

<details>
<summary>There is a line right through my drawing</summary>

Points with the same name are all connected, also if you meant to start somewhere else. Use a new name for the next part.

</details>

## Use it in the exercises

- **A chart:** [The same birthday](level-1/2_the_same_birthday/the_same_birthday.md) and [Is the test right?](level-2/3_is_the_test_right/is_the_test_right.md)
- **A drawing:** [Draw a star](level-1/5_draw_a_star/draw_a_star.md) and [Find pi with random dots](level-2/4_find_pi/find_pi.md)
