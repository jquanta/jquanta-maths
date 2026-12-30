# A smaller photo

**You throw away nine tenths of a photo, and nobody notices. How is that possible?**

![A photo of a pink bird with its wings open. An arrow goes from a large pile of blocks to a small one, a tenth of the size. Next to the small pile is the same photo again](smaller.svg)

- **Level:** 3, from about 17 years old
- **Maths:** a matrix, averages, waves (cosines) and rounding
- **Java:** bytes, arrays in arrays, and types that work together
- **You get:** a photo, an empty file, and fewer hints

Without this trick, there would be no video calls, and a website full of photos would take minutes to load. The trick is called JPEG, and it's from 1992. It works because its makers knew exactly what your eyes *don't* see. In this exercise, you build it yourself.

**Guess first:** you make a part of a photo much less precise. In which part do you notice it least: in **the colors**, in **how light and dark it is**, or is there **no difference**?

## Step 1: how large is a photo?

The photo of the bird is next to your program. It's 512 by 352 pixels. This is how you open it, and how you get one pixel:

```java
BufferedImage image = ImageIO.read(
        SmallerPhoto.class.getResourceAsStream("spoonbill.png"));
Color color = new Color(image.getRGB(x, y));
```

This `Color` is from `java.awt`. It has `getRed()`, `getGreen()` and `getBlue()`. How many bytes do you need for the whole photo? A byte is a number with 256 possible values.

Then try to *zip* it, just as you do with a folder. How many bytes are left?

```java
static int zip(byte[] bytes) {
    Deflater deflater =
            new Deflater(Deflater.BEST_COMPRESSION);
    deflater.setInput(bytes);
    deflater.finish();
    byte[] buffer = new byte[8192];
    int size = 0;
    while (!deflater.finished()) {
        size += deflater.deflate(buffer);
    }
    deflater.end();
    return size;
}
```

Work in `exercises/src/main/java/jquanta/maths/exercises/color/SmallerPhoto.java`.

<details>
<summary>The answer</summary>

Every pixel has a red, a green and a blue byte: 512 × 352 × 3 = **540,672** bytes.

After zipping, there are still **393,803** left. That's only a quarter less. Zip looks for things that come back, and in a photo, almost no pixel is exactly the same as another. We need something better.

</details>

## Step 2: brightness apart from color

In every pixel, the red, the green and the blue tell almost the same story: is it light here, or dark? So let's use three other numbers:

- **Y** is how bright it is;
- **Cb** is how much bluer it is than gray;
- **Cr** is how much redder it is than gray.

| | Red | Green | Blue | Plus |
|---|---|---|---|---|
| Y | 0.299 | 0.587 | 0.114 | 0 |
| Cb | −0.168736 | −0.331264 | 0.5 | 128 |
| Cr | 0.5 | −0.418688 | −0.081312 | 128 |

And this is the way back:

- red = Y + 1.402 × (Cr − 128)
- green = Y − 0.344136 × (Cb − 128) − 0.714136 × (Cr − 128)
- blue = Y + 1.772 × (Cb − 128)

Make a type `YCbCr` for one pixel, and a type for one *layer*: one number for every pixel. Then draw the three layers of the bird, each as a gray picture. What do you notice?

<details>
<summary>The answer</summary>

![The photo of the bird, and its three layers. The brightness is a sharp black-and-white photo. The two layers with color are almost completely gray](layers.jpg)

You recognize the bird from the brightness alone. There is hardly anything in the other two layers.

For a real gray, Cb and Cr are both 128. That's a good test for your type.

</details>

## Step 3: what don't you see?

Divide a layer into blocks of 4 by 4 pixels, and give all pixels of a block their average. Do that in two ways:

1. only with the two layers with *color*, and keep the brightness;
2. only with the *brightness*, and keep the color.

Which one looks worse? Also calculate the average mistake, in steps of the screen.

<details>
<summary>The answer</summary>

![Two photos. The one with blocks in the color looks sharp and normal. The one with blocks in the brightness is full of squares](coarse.jpg)

With coarse color, you see almost nothing: the mistake is 2.2. With coarse brightness, it's a mess: 8.6.

So you notice it least in **the colors**. Your eyes see color much less sharply than light and dark. In the first photo, you threw away **15 of every 16** numbers of both color layers!

</details>

JPEG usually takes blocks of 2 by 2 for the color. How many bytes do you have per pixel then, instead of 3?

<details>
<summary>The answer</summary>

One for the brightness, and a quarter for each color layer: 1 + ¼ + ¼ = **1.5**. So the photo is only half as large, before the real work has started.

</details>

## Step 4: a row of waves

Now the brightness. Take a row of 8 pixels. You can make *every* possible row by adding up 8 waves:

- wave 0 is flat;
- wave 1 goes down once, from light to dark;
- wave 7 goes up and down as fast as possible.

At place *i* (from 0 to 7), the height of wave *k* is

*height* = *c* × cos(π × *k* × (*i* + 0.5) ÷ 8)

where *c* is √(1 ÷ 8) for wave 0, and √(2 ÷ 8) for all others.

How much is there of a wave in a row? Multiply the row by the wave, place by place, and add it up. To go back, add all the waves again, each as often as it was there.

Do you get your row back? Which waves do you get for a row in which all pixels are the same? And for a row that slowly gets lighter?

<details>
<summary>The answer</summary>

```java
static double[] toWaves(double[] row) {
    double[] waves = new double[8];
    for (int wave = 0; wave < 8; wave++) {
        for (int i = 0; i < 8; i++) {
            waves[wave] += row[i] * wave(wave, i);
        }
    }
    return waves;
}
```

