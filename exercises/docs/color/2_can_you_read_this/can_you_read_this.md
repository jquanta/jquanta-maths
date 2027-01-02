# Can you read this?

**You can read this sign easily. But can somebody of 80 read it too, or somebody with the sun on the screen? Can you calculate that?**

![Three signs with the words Exit, Pay now and Closed today. The first has white letters on dark green, the second has white letters on orange, and the third has light gray letters on white. Below each of them is a question mark](signs.svg)

- **Level:** 2, from about 15 years old
- **Maths:** powers, ratios and a formula with two parts
- **Java:** two types that you must not mix up, and a list of your own type
- **You get:** an empty file

In 2026, a group in the United States looked at the homepages of a million websites. On almost 84 of every 100, they found text that is too pale to read well. That's not only annoying. For people with weak eyes, a pale button means that they can't pay, or can't find their train.

There is a rule for this, with a number in it. In this exercise, you make that rule yourself.

**Guess first:** a website has an orange button with the words "Pay now". Which letters can you read best on it: **white** ones, **black** ones, or is there **no difference**?

## Step 1: half of the light

The lamps of a screen go from 0 to 255. So 128 should be half of the light, right?

Let's test that. Make a picture with three parts next to each other:

- on the left, the gray (128, 128, 128);
- in the middle, a pattern like a chessboard, where every pixel is black or white;
- on the right, the gray (188, 188, 188).

In the middle, half of the pixels are on and half are off. So that's *exactly* half of the light. Look at it from a few meters away, until you don't see the pattern anymore. Which gray looks the same?

Use a [`SimplePicture`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/color/SimplePicture.java) and an `Rgb`, both from the library. You made `Rgb` yourself in [Light and paint](../1_light_and_paint/light_and_paint.md). This is how you make a picture pixel by pixel:

```java
SimplePicture picture = new SimplePicture("Half");
picture.addPixels("Which gray?", 900, 500, (x, y) -> {
    // Return an Rgb for every pixel
});
picture.show();
```

Work in `exercises/src/main/java/jquanta/maths/exercises/color/CanYouReadThis.java`.

<details>
<summary>Hint</summary>

`x / 300` is 0, 1 or 2: that's the part. And `(x + y) % 2 == 0` is true for the black fields of a chessboard.

</details>

<details>
<summary>The answer</summary>

It's the gray on the right, **188**! The gray of 128 is much too dark.

There is no picture here, because it only works if one pixel of the picture is one pixel of your screen. Many programs that make a picture smaller calculate with 128 as if it were half of the light. Then the pattern gets the wrong gray.

</details>

## Step 2: from steps to light

So 128 is not an amount of light, but a *step*. The steps are not equally large. In the dark, your eyes see tiny differences. So a screen has many small steps there, and large ones in the light.

This is the rule that almost all screens use, with the name *sRGB*. First divide the step by 255. Call that *s*. Then:

- if *s* is 0.04045 or less, the light is *s* ÷ 12.92;
- otherwise, the light is ((*s* + 0.055) ÷ 1.055) to the power 2.4.

Make a type `LinearRgb` for an amount of light: three numbers from 0 (off) to 1 (as bright as possible). Make methods to go from `Rgb` to `LinearRgb`, and back. How much light is step 128? And which step is half of the light?

<details>
<summary>Hint: the way back</summary>

Turn the rule around. If the light is 0.0031308 or less, *s* is 12.92 × the light. Otherwise, it's 1.055 × the light to the power (1 ÷ 2.4), minus 0.055.

In Java, a power is `Math.pow(light, 1 / 2.4)`.

</details>

<details>
<summary>The answer</summary>

```java
static double toLight(int step) {
    double part = step / 255.0;
    return part <= 0.04045
            ? part / 12.92
            : Math.pow((part + 0.055) / 1.055, 2.4);
}
```

Step 128 is only **0.216** of the light, so about a fifth. Half of the light is step **188**, as you saw.

Check all 256 steps: if you go to the light and back, you must get the same step again.

</details>

Now you have two types with three numbers each. What happens if somebody forgets which is which, and uses 128 as light? With `LinearRgb`, Java stops you: 128 is more than 1.

## Step 3: a mistake that you can see

Go from red to green, in 400 small steps, in two ways:

1. **the wrong way:** halfway between two steps;
2. **the right way:** first to the light, then halfway, and then back to the steps.

What is the color in the middle, for both of them? Draw the two below each other.

<details>
<summary>The answer</summary>

The wrong way gives (128, 128, 0), and the right way (188, 188, 0).

![Two bands from red to green. The top one becomes a dark, dirty brown in the middle. The one below it goes through orange and yellow, and stays bright](gradients.png)

The dark band in the middle of the first one is a mistake of the program. You can find it in many drawing programs and on many websites. Now you know how to recognize it.

</details>

## Step 4: how bright does it look?

To read something, you need a difference between light and dark. So you must know how *bright* a color looks. Your eyes don't see all three lamps equally well. For the same amount of light, green looks much brighter than blue:

*brightness* = 0.2126 × red + 0.7152 × green + 0.0722 × blue

