package jquanta.maths.color;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/// Shows colors in a window, in three steps: create it, add colors, show it. You don't need to know how it works to use it.
///
/// ```
/// SimplePicture picture = new SimplePicture("My colors");
/// picture.addColor("Orange", 255, 153, 0);
/// picture.show();
/// ```
///
/// You can also add a picture that you make pixel by pixel, or a text on a background. Everything gets its own place in the
/// window, with its name below it.
public final class SimplePicture {

    /// Tells the color of every pixel of a picture.
    @FunctionalInterface
    public interface Pixels {

        /// The color of one pixel.
        ///
        /// @param x how far to the right, from 0
        /// @param y how far down, from 0
        Rgb at(int x, int y);
    }

    /// Something in the window: it draws itself in the space that it gets.
    private interface Item {

        /// How large it wants to be, if there is this much space.
        default Dimension size(int width, int height) {
            return new Dimension(width, height);
        }

        void draw(Graphics2D graphics, int x, int y, int width, int height);
    }

    private record Named(String name, Item item) {
    }

    /// A picture of pixels, which keeps its shape.
    private record Image(BufferedImage image) implements Item {

        @Override
        public Dimension size(int width, int height) {
            double scale = Math.min(width / (double) image.getWidth(), height / (double) image.getHeight());
            // Whole pixels stay sharp, so 1 pixel becomes 1, 2 or 3 pixels, and never a part of one
            scale = scale >= 1 ? Math.floor(scale) : scale;
            return new Dimension((int) Math.round(image.getWidth() * scale), (int) Math.round(image.getHeight() * scale));
        }

        @Override
        public void draw(Graphics2D graphics, int x, int y, int width, int height) {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, width >= image.getWidth()
                    ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(image, x, y, width, height, null);
        }
    }

    private static final int MARGIN = 16;
    private static final int TITLE = 48;
    private static final int NAME = 26;

    private final String title;
    private final List<Named> items = new ArrayList<>();
    /// After [#show()], nothing changes anymore: the window may be reading it on the Swing thread.
    private boolean shown;

    /// A new, empty picture. Nothing is shown until you call [#show()].
    ///
    /// @param title the title of the window
    public SimplePicture(String title) {
        this.title = title;
    }

    /// Adds a color.
    public void addColor(String name, Rgb color) {
        Color paint = paint(color);
        add(name, (graphics, x, y, width, height) -> {
            graphics.setColor(paint);
            graphics.fillRect(x, y, width, height);
        });
    }

    /// Adds a color, with three numbers from 0 to 255.
    ///
    /// @throws IllegalArgumentException if one of them isn't between 0 and 255
    public void addColor(String name, int red, int green, int blue) {
        addColor(name, new Rgb(red, green, blue));
    }

    /// Adds a text on a background, as on a sign.
    ///
    /// @param text       what is on the sign
    /// @param letters    the color of the letters
    /// @param background the color behind them
    public void addText(String text, Rgb letters, Rgb background) {
        Color back = paint(background);
        Color front = paint(letters);
        add(text, (graphics, x, y, width, height) -> {
            graphics.setColor(back);
            graphics.fillRect(x, y, width, height);
            graphics.setColor(front);
            Font font = new Font(Font.SANS_SERIF, Font.BOLD, 100);
            double wide = graphics.getFontMetrics(font).stringWidth(text);
            float size = (float) Math.min(height * 0.3, 100 * width * 0.8 / Math.max(1, wide));
            graphics.setFont(font.deriveFont(size));
            FontMetrics metrics = graphics.getFontMetrics();
            graphics.drawString(text, x + (width - metrics.stringWidth(text)) / 2,
                    y + (height - metrics.getHeight()) / 2 + metrics.getAscent());
        });
    }

    /// Adds a picture that you make pixel by pixel. It asks for the color of every pixel once, right away.
    ///
    /// ```
    /// picture.addPixels("From black to red", 256, 100, (x, y) -> new Rgb(x, 0, 0));
    /// ```
    ///
    /// @param width  how many pixels from left to right
    /// @param height how many pixels from top to bottom
    /// @param pixels the color of each pixel
    public void addPixels(String name, int width, int height, Pixels pixels) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, paint(pixels.at(x, y)).getRGB());
            }
        }
        add(name, new Image(image));
    }

    private void add(String name, Item item) {
        if (shown) {
            throw new IllegalStateException("This picture is shown already, so it can't change anymore. "
                    + "Add everything before show().");
        }
        items.add(new Named(name, item));
    }

    private static Color paint(Rgb color) {
        return new Color(color.red(), color.green(), color.blue());
    }

    /// Opens a window with everything that you added. When all windows are closed and your main method is done, the program
    /// stops.
    ///
    /// Add everything before this. After it, a change is an [IllegalStateException].
    public void show() {
        shown = true;
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame(title);
            window.add(new JPanel() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    draw((Graphics2D) graphics, getWidth(), getHeight());
                }
            });
            window.setSize(1000, 700);
            window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    /// The same as the window shows, as an image. For example, to save it as a file with `ImageIO.write`.
    ///
    /// @param width  how many pixels from left to right
    /// @param height how many pixels from top to bottom
    public BufferedImage createImage(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        draw(graphics, width, height);
        graphics.dispose();
        return image;
    }

    private void draw(Graphics2D graphics, int width, int height) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        graphics.setColor(Color.BLACK);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        center(graphics, title, 0, 30, width);
        int columns = columns(width, height);
        Dimension space = space(columns, width, height);
        if (items.isEmpty() || space.width <= 0 || space.height <= 0) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            Named named = items.get(i);
            Dimension size = named.item().size(space.width, space.height);
            int left = MARGIN + i % columns * (space.width + MARGIN);
            int x = left + (space.width - size.width) / 2;
            int y = TITLE + i / columns * (space.height + NAME + MARGIN / 2) + (space.height - size.height) / 2;
            // A thin line around it, so you also see where something white ends
            graphics.setColor(Color.LIGHT_GRAY);
            graphics.fillRect(x - 1, y - 1, size.width + 2, size.height + 2);
            named.item().draw(graphics, x, y, size.width, size.height);
            graphics.setColor(Color.BLACK);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            center(graphics, named.name(), left, y + size.height + 18, space.width);
        }
    }

    private static void center(Graphics2D graphics, String text, int x, int y, int width) {
        graphics.drawString(text, x + (width - graphics.getFontMetrics().stringWidth(text)) / 2, y);
    }

    /// The space for one item, without its name.
    private Dimension space(int columns, int width, int height) {
        int rows = (items.size() + columns - 1) / columns;
        return new Dimension((width - MARGIN) / columns - MARGIN, (height - TITLE) / Math.max(1, rows) - NAME - MARGIN / 2);
    }

    /// As many columns as you need to make everything as large as possible. A color or a sign may have any shape, but a bit
    /// wider than high looks best.
    private int columns(int width, int height) {
        int best = 1;
        double largest = 0;
        for (int columns = 1; columns <= items.size(); columns++) {
            Dimension space = space(columns, width, height);
            double smallest = Double.MAX_VALUE;
            for (Named named : items) {
                Dimension size = named.item().size(space.width, space.height);
                double side = named.item() instanceof Image
                        ? Math.sqrt((double) size.width * size.height) : Math.min(size.width / 1.4, size.height);
                smallest = Math.min(smallest, side);
            }
            if (smallest > largest) {
                largest = smallest;
                best = columns;
            }
        }
        return best;
    }
}