You get your row back exactly. For 8 equal pixels, there is only wave 0. For a row that slowly gets lighter, you mostly have wave 0 and wave 1, and almost nothing of the others.

So far, you didn't save anything: 8 numbers became 8 other numbers. But most of the new ones are very small!

</details>

A photo isn't a row, but a plane. So take blocks of 8 by 8 pixels. First do all 8 rows, and then all 8 columns of the result. That gives you 64 waves. First take 128 off every pixel, so the numbers are around 0.

## Step 5: round what nobody sees

Here comes the trick. Divide each wave by a step, and round it to a whole number. Your eyes hardly see fine waves, so those get a larger step:

*step* = *strength* × (1 + *x* + *y*)

where *x* and *y* are the numbers of the wave, from 0 to 7. For the photo, multiply by the step again and go back to pixels.

Do it for the brightness, and for the two color layers with blocks of 2 by 2. Which part of all the whole numbers is 0, for a strength of 1, 3, 10 and 30?

<details>
<summary>The answer</summary>

| Strength | Zeros |
|---|---|
| 1 | 65% |
| 3 | 85% |
| 10 | 94% |
| 30 | 97% |

In JPEG, this is the only step that really throws something away, apart from the coarse color.

</details>

## Step 6: zip again

Now put all the whole numbers in one long row of bytes, and zip it. Some numbers don't fit in one byte, so use two for each. It also matters in which order you write them. Can you think of a good one?

How small does the photo become? And how large is the average mistake?

<details>
<summary>Hint</summary>

Zip loves long rows of zeros. So put the same wave of all blocks together. Do the same with the two bytes of a number: first all the small halves, and then all the large ones.

</details>

<details>
<summary>The answer</summary>

| Strength | Bytes | Part of the photo | Mistake |
|---|---|---|---|
| 1 | 103,233 | 1/5 | 2.7 |
| 3 | 50,461 | **1/11** | 4.1 |
| 10 | 21,738 | 1/25 | 5.8 |
| 30 | 9,413 | 1/57 | 7.9 |

![The photo, the photo with a strength of 3 and 50,461 bytes, which looks the same, and the photo with a strength of 30 and 9,413 bytes, in which you see blocks](packed.jpg)

With a strength of 3, you have **less than a tenth**, and you have to look very carefully to see it. With a strength of 30, you see the blocks of 8 by 8 pixels. Now you know where they come from, if you see them in a bad video call.

</details>

Draw a chart of the bytes and the mistake, for many strengths. What would you choose for a website?

<details>
<summary>The answer</summary>

![A chart of the average mistake against the number of bytes. With few bytes, the mistake goes up steeply](size.png)

There is no best answer, only a choice. With twice as many bytes, the photo gets better, but each time by a bit less. Below 20,000 bytes, it quickly gets worse.

</details>

**Try it for real:** save a photo as a JPEG in a drawing program, with a quality of 90, 50 and 10. Compare the sizes, and look at the edges from very close.

## How sure is this?

- **Exact:** the numbers of bytes, for this photo and these strengths.
- **From real sources:** the photo, and the steps of a JPEG: coarse color, blocks of 8 by 8, these waves and rounding.
- **Our choice:** the rule for the step, and the strengths.

**Left out:**

- **The real table.** A real JPEG has a table with 64 steps, that people chose by looking at many photos. Our rule is a simple one.
- **A smarter way to pack the numbers.** We use zip. So a real JPEG is usually a bit smaller for the same quality.

With another photo, you get another size. And the average mistake is an easy number, but not the same as what you *see*. In step 3, the color hardly seemed to change, although the mistake wasn't 0. The best test is to look.

## Extra challenges

- **Your own photo:** try it with a photo of a face, a drawing, and a page with text. Which one goes wrong first?
- **Again and again:** pack the photo, open it, pack it again, and so on, 20 times. How bad does it get?
- **Video:** one second of video has 30 pictures of 1920 by 1080 pixels. How many bytes is that? Your internet gives you 20 million bits per second. How much smaller must the video become?

<details>
<summary>Some answers</summary>

- **Your own photo:** text goes wrong first. A sharp edge needs all the waves, also the fine ones. Try it with the row 0, 0, 0, 255, 255, 255, 255, 255. That's why you save a drawing or a page with text as a PNG, that doesn't throw anything away.
- **Again and again:** for a strength of 10, the mistake goes from 5.8 to only **5.9**. The second time, almost all numbers are already round. But if you move the photo by 3 pixels each time, the mistake becomes **9.3**, because then the blocks are in another place every time.
- **Video:** 1920 × 1080 × 3 × 30 = 186,624,000 bytes. A byte is 8 bits, so it must become almost **75 times** smaller. JPEG alone isn't enough. A video also remembers what *didn't* change since the last picture.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The photo:** a roseate spoonbill near the Kennedy Space Center in Florida, 2000. Credit: [NASA](https://images.nasa.gov/details/KSC-00pp0154). We cut out a part and made it smaller.
- **The steps of a JPEG:** [JPEG](https://en.wikipedia.org/wiki/JPEG) on Wikipedia.
- **Brightness and color:** [YCbCr](https://en.wikipedia.org/wiki/YCbCr) and [Chroma subsampling](https://en.wikipedia.org/wiki/Chroma_subsampling) on Wikipedia.
- **What your eyes don't see:** [The contrast sensitivity of human colour vision](https://pmc.ncbi.nlm.nih.gov/articles/PMC1193381), by Kathy Mullen, 1985.

This was the last exercise about color. [Go back to all exercises](../../../../index.html).
