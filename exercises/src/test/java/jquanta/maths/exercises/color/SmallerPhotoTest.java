package jquanta.maths.exercises.color;

import jquanta.maths.color.Rgb;
import jquanta.maths.exercises.color.SmallerPhoto.Layer;
import jquanta.maths.exercises.color.SmallerPhoto.Packed;
import jquanta.maths.exercises.color.SmallerPhoto.Photo;
import jquanta.maths.exercises.color.SmallerPhoto.YCbCr;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.List;

import static jquanta.maths.exercises.color.SmallerPhoto.*;
import static org.junit.jupiter.api.Assertions.*;

public class SmallerPhotoTest {

    private static final BufferedImage IMAGE = open("spoonbill.png");
    private static final Photo PHOTO = Photo.of(IMAGE);

    @Test
    public void testBytes() {
        assertEquals(540_672, allBytes(IMAGE).length);
        assertEquals(186_624_000, 1920 * 1080 * 3 * 30);
    }

    @Test
    public void testYCbCr() {
        YCbCr gray = YCbCr.of(new Rgb(100, 100, 100));
        assertEquals(100, gray.y(), 1e-3);
        assertEquals(128, gray.cb(), 1e-3);
        assertEquals(128, gray.cr(), 1e-3);
        for (int red = 0; red <= 255; red += 51) {
            for (int green = 0; green <= 255; green += 51) {
                for (int blue = 0; blue <= 255; blue += 51) {
                    assertEquals(new Rgb(red, green, blue), YCbCr.of(new Rgb(red, green, blue)).toRgb());
                }
            }
        }
    }

    @Test
    public void testSmallerAndLarger() {
        Layer layer = Layer.of(4, 2, (x, y) -> 10 * y + x);
        Layer smaller = layer.smaller(2);
        assertEquals(2, smaller.width());
        assertEquals(1, smaller.height());
        assertEquals(5.5, smaller.at(0, 0));
        assertEquals(7.5, smaller.larger(2).at(3, 1));
    }

    @Test
    public void testColorMayBeCoarse() {
        assertEquals(2.2, mistake(PHOTO, PHOTO.withCoarseColor(4)), 0.05);
        assertEquals(8.6, mistake(PHOTO, PHOTO.withCoarseBrightness(4)), 0.05);
    }

    @Test
    public void testWaves() {
        // Everything the same is only wave 0
        double[] flat = toWaves(new double[] {10, 10, 10, 10, 10, 10, 10, 10});
        assertEquals(28.28, flat[0], 0.01);
        for (int wave = 1; wave < 8; wave++) {
            assertEquals(0, flat[wave], 1e-9);
        }
        double[] row = {3, 1, 4, 1, 5, 9, 2, 6};
        assertArrayEquals(row, fromWaves(toWaves(row)), 1e-9);
        double[][] block = new double[8][8];
        for (int i = 0; i < 64; i++) {
            block[i / 8][i % 8] = i * 37 % 100;
        }
        double[][] back = blockFromWaves(blockToWaves(block));
        for (int y = 0; y < 8; y++) {
            assertArrayEquals(block[y], back[y], 1e-9);
        }
    }

    /** Not the exact number: another version of Java may zip a little bit better. */
    @Test
    public void testATenth() {
        assertEquals(394_000, zip(allBytes(IMAGE)), 8000);
        check(1, 103_200, 2.7, 0.65);
        check(3, 50_500, 4.1, 0.85);
        check(10, 21_700, 5.8, 0.94);
        check(30, 9_400, 7.9, 0.97);
    }

    private static void check(double strength, int bytes, double mistake, double zeros) {
        Packed packed = pack(PHOTO, strength);
        assertEquals(bytes, packed.bytes(), 0.03 * bytes);
        assertEquals(mistake, mistake(PHOTO, packed.photo()), 0.05);
        assertEquals(zeros, packed.zeros(), 0.005);
    }

    /** The numbers are round already, so packing it again hardly changes them. */
    @Test
    public void testPackAgain() {
        Photo again = PHOTO;
        for (int i = 0; i < 20; i++) {
            again = pack(again, 10).photo();
        }
        assertEquals(5.8, mistake(PHOTO, again), 0.1);
    }

    @Test
    public void testTwoBytesEach() {
        assertArrayEquals(new byte[] {5, -1, 0, 0, -1, 1}, twoBytesEach(List.of(5, -1, 256)));
    }

    /** If the blocks are in another place every time, it gets worse and worse. */
    @Test
    public void testPackAndMove() {
        assertEquals(0, mistake(PHOTO, PHOTO.moved(3).moved(-3)));
        assertEquals(9.3, mistake(PHOTO, packAndMove(PHOTO, 10, 20)), 0.1);
    }

    /** A slow change is mostly the first two waves. A sharp edge needs all eight. */
    @Test
    public void testSharpEdge() {
        double[] slow = toWaves(new double[] {0, 10, 20, 30, 40, 50, 60, 70});
        double[] edge = toWaves(new double[] {0, 0, 0, 255, 255, 255, 255, 255});
        for (int wave = 2; wave < 8; wave++) {
            assertTrue(Math.abs(slow[wave]) < 7);
            assertTrue(Math.abs(edge[wave]) > 29);
        }
    }

    @Test
    public void testVideo() {
        long bytes = 1920L * 1080 * 3 * 30;
        assertEquals(186_624_000, bytes);
        assertEquals(75, bytes * 8 / 20e6, 0.5);
    }

    /** One code for every number loses from zip. If you take rows of zeros together, it wins. */
    @Test
    public void testHuffman() {
        List<Integer> numbers = numbers(PHOTO, 3);
        assertEquals(270_336, numbers.size());
        assertEquals(50_500, zip(twoBytesEach(numbers)), 500);
        assertEquals(54_110, withHuffman(numbers));
        assertEquals(33_377, withHuffman(joinZeros(numbers)));
        assertEquals(List.of(5, 100_002, -1, 100_001), joinZeros(List.of(5, 0, 0, -1, 0)));
    }
}
