# Light and paint

**Red light and green light together make yellow. But red paint and green paint make brown. How can the same two colors do that?**

![On the left, a red and a green lamp shine on a dark wall. Where the two circles of light overlap, the wall is yellow. On the right, red and green paint on a white palette, with a brown puddle between them](light_paint.svg)

- **Level:** 1, from about 13 years old
- **Maths:** adding, multiplying, and parts between 0 and 1
- **Java:** your own types with `record`, and methods that give back a new one
- **You get:** an empty file

Every color on your screen is made by three tiny lamps: a red, a green and a blue one. A printer makes the same picture with ink. Still, the picture never looks exactly the same on paper. So everybody who makes books, posters or packages has to translate colors between the two. In this exercise, you find out why that is needed.

**Guess first:** there is no brown in a rainbow. So what is brown: a **dark green**, a **dark orange**, or **all colors together**?

## Step 1: three lamps

You can tell each lamp of the screen how bright it must be, with a whole number from 0 (off) to 255. Together, the three numbers are a color:

| Color | Red | Green | Blue |
|---|---|---|---|
| Red | 255 | 0 | 0 |
| Orange | 255 | 140 | 0 |
| White | 255 | 255 | 255 |

Make a type `Rgb` for that. The name is short for red, green and blue. A lamp can't be brighter than 255, and not darker than off. What should your type do if somebody tries that?

Work in `exercises/src/main/java/jquanta/maths/exercises/color/LightAndPaint.java`.

<details>
<summary>The answer</summary>

It should refuse. Then a color that can't exist never gets into your program.

```java
record Rgb(int red, int green, int blue) {

    Rgb {
        for (int lamp : new int[] {red, green, blue}) {
            if (lamp < 0 || lamp > 255) {
                throw new IllegalArgumentException(
                        "A lamp is between 0 and 255, not " + lamp);
            }
        }
    }
}
```

The part without the brackets behind `Rgb` runs every time that somebody makes a new color.

</details>

## Step 2: light on light

Two lamps shine on the same white wall. On that place, you get the light of both of them. Give your type a method `plus` for that. What do you get for red and green? And for red, green and blue?

Think of one problem: what if the sum of a lamp is more than 255?

<details>
<summary>Hint</summary>

`Math.min(255, red + other.red)` is the smallest of the two, so it's never more than 255.

</details>

<details>
<summary>The answer</summary>

```java
Rgb plus(Rgb other) {
    return new Rgb(
            Math.min(255, red + other.red),
            Math.min(255, green + other.green),
            Math.min(255, blue + other.blue));
}
```

Red and green are (255, 255, 0), and that is **yellow**! All three together are (255, 255, 255): **white**.

</details>

Look at your colors, with a [`SimplePicture`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/color/SimplePicture.java) from the library:

```java
SimplePicture picture = new SimplePicture("Light");
picture.addColor("Red", 255, 0, 0);
picture.addColor("Green", 0, 255, 0);
picture.addColor("Red + green", 255, 255, 0);
picture.show();
```

Can you make the six colors below with your method?

<details>
<summary>The answer</summary>

![Red, green and blue. Below them, red and green make yellow, green and blue make cyan, and blue and red make magenta](light.png)

Every lamp *adds* something. So the more lamps, the lighter it gets.

</details>

**Try it for real:** put one tiny drop of water on a white place of your screen, and look through the drop from very close. It works as a magnifying glass, so you see the red, the green and the blue lamps. Be careful with the water, and dry your screen again.

## Step 3: ink on paper

Paper has no lamps. White light falls on it, for example from the sun, and the paper sends everything back. Ink does the opposite of a lamp: it *takes light away*.

Printers use these three:

- **Cyan** takes away the red light.
- **Magenta** takes away the green light.
- **Yellow** takes away the blue light.

Make a type `Ink`, with how much there is of each. Take a number from 0 (nothing) to 1 (a full layer). Give it two methods: `plus` for two inks on the same place, and `onPaper` that gives the `Rgb` that is left of the white light.

What do you get for cyan on yellow? And for all three?

<details>
<summary>The answer</summary>

Cyan takes away the red light and yellow takes away the blue light. Only **green** is left. All three together leave nothing, so that's **black**.

```java
Rgb onPaper() {
    return new Rgb(left(cyan), left(magenta), left(yellow));
}

private static int left(double ink) {
    return (int) Math.round(255 * (1 - ink));
}
```

![Cyan, magenta and yellow ink. Below them, cyan and yellow make green, magenta and yellow make red, and cyan and magenta make blue](ink.png)

Look at both pictures again. Two lamps make the color of an ink, and two inks make the color of a lamp!

</details>

`Rgb` and `Ink` are both three numbers. Why is it good that they are two different types?

<details>
<summary>The answer</summary>

Because (1, 0, 0) means red for one of them, and *no red* for the other one. Now Java stops you if you give an ink to something that needs light.

