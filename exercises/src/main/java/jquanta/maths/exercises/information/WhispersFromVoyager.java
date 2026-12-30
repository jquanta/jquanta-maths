package jquanta.maths.exercises.information;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.information.Bits;
import jquanta.maths.information.ErrorCorrection;
import jquanta.maths.information.HammingCode;
import jquanta.maths.information.NoisyChannel;
import jquanta.maths.information.RepetitionCode;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Solution: how do you get a clear message from a radio that is only a whisper in the noise?
 *
 * The assignment is in exercises/docs/information/6_whispers_from_voyager.
 */
public class WhispersFromVoyager {

    /** The usual speed of Voyager 1: 160 bits per second. */
    static final Frequency BITS_PER_SECOND = new Frequency(160, Frequency.Unit.Hz);

    /** 800 by 800 dots, with 8 bits for each: from black to white in 256 steps. */
    static final int PICTURE = 800 * 800 * 8;

    /** On November 18, 2026. */
    static final Length FAR_AWAY = new Length(25.9e9, Length.Unit.km);
    static final Speed LIGHT = new Speed(299_792.458, Speed.Unit.km_s);

    static final Probability NOISE = new Probability(0.05);

    /** Enough to see mistakes that are rare. Every block that we use fits a whole number of times. */
    static final int MANY = 4 * 11 * 26 * 1000;

    public static void main(String[] args) {
        System.out.printf("A picture takes %.1f hours, and the way takes %.1f hours%n", timeToSend(PICTURE, 1).getInUnit(Duration.Unit.h),
                FAR_AWAY.divide(LIGHT).getInUnit(Duration.Unit.h));
        for (double noise : new double[] {0.01, NOISE.value(), 0.1}) {
            NoisyChannel channel = new NoisyChannel(new Probability(noise));
            System.out.printf("Noise %.0f%%. Limit: %.2f times the bits%n", 100 * noise, limit(channel));
            for (Map.Entry<String, ErrorCorrection> code : codes().entrySet()) {
                System.out.printf("  %-22s %.2f times the bits, %8.1f wrong in a million%n", code.getKey(), code.getValue().bandwidth(),
                        1e6 * wrong(code.getValue(), channel, new Random(1)));
            }
        }
        System.out.printf("Calculated, for 1%%: %.1f wrong in a million for 5 times, %.1f for Hamming(15,11) + 3 times%n",
                1e6 * wrongExactly(new RepetitionCode(5), 0.01), 1e6 * wrongExactly(codes().get("Hamming(15,11) + 3 times"), 0.01));
        for (Map.Entry<String, ErrorCorrection> code : nested().entrySet()) {
            System.out.printf("%s: %.2f times the bits, %.1f wrong in a million with 5%% noise%n",
                    code.getKey(), code.getValue().bandwidth(), 1e6 * wrongExactly(code.getValue(), 0.05));
        }
        for (double flip : new double[] {0, 0.1, 0.2, 0.3, 0.4, 0.45, 0.49, 0.5, 0.9}) {
            NoisyChannel channel = new NoisyChannel(new Probability(flip));
            System.out.printf("Noise %.0f%%: a capacity of %.4f, so %.1f bits for every bit%n",
                    100 * flip, channel.capacity().bits(), limit(channel));
        }
        draw(new Random(1)).show();
    }

    static Duration timeToSend(int bits, double bandwidth) {
        return new Duration(bits * bandwidth / BITS_PER_SECOND.si(), Duration.Unit.s);
    }

    /** First the outer code, and then the inner one. The receiver goes the other way around. */
    record Both(ErrorCorrection outer, ErrorCorrection inner) implements ErrorCorrection {

        Both {
            if (outer.sentBits() % inner.messageBits() != 0) {
                throw new IllegalArgumentException("A block of " + outer.sentBits() + " doesn't fit in " + inner);
            }
        }

        @Override
        public int messageBits() {
            return outer.messageBits();
        }

