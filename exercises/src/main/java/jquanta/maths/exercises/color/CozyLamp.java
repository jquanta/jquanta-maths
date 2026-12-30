package jquanta.maths.exercises.color;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.color.LinearRgb;
import jquanta.maths.color.Oklab;
import jquanta.maths.color.Rgb;
import jquanta.maths.color.SimplePicture;

/**
 * Solution: why does a room look cozy in the light of an old bulb, and harsh in the light of an office lamp?
 *
 * The assignment is in exercises/docs/color/5_a_cozy_lamp.
 */
public class CozyLamp {

    /** The temperature of something that glows. */
    record Kelvin(double value) {

        Kelvin {
            if (!(value > 0)) {
                throw new IllegalArgumentException("Nothing is colder than 0 K, so not " + value);
            }
        }

        static Kelvin ofCelsius(double celsius) {
            return new Kelvin(celsius + 273.15);
        }

        double mireds() {
            return 1_000_000 / value;
        }
    }

    /** How much light there is of every color of the rainbow. A color is a wavelength, in nanometers. */
    interface Light {

        double at(double nanometers);

        default Light plus(Light other) {
            return nanometers -> at(nanometers) + other.at(nanometers);
        }

        default Light times(double factor) {
            return nanometers -> factor * at(nanometers);
        }

        /** What comes back from a thing in this light. The thing gives back a part of every color. */
        default Light on(Light thing) {
            return nanometers -> at(nanometers) * thing.at(nanometers);
        }
    }

    /** The three numbers that your eyes make of a light. Y is how bright it is. */
    record Xyz(double x, double y, double z) {

        LinearRgb toLinear(double white) {
            return LinearRgb.closest((3.2404542 * x - 1.5371385 * y - 0.4985314 * z) / white,
                    (-0.9692660 * x + 1.8760108 * y + 0.0415560 * z) / white,
                    (0.0556434 * x - 0.2040259 * y + 1.0572252 * z) / white);
        }

        /** The brightest of the three lamps of the screen, if this must be shown as bright as possible. */
        double brightest() {
            return Math.max(3.2404542 * x - 1.5371385 * y - 0.4985314 * z,
                    Math.max(-0.9692660 * x + 1.8760108 * y + 0.0415560 * z, 0.0556434 * x - 0.2040259 * y + 1.0572252 * z));
        }
    }

    /** How strongly your eyes react to each color. These formulas come with the exercise. */
    static final class Eye {

        static double x(double nanometers) {
            return bump(nanometers, 0.362, 442.0, 0.0624, 0.0374) + bump(nanometers, 1.056, 599.8, 0.0264, 0.0323)
                    + bump(nanometers, -0.065, 501.1, 0.0490, 0.0382);
        }

        static double y(double nanometers) {
            return bump(nanometers, 0.821, 568.8, 0.0213, 0.0247) + bump(nanometers, 0.286, 530.9, 0.0613, 0.0322);
        }

        static double z(double nanometers) {
            return bump(nanometers, 1.217, 437.0, 0.0845, 0.0278) + bump(nanometers, 0.681, 459.0, 0.0385, 0.0725);
        }

        private static double bump(double nanometers, double height, double top, double left, double right) {
            double t = (nanometers - top) * (nanometers < top ? left : right);
            return height * Math.exp(-0.5 * t * t);
        }
    }

    static final Kelvin CANDLE = new Kelvin(1850);
    static final Kelvin BULB = new Kelvin(2700);
    static final Kelvin OFFICE = new Kelvin(4000);
    static final Kelvin DAYLIGHT = new Kelvin(6500);

    static final Kelvin TUNGSTEN_MELTS = new Kelvin(3695);

    /** Two stars in the winter sky. Astronomers don't agree on the exact numbers. */
    static final Kelvin BETELGEUSE = new Kelvin(3600);
    static final Kelvin SIRIUS = new Kelvin(9900);

    /** Planck's constant times the speed of light, divided by Boltzmann's constant, in nanometers times kelvin. */
    static final double HC_K = 1.438777e7;

    /** A white shirt gives back every color. A tomato gives back almost only red. We invented the numbers. */
    static final Light SHIRT = _ -> 0.9;
    static final Light TOMATO = nanometers -> 0.05 + 0.6 / (1 + Math.exp((610 - nanometers) / 8));

