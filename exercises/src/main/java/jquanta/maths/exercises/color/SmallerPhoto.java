package jquanta.maths.exercises.color;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;
import jquanta.maths.information.Distribution;
import jquanta.maths.information.HuffmanCode;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.Deflater;

/**
 * Solution: how can a photo become ten times smaller, without anybody noticing?
 *
 * The assignment is in exercises/docs/color/7_a_smaller_photo.
 */
public class SmallerPhoto {

    /** Brightness, and the color apart from it: how much bluer, and how much redder than gray. */
    record YCbCr(double y, double cb, double cr) {

        static YCbCr of(Rgb color) {
            return new YCbCr(0.299 * color.red() + 0.587 * color.green() + 0.114 * color.blue(),
                    128 - 0.168736 * color.red() - 0.331264 * color.green() + 0.5 * color.blue(),
                    128 + 0.5 * color.red() - 0.418688 * color.green() - 0.081312 * color.blue());
        }

        Rgb toRgb() {
            return new Rgb(step(y + 1.402 * (cr - 128)),
                    step(y - 0.344136 * (cb - 128) - 0.714136 * (cr - 128)),
                    step(y + 1.772 * (cb - 128)));
        }

        private static int step(double value) {
            return Math.clamp(Math.round(value), 0, 255);
        }
    }

    /** One number for every pixel, such as the brightness. */
    record Layer(double[][] values) {

        interface Rule {
            double at(int x, int y);
        }

