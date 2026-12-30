# One in twelve

**Maybe this chart is perfectly clear to you. But for one in twelve men, it's hard to read. How can you see what they see?**

![On the left, a chart with a red, an orange and a green bar. On the right, the same chart, but now all bars have almost the same dark yellow color. Below them are twelve small people, and one of them is orange](one_in_twelve.svg)

- **Level:** 2, from about 15 years old
- **Maths:** a table with nine numbers that makes a new color, called a *matrix*, and comparing all pairs
- **Java:** a type inside another type, a `Map`, and a loop in a loop
- **You get:** an empty file

In Europe, about 8 of every 100 men, and 1 of every 250 women, see colors differently. Most of them have trouble with red and green. Yet we use exactly those two for "wrong" and "right", for "stop" and "go", and for the lines on the map of the subway. Somebody in your class may see it that way too. Many people only find out when they are older.

**Guess first:** a chart with only red, orange and green is hard to read for some people. Now you use *eight* colors, and you choose them well. What happens to the two colors that look most alike: are they **even more alike**, **just as much alike**, or **easier to tell apart**?

## Step 1: three kinds of cones

At the back of your eyes are millions of tiny *cones* that catch light. There are three kinds. They react best to long waves (red and yellow), middle waves (green) and short waves (blue). Your brain compares the three, and that is what you call a color.

In some people, one kind works differently, or isn't there at all. What does the world look like without the cones for middle waves? Scientists measured that, and turned it into nine numbers. For every new light, you take a part of the red, the green and the blue light:

| No middle cones | Red light | Green light | Blue light |
|---|---|---|---|
| The new red | 0.29275 | 0.70725 | 0 |
| The new green | 0.29275 | 0.70725 | 0 |
| The new blue | −0.02234 | 0.02234 | 1 |

And this is the table for people without the cones for long waves:

| No long cones | Red light | Green light | Blue light |
|---|---|---|---|
| The new red | 0.11238 | 0.88762 | 0 |
| The new green | 0.11238 | 0.88762 | 0 |
| The new blue | 0.00401 | −0.00401 | 1 |

A table like this is called a **matrix**. Look at the first two rows. What do you notice? What does that mean for the colors?

<details>
<summary>The answer</summary>

They are the same. So the new red and the new green are always equal. Red and green together make yellow. So only yellow, blue and gray are left, in light and dark.

</details>

Make a type `Mix` for one row, and a type `Eyes` with three of them. Give `Eyes` a method `see`, that turns a color into the color that these people see. What do they see for pure red, and for pure green?

You made `Rgb` and `LinearRgb` yourself in the exercises before this one, so now you can take them from the library. Think: must you use the steps, or the light?

Work in `exercises/src/main/java/jquanta/maths/exercises/color/OneInTwelve.java`.

<details>
<summary>Hint</summary>

The table mixes *light*, so go to `LinearRgb` first. Use `LinearRgb.closest(red, green, blue)` for the result. It repairs numbers that are just below 0 or above 1.

</details>

<details>
<summary>The answer</summary>

```java
record Mix(double red, double green, double blue) {

    double of(LinearRgb light) {
        return red * light.red()
                + green * light.green()
                + blue * light.blue();
    }
}

record Eyes(Mix red, Mix green, Mix blue) {

    Rgb see(Rgb color) {
        LinearRgb light = color.toLinear();
        return LinearRgb.closest(red.of(light),
                green.of(light), blue.of(light)).toRgb();
    }
}
```

Without middle cones, red becomes (147, 147, 0) and green becomes (219, 219, 41). Both are a kind of yellow, but green is much lighter.

A good check: people with all cones have the matrix with 1, 0, 0 and 0, 1, 0 and 0, 0, 1. It must not change anything.

</details>

## Step 2: two colors that look the same

Red and green are still different for them, because one is lighter. But take the red (200, 0, 0). Can you find a green that looks *exactly* the same without middle cones? Use only the green lamp.

<details>
<summary>Hint</summary>

Red light gives 0.29275 times itself. Green light gives 0.70725 times itself. When are those two equal?

</details>

<details>
<summary>The answer</summary>

You need 0.29275 ÷ 0.70725 = 0.414 times as much green light as red light. In steps, that is **(0, 134, 0)**.

For most people, those are two totally different colors. Without middle cones, there is no difference to see. The blue isn't exactly equal, but the difference is too small to notice.

</details>

## Step 3: hide a digit

Now you can write a secret! Draw a page full of dots. Give the dots of one digit the red of step 2, and all the others the green. Make every dot a bit darker by a random amount, so that the light doesn't give away anything.

Then draw the same page again, but through the eyes of somebody without middle cones.

<details>
<summary>Hint</summary>

Write your digit as text. `#` is a dot of the digit:

```java
List<String> five = List.of(
        "#####",
        "#....",
        "####.",
        "....#",
        "....#",
        "#...#",
        ".###.");
```

A dot is a circle: everything at less than 9 pixels from its middle.

</details>

<details>
<summary>The answer</summary>

![Two pages with dots. On the left, a red 5 between green dots. On the right, all dots are dark yellow, and there is no digit to see](hidden_digit.png)

Doctors do a test like this one, with pages full of dots. It's called the *Ishihara test*.

</details>

## Step 4: test the colors of a chart

Many charts use these three colors:

| Name | Color |
|---|---|
| Red | `#d62728` |
| Orange | `#ff7f0e` |
| Green | `#2ca02c` |

A set of colors for charts is called a *palette*. It's only as good as the two colors that look most alike. So compare every color with every other one, and find that pair. Do it for all three kinds of eyes.

