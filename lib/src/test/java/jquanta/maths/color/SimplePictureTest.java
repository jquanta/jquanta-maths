package jquanta.maths.color;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

public class SimplePictureTest {

    private static final Rgb RED = new Rgb(200, 0, 0);
    private static final Rgb GREEN = new Rgb(0, 150, 0);

    private static int count(BufferedImage image, Rgb color) {
        int count = 0;
        int rgb = 0xFF000000 | color.red() << 16 | color.green() << 8 | color.blue();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                count += image.getRGB(x, y) == rgb ? 1 : 0;
            }
        }
        return count;
    }

    @Test
    public void testEveryColorGetsTheSameSpace() {
        SimplePicture picture = new SimplePicture("Two colors");
        picture.addColor("Red", RED);
        picture.addColor("Green", 0, 150, 0);
        BufferedImage image = picture.createImage(800, 400);
        assertTrue(count(image, RED) > 800 * 400 / 4);
        assertEquals(count(image, RED), count(image, GREEN));
    }

    /** One pixel of the picture is one pixel of the window, or 2 by 2, or 3 by 3. So stripes stay sharp. */
    @Test
    public void testPixelsStaySharp() {
        SimplePicture picture = new SimplePicture("Stripes");
        picture.addPixels("Stripes", 100, 60, (x, _) -> x % 2 == 0 ? RED : GREEN);
        BufferedImage image = picture.createImage(500, 350);
        assertEquals(100 * 60 / 2 * 16, count(image, RED), "Every pixel is 4 by 4");
        assertEquals(100 * 60 / 2 * 16, count(image, GREEN), "Every pixel is 4 by 4");
    }

    /** Two wide pictures are larger if one is below the other. */
    @Test
    public void testWidePicturesBelowEachOther() {
        SimplePicture picture = new SimplePicture("Wide");
        picture.addPixels("Red", 400, 100, (_, _) -> RED);
        picture.addPixels("Green", 400, 100, (_, _) -> GREEN);
        BufferedImage image = picture.createImage(1000, 700);
        assertEquals(800 * 200, count(image, RED));
        assertEquals(800 * 200, count(image, GREEN));
    }

    @Test
    public void testLargePictureBecomesSmaller() {
        SimplePicture picture = new SimplePicture("Large");
        picture.addPixels("Large", 2000, 1000, (_, _) -> RED);
        int count = count(picture.createImage(500, 350), RED);
        assertTrue(count > 400 * 200 && count < 500 * 250, "Was " + count);
    }

    @Test
    public void testSign() {
        SimplePicture picture = new SimplePicture("Sign");
        picture.addText("Platform 3", RED, GREEN);
        BufferedImage image = picture.createImage(500, 350);
        assertTrue(count(image, RED) > 100);
        assertTrue(count(image, GREEN) > count(image, RED));
    }

    @Test
    public void testEmptyAndTiny() {
        assertNotNull(new SimplePicture("Empty").createImage(300, 200));
        SimplePicture picture = new SimplePicture("Tiny");
        picture.addText("Hello", RED, GREEN);
        picture.addPixels("Pixels", 10, 10, (_, _) -> RED);
        assertNotNull(picture.createImage(20, 20));
    }

    @Test
    public void testImpossibleColor() {
        SimplePicture picture = new SimplePicture("Impossible");
        assertThrows(IllegalArgumentException.class, () -> picture.addColor("Too much", 300, 0, 0));
    }
}
