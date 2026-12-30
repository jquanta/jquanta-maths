package jquanta.maths.exercises.level1;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.MonthDay;
import java.util.List;

/**
 * How many babies were born on one day of the year. You can use this in the exercise The same birthday.
 *
 * Births.UNITED_STATES has all 366 days of the year. The numbers are for the years 2000 to 2014 together.
 */
public record Births(MonthDay day, int babies) {

    /** Counted by the Social Security Administration. The file SOURCE.md, next to the data, tells more. */
    public static final List<Births> UNITED_STATES =
            fromResource("/data/united-states/social-security-administration/births_per_day.csv");

    public Births {
        if (babies < 0) {
            throw new IllegalArgumentException("Less than zero babies on " + day + ": " + babies);
        }
    }

    /** Reads a file with a month, a day and a number of babies on every line. A line with # is not a day. */
    static List<Births> fromResource(String file) {
        try (InputStream in = Births.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalArgumentException("There is no file " + file + " in src/main/resources");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .filter(line -> !line.isBlank() && !line.startsWith("#")).map(Births::parse).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Births parse(String line) {
        String[] parts = line.split(",\\s*");
        MonthDay day = MonthDay.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        return new Births(day, Integer.parseInt(parts[2]));
    }
}
