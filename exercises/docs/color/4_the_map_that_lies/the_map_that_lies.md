# The map that lies

**This is a map of a perfectly smooth hill. So why do you see rings on it?**

![A round hill in the colors of the rainbow, from blue at the edge to red at the top. You see a bright ring of cyan and a bright ring of yellow. Next to it, the hill from the side is a smooth curve](rainbow_hill.svg)

- **Level:** 2, from about 15 years old
- **Maths:** Pythagoras in three directions, cube roots, and a straight line between two points
- **Java:** a method as a value, with your own interface
- **You get:** an empty file

You see maps like this for the weather, the climate, the bottom of the sea, and even in hospitals. They use the rainbow, because it looks beautiful and has many colors. But a map must show what is there, and nothing else. In this exercise, you find out where the rings come from, and you make a map that doesn't lie.

**Guess first:** you print the map with the rainbow on a black-and-white printer. What does the top of the hill look like: **the lightest place**, **a hole**, or **a flat piece**?

## Step 1: how far apart are two colors?

A color on the screen is three numbers. So you can see it as a point in space, with red, green and blue as directions. Then the distance between two colors is Pythagoras, but with three numbers:

*distance* = √(red² + green² + blue²), where *red* is the difference between the two reds, and so on.

Calculate it for these four pairs. Then look at them, with a [`SimplePicture`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/color/SimplePicture.java). For which pair do you see the largest difference?

| One | Other |
|---|---|
| `#00c800` | `#00ff00` |
| `#000000` | `#000037` |
| `#00c800` | `#37c800` |
| `#0000c8` | `#0037c8` |

Work in `exercises/src/main/java/jquanta/maths/exercises/color/TheMapThatLies.java`. You can use `Rgb` and `LinearRgb` from the library.

<details>
<summary>The answer</summary>

All four have a distance of exactly **55** steps. But they don't look equally different at all! The two greens of the third pair are almost the same.

So the numbers of the screen are fine for lamps, but not for eyes.

</details>

## Step 2: numbers for eyes

In 2020, the programmer Björn Ottosson found three better numbers, with measurements of what people really see. The calculation starts with the light, then mimics the three kinds of cones in your eyes, and takes the cube root. The name is **Oklab**. *Lab* is what people call spaces like this one, and this is an OK one.

- **Lightness** goes from 0 (black) to 1 (white).
- **a** goes from green (below 0) to red (above 0).
- **b** goes from blue (below 0) to yellow (above 0).

You don't have to invent these numbers yourself. Copy this into your program:

```java
record Oklab(double lightness, double a, double b) {

    static Oklab of(Rgb color) {
        LinearRgb light = color.toLinear();
        double red = light.red();
        double green = light.green();
        double blue = light.blue();
        double l = Math.cbrt(0.4122214708 * red
                + 0.5363325363 * green + 0.0514459929 * blue);
        double m = Math.cbrt(0.2119034982 * red
                + 0.6806995451 * green + 0.1073969566 * blue);
        double s = Math.cbrt(0.0883024619 * red
                + 0.2817188376 * green + 0.6299787005 * blue);
        return new Oklab(
                0.2104542553 * l + 0.7936177850 * m
                        - 0.0040720468 * s,
                1.9779984951 * l - 2.4285922050 * m
                        + 0.4505937099 * s,
                0.0259040371 * l + 0.7827717662 * m
                        - 0.8086757660 * s);
    }

    Rgb toRgb() {
        double l = Math.pow(lightness
                + 0.3963377774 * a + 0.2158037573 * b, 3);
        double m = Math.pow(lightness
                - 0.1055613458 * a - 0.0638541728 * b, 3);
        double s = Math.pow(lightness
                - 0.0894841775 * a - 1.2914855480 * b, 3);
        return LinearRgb.closest(
                4.0767416621 * l - 3.3077115913 * m
                        + 0.2309699292 * s,
                -1.2684380046 * l + 2.6097574011 * m
                        - 0.3413193965 * s,
                -0.0041960863 * l - 0.7034186147 * m
                        + 1.7076147010 * s).toRgb();
    }
}
```

First check it: what must you get for black and for white? Then add a method `distanceTo`, and calculate the four pairs again.

<details>
<summary>The answer</summary>

Black is (0, 0, 0). White has a lightness of 1, and both others are 0, because white has no color.

| Pair | On the screen | For your eyes |
|---|---|---|
| `#00c800` and `#00ff00` | 55 | 0.153 |
| `#000000` and `#000037` | 55 | 0.185 |
| `#00c800` and `#37c800` | 55 | 0.013 |
| `#0000c8` and `#0037c8` | 55 | 0.062 |

The largest is 14 times the smallest one!

</details>

## Step 3: steps on the rainbow

A map gives a color to every height. We use heights from 0 (the lowest) to 1 (the top). In Java, that's a method that you can hand over to other methods:

```java
interface ColorMap {
    Rgb at(double height);
}

static final ColorMap RAINBOW = height ->
        new Hsl(240 * (1 - height), 1, 0.5).toRgb();
```

[`Hsl`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/color/Hsl.java) comes from the library. Its first number is the place on the color wheel: 240 is blue, 120 is green and 0 is red.

Divide the heights into 24 equal steps. How different do the colors at both ends of every step look? Draw a chart of that. What do you expect for a fair map?

<details>
<summary>The answer</summary>

On a fair map, equal steps in height look like equal steps in color. So the chart should be a flat line. But this is the rainbow:

