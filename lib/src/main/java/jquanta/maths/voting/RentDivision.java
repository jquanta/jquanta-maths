package jquanta.maths.voting;

import jquanta.common.Fraction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Some people rent a house together, and the rooms are not equally good. Who gets which room, and for how much? Everybody
/// says what each room is worth to them. The answer is **envy-free**: for these prices, nobody would rather have the room of
/// somebody else.
///
/// Usually, more than one list of prices is envy-free. This one is in the middle: it is the average of the prices that are the
/// best for each of the rooms.
///
/// If somebody finds one room much more valuable than the whole rent, a price can be below 0. Then the others pay a person to
/// take the worst room, and that is still envy-free.
///
/// @param <P> the people
/// @param <R> the rooms
/// @param rooms the room of every person
/// @param prices the price of every room. Together, they are exactly the rent
public record RentDivision<P, R>(Map<P, R> rooms, Map<R, Fraction> prices) {

    private static final int MOST_PEOPLE = 12;

    /// Divides the rooms and the rent.
    ///
    /// @param values for every person, what each room is worth, in whole euros or another unit
    /// @param rent what they pay together, in the same unit
    /// @throws IllegalArgumentException if there are not as many rooms as people, somebody forgot a room, or there are more
    ///                                  than 12 people
    public static <P, R> RentDivision<P, R> of(Map<P, Map<R, Integer>> values, int rent) {
        List<P> people = List.copyOf(values.keySet());
        if (people.isEmpty() || people.size() > MOST_PEOPLE) {
            throw new IllegalArgumentException("This works for 1 to " + MOST_PEOPLE + " people, not " + people.size());
        }
        List<R> rooms = List.copyOf(values.get(people.getFirst()).keySet());
        int size = people.size();
        long[][] worth = new long[size][size];
        for (int person = 0; person < size; person++) {
            Map<R, Integer> own = values.get(people.get(person));
            if (rooms.size() != size || own.size() != size || !own.keySet().containsAll(rooms)) {
                throw new IllegalArgumentException("Everybody gives a value to the same rooms, one room for every person");
            }
            for (int room = 0; room < size; room++) {
                worth[person][room] = own.get(rooms.get(room));
            }
        }
        int[] roomOf = bestRooms(worth);
        Map<P, R> chosen = new LinkedHashMap<>();
        for (int person = 0; person < size; person++) {
            chosen.put(people.get(person), rooms.get(roomOf[person]));
        }
        Fraction[] price = prices(worth, roomOf, rent);
        Map<R, Fraction> prices = new LinkedHashMap<>();
        for (int room = 0; room < size; room++) {
            prices.put(rooms.get(room), price[room]);
        }
        return new RentDivision<>(Collections.unmodifiableMap(chosen), Collections.unmodifiableMap(prices));
    }

    /// What this person pays.
    ///
    /// @throws IllegalArgumentException if this person doesn't live here
    public Fraction pays(P person) {
        if (!rooms.containsKey(person)) {
            throw new IllegalArgumentException(person + " doesn't live here");
        }
        return prices.get(rooms.get(person));
    }

    /// Everybody in a room, so that all values together are as high as possible. Without this, no prices are envy-free.
    /// If there is more than one way, the prices are right for all of them.
    private static int[] bestRooms(long[][] worth) {
        int size = worth.length;
        // The best total for the first people, with this set of rooms. One bit for every room
        long[] best = new long[1 << size];
        int[] last = new int[1 << size];
        for (int taken = 1; taken < best.length; taken++) {
            int person = Integer.bitCount(taken) - 1;
            best[taken] = Long.MIN_VALUE;
            for (int room = 0; room < size; room++) {
                if ((taken & 1 << room) != 0 && best[taken ^ 1 << room] + worth[person][room] > best[taken]) {
                    best[taken] = best[taken ^ 1 << room] + worth[person][room];
                    last[taken] = room;
                }
            }
        }
        int[] roomOf = new int[size];
        int taken = best.length - 1;
        for (int person = size - 1; person >= 0; person--) {
            roomOf[person] = last[taken];
            taken ^= 1 << last[taken];
        }
        return roomOf;
    }

    /// Nobody may want to change. So a room costs at least the price of my room, plus how much better I find it.
    private static Fraction[] prices(long[][] worth, int[] roomOf, int rent) {
        int size = worth.length;
        // least[a][b]: how much room b costs at least, more than room a
        long[][] least = new long[size][size];
        for (int person = 0; person < size; person++) {
            for (int room = 0; room < size; room++) {
                least[roomOf[person]][room] = worth[person][room] - worth[person][roomOf[person]];
            }
        }
        // Also by way of other rooms (Floyd and Warshall)
        for (int via = 0; via < size; via++) {
            for (int from = 0; from < size; from++) {
                for (int to = 0; to < size; to++) {
                    least[from][to] = Math.max(least[from][to], least[from][via] + least[via][to]);
                }
            }
        }
        // Every row is a list of envy-free prices, and so is their average. Then everybody pays the same amount more or less
        long all = 0;
        List<Long> sums = new ArrayList<>();
        for (int room = 0; room < size; room++) {
            long sum = 0;
            for (int from = 0; from < size; from++) {
                sum += least[from][room];
            }
            sums.add(sum);
            all += sum;
        }
        Fraction[] prices = new Fraction[size];
        for (int room = 0; room < size; room++) {
            prices[room] = new Fraction(size * sums.get(room) + (long) size * rent - all, (long) size * size);
        }
        return prices;
    }
}
