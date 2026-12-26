# Charts and drawings

**A picture often shows you more than a list of numbers. There are three ways to make one, and all of them take three steps: create it, add something, show it.**

| | Use it for | You see |
|---|---|---|
| `SimpleChart` | Numbers that you want to compare, such as how a chance grows with the number of people | Two axes with numbers. It fills the window, so a circle can look like an egg |
| `SimpleDrawing` | Shapes, such as a star, or thousands of dots | Only your lines and dots. A circle stays round |
| `SimplePicture` | Colors, such as a sunset or a photo | Colors, words and pictures, next to each other. Each one keeps its shape |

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

Do your numbers have a unit, such as meters or seconds? `SimpleChart` can do that as well. JQuanta Physics has [a page about that](https://jquanta.dev/physics/exercises/docs/drawing_a_chart.html).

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

## A picture with your own colors

With `SimplePicture`, you choose the color of everything. You need it for the exercises about color. Call this class `PictureExample`:

```java
package jquanta.maths.exercises;

import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;

public class PictureExample {

    public static void main(String[] args) {
        // 1. Create the picture
        SimplePicture picture = new SimplePicture("An evening");

        // 2. Add colors, words, and pictures made of pixels
        picture.addColor("The sun", 255, 200, 80);
        picture.addText("Good night", Rgb.of("#ffd100"),
                Rgb.of("#1b2a5c"));
        picture.addPixels("The sky", 300, 200, (x, y) -> {
            boolean sun = Math.hypot(x - 150, y - 150) < 30;
            return sun
                    ? new Rgb(255, 200, 80)
                    : new Rgb(40 + y, 50 + y / 3, 120 - y / 3);
        });

        // 3. Show the picture
        picture.show();
    }
}
```

![Three pictures: the yellow color of the sun, the words Good night in yellow on dark blue, and an orange sky with a sun](picture_example.png)

- A color is three numbers from 0 to 255: how much red, green and blue. `Rgb.of("#ffd100")` reads a color as you find it on websites.
- `addPixels` wants a name, a width and a height. After that, you tell the color of every pixel. *x* goes to the right, and *y* goes **down**, so (0, 0) is the corner at the top left.
- Everything that you add gets its own place in the window.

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
- **A picture:** all exercises about color, such as [Light and paint](color/1_light_and_paint/light_and_paint.md)