    /** Three small kinds of light that an LED lamp could be made of. We invented them, too. */
    static final Light BLUE_LED = peak(450, 10);
    static final Light GREEN_LED = peak(545, 20);
    static final Light RED_LED = peak(605, 12);

    public static void main(String[] args) {
        for (Kelvin lamp : new Kelvin[] {CANDLE, BULB, OFFICE, DAYLIGHT}) {
            System.out.printf("%.0f K: blue is %.2f times red, the top is at %.0f nm, %.0f%% is visible, and it looks like %s%n",
                    lamp.value(), glow(lamp).at(450) / glow(lamp).at(650), top(lamp), 100 * visiblePart(lamp), color(glow(lamp)));
        }

        System.out.printf("From 2700 to 3000 K: %.4f. From 6500 to 6800 K: %.4f%n", step(2700, 3000), step(6500, 6800));
        System.out.printf("That is %.0f and %.0f mireds%n", BULB.mireds() - new Kelvin(3000).mireds(),
                DAYLIGHT.mireds() - new Kelvin(6800).mireds());

        Light bulb = glow(BULB);
        Light led = sameColor(bulb);
        System.out.printf("The shirt: %s and %s, a difference of %.3f%n", show(bulb, SHIRT), show(led, SHIRT), difference(bulb, led, SHIRT));
        System.out.printf("The tomato: %s and %s, a difference of %.3f%n", show(bulb, TOMATO), show(led, TOMATO), difference(bulb, led, TOMATO));

        System.out.printf("Light for your body clock, compared to daylight: %.2f for the bulb, %.2f for 4000 K%n",
                forBodyClock(bulb) / forBodyClock(glow(DAYLIGHT)), forBodyClock(glow(OFFICE)) / forBodyClock(glow(DAYLIGHT)));

        System.out.printf("The LED lamp has %.2f times as much of that light as the bulb%n", forBodyClock(led) / forBodyClock(bulb));

        Light better = withDeepRed(bulb);
        System.out.printf("With a fourth peak, the tomato has a difference of %.3f%n", difference(bulb, better, TOMATO));
        System.out.printf("But for the same energy, you get %.0f%% of the brightness%n",
                100 * brightnessForEnergy(better) / brightnessForEnergy(led));
        System.out.printf("Just before tungsten melts, you can see %.0f%%%n", 100 * visiblePart(TUNGSTEN_MELTS));
        System.out.println("Betelgeuse is " + color(glow(BETELGEUSE)) + " and Sirius is " + color(glow(SIRIUS)));

        drawSpectrum().show();
        drawLamps().show();
        drawTwoLamps().show();
        drawThings().show();
    }

    /** Planck's law: the light of something that glows. Only compare it: the numbers have no unit. */
    static Light glow(Kelvin temperature) {
        return nanometers -> 1e15 / Math.pow(nanometers, 5) / Math.expm1(HC_K / (nanometers * temperature.value()));
    }

    /** A smooth hill around one color. */
    static Light peak(double top, double width) {
        return nanometers -> Math.exp(-0.5 * Math.pow((nanometers - top) / width, 2));
    }

    /** The color with the most light, in nanometers. */
    static double top(Kelvin temperature) {
        Light light = glow(temperature);
        double top = 100;
        for (double nanometers = 100; nanometers < 5000; nanometers++) {
            if (light.at(nanometers) > light.at(top)) {
                top = nanometers;
            }
        }
        return top;
    }

    /** All the light between two wavelengths, in steps of 1 nanometer. */
    static double sum(Light light, int from, int to) {
        double sum = 0;
        for (int nanometers = from; nanometers < to; nanometers++) {
            sum += light.at(nanometers + 0.5);
        }
        return sum;
    }

    /** The part of the energy that you can see. The rest is mostly heat. */
    static double visiblePart(Kelvin temperature) {
        return sum(glow(temperature), 380, 780) / sum(glow(temperature), 100, 100_000);
    }

    static Xyz see(Light light) {
        return new Xyz(sum(light.on(Eye::x), 380, 780), sum(light.on(Eye::y), 380, 780), sum(light.on(Eye::z), 380, 780));
    }

    /** The color of a light on the screen, as bright as possible. */
    static Rgb color(Light light) {
        Xyz seen = see(light);
        return seen.toLinear(seen.brightest()).toRgb();
    }

    /** How different two temperatures look. */
    static double step(double from, double to) {
        return fine(new Kelvin(from)).distanceTo(fine(new Kelvin(to)));
    }