![A chart of how large each step looks. The line for the rainbow has two high tops, near 0.2 and 0.8, and is almost 0 in the middle. The line for the fair map is flat](steps.png)

The largest step looks **21 times** as large as the smallest one. Around a height of 0.2 and 0.8, the color changes very fast. There you see a border. Around 0.5, everything is green. Something could be there, and you would miss it.

The blue line is the map that you make in the next step.

</details>

## Step 4: a map that is fair

How can you make a map with equal steps? You already have everything you need. In Oklab, distances are right. So what is the simplest way to go from one color to another?

Go from dark blue, `#0a2a66`, to light yellow, `#ffe680`. How large are the steps now?

<details>
<summary>Hint</summary>

Take a straight line! For a height of 0.3, you go 30% of the way, for each of the three numbers.

</details>

<details>
<summary>The answer</summary>

```java
Oklab mix(Oklab other, double part) {
    return new Oklab(
            lightness + part * (other.lightness - lightness),
            a + part * (other.a - a),
            b + part * (other.b - b));
}
```

```java
static final ColorMap FAIR = height ->
        LOW.mix(HIGH, height).toRgb();
```

All steps are between **0.025 and 0.030**. They are not exactly equal, because the lamps of a screen only know whole numbers.

</details>

## Step 5: draw the hill

This is a perfectly smooth hill. *x* and *y* go from −1 to 1:

*height* = *e* to the power −2.5 × (*x*² + *y*²)

In Java, *e* to a power is `Math.exp(...)`. Draw the hill with both maps. Then draw both again *without color*, as a black-and-white printer does. How do you do that with Oklab?

<details>
<summary>The answer</summary>

Keep the lightness, and make *a* and *b* 0.

![The hill in rainbow colors has bright rings, and the fair map has none. Without color, the rainbow becomes a light ring with a dark spot in the middle, and the fair map is still a hill](hill.png)

Without color, the rainbow is a disaster. The top of the hill now looks like **a hole**!

</details>

## Step 6: why does that happen?

Draw a chart of the lightness of both maps, for every height. Can you explain the rings now? And the hole?

<details>
<summary>The answer</summary>

![A chart of the lightness. The rainbow goes up from 0.45 to 0.91, stays there, has a peak of 0.97 and goes down to 0.63. The fair map goes up in a straight line](lightness.png)

Your eyes are very good at seeing light and dark. On the fair map, higher is always lighter. The rainbow starts dark (blue, 0.45), and is light in the middle (cyan is 0.91, green 0.87 and yellow 0.97). Then it gets darker again (red, 0.63).

The two rings are the cyan and the yellow. There, the lightness suddenly turns around. The hill has nothing special in those places.

</details>

**Try it for real:** look up the weather map for today. Which colors does it use? Where do you see a sharp border? Now find out how many degrees or millimeters there are on both sides of it.

## How sure is this?

- **Exact:** the distances between the colors, with the formula of Oklab.
- **From real sources:** the formula of Oklab, and the study with the arteries.
- **Our choice:** the hill, and the colors of the fair map.

**Left out:**

- **Your screen, and the light in your room.** They change what you see.
- **The colors around it.** The same color looks different next to another one.
- **What a rainbow is good at.** It quickly tells somebody which *value* is where, such as "it's 20 degrees here". But for the *shape* of something, you need the lightness.

A distance in Oklab is a good estimate of what people see, but it's not perfect. It works best for colors that are not too far apart. A small difference between two steps means nothing. But the largest step of the rainbow is about 20 times the smallest one, and that you really see.

## Extra challenges

- **Does it matter?** Medical students looked for places in the arteries of the heart where a disease can start. Some pictures had the colors of the rainbow, and others went from red to black. What do you think happened?
- **Your own map:** choose two other colors. Which ones make a clear map? When does it go wrong?
- **Warmer and colder:** for the temperature, 0 °C is a special place. Can you make a map with *three* colors, that is fair on both sides?
- **Everybody:** look at both maps through the eyes from [One in twelve](../3_one_in_twelve/one_in_twelve.md).

<details>
<summary>Some answers</summary>

- **Does it matter?** With the better colors, they found almost one and a half times as many of those places in flat pictures. So yes, it matters a lot! See below for the study.
- **Your own map:** you need a large difference in lightness. From the red `#d62728` to the green `#2ca02c` goes wrong. Their lightness is 0.57 and 0.62, so almost the same, and halfway you get a brown, `#9f762a`.
- **Warmer and colder:** go in a straight line from blue to white, and then from white to red. Use the same distance on both sides: if one side is longer, stop a bit earlier there. This is called a *diverging* map.
- **Everybody:** the fair map gets lighter with every step, for all three kinds of eyes. So it works for everybody.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The numbers for eyes:** [A perceptual color space for image processing](https://bottosson.github.io/posts/oklab/), by Björn Ottosson, 2020.
- **Rainbows in science:** [The misuse of colour in science communication](https://pmc.ncbi.nlm.nih.gov/articles/PMC7595127/), by Fabio Crameri, Grace Shephard and Philip Heron, in Nature Communications, 2020.
- **The arteries:** [Evaluation of Artery Visualizations for Heart Disease Diagnosis](https://www.eecs.harvard.edu/~kgajos/papers/2011/borkin11-infoviz.pdf), by Michelle Borkin and others, 2011. The 21 people in the study were medical students. In flat pictures, they found about 47% more of the places with a risk.

**Next:** [A cozy lamp](../5_a_cozy_lamp/a_cozy_lamp.md)