But how different do two colors look? The library can tell you. A difference of 0 is the same color, and black and white are 1 apart:

```java
Oklab.of(one).distanceTo(Oklab.of(other))
```

In the next exercise, you find out how that works.

<details>
<summary>The answer</summary>

| Eyes | Most alike | Difference |
|---|---|---|
| All cones | Red and orange | 0.186 |
| No long cones | Orange and green | **0.014** |
| No middle cones | Red and green | **0.039** |

![Red, orange and green, and below them how they look without long cones and without middle cones. The orange and the green become almost the same dark yellow](traffic_light.png)

Without long cones, orange and green are almost the same.

</details>

## Step 5: colors for everybody

In Japan, Masataka Okabe and Kei Ito made a palette that everybody can use. Both are color-blind themselves: without long cones.

| Name | Color |
|---|---|
| Black | `#000000` |
| Orange | `#e69f00` |
| Sky blue | `#56b4e9` |
| Bluish green | `#009e73` |
| Yellow | `#f0e442` |
| Blue | `#0072b2` |
| Vermilion | `#d55e00` |
| Reddish purple | `#cc79a7` |

There are eight colors, not three. That makes it much harder! Is this palette still better?

<details>
<summary>The answer</summary>

| Eyes | Most alike | Difference |
|---|---|---|
| All cones | Orange and vermilion | 0.156 |
| No long cones | Blue and reddish purple | **0.091** |
| No middle cones | Bluish green and reddish purple | **0.080** |

![The eight colors, and below them how they look without long cones and without middle cones. All eight stay different](okabe_ito.png)

Yes. Even with eight colors, the worst pair is **easier to tell apart**. It's at least twice as different as the worst pair of the traffic light.

The trick: the colors don't only differ in red and green, but also in blue and in how light they are.

</details>

## Step 6: test us

The charts in our own exercises use these colors: `#c8452f`, `#1f5fa8`, `#2f8f4e`, `#8e44ad`, `#d98200` and `#404040`. Are we doing it right?

And can you use all the colors of Okabe and Ito for thin lines on white paper? Calculate their contrast, with your formula from [Can you read this?](../2_can_you_read_this/can_you_read_this.md) or with `ContrastRatio.of(one, other)` from the library. For lines, you need at least 3.

<details>
<summary>The answer</summary>

Not perfectly! For most people, it's fine: 0.147. But without long cones, our blue and our purple are only **0.031** apart. So we should not put those two in one chart.

On white, black (21), blue (5.2), vermilion (3.9), bluish green (3.4) and reddish purple (3.1) are good enough. Orange and sky blue (both 2.3) and yellow (1.3) are too pale for thin lines. Use those for large areas.

</details>

**Try it for real:** take a chart from a newspaper, or the map of the subway, and test its colors. Use the color picker of a drawing program to find them. If you find a mistake, write to the makers.

## How sure is this?

- **Exact:** the calculations with the nine numbers.
- **From real sources:** the nine numbers, the palette for everybody, and how many people are color-blind. One in twelve is for men with ancestors from Europe. With ancestors from Asia it's about one in 20, and from Africa about one in 25. Women have it much less often. It comes from the X chromosome, and women have two of those.
- **Our choice:** the colors of our charts.

**Left out:**

- **The weaker kinds.** Our pictures show eyes without one kind of cones. For most people who are color-blind, those cones are there, but work differently. They see something in between.
- **The third kind,** without the cones for short waves. That's very rare, and you need a different calculation for it.

The nine numbers tell you which colors look the same, not what it feels like. Nobody can know exactly what somebody else sees. So if your chart fails this test, change it. If it passes, still ask somebody who is color-blind.

## Extra challenges

- **Your own palette:** let your program try random colors, and keep the five that have the best worst pair, for all three kinds of eyes. Can you beat Okabe and Ito?
- **Without color:** draw a chart that everybody can read, even on a black-and-white printer. What do you use to replace the colors?
- **Your favorite game:** which things in a game do you only recognize by their color?

<details>
<summary>Some answers</summary>

- **Your own palette:** we did 20,000 random tries, and we did that ten times. Our worst pair was 0.23 to 0.27 apart. That's much better than 0.080, but we only needed five colors, and not eight. Look at your colors as well: a program doesn't know what is beautiful.
- **Without color:** put the name next to the line, or use dashes, patterns and shapes. That's the best rule of all: color may help, but it must never be the *only* difference.
- **Your favorite game:** many games have a setting for this. Now you know what it does.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **One in twelve:** [Color Blindness](https://www.nei.nih.gov/eye-health-information/eye-conditions-and-diseases/color-blindness), from the National Eye Institute in the United States, and [Worldwide prevalence of red-green color deficiency](https://pubmed.ncbi.nlm.nih.gov/22472762/), by Jennifer Birch, 2012.
- **The nine numbers:** a method of Françoise Viénot, Hans Brettel and John Mollon from 1999, as calculated by [DaltonLens](https://github.com/DaltonLens/libDaltonLens).
- **The palette for everybody, and the numbers for other parts of the world:** [Color Universal Design](https://jfly.uni-koeln.de/color/), by Masataka Okabe and Kei Ito.
- **The page full of dots:** [Ishihara test](https://en.wikipedia.org/wiki/Ishihara_test) on Wikipedia.
- **How different two colors look:** [Oklab](https://bottosson.github.io/posts/oklab/), by Björn Ottosson, 2020.

**Next:** [The map that lies](../4_the_map_that_lies/the_map_that_lies.md)
