# A cozy lamp

**At home, the light in the evening is cozy. In an office, it's harsh. But both lamps are white! What is the difference?**

![On the left, a room with an armchair in the warm, yellow light of a bulb, with 2700 K. On the right, a desk in the bluish white light of an office lamp, with 4000 K](two_rooms.svg)

- **Level:** 3, from about 17 years old
- **Maths:** powers of *e*, adding up many small pieces, and three equations with three unknowns
- **Java:** methods as values, and default methods in an interface
- **You get:** an empty file, and fewer hints

Look at the box of a lamp. It says 2700 K, or 4000 K. That's a temperature, and a very high one! The people who choose the lamps for a hospital, a school or a street look at that number. It changes how a room feels, how the food looks, and even how well you sleep.

**Guess first:** an old bulb makes light from electricity. How much of that energy becomes light that you can see: **8%**, **40%** or **90%**?

## Step 1: a color with a temperature

Heat a piece of iron. First it glows red, then orange, then yellowish white. How hot it is tells you its color. That's what the number on the box means: *this lamp has the same color as something that glows at 2700 kelvin.*

Kelvin starts at the coldest temperature that exists, −273.15 °C. Make a type `Kelvin` that refuses impossible temperatures.

Does "warm" light have a higher or a lower number than "cool" light?

Work in `exercises/src/main/java/jquanta/maths/exercises/color/CozyLamp.java`.

<details>
<summary>The answer</summary>

A lower one! A candle is about 1850 K, an old bulb about 2700 K, and the light outside during the day is about 6500 K. We call orange light warm because it makes us think of fire. But blue light comes from things that are hotter.

</details>

## Step 2: how much of every color?

White light is a mix of all colors of the rainbow. Every color is a wave with its own length: the *wavelength*, in nanometers (nm). Blue is around 450 nm, green around 550 nm and red around 650 nm. You can see from about 380 to 780 nm.

In 1900, Max Planck found out how much light of every wavelength *w* comes from something that glows at a temperature *T*:

*light* = 1 ÷ *w*⁵ ÷ (*e* to the power (14,387,770 ÷ (*w* × *T*)) − 1)

This leaves out a constant number in front, so you can only use it to compare.

How do you put a *light* in a type, if it has a number for every wavelength? And how much blue (450 nm) is there for every red (650 nm), for 1850, 2700, 4000 and 6500 K?

<details>
<summary>Hint</summary>

A light is a method: you give it a wavelength, and it tells you how much there is. `Math.expm1(x)` is *e* to the power *x*, minus 1. And multiply by a large number such as 10¹⁵, or your numbers become very small.

</details>

<details>
<summary>The answer</summary>

```java
interface Light {
    double at(double nanometers);
}

static final double HC_K = 1.438777e7;

static Light glow(Kelvin temperature) {
    return nanometers -> 1e15 / Math.pow(nanometers, 5)
            / Math.expm1(HC_K
                    / (nanometers * temperature.value()));
}
```

| Lamp | Blue for every red |
|---|---|
| 1850 K | 0.03 |
| 2700 K | 0.16 |
| 4000 K | 0.54 |
| 6500 K | 1.35 |

![A chart of the light of every color. At 2700 K, the line goes steeply up from blue to red. At 4000 K, it goes up slowly. At 6500 K, it goes down a little](spectrum.png)

So the office lamp has more than three times as much blue as the bulb.

</details>

## Step 3: why the old bulb is gone

An old bulb glows, so Planck's formula fits it. At which wavelength is the top? Can you see that light? And which part of all its energy is between 380 and 780 nm?

<details>
<summary>Hint</summary>

Add up the light of every nanometer, from 100 to 100,000. Then do it again for the part that you can see.

</details>

<details>
<summary>The answer</summary>

| Temperature | The top | You can see |
|---|---|---|
| 1850 K | 1566 nm | 1% |
| 2700 K | 1073 nm | **8%** |
| 4000 K | 724 nm | 29% |
| 6500 K | 446 nm | 49% |

The top of the old bulb is outside of what you can see. **92 of every 100** parts of its energy are heat. An old bulb is really a heater that also gives a bit of light.

LED lamps don't glow from heat. They make light in another way, so they don't have that problem.

</details>

## Step 4: from light to a color on your screen

