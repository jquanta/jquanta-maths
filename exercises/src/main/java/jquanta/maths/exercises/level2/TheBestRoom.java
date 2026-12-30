package jquanta.maths.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.voting.AdjustedWinner;
import jquanta.maths.voting.RentDivision;

import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;

/**
 * Solution: three friends rent a house. Who gets the best room, and for how much?
 *
 * The assignment is in exercises/docs/level-2/9_the_best_room.
 */
public class TheBestRoom {

    enum Room {
        BALCONY, GARDEN, ATTIC
    }

    /** What each room is worth to somebody, in euros a month. Together, that's the whole rent. */
    record Wishes(String name, Map<Room, Integer> worth) {

        Wishes {
            worth = Map.copyOf(worth);
            int all = worth.values().stream().mapToInt(Integer::intValue).sum();
            if (worth.size() != Room.values().length || all != RENT) {
                throw new IllegalArgumentException(name + " must divide " + RENT + " euros over all rooms, not " + all);
            }
        }

        /** How happy somebody is with a room: what it is worth, minus the price. */
        int gain(Room room, Prices prices) {
            return worth.get(room) - prices.of(room);
        }
    }

    record Prices(int balcony, int garden, int attic) {

        Prices {
            if (balcony + garden + attic != RENT) {
                throw new IllegalArgumentException("Together, the prices must be " + RENT);
            }
        }

        int of(Room room) {
            return switch (room) {
                case BALCONY -> balcony;
                case GARDEN -> garden;
                case ATTIC -> attic;
            };
        }
    }

    static final int RENT = 1200;

    static final Wishes ANN = new Wishes("Ann", Map.of(Room.BALCONY, 600, Room.GARDEN, 350, Room.ATTIC, 250));
    static final Wishes BOB = new Wishes("Bob", Map.of(Room.BALCONY, 550, Room.GARDEN, 400, Room.ATTIC, 250));
    static final Wishes CAS = new Wishes("Cas", Map.of(Room.BALCONY, 500, Room.GARDEN, 350, Room.ATTIC, 350));
    static final List<Wishes> FRIENDS = List.of(ANN, BOB, CAS);

    public static void main(String[] args) {
        Prices equal = new Prices(400, 400, 400);
        for (Wishes friend : FRIENDS) {
            System.out.println(friend.name() + " with equal prices likes best: " + favorite(friend, equal));
        }
        for (List<Room> way : allWays()) {
            System.out.println(way + " is worth " + total(FRIENDS, way));
        }
        List<Room> best = bestWay(FRIENDS);
        System.out.println("The best way: " + best + ", nobody is jealous with equal prices: "
                + nobodyJealous(FRIENDS, best, equal));

        List<Prices> fair = fairPrices(FRIENDS, best, 10);
        System.out.println(fair.size() + " fair lists of prices");
        for (Room room : Room.values()) {
            System.out.println("  " + room + " from " + fair.stream().mapToInt(prices -> prices.of(room)).min().orElseThrow()
                    + " to " + fair.stream().mapToInt(prices -> prices.of(room)).max().orElseThrow());
        }
        System.out.println("In all other ways, the number of fair lists is " + allWays().stream().filter(way -> !way.equals(best))
                .mapToInt(way -> fairPrices(FRIENDS, way, 10).size()).sum());

        System.out.println("The library: " + library(FRIENDS));
        System.out.println("Ann doesn't tell the truth: " + library(List.of(annLies(560, 370, 270), BOB, CAS)));
        System.out.println("Ann goes too far: " + library(List.of(annLies(500, 400, 300), BOB, CAS)));
        System.out.println("The inheritance: " + inheritance());
        drawPrices().show();
    }

    /** Step 1: the room that is the best for this price. */
    static Room favorite(Wishes friend, Prices prices) {
        Room best = Room.BALCONY;
        for (Room room : Room.values()) {
            if (friend.gain(room, prices) > friend.gain(best, prices)) {
                best = room;
            }
        }
        return best;
    }

    /** Step 2: every way to give three rooms to three people. The first room is for Ann, and so on. */
    static List<List<Room>> allWays() {
        List<List<Room>> ways = new ArrayList<>();
        for (Room first : Room.values()) {
            for (Room second : Room.values()) {
                for (Room third : Room.values()) {
                    if (first != second && second != third && first != third) {
                        ways.add(List.of(first, second, third));
                    }
                }
            }
        }
        return ways;
    }

    static int total(List<Wishes> friends, List<Room> way) {
        int total = 0;
        for (int i = 0; i < friends.size(); i++) {
            total += friends.get(i).worth().get(way.get(i));
        }
        return total;
    }

    static List<Room> bestWay(List<Wishes> friends) {
        List<Room> best = allWays().getFirst();
        for (List<Room> way : allWays()) {
            if (total(friends, way) > total(friends, best)) {
                best = way;
            }
        }
        return best;
    }

    /** Step 3: would nobody rather have another room, for the price of that room? */
    static boolean nobodyJealous(List<Wishes> friends, List<Room> way, Prices prices) {
        for (int i = 0; i < friends.size(); i++) {
            Wishes friend = friends.get(i);
            for (Room other : Room.values()) {
                if (friend.gain(other, prices) > friend.gain(way.get(i), prices)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Step 4: tries all prices, in steps of so many euros. */
    static List<Prices> fairPrices(List<Wishes> friends, List<Room> way, int step) {
        List<Prices> fair = new ArrayList<>();
        for (int balcony = 0; balcony <= RENT; balcony += step) {
            for (int garden = 0; balcony + garden <= RENT; garden += step) {
                Prices prices = new Prices(balcony, garden, RENT - balcony - garden);
                if (nobodyJealous(friends, way, prices)) {
                    fair.add(prices);
                }
            }
        }
        return fair;
    }

    /** Step 5: one answer, in the middle. */
    static RentDivision<String, Room> library(List<Wishes> friends) {
        return RentDivision.of(Map.of(friends.get(0).name(), friends.get(0).worth(), friends.get(1).name(),
                friends.get(1).worth(), friends.get(2).name(), friends.get(2).worth()), RENT);
    }

    /** Step 6: Ann says something else than what she really thinks. */
    static Wishes annLies(int balcony, int garden, int attic) {
        return new Wishes("Ann", Map.of(Room.BALCONY, balcony, Room.GARDEN, garden, Room.ATTIC, attic));
    }

    /** Step 7: both have 100 points for the things of their grandmother. */
    static AdjustedWinner<String> inheritance() {
        return AdjustedWinner.of(Map.of("piano", 50, "painting", 20, "boat", 20, "clock", 10),
                Map.of("piano", 30, "painting", 10, "boat", 40, "clock", 20));
    }

    static SimpleChart drawPrices() {
        SimpleChart chart = new SimpleChart("With these prices, nobody is jealous");
        chart.setXAxis("Price of the balcony room (euros)");
        chart.setYAxis("Price of the garden room (euros)");
        List<Prices> fair = fairPrices(FRIENDS, bestWay(FRIENDS), 10);
        for (int balcony = 0; balcony <= RENT; balcony += 10) {
            int price = balcony;
            IntSummaryStatistics garden = fair.stream().filter(prices -> prices.balcony() == price)
                    .mapToInt(Prices::garden).summaryStatistics();
            if (garden.getCount() > 0) {
                chart.addPoint("Highest fair price", balcony, garden.getMax());
                chart.addPoint("Lowest fair price", balcony, garden.getMin());
            }
        }
        RentDivision<String, Room> middle = library(FRIENDS);
        chart.addPoint("The library", middle.pays("Ann").value(), middle.pays("Bob").value());
        return chart;
    }
}
