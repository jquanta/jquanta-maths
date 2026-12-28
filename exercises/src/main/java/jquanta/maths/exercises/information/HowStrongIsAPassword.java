package jquanta.maths.exercises.information;

import jquanta.common.Probability;
import jquanta.maths.information.Information;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Solution: which password is stronger: a short one that nobody can remember, or a few normal words?
 *
 * The assignment is in exercises/docs/information/2_how_strong_is_a_password.
 */
public class HowStrongIsAPassword {

    /** A to Z, a to z, 0 to 9, and 32 others, such as ! and ?. */
    static final int CHARACTERS = 26 + 26 + 10 + 32;

    /** On the list of the EFF: one word for every throw with five dice. */
    static final int WORDS = 6 * 6 * 6 * 6 * 6;

    /** One graphics card for games, in 2022. The first one is for a website that stores passwords in a fast way. */
    static final Frequency FAST = new Frequency(164.1, Frequency.Unit.GHz);
    static final Frequency SLOW = new Frequency(184, Frequency.Unit.kHz);

    static final Information PIN = Information.ofChoices(10_000);

    /** A word with a capital, a year of this century or the last one, and one of ten signs. */
    static final Information SUMMER = Information.ofChoices(WORDS).plus(Information.ofChoices(100)).plus(Information.ofChoices(10));

    /** The chance that somebody chose 1234. */
    static final Probability MOST_POPULAR = new Probability(0.107);

    public static void main(String[] args) {
        System.out.println("Doublings from 1 to 10,000: " + doublings(10_000));
        for (Map.Entry<String, Information> password : passwords().entrySet()) {
            Information strength = password.getValue();
            System.out.printf("%-28s %10s  %-20s %s%n", password.getKey(), strength, readable(timeToTryAll(strength, FAST)),
                    readable(timeToTryAll(strength, SLOW)));
        }
        System.out.println("Summer2026! if it were random: " + random(11) + ", " + readable(timeToTryAll(random(11), FAST)));
        System.out.println("1234 as a PIN: " + Information.of(MOST_POPULAR) + " instead of " + PIN);
    }

    static Map<String, Information> passwords() {
        Map<String, Information> passwords = new LinkedHashMap<>();
        passwords.put("PIN", PIN);
        passwords.put("Summer2026!", SUMMER);
        passwords.put("8 small letters", Information.ofChoices(26).times(8));
        passwords.put("8 random characters", random(8));
        passwords.put("12 random characters", random(12));
        for (int words = 4; words <= 6; words++) {
            passwords.put(words + " random words", words(words));
        }
        return passwords;
    }

    static Information random(int characters) {
        return Information.ofChoices(CHARACTERS).times(characters);
    }

    static Information words(int words) {
        return Information.ofChoices(WORDS).times(words);
    }

    /** How often must you double 1, until you have at least this many? */
    static int doublings(double choices) {
        int times = 0;
        for (double reached = 1; reached < choices; reached *= 2) {
            times++;
        }
        return times;
    }

    /** The library has this one too: strength.timeToTryAll(tries). */
    static Duration timeToTryAll(Information strength, Frequency tries) {
        return new Duration(strength.choices() / tries.si(), Duration.Unit.s);
    }

    static String readable(Duration time) {
        double years = time.getInUnit(Duration.Unit.day) / 365.25;
        if (years >= 1) {
            return String.format(Locale.ENGLISH, "%,.0f years", years);
        }
        if (time.getInUnit(Duration.Unit.h) >= 1) {
            return String.format(Locale.ENGLISH, "%.1f hours", time.getInUnit(Duration.Unit.h));
        }
        return String.format(Locale.ENGLISH, "%.6f seconds", time.si());
    }
}