Which color does your screen have to show? For that, you need to know how your eyes react to every wavelength. Copy these formulas:

```java
static final class Eye {

    static double x(double nm) {
        return bump(nm, 0.362, 442.0, 0.0624, 0.0374)
                + bump(nm, 1.056, 599.8, 0.0264, 0.0323)
                + bump(nm, -0.065, 501.1, 0.0490, 0.0382);
    }

    static double y(double nm) {
        return bump(nm, 0.821, 568.8, 0.0213, 0.0247)
                + bump(nm, 0.286, 530.9, 0.0613, 0.0322);
    }

    static double z(double nm) {
        return bump(nm, 1.217, 437.0, 0.0845, 0.0278)
                + bump(nm, 0.681, 459.0, 0.0385, 0.0725);
    }

    private static double bump(double nm, double height,
            double top, double left, double right) {
        double t = (nm - top) * (nm < top ? left : right);
        return height * Math.exp(-0.5 * t * t);
    }
}
```

Multiply the light by `Eye.x` for every wavelength, and add it all up. Do the same for *y* and *z*. Now you have three numbers. This matrix turns them into the light of the three lamps of your screen:

| | X | Y | Z |
|---|---|---|---|
| Red light | 3.2404542 | −1.5371385 | −0.4985314 |
| Green light | −0.9692660 | 1.8760108 | 0.0415560 |
| Blue light | 0.0556434 | −0.2040259 | 1.0572252 |

Divide all three by the largest one, so that the brightest lamp is at 1. Which colors do you get?

<details>
<summary>The answer</summary>

![Eight colors: 1850 K is deep orange, 2700 K and 3000 K are light orange, 4000 K and 5000 K are pale, 6500 K is white, and 8000 K and 10000 K are light blue](lamps.png)

They look very strong here, because you compare them with the white of your screen. In a room with only one lamp, your brain gets used to it after a while. Then white paper looks white again.

</details>

## Step 5: is 300 kelvin much?

One lamp is 2700 K and the other is 3000 K. Or one is 6500 K and the other 6800 K. In which case do you see the difference better? Use `Oklab.of(light).distanceTo(...)` from the library. You made that yourself in [The map that lies](../4_the_map_that_lies/the_map_that_lies.md).

<details>
<summary>The answer</summary>

From 2700 to 3000 K, the difference is 0.027. From 6500 to 6800 K, it's only **0.014**, so half of it.

That's why people who work with light like to use another number, the **mired**: 1,000,000 ÷ the temperature. The first step is 37 mireds, and the second one is only 7. Your eyes are not as simple as one division, but a step in mireds tells you much more than a step in kelvins.

</details>

## Step 6: two lamps that look the same

An LED lamp doesn't glow like a bulb. Let's say that ours is made of three kinds of light. Each is a smooth peak:

| Peak | Top | Width |
|---|---|---|
| Blue | 450 nm | 10 nm |
| Green | 545 nm | 20 nm |
| Red | 605 nm | 12 nm |

*light* = *e* to the power −0.5 × ((*w* − *top*) ÷ *width*)²

How much of each do you need, to get *exactly* the same color as the bulb of 2700 K?

<details>
<summary>Hint</summary>