        @Override
        public int sentBits() {
            return outer.sentBits() / inner.messageBits() * inner.sentBits();
        }

        @Override
        public Bits encode(Bits message) {
            return inner.encode(outer.encode(message));
        }

        @Override
        public Bits decode(Bits received) {
            return outer.decode(inner.decode(received));
        }
    }

    static Map<String, ErrorCorrection> codes() {
        Map<String, ErrorCorrection> codes = new LinkedHashMap<>();
        for (int times : List.of(1, 3, 5, 7)) {
            codes.put(times + " times", new RepetitionCode(times));
        }
        for (int extra : List.of(3, 4, 5)) {
            HammingCode hamming = new HammingCode(extra);
            codes.put(hamming.toString(), hamming);
        }
        codes.put("Hamming(7,4) + 3 times", new Both(HammingCode.SEVEN_FOUR, new RepetitionCode(3)));
        codes.put("Hamming(15,11) + 3 times", new Both(new HammingCode(4), new RepetitionCode(3)));
        return codes;
    }

    /** A code inside a code inside a code. */
    static Map<String, ErrorCorrection> nested() {
        ErrorCorrection three = new RepetitionCode(3);
        Map<String, ErrorCorrection> codes = new LinkedHashMap<>();
        codes.put("3 times 3 times", new Both(three, three));
        codes.put("9 times", new RepetitionCode(9));
        codes.put("Hamming(7,4) + 3 times 3 times", new Both(HammingCode.SEVEN_FOUR, new Both(three, three)));
        codes.put("15 times", new RepetitionCode(15));
        return codes;
    }

    /** Which part of the message is still wrong after the repair? */
    static double wrong(ErrorCorrection code, NoisyChannel channel, Random random) {
        Bits message = Bits.generate(MANY, _ -> random.nextBoolean());
        Bits received = code.decode(channel.send(code.encode(message), random));
        return (double) message.differences(received) / MANY;
    }

    /**
     * The same, but calculated instead of measured. The mistakes don't depend on the message, so we send only zeros. Then try
     * every way in which one block can arrive. That works for blocks of up to about 20 bits.
     */
    static double wrongExactly(ErrorCorrection code, double flip) {
        if (code instanceof Both(ErrorCorrection outer, ErrorCorrection inner) && inner.messageBits() == 1) {
            return wrongExactly(outer, wrongExactly(inner, flip));
        }
        double sum = 0;
        for (int way = 0; way < 1 << code.sentBits(); way++) {
            int flips = way;
            Bits received = Bits.generate(code.sentBits(), i -> (flips >> i & 1) == 1);
            double chance = Math.pow(flip, received.ones()) * Math.pow(1 - flip, code.sentBits() - received.ones());
            sum += chance * code.decode(received).ones() / code.messageBits();
        }
        return sum;
    }

    /** How many bits you must send for every bit of the message, with the best code that can exist. */
    static double limit(NoisyChannel channel) {
        return 1 / channel.capacity().bits();
    }

    /** SimpleChart can't make every line ten times smaller, so we count the zeros: 3 is a thousand mistakes in a million. */
    static SimpleChart draw(Random random) {
        NoisyChannel channel = new NoisyChannel(NOISE);
        SimpleChart chart = new SimpleChart("What do you pay for fewer mistakes?");
        chart.setXAxis("Bits that you send for each bit of the message");
        chart.setYAxis("Mistakes in a million, as a power of ten");
        for (Map.Entry<String, ErrorCorrection> code : codes().entrySet()) {
            String line = switch (code.getValue()) {
                case RepetitionCode _ -> "Say it again";
                case HammingCode _ -> "Hamming";
                default -> "Both";
            };
            chart.addPoint(line, code.getValue().bandwidth(), Math.log10(1e6 * wrong(code.getValue(), channel, random)));
        }
        chart.addPoint("The limit of Shannon", limit(channel), 0);
        chart.addPoint("The limit of Shannon", limit(channel), 5);
        return chart;
    }
}
