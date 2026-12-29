package jquanta.maths.exercises.information;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Texts to count and to compress. You can use them in every exercise about information: Text.ENGLISH.read() gives you all of it.
 *
 * The first three are the same text in three languages: the Universal Declaration of Human Rights. The last one was not
 * written by anybody. It is a small piece of DNA of the bacterium that causes the plague.
 */
public enum Text {

    ENGLISH("declaration_english.txt"), DUTCH("declaration_dutch.txt"), DANISH("declaration_danish.txt"), PLAGUE("plague.txt");

    private final String file;

    Text(String file) {
        this.file = file;
    }

    /** The whole text, with its capitals, commas and new lines. */
    public String read() {
        try (InputStream in = Text.class.getResourceAsStream(file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r", "");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Only capitals, with one space between two words. DNA has no words, so there you get only the letters. */
    public String letters() {
        String space = this == PLAGUE ? "" : " ";
        return read().toUpperCase(Locale.ROOT).replaceAll("[^\\p{L}]+", space).strip();
    }
}