"The same color" means that X, Y and Z are the same. Those are three equations, and you have three unknown amounts. You can solve them with determinants (Cramer's rule), or by getting rid of the unknowns one by one.

</details>

<details>
<summary>The answer</summary>

![A chart with the light of both lamps. The line of the old bulb goes up smoothly. The line of the LED lamp has three separate peaks](two_lamps.png)

These two look exactly the same! Your eyes only have three kinds of cones, so three numbers are all that is left. Two different lights that look the same are called **metamers**.

</details>

## Step 7: hold something in the light

A thing sends back a part of every wavelength. Take a white shirt, that sends back 0.9 of everything. And take a tomato, that sends back almost only red:

*part* = 0.05 + 0.6 ÷ (1 + *e* to the power ((610 − *w*) ÷ 8))

Which colors do they have in the light of both lamps?

<details>
<summary>The answer</summary>

![The shirt has the same light orange color in both lamps. The tomato is bright red in the light of the bulb, and brownish red in the light of the LED lamp](things.png)

The shirt is the same in both. But the tomato isn't: the difference is **0.052**. That's twice as much as the step from 2700 to 3000 K!

Our LED has almost no light above 640 nm. But a tomato needs just that part. So the tomato looks brown, and not so fresh.

That's why there is a second number on the box: the **CRI**, or *Ra*. It tells you how natural things look, and 100 is the best. The number of kelvins alone isn't enough.

</details>

## Step 8: light and sleep

Your eyes have another kind of cells, that you don't see with. They tell your body whether it's day or night, and they react best to light around 480 nm. Use a peak with its top at 480 nm and a width of 35 nm.

How much do they get from the bulb, from a 4000 K lamp, and from the daylight of 6500 K? Compare lamps that look *equally bright*. And how much do they get from the LED lamp of step 6?

<details>
<summary>The answer</summary>

"Equally bright" means the same Y, so divide by Y. If daylight is 1:

- the 4000 K lamp gives **0.68**;
- the bulb gives **0.41**.

So warm light in the evening tells your body less that it's still day. In a classroom in the morning, you may want just the opposite.

And our LED, with exactly the same color as the bulb? It gives only 0.69 times as much as the bulb. So two lamps that look the same can do something different to your body.

</details>

**Try it for real:** look at the lamps in your house. What does it say on them? Hold a tomato or a red apple in the light of each of them, and take a photo with the same settings.

## How sure is this?

- **Exact:** Planck's formula, for something that is black and glows. A bulb comes close.
- **From real sources:** the formulas for the eye, and the temperatures of the lamps and the stars. Astronomers don't agree on the exact temperature of the stars, so we rounded them.
- **Our choice:** the three peaks of the LED, the shirt, the tomato, and the width of the peak for the body clock.

**Left out:**

- **A real LED.** Most have one narrow blue peak, and a wide one from green to red.
- **What else changes your sleep:** how bright the light is, how long you're in it, and what time it is. Scientists are still finding out how that works.

The sky and an LED don't glow like a bulb. For them, the number of kelvins only says which color looks most like it. And our number for the body clock only compares lamps. It doesn't tell you how well you will sleep.

## Extra challenges

- **A better LED:** add a fourth peak at 650 nm, and choose how strong it is. How good does the tomato become?
- **The filament:** the wire in an old bulb was made of tungsten, that melts at 3695 K. What would be the best possible bulb?
- **A star:** the surface of the star Betelgeuse is about 3600 K, and of Sirius about 9900 K. Which colors do they have?

<details>
<summary>Some answers</summary>

- **A better LED:** make a fourth peak of the same width as the red one, and just as strong as the red one was. Then find the other three again, so the color stays the same. Now the tomato looks almost perfect: a difference of 0.003. But your eyes hardly see that light, so the lamp gives about 30% less brightness for the same energy. The makers of lamps have to choose.
- **The filament:** just before it melts, 24% of the energy is visible. So even then, most of it is heat.
- **A star:** Betelgeuse is (255, 203, 145), so orange, and Sirius is (206, 218, 255), so bluish white. Go and look, they're both in the sky on a winter evening!

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The light of something that glows:** [Planck's law](https://en.wikipedia.org/wiki/Planck%27s_law) on Wikipedia.
- **The formulas for the eye:** [Simple Analytic Approximations to the CIE XYZ Color Matching Functions](https://jcgt.org/published/0002/02/01/), by Chris Wyman, Peter-Pike Sloan and Peter Shirley, 2013.
- **Temperatures of lamps:** [Color temperature](https://en.wikipedia.org/wiki/Color_temperature) and [Mired](https://en.wikipedia.org/wiki/Mired) on Wikipedia.
- **Things in the light of a lamp:** [Color rendering index](https://en.wikipedia.org/wiki/Color_rendering_index) and [Metamerism](https://en.wikipedia.org/wiki/Metamerism_(color)) on Wikipedia.
- **The body clock:** [Melanopsin](https://en.wikipedia.org/wiki/Melanopsin) on Wikipedia, the substance in those cells.
- **The stars:** [Betelgeuse](https://en.wikipedia.org/wiki/Betelgeuse) and [Sirius](https://en.wikipedia.org/wiki/Sirius) on Wikipedia.

**Next:** [The same orange](../6_the_same_orange/the_same_orange.md)
