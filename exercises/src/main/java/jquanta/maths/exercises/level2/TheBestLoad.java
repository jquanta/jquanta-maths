package jquanta.maths.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.optimization.LinearProgram;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Volume;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Solution: a van can carry 1000 kg, and there is room for 5.2 m³. What do you put in it?
 *
 * The assignment is in exercises/docs/level-2/10_the_best_load.
 */
public class TheBestLoad {

    record Crate(Mass mass, Volume volume, int meals) {
    }

    static final Crate POTATOES = new Crate(Mass.of(20, "kg"), Volume.of(0.04, "m3"), 40);
    static final Crate BREAD = new Crate(Mass.of(8, "kg"), Volume.of(0.08, "m3"), 30);

    static final Mass MOST_MASS = Mass.of(1000, "kg");
    static final Volume MOST_VOLUME = Volume.of(5.2, "m3");

    /** How many crates of each kind are in the van. */
    record Load(int potatoes, int bread) {

        Mass mass() {
            return POTATOES.mass().scaleBy(potatoes).add(BREAD.mass().scaleBy(bread));
        }

        Volume volume() {
            return POTATOES.volume().scaleBy(potatoes).add(BREAD.volume().scaleBy(bread));
        }

        int meals() {
            return potatoes * POTATOES.meals() + bread * BREAD.meals();
        }

        boolean fits(Mass mostMass, Volume mostVolume) {
            // A computer can't write 0.04 exactly, so allow a very small mistake
            return mass().si() <= mostMass.si() + 1e-9 && volume().si() <= mostVolume.si() + 1e-9;
        }
    }

    /** The parcels of step 6, in the order in which they come in. */
    static final List<Mass> PARCELS = kilograms(37, 50, 23, 29, 17, 20, 16, 47, 50, 57, 54);
    static final Mass BIKE = Mass.of(100, "kg");

    public static void main(String[] args) {
        System.out.println("Only potatoes: " + mostPotatoes(0));
        System.out.println("Only bread: " + mostBread());
        System.out.println("The best of all " + allLoads(MOST_MASS, MOST_VOLUME).size() + " loads: " + best(MOST_MASS, MOST_VOLUME)
                + ", " + best(MOST_MASS, MOST_VOLUME).meals() + " meals");
        System.out.println("The library: " + library(MOST_MASS, MOST_VOLUME));
        System.out.println("Only 40 crates of bread: " + program(MOST_MASS, MOST_VOLUME).noMoreThan(40, 1).solve());
        System.out.println("100 kg more: " + library(Mass.of(1100, "kg"), MOST_VOLUME));
        System.out.println("1 m³ more: " + library(MOST_MASS, Volume.of(6.2, "m3")));
        System.out.println("A roof box, 0.1 m³ more: " + library(MOST_MASS, Volume.of(5.3, "m3")) + ", in whole crates "
                + best(MOST_MASS, Volume.of(5.3, "m3")));
        System.out.println("The cheapest bars: " + bars());

        System.out.println("As they come in: " + firstFit(PARCELS, BIKE));
        System.out.println("The heaviest first: " + firstFit(heaviestFirst(PARCELS), BIKE));
        System.out.println("The best: " + fewestBikes(PARCELS, BIKE));
        drawLoads().show();
    }

    static List<Mass> kilograms(int... numbers) {
        List<Mass> masses = new ArrayList<>();
        for (int number : numbers) {
            masses.add(Mass.of(number, "kg"));
        }
        return masses;
    }

    /** Step 2: fills the van with potatoes, next to this much bread. */
    static Load mostPotatoes(int bread) {
        Load load = new Load(0, bread);
        while (new Load(load.potatoes() + 1, bread).fits(MOST_MASS, MOST_VOLUME)) {
            load = new Load(load.potatoes() + 1, bread);
        }
        return load;
    }

    static Load mostBread() {
        Load load = new Load(0, 0);
        while (new Load(0, load.bread() + 1).fits(MOST_MASS, MOST_VOLUME)) {
            load = new Load(0, load.bread() + 1);
        }
        return load;
    }

    /** Step 3: every load that fits. */
    static List<Load> allLoads(Mass mostMass, Volume mostVolume) {
        List<Load> loads = new ArrayList<>();
        for (int potatoes = 0; new Load(potatoes, 0).fits(mostMass, mostVolume); potatoes++) {
            for (int bread = 0; new Load(potatoes, bread).fits(mostMass, mostVolume); bread++) {
                loads.add(new Load(potatoes, bread));
            }
        }
        return loads;
    }