        static Layer of(int width, int height, Rule rule) {
            double[][] values = new double[height][width];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    values[y][x] = rule.at(x, y);
                }
            }
            return new Layer(values);
        }

        int width() {
            return values[0].length;
        }

        int height() {
            return values.length;
        }

        double at(int x, int y) {
            return values[y][x];
        }

        /** One number for every block of size by size pixels: their average. */
        Layer smaller(int size) {
            return of(width() / size, height() / size, (x, y) -> {
                double sum = 0;
                for (int i = 0; i < size * size; i++) {
                    sum += at(x * size + i % size, y * size + i / size);
                }
                return sum / (size * size);
            });
        }

        /** Everything goes to the left and up. What falls off at one side comes back at the other side. */
        Layer moved(int pixels) {
            return of(width(), height(), (x, y) -> at(Math.floorMod(x + pixels, width()), Math.floorMod(y + pixels, height())));
        }

        /** Every number becomes a block of size by size pixels again. */
        Layer larger(int size) {
            return of(width() * size, height() * size, (x, y) -> at(x / size, y / size));
        }
    }

    /** A photo in three layers. */
    record Photo(Layer y, Layer cb, Layer cr) {

        static Photo of(BufferedImage image) {
            int width = image.getWidth();
            int height = image.getHeight();
            return new Photo(
                    Layer.of(width, height, (x, y) -> YCbCr.of(pixel(image, x, y)).y()),
                    Layer.of(width, height, (x, y) -> YCbCr.of(pixel(image, x, y)).cb()),
                    Layer.of(width, height, (x, y) -> YCbCr.of(pixel(image, x, y)).cr()));
        }

        private static Rgb pixel(BufferedImage image, int x, int y) {
            java.awt.Color color = new java.awt.Color(image.getRGB(x, y));
            return new Rgb(color.getRed(), color.getGreen(), color.getBlue());
        }

        Rgb at(int x, int y) {
            return new YCbCr(this.y.at(x, y), cb.at(x, y), cr.at(x, y)).toRgb();
        }

        Photo moved(int pixels) {
            return new Photo(y.moved(pixels), cb.moved(pixels), cr.moved(pixels));
        }

        /** Keeps the brightness, and makes the two layers with color coarser. */
        Photo withCoarseColor(int size) {
            return new Photo(y, cb.smaller(size).larger(size), cr.smaller(size).larger(size));
        }

        /** Keeps the color, and makes the brightness coarser. */
        Photo withCoarseBrightness(int size) {
            return new Photo(y.smaller(size).larger(size), cb, cr);
        }
    }

    /** A photo after packing: how it looks, how many bytes it takes, and which part of the numbers is 0. */
    record Packed(Photo photo, int bytes, double zeros) {
    }

    static final int BLOCK = 8;

    public static void main(String[] args) {
        BufferedImage image = open("spoonbill.png");
        Photo photo = Photo.of(image);
        int bytes = image.getWidth() * image.getHeight() * 3;
        System.out.printf("%d by %d pixels: %,d bytes%n", image.getWidth(), image.getHeight(), bytes);
        System.out.printf("Only zipped: %,d bytes%n", zip(allBytes(image)));

        System.out.printf("Mistake with coarse color: %.1f. With coarse brightness: %.1f%n",
                mistake(photo, photo.withCoarseColor(4)), mistake(photo, photo.withCoarseBrightness(4)));

        for (double strength : new double[] {1, 3, 10, 30}) {
            Packed packed = pack(photo, strength);
            System.out.printf("Strength %.0f: %,d bytes, 1 / %.1f of the photo, with a mistake of %.1f. %.0f%% of the numbers is 0%n", strength,
                    packed.bytes(), bytes / (double) packed.bytes(), mistake(photo, packed.photo()), 100 * packed.zeros());
        }
        Photo again = photo;
        for (int i = 0; i < 20; i++) {
            again = pack(again, 10).photo();
        }
        System.out.printf("Packed 20 times: a mistake of %.1f%n", mistake(photo, again));
        System.out.printf("Packed 20 times, and moved by 3 pixels each time: %.1f%n", mistake(photo, packAndMove(photo, 10, 20)));

        List<Integer> numbers = numbers(photo, 3);
        System.out.printf("%,d numbers. Zipped: %,d bytes%n", numbers.size(), zip(twoBytesEach(numbers)));
        System.out.printf("With a code for each number: %,d bytes. With rows of zeros together: %,d bytes%n",
                withHuffman(numbers), withHuffman(joinZeros(numbers)));
        System.out.printf("One second of video: %,d bytes%n", 1920L * 1080 * 3 * 30);

        drawLayers(photo).show();
        drawCoarse(photo).show();
        drawPacked(photo).show();
        drawSize(photo).show();
    }

    /** Opens a photo that is next to this program. */
    static BufferedImage open(String name) {
        try (InputStream file = SmallerPhoto.class.getResourceAsStream(name)) {
            return ImageIO.read(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static byte[] allBytes(BufferedImage image) {
        byte[] all = new byte[image.getWidth() * image.getHeight() * 3];
        for (int i = 0; i < all.length / 3; i++) {
            Rgb color = Photo.pixel(image, i % image.getWidth(), i / image.getWidth());
            all[3 * i] = (byte) color.red();
            all[3 * i + 1] = (byte) color.green();
            all[3 * i + 2] = (byte) color.blue();
        }
        return all;
    }

    /** How many bytes are left if you zip them. Many zeros become very small. */
    static int zip(byte[] bytes) {
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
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

    /** The average difference between two photos, in steps of the screen. */
    static double mistake(Photo one, Photo other) {
        double sum = 0;
        for (int y = 0; y < one.y().height(); y++) {
            for (int x = 0; x < one.y().width(); x++) {
                Rgb a = one.at(x, y);
                Rgb b = other.at(x, y);
                sum += Math.abs(a.red() - b.red()) + Math.abs(a.green() - b.green()) + Math.abs(a.blue() - b.blue());
            }
        }
        return sum / (3 * one.y().height() * one.y().width());
    }

    /** How much there is of every wave in a row of 8 numbers. Wave 0 is flat, and wave 7 is the finest. */
    static double[] toWaves(double[] row) {
        double[] waves = new double[BLOCK];
        for (int wave = 0; wave < BLOCK; wave++) {
            for (int i = 0; i < BLOCK; i++) {
                waves[wave] += row[i] * wave(wave, i);
            }
        }
        return waves;
    }

    /** The row again: all the waves together. */
    static double[] fromWaves(double[] waves) {
        double[] row = new double[BLOCK];
        for (int wave = 0; wave < BLOCK; wave++) {
            for (int i = 0; i < BLOCK; i++) {
                row[i] += waves[wave] * wave(wave, i);
            }
        }
        return row;
    }

    private static final double[][] WAVES = new double[BLOCK][BLOCK];

    static {
        for (int wave = 0; wave < BLOCK; wave++) {
            for (int i = 0; i < BLOCK; i++) {
                WAVES[wave][i] = Math.sqrt((wave == 0 ? 1.0 : 2.0) / BLOCK) * Math.cos(Math.PI * wave * (i + 0.5) / BLOCK);
            }
        }
    }

    /** The height of a wave at one of the 8 places. */
    static double wave(int wave, int place) {
        return WAVES[wave][place];
    }

    private static double[][] turn(double[][] block) {
        double[][] turned = new double[BLOCK][BLOCK];
        for (int y = 0; y < BLOCK; y++) {
            for (int x = 0; x < BLOCK; x++) {
                turned[x][y] = block[y][x];
            }
        }
        return turned;
    }

    /** First all rows, and then all columns. */
    static double[][] blockToWaves(double[][] block) {
        double[][] result = block;
        for (int i = 0; i < 2; i++) {
            result = turn(result);
            for (int y = 0; y < BLOCK; y++) {
                result[y] = toWaves(result[y]);
            }
        }
        return result;
    }

    static double[][] blockFromWaves(double[][] waves) {
        double[][] result = waves;
        for (int i = 0; i < 2; i++) {
            result = turn(result);
            for (int y = 0; y < BLOCK; y++) {
                result[y] = fromWaves(result[y]);
            }
        }
        return result;
    }

    /** The finer the wave, the coarser we round it. */
    static double roundTo(double strength, int waveX, int waveY) {
        return strength * (1 + waveX + waveY);
    }

    /** Rounds all the waves of a layer. Adds the whole numbers to the list, and gives back the layer that is left. */
    static Layer packLayer(Layer layer, double strength, List<Integer> file) {
        double[][] left = new double[layer.height()][layer.width()];
        int blocks = layer.width() / BLOCK * (layer.height() / BLOCK);
        int[][] numbers = new int[BLOCK * BLOCK][blocks];
        for (int block = 0; block < blocks; block++) {
            int startX = block % (layer.width() / BLOCK) * BLOCK;
            int startY = block / (layer.width() / BLOCK) * BLOCK;
            double[][] values = new double[BLOCK][BLOCK];
            for (int i = 0; i < BLOCK * BLOCK; i++) {
                values[i / BLOCK][i % BLOCK] = layer.at(startX + i % BLOCK, startY + i / BLOCK) - 128;
            }
            double[][] waves = blockToWaves(values);
            for (int i = 0; i < BLOCK * BLOCK; i++) {
                double step = roundTo(strength, i % BLOCK, i / BLOCK);
                int number = (int) Math.round(waves[i / BLOCK][i % BLOCK] / step);
                numbers[i][block] = number;
                waves[i / BLOCK][i % BLOCK] = number * step;
            }
            double[][] back = blockFromWaves(waves);
            for (int i = 0; i < BLOCK * BLOCK; i++) {
                left[startY + i / BLOCK][startX + i % BLOCK] = Math.clamp(back[i / BLOCK][i % BLOCK] + 128, 0, 255);
            }
        }
        // The same wave of all the blocks together: then the zeros are together too
        for (int[] wave : numbers) {
            for (int number : wave) {
                file.add(number);
            }
        }
        return new Layer(left);
    }

    /** All the tricks together: coarse color, rounded waves, and zip. */
    static Packed pack(Photo photo, double strength) {
        List<Integer> file = new ArrayList<>();
        Layer y = packLayer(photo.y(), strength, file);
        Layer cb = packLayer(photo.cb().smaller(2), strength, file).larger(2);
        Layer cr = packLayer(photo.cr().smaller(2), strength, file).larger(2);
        double zeros = file.stream().filter(number -> number == 0).count() / (double) file.size();
        return new Packed(new Photo(y, cb, cr), zip(twoBytesEach(file)), zeros);
    }

    /** Packs the photo many times, and moves it by 3 pixels each time. In the end, it goes back to its own place. */
    static Photo packAndMove(Photo photo, double strength, int times) {
        Photo again = photo;
        for (int i = 0; i < times; i++) {
            again = pack(again.moved(3), strength).photo();
        }
        return again.moved(-3 * times);
    }

    /** All the whole numbers of a packed photo. */
    static List<Integer> numbers(Photo photo, double strength) {
        List<Integer> file = new ArrayList<>();
        packLayer(photo.y(), strength, file);
        packLayer(photo.cb().smaller(2), strength, file);
        packLayer(photo.cr().smaller(2), strength, file);
        return file;
    }

    /** How many bytes it takes if every number gets its own code, with the shortest codes for the numbers that you see most. */
    static int withHuffman(List<Integer> numbers) {
        double bits = HuffmanCode.of(Distribution.count(numbers)).averageLength() * numbers.size();
        return (int) Math.ceil(bits / 8);
    }

    /** One number for a whole row of zeros: 100,000 plus how many there are. */
    static List<Integer> joinZeros(List<Integer> numbers) {
        List<Integer> joined = new ArrayList<>();
        int zeros = 0;
        for (int number : numbers) {
            if (number == 0) {
                zeros++;
                continue;
            }
            if (zeros > 0) {
                joined.add(100_000 + zeros);
                zeros = 0;
            }
            joined.add(number);
        }
        if (zeros > 0) {
            joined.add(100_000 + zeros);
        }
        return joined;
    }

    /** Two bytes for every number, because the large ones don't fit in one: first all the small halves, and then all the large halves. */
    static byte[] twoBytesEach(List<Integer> numbers) {
        byte[] bytes = new byte[2 * numbers.size()];
        for (int i = 0; i < numbers.size(); i++) {
            bytes[i] = (byte) (int) numbers.get(i);
            bytes[numbers.size() + i] = (byte) (numbers.get(i) >> 8);
        }
        return bytes;
    }

    static SimplePicture drawLayers(Photo photo) {
        SimplePicture picture = new SimplePicture("One photo, in three layers");
        add(picture, "The photo", photo);
        addLayer(picture, "Brightness", photo.y());
        addLayer(picture, "Bluer than gray", photo.cb());
        addLayer(picture, "Redder than gray", photo.cr());
        return picture;
    }

    private static void add(SimplePicture picture, String name, Photo photo) {
        picture.addPixels(name, photo.y().width(), photo.y().height(), photo::at);
    }

    private static void addLayer(SimplePicture picture, String name, Layer layer) {
        picture.addPixels(name, layer.width(), layer.height(), (x, y) -> new YCbCr(layer.at(x, y), 128, 128).toRgb());
    }

    static SimplePicture drawCoarse(Photo photo) {
        SimplePicture picture = new SimplePicture("Which one is worse?");
        add(picture, "Color in blocks of 4 by 4", photo.withCoarseColor(4));
        add(picture, "Brightness in blocks of 4 by 4", photo.withCoarseBrightness(4));
        return picture;
    }

    static SimplePicture drawPacked(Photo photo) {
        SimplePicture picture = new SimplePicture("The photo, and what is left of it");
        add(picture, "The photo", photo);
        for (double strength : new double[] {3, 30}) {
            Packed packed = pack(photo, strength);
            add(picture, String.format("Strength %.0f: %,d bytes", strength, packed.bytes()), packed.photo());
        }
        return picture;
    }

    static SimpleChart drawSize(Photo photo) {
        SimpleChart chart = new SimpleChart("Smaller, but how much worse?");
        chart.setXAxis("Bytes");
        chart.setYAxis("Average mistake, in steps of the screen");
        for (double strength = 1; strength <= 40; strength *= 1.25) {
            Packed packed = pack(photo, strength);
            chart.addPoint("The photo", packed.bytes(), mistake(photo, packed.photo()));
        }
        return chart;
    }
}
