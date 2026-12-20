package huygens.exercises;

import java.util.Random;

/**
 * Solution: three doors and one car. Do you stay with your first choice, or do you switch?
 *
 * The assignment is in docs/three_doors.
 */
public class ThreeDoors {

    enum Door { LEFT, MIDDLE, RIGHT }

    enum Strategy { STAY, SWITCH }

    /** A chance between 0 (never) and 1 (always). Nothing else is possible. */
    record Probability(double value) {

        Probability {
            if (!(value >= 0 && value <= 1)) {
                throw new IllegalArgumentException("Not between 0 and 1: " + value);
            }
        }

        static Probability of(int wins, int games) {
            return new Probability((double) wins / games);
        }

        /** The chance that it does not happen. */
        Probability not() {
            return new Probability(1 - value);
        }

        @Override
        public String toString() {
            return String.format("%.1f%%", 100 * value);
        }
    }

    public static void main(String[] args) {
        Random random = new Random();

        for (int games = 10; games <= 100_000; games *= 10) {
            System.out.println(games + " games: stay " + play(Strategy.STAY, games, random)
                    + ", switch " + play(Strategy.SWITCH, games, random));
        }

        System.out.println("All nine cases: stay " + exact(Strategy.STAY) + ", switch " + exact(Strategy.SWITCH));
        System.out.println("The opposite of staying: " + exact(Strategy.STAY).not());

        System.out.println("A host who forgot: stay " + playWithForgetfulHost(Strategy.STAY, 100_000, random)
                + ", switch " + playWithForgetfulHost(Strategy.SWITCH, 100_000, random));
    }

    static Door randomDoor(Random random) {
        return Door.values()[random.nextInt(3)];
    }

    /** The host knows where the car is. He never opens your door, and never the door with the car. */
    static Door hostOpens(Door car, Door choice, Random random) {
        Door door = randomDoor(random);
        while (door == choice || door == car) {
            door = randomDoor(random);
        }
        return door;
    }

    /** The only door that is neither of these two. */
    static Door otherDoor(Door choice, Door opened) {
        for (Door door : Door.values()) {
            if (door != choice && door != opened) {
                return door;
            }
        }
        throw new IllegalStateException("There is always another door");
    }

    static boolean wins(Strategy strategy, Door car, Door choice, Door opened) {
        Door last = strategy == Strategy.STAY ? choice : otherDoor(choice, opened);
        return last == car;
    }

    static Probability play(Strategy strategy, int games, Random random) {
        int wins = 0;
        for (int i = 0; i < games; i++) {
            Door car = randomDoor(random);
            Door choice = randomDoor(random);
            Door opened = hostOpens(car, choice, random);
            if (wins(strategy, car, choice, opened)) {
                wins++;
            }
        }
        return Probability.of(wins, games);
    }

    /** Every place of the car with every choice: nine cases, which are all equally likely. */
    static Probability exact(Strategy strategy) {
        int wins = 0;
        int cases = 0;
        for (Door car : Door.values()) {
            for (Door choice : Door.values()) {
                // If the host can choose between two doors, it doesn't matter which one he takes
                Door opened = hostOpens(car, choice, new Random());
                if (wins(strategy, car, choice, opened)) {
                    wins++;
                }
                cases++;
            }
        }
        return Probability.of(wins, cases);
    }

    /** This host opens one of the other two doors without knowing. If the car is there, the game doesn't count. */
    static Probability playWithForgetfulHost(Strategy strategy, int games, Random random) {
        int wins = 0;
        int gamesThatCount = 0;
        for (int i = 0; i < games; i++) {
            Door car = randomDoor(random);
            Door choice = randomDoor(random);
            Door opened = randomDoor(random);
            while (opened == choice) {
                opened = randomDoor(random);
            }
            if (opened != car) {
                gamesThatCount++;
                if (wins(strategy, car, choice, opened)) {
                    wins++;
                }
            }
        }
        return Probability.of(wins, gamesThatCount);
    }
}