    private static Oklab fine(Kelvin temperature) {
        Xyz seen = see(glow(temperature));
        return Oklab.of(seen.toLinear(seen.brightest()));
    }

    /** Mixes the three LEDs, so the mix looks exactly the same as this light. Three equations with three unknowns. */
    static Light sameColor(Light light) {
        Xyz wanted = see(light);
        Xyz blue = see(BLUE_LED);
        Xyz green = see(GREEN_LED);
        Xyz red = see(RED_LED);
        double all = determinant(blue, green, red);
        return BLUE_LED.times(determinant(wanted, green, red) / all)
                .plus(GREEN_LED.times(determinant(blue, wanted, red) / all))
                .plus(RED_LED.times(determinant(blue, green, wanted) / all));
    }

    /** A fourth peak at 650 nm, as strong as the red one was. The other three change, so the lamp still looks the same. */
    static Light withDeepRed(Light light) {
        Light deepRed = peak(650, 12).times(sameColor(light).at(605));
        return sameColor(light.plus(deepRed.times(-1))).plus(deepRed);
    }

    /** How bright a lamp looks, for the energy of its light. Only compare it. */
    static double brightnessForEnergy(Light light) {
        return see(light).y() / sum(light, 380, 780);
    }

    private static double determinant(Xyz a, Xyz b, Xyz c) {
        return a.x() * (b.y() * c.z() - c.y() * b.z()) - b.x() * (a.y() * c.z() - c.y() * a.z()) + c.x() * (a.y() * b.z() - b.y() * a.z());
    }

    /** The color of a thing in the light of a lamp. A thing that gives back everything is as bright as the screen can be. */
    static Rgb show(Light lamp, Light thing) {
        return see(lamp.on(thing)).toLinear(see(lamp).brightest()).toRgb();
    }

    /** How different the thing looks in the two lamps. */
    static double difference(Light one, Light other, Light thing) {
        return Oklab.of(show(one, thing)).distanceTo(Oklab.of(show(other, thing)));
    }

    /** The light that sets your body clock is around 480 nm. This compares lamps that look equally bright. */
    static double forBodyClock(Light light) {
        return sum(light.on(peak(480, 35)), 380, 780) / see(light).y();
    }

    static SimpleChart drawSpectrum() {
        SimpleChart chart = new SimpleChart("How much light of every color?");
        chart.setXAxis("Wavelength (nm): 450 is blue, 550 is green, 650 is red");
        chart.setYAxis("Light, compared to 560 nm");
        for (Kelvin lamp : new Kelvin[] {BULB, OFFICE, DAYLIGHT}) {
            for (int nanometers = 380; nanometers <= 780; nanometers += 5) {
                chart.addPoint((int) lamp.value() + " K", nanometers, glow(lamp).at(nanometers) / glow(lamp).at(560));
            }
        }
        return chart;
    }

    static SimplePicture drawLamps() {
        SimplePicture picture = new SimplePicture("The color of a lamp");
        for (int kelvin : new int[] {1850, 2700, 3000, 4000, 5000, 6500, 8000, 10_000}) {
            picture.addColor(kelvin + " K", color(glow(new Kelvin(kelvin))));
        }
        return picture;
    }

    static SimpleChart drawTwoLamps() {
        SimpleChart chart = new SimpleChart("Two lamps that look exactly the same");
        chart.setXAxis("Wavelength (nm)");
        chart.setYAxis("Light");
        Light bulb = glow(BULB);
        Light led = sameColor(bulb);
        for (int nanometers = 380; nanometers <= 780; nanometers += 2) {
            chart.addPoint("Old bulb", nanometers, bulb.at(nanometers) / bulb.at(560));
            chart.addPoint("LED lamp", nanometers, led.at(nanometers) / bulb.at(560));
        }
        return chart;
    }

    static SimplePicture drawThings() {
        SimplePicture picture = new SimplePicture("A shirt and a tomato, in the light of two lamps");
        Light bulb = glow(BULB);
        Light led = sameColor(bulb);
        picture.addColor("White shirt, old bulb", show(bulb, SHIRT));
        picture.addColor("White shirt, LED lamp", show(led, SHIRT));
        picture.addColor("Tomato, old bulb", show(bulb, TOMATO));
        picture.addColor("Tomato, LED lamp", show(led, TOMATO));
        return picture;
    }
}