    static Load best(Mass mostMass, Volume mostVolume) {
        Load best = new Load(0, 0);
        for (Load load : allLoads(mostMass, mostVolume)) {
            if (load.meals() > best.meals()) {
                best = load;
            }
        }
        return best;
    }

    /** Step 5: the library goes from corner to corner. */
    static LinearProgram program(Mass mostMass, Volume mostVolume) {
        return LinearProgram.most(POTATOES.meals(), BREAD.meals())
                .atMost(mostMass, POTATOES.mass(), BREAD.mass())
                .atMost(mostVolume, POTATOES.volume(), BREAD.volume());
    }

    static LinearProgram.Best library(Mass mostMass, Volume mostVolume) {
        return program(mostMass, mostVolume).solve();
    }

    /** Extra challenge: the cheapest bars for a day of walking. One kind has much energy, the other one much protein. */
    static LinearProgram.Best bars() {
        return LinearProgram.least(50, 75)
                .atLeast(Energy.of(4200, "kJ"), Energy.of(1000, "kJ"), Energy.of(600, "kJ"))
                .atLeast(Mass.of(45, "g"), Mass.of(5, "g"), Mass.of(15, "g"))
                .solve();
    }

    /** Step 6: every parcel goes on the first bike that still has room for it. */
    static List<List<Mass>> firstFit(List<Mass> parcels, Mass most) {
        List<List<Mass>> bikes = new ArrayList<>();
        for (Mass parcel : parcels) {
            List<Mass> bike = null;
            for (List<Mass> other : bikes) {
                if (bike == null && total(other).add(parcel).le(most)) {
                    bike = other;
                }
            }
            if (bike == null) {
                bike = new ArrayList<>();
                bikes.add(bike);
            }
            bike.add(parcel);
        }
        return bikes;
    }

    static Mass total(List<Mass> parcels) {
        Mass total = Mass.of(0, "kg");
        for (Mass parcel : parcels) {
            total = total.add(parcel);
        }
        return total;
    }

    static List<Mass> heaviestFirst(List<Mass> parcels) {
        return parcels.stream().sorted(Comparator.<Mass>naturalOrder().reversed()).toList();
    }

    /** Step 7: tries everything, first with one bike, then with two, and so on. */
    static List<List<Mass>> fewestBikes(List<Mass> parcels, Mass most) {
        for (int number = 1; ; number++) {
            List<List<Mass>> bikes = new ArrayList<>();
            for (int i = 0; i < number; i++) {
                bikes.add(new ArrayList<>());
            }
            if (canLoad(heaviestFirst(parcels), 0, bikes, most)) {
                return bikes;
            }
        }
    }

    private static boolean canLoad(List<Mass> parcels, int next, List<List<Mass>> bikes, Mass most) {
        if (next == parcels.size()) {
            return true;
        }
        for (List<Mass> bike : bikes) {
            if (total(bike).add(parcels.get(next)).le(most)) {
                bike.add(parcels.get(next));
                if (canLoad(parcels, next + 1, bikes, most)) {
                    return true;
                }
                bike.removeLast();
            }
            if (bike.isEmpty()) {
                // All other empty bikes are the same
                return false;
            }
        }
        return false;
    }

    /** Step 4: the two limits, and two lines with the same number of meals. */
    static SimpleChart drawLoads() {
        SimpleChart chart = new SimpleChart("Which loads fit?");
        chart.setXAxis("Crates of potatoes");
        chart.setYAxis("Crates of bread");
        chart.addPoint("1000 kg", 24, 65);
        chart.addPoint("1000 kg", 50, 0);
        chart.addPoint("5.2 m³", 0, 65);
        chart.addPoint("5.2 m³", 60, 35);
        for (int meals : new int[]{1500, 2100, 2700}) {
            // From the left side to the bottom
            chart.addPoint(meals + " meals", Math.max(0, (meals - 70 * 30) / 40.0), Math.min(70, meals / 30.0));
            chart.addPoint(meals + " meals", Math.min(60, meals / 40.0), Math.max(0, (meals - 60 * 40) / 30.0));
        }
        chart.addPoint("The best load", 30, 50);
        return chart;
    }
}