This is called the **luminance**. You need the light for it, and not the steps. White is 1 and black is 0.

And this is the **contrast** between two colors:

*contrast* = (the lightest + 0.05) ÷ (the darkest + 0.05)

What is the contrast of black and white? And of a color with itself? Why is the 0.05 there?

<details>
<summary>The answer</summary>

Black and white give 1.05 ÷ 0.05 = **21**. That's the most there is. A color with itself is **1**: then you see nothing.

The 0.05 is the light that falls on your screen from the room. Even black is never completely black. Without it, you would divide by zero.

</details>

Make a type `Contrast` that refuses everything below 1 and above 21.

## Step 5: test the signs

These are the rules for websites:

| Text | Contrast |
|---|---|
| Normal text | At least 4.5 |
| Large text | At least 3 |

Make a type `Sign`, with a text and two colors. Which of these six can you use for normal text? Which ones for large text?

| Sign | Letters | Background |
|---|---|---|
| Exit | `#ffffff` | `#00843d` |
| Platform 3 | `#ffd100` | `#003082` |
| Pay now | `#ffffff` | `#ff8c00` |
| Pay now | `#000000` | `#ff8c00` |
| Closed today | `#999999` | `#ffffff` |
| No entry | `#0000ff` | `#000000` |

This is how websites write a color: two signs for each lamp, in the *hexadecimal* system. `Rgb.of("#00843d")` reads it for you. And `picture.addText(text, letters, background)` draws a sign.

<details>
<summary>The answer</summary>

![The six signs. White on green, yellow on blue and black on orange are easy to read. White on orange, gray on white and blue on black are not](signs.png)

| Sign | Contrast | Normal text | Large text |
|---|---|---|---|
| Exit | 4.81 | Yes | Yes |
| Platform 3 | 8.24 | Yes | Yes |
| Pay now, in white | 2.33 | No | No |
| Pay now, in black | 9.00 | Yes | Yes |
| Closed today | 2.85 | No | No |
| No entry | 2.44 | No | No |

An orange button with white letters is very common. With **black** letters, the contrast is almost four times as high!

</details>

## Step 6: help the designer

Somebody who makes a website wants light gray letters on white, "because it looks nice". What is the lightest gray that is still allowed? Let your program search.

And write a method that chooses the best letters for any background: black or white. On how many of the 256 grays does white win?

<details>
<summary>The answer</summary>

The lightest gray is **`#767676`**, with a contrast of 4.54. One step lighter is not allowed anymore.

White wins on **118** of the 256 grays: from 0 to 117. You would expect the border at 128. And if you think of the light, at 188! But the contrast is a *ratio*, so the border is lower than both.

</details>

## Try it for real

Take a photo of a sign, a menu or a book cover that is hard to read. Open it in a drawing program, and find the colors of the letters and the background with the *color picker*. What does your program say?

Then do it for a website that you use every day.

## How sure is this?

- **Exact:** the contrast of two colors, with this formula.
- **From real sources:** the two formulas, the numbers 4.5 and 3, and the million homepages. The rules are called WCAG, and many countries use them. In the European Union, a law says since June 2025 that everybody must be able to use web shops, banks and the websites of trains and buses.
- **Our choice:** the six signs.

**Left out:**

- **The letters.** The formula doesn't know how thin they are.
- **You.** It doesn't know how tired you are, or how old.
- **The light around you.** The 0.05 stands for a little light on the screen, and not for bright sun.

The 4.5 is a choice, but not a random one. A contrast of 3 is enough for good eyes. People of around 80 often need 1.5 times as much, and 3 × 1.5 = 4.5. So a sign with 4.4 isn't suddenly impossible to read. Calculate first, and then also ask a real person.

## Extra challenges

- **A bright day:** the sun shines on your phone. Let the light from outside be 0.5 instead of 0.05. What is left of the contrast of black on white?
- **Repair it:** write a method that makes the letters of a sign darker in small steps, until you can read it. Does it work for all signs?

<details>
<summary>Some answers</summary>

- **A bright day:** (1 + 0.5) ÷ (0 + 0.5) = **3**. So even the best text is only just good enough for large letters. That's why your phone makes the screen brighter outside.
- **Repair it:** work with the light, so multiply all three numbers of `LinearRgb` by 0.95 every time. Then the color stays the same, and only gets darker. The gray of "Closed today" needs 11 steps, and becomes `#767676`. But the blue of "No entry" never gets there, because its background is black! There you need *lighter* letters. Mix in 5% white every time, and after 3 steps you have `#6969ff`.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The rules and the formulas:** [Web Content Accessibility Guidelines 2.2](https://www.w3.org/TR/WCAG22/), and the page that explains [the number 4.5](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html).
- **The million homepages:** [The WebAIM Million](https://webaim.org/projects/million/), 2026: 83.9% had text with a low contrast.
- **The law:** [European Accessibility Act](https://commission.europa.eu/strategy-and-policy/policies/justice-and-fundamental-rights/disability/european-accessibility-act-eaa_en), from the European Commission.

**Next:** [One in twelve](../3_one_in_twelve/one_in_twelve.md)