</details>

## Step 4: red and green paint

Now paint. A paint also takes light away, but never everything. So for every paint, we write down which *part* of the light comes back:

| Paint | Red | Green | Blue |
|---|---|---|---|
| Red paint | 0.8 | 0.1 | 0.1 |
| Green paint | 0.1 | 0.5 | 0.2 |

What if you mix one spoon of each? The light goes from grain to grain, and meets both paints. After the red one, 0.8 of the red light is left. After the green one, only 0.1 of *that*. So here you must **multiply**: 0.8 × 0.1 = 0.08.

But in the mix, there is only half as much of each paint. For a half, you take the square root: √0.08 = 0.28.

Make a type `Paint` with a method `mix`, and a method that shows it in white light. Which color do you get?

<details>
<summary>Hint: why the square root?</summary>

Mix a paint with *itself*. Then nothing may change. For the red light of the red paint: √(0.8 × 0.8) = 0.8. That's right!

In Java, it's `Math.sqrt(red * other.red)`.

</details>

<details>
<summary>The answer</summary>

(72, 57, 36), and that is a dark **brown**!

![Red paint, green paint and the dark brown mix. Below them an orange, the same orange but darker, which is brown, and the mix but three times as bright, which is a light orange brown](paint.png)

With light, you add. With paint, you multiply by a part, so you always lose something. That's why paint gets darker when you mix it.

</details>

## Step 5: what is brown?

There is no brown in a rainbow. So what is it? Look at the numbers of your mix: the most red, less green, and the least blue. You have seen that before, in the table of step 1.

Give `Rgb` a method `times`, that makes a color brighter or darker. Make orange 0.4 times as bright. And make your mix 3 times as bright. What do you see?

<details>
<summary>The answer</summary>

Orange times 0.4 is (102, 56, 0), and you call that brown. And the mix times 3 is (216, 171, 108): a light, pale orange.

So brown is **dark orange**. A color is only brown for you if you see something brighter next to it. In a dark room, with nothing else to look at, the same light looks orange.

</details>

## Step 6: save ink

A printer gets your brown, (72, 57, 36), and has to find out which ink it needs. Write that method. How much ink is it together, in full layers?

There is a trick. Printers have a fourth ink: black. One layer of black takes away all the light, just as a layer of each of the other three. How much ink do you save?

<details>
<summary>Hint</summary>

For the ink, turn `onPaper` around: `1 - red / 255.0` is the cyan. Then look at the smallest of the three. That much black can replace the same amount of *each* of them.

</details>

<details>
<summary>The answer</summary>

It needs 0.72 cyan, 0.78 magenta and 0.86 yellow. That's **2.35 layers**.

There is at least 0.72 of each. So 0.72 black does the same work as 3 × 0.72 of the others. Together, you need only **0.92 layers** now.

That's cheaper, and the paper dries faster. That's why your printer has four colors: **CMYK**. The K is for *key*, the black plate.

</details>

## How sure is this?

- **Exact:** the light of lamps adds up, and the calculations with our numbers.
- **From real sources:** cyan, magenta, yellow and black ink, and that brown is dark orange.
- **Our choice:** the numbers of the paints and the car.

**Left out:**

- **How much light it really is.** The numbers of a screen are *not* the amount of light. 128 gives much less than half of the light of 255. That's the start of the next exercise.
- **All the other colors of the rainbow.** Real paint sends back a different part of each of them, and we use only three.
- **Dirty ink.** Real cyan, magenta and yellow together make a dark brown, and not black.

So our numbers tell you which *kind* of color you get, but not exactly which one. Companies measure what each screen and each printer does, and write that down in a *color profile*.

## Extra challenges

- **A blue car:** a blue car stands under a yellow lamp, (255, 255, 0). Its paint sends back 0.1 of the red, 0.2 of the green and 0.8 of the blue light. Which color does it have?
- **Your own paint:** can you find two paints with a mix that is really green, and not dark?
- **All colors of a photo:** which color costs the most ink? And which one is free?

<details>
<summary>Some answers</summary>

- **A blue car:** (26, 51, 0), so it's almost black! There is no blue light to send back.
- **Your own paint:** choose two paints that both send back a lot of green, such as a light yellow (0.9, 0.9, 0.1) and a light cyan (0.1, 0.9, 0.9). You get (77, 230, 77).
- **All colors of a photo:** without black ink, black costs 3 layers. White is free: that's the paper.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Ink, and why there is black:** [CMYK color model](https://en.wikipedia.org/wiki/CMYK_color_model) on Wikipedia.
- **Light:** [Additive color](https://en.wikipedia.org/wiki/Additive_color) on Wikipedia.
- **Brown is dark orange:** [Brown](https://en.wikipedia.org/wiki/Brown) on Wikipedia.

**Next:** [Can you read this?](../2_can_you_read_this/can_you_read_this.md)
