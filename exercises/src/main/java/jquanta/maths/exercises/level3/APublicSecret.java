package jquanta.maths.exercises.level3;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/**
 * Solution: how can everybody send you a secret, if everybody may see your key?
 *
 * The assignment is in exercises/docs/level-3/2_a_public_secret.
 */
public class APublicSecret {

    /** You give this one to everybody. With it, they can lock a message, but not open it. */
    record PublicKey(BigInteger product, BigInteger power) {

        Secret lock(BigInteger message) {
            if (message.signum() < 0 || message.compareTo(product) >= 0) {
                throw new IllegalArgumentException("This doesn't fit");
            }
            return new Secret(message.modPow(power, product));
        }
    }

    /** You keep this one for yourself. Only this one can open the message. */
    record PrivateKey(BigInteger product, BigInteger power) {

        BigInteger open(Secret secret) {
            return secret.number().modPow(power, product);
        }

        /** Otherwise, you would give it away if you print it by accident. */
        @Override
        public String toString() {
            return "a private key";
        }
    }

    record Secret(BigInteger number) {
    }

    record Keys(PublicKey forEverybody, PrivateKey forYou) {

        /** Makes both keys out of two different prime numbers. */
        static Keys of(BigInteger p, BigInteger q, BigInteger power) {
            if (p.equals(q)) {
                throw new IllegalArgumentException("You need two different prime numbers");
            }
            BigInteger product = p.multiply(q);
            BigInteger round = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
            // Stops with an ArithmeticException if this power doesn't fit with these prime numbers
            BigInteger opposite = power.modInverse(round);
            return new Keys(new PublicKey(product, power), new PrivateKey(product, opposite));
        }

        static Keys random(int bits, SecureRandom random) {
            BigInteger power = BigInteger.valueOf(65537);
            while (true) {
                BigInteger p = BigInteger.probablePrime(bits / 2, random);
                BigInteger q = BigInteger.probablePrime(bits / 2, random);
                try {
                    return of(p, q, power);
                } catch (ArithmeticException | IllegalArgumentException e) {
                    // Very rare. Just try two others
                }
            }
        }
    }

    public static void main(String[] args) {
        Keys small = Keys.of(BigInteger.valueOf(5), BigInteger.valueOf(11), BigInteger.valueOf(3));
        Secret secret = small.forEverybody().lock(BigInteger.valueOf(8));
        System.out.println("8 becomes " + secret.number() + ", and then " + small.forYou().open(secret) + " again");
        System.out.println("The power to open: " + small.forYou().power() + ", and printed: " + small.forYou());
        System.out.println("17 to the power 27, modulo 55, with Math.pow: " + Math.pow(17, 27) % 55
                + ", but really " + powerModulo(17, 27, 55));
        System.out.println("Not hidden at all: " + notHidden(small.forEverybody()));

        SecureRandom random = new SecureRandom();
        Keys large = Keys.random(2048, random);
        System.out.println("The product has " + large.forEverybody().product().toString().length() + " digits");
        Secret text = large.forEverybody().lock(toNumber("Meet me at the windmill"));
        System.out.println(toText(large.forYou().open(text)));

        for (int bits = 40; bits <= 60; bits += 4) {
            PublicKey key = Keys.random(bits, random).forEverybody();
            long start = System.nanoTime();
            PrivateKey stolen = crack(key);
            System.out.println(key.product() + " (" + key.product().toString().length() + " digits) cracked in "
                    + (System.nanoTime() - start) / 1_000_000 + " ms: " + stolen.open(key.lock(BigInteger.valueOf(42))));
        }

        Secret answer = large.forEverybody().lock(toNumber("YES"));
        for (String guess : new String[] {"NO", "YES"}) {
            System.out.println("Is it " + guess + "? " + answer.equals(large.forEverybody().lock(toNumber(guess))));
        }
    }

    /** Multiplies step by step, and keeps only the rest each time. So the numbers stay small. */
    static long powerModulo(long number, int power, long modulo) {
        long result = 1;
        for (int i = 0; i < power; i++) {
            result = Math.multiplyExact(result, number) % modulo;
        }
        return result;
    }

    /** Extra challenge: the messages that don't change if you lock them. Only for small keys, because it tries them all. */
    static List<Integer> notHidden(PublicKey key) {
        List<Integer> same = new ArrayList<>();
        for (int message = 0; message < key.product().intValueExact(); message++) {
            BigInteger number = BigInteger.valueOf(message);
            if (key.lock(number).number().equals(number)) {
                same.add(message);
            }
        }
        return same;
    }

    static BigInteger toNumber(String text) {
        return new BigInteger(1, text.getBytes(StandardCharsets.UTF_8));
    }

    static String toText(BigInteger number) {
        byte[] bytes = number.toByteArray();
        // Java sometimes puts an extra 0 in front,
        // to show that the number isn't negative
        int start = bytes[0] == 0 ? 1 : 0;
        int length = bytes.length - start;
        return new String(bytes, start, length, StandardCharsets.UTF_8);
    }

    /** Finds the two prime numbers by trying them all. That works only if they are small. */
    static PrivateKey crack(PublicKey key) {
        long product = key.product().longValueExact();
        long p = 3;
        while (product % p != 0) {
            p += 2;
        }
        return Keys.of(BigInteger.valueOf(p), BigInteger.valueOf(product / p), key.power()).forYou();
    }
}
