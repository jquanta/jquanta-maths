package jquanta.maths.exercises.level3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Solution: can you cross every bridge of Königsberg exactly once?
 *
 * The assignment is in exercises/docs/level-3/1_the_bridges.
 */
public class TheBridges {

    record Land(String name) {
    }

    /** The name is important: there can be two bridges between the same pieces of land. */
    record Bridge(String name, Land one, Land two) {

        boolean touches(Land land) {
            return one.equals(land) || two.equals(land);
        }

        Land otherSide(Land from) {
            if (!touches(from)) {
                throw new IllegalArgumentException(name + " doesn't start at " + from.name());
            }
            return from.equals(one) ? two : one;
        }
    }

    static final Land NORTH = new Land("north");
    static final Land SOUTH = new Land("south");
    static final Land ISLAND = new Land("island");
    static final Land EAST = new Land("east");

    static final Set<Bridge> KONIGSBERG = Set.of(
            new Bridge("a", ISLAND, NORTH), new Bridge("b", ISLAND, NORTH),
            new Bridge("c", ISLAND, SOUTH), new Bridge("d", ISLAND, SOUTH),
            new Bridge("e", ISLAND, EAST), new Bridge("f", NORTH, EAST), new Bridge("g", SOUTH, EAST));

    static final Set<Bridge> TODAY = Set.of(
            new Bridge("a", ISLAND, NORTH), new Bridge("c", ISLAND, SOUTH),
            new Bridge("e", ISLAND, EAST), new Bridge("f", NORTH, EAST), new Bridge("g", SOUTH, EAST));

    /** A square with a cross inside and a roof on top. */
    static final Set<Bridge> HOUSE = house();

    public static void main(String[] args) {
        for (Set<Bridge> city : List.of(KONIGSBERG, TODAY, HOUSE)) {
            System.out.println(city.size() + " bridges, longest walk " + longestWalk(city)
                    + ", complete walks " + completeWalks(city));
            for (Land land : lands(city)) {
                System.out.println("  " + land.name() + ": " + bridgesAt(land, city) + " bridges, "
                        + completeWalks(land, city) + " complete walks from here");
            }
            System.out.println("  Possible, says Euler: " + isPossible(city));
        }
        for (Land from : List.of(NORTH, SOUTH, ISLAND)) {
            Set<Bridge> more = new HashSet<>(KONIGSBERG);
            more.add(new Bridge("new", from, EAST));
            System.out.println("With a new bridge from " + from.name() + " to east: " + isPossible(more));
        }
        System.out.println("A walk today: " + findWalk(TODAY).stream().map(Bridge::name).toList());

        Set<Bridge> large = everyPair(101);
        long start = System.nanoTime();
        System.out.println("A city with " + large.size() + " bridges: " + findWalk(large).size()
                + " crossed in " + (System.nanoTime() - start) / 1_000_000 + " ms");
        System.out.println("The postman crosses " + postman(KONIGSBERG, true) + " bridges and is back home, or "
                + postman(KONIGSBERG, false) + " to end somewhere else");
    }

    static Set<Land> lands(Set<Bridge> bridges) {
        Set<Land> lands = new LinkedHashSet<>();
        for (Bridge bridge : bridges) {
            lands.add(bridge.one());
            lands.add(bridge.two());
        }
        return lands;
    }

    static Set<Bridge> without(Bridge bridge, Set<Bridge> bridges) {
        Set<Bridge> others = new HashSet<>(bridges);
        others.remove(bridge);
        return others;
    }

    /** Tries every walk, and gives the largest number of bridges. */
    static int longestWalk(Set<Bridge> bridges) {
        int longest = 0;
        for (Land land : lands(bridges)) {
            longest = Math.max(longest, longestWalk(land, bridges));
        }
        return longest;
    }

    static int longestWalk(Land here, Set<Bridge> left) {
        int longest = 0;
        for (Bridge bridge : left) {
            if (bridge.touches(here)) {
                longest = Math.max(longest, 1 + longestWalk(bridge.otherSide(here), without(bridge, left)));
            }
        }
        return longest;
    }

    static int completeWalks(Set<Bridge> bridges) {
        int walks = 0;
        for (Land land : lands(bridges)) {
            walks += completeWalks(land, bridges);
        }
        return walks;
    }

    static int completeWalks(Land here, Set<Bridge> left) {
        if (left.isEmpty()) {
            return 1;
        }
        int walks = 0;
        for (Bridge bridge : left) {
            if (bridge.touches(here)) {
                walks += completeWalks(bridge.otherSide(here), without(bridge, left));
            }
        }
        return walks;
    }

    static int bridgesAt(Land land, Set<Bridge> bridges) {
        int count = 0;
        for (Bridge bridge : bridges) {
            if (bridge.touches(land)) {
                count++;
            }
        }
        return count;
    }

    static List<Land> oddLands(Set<Bridge> bridges) {
        List<Land> odd = new ArrayList<>();
        for (Land land : lands(bridges)) {
            if (bridgesAt(land, bridges) % 2 == 1) {
                odd.add(land);
            }
        }
        return odd;
    }

    /** The rule of Euler: you can reach every bridge, and at most two pieces of land have an odd number of them. */
    static boolean isPossible(Set<Bridge> bridges) {
        return isConnected(bridges) && oddLands(bridges).size() <= 2;
    }

    static boolean isConnected(Set<Bridge> bridges) {
        Set<Land> lands = lands(bridges);
        if (lands.isEmpty()) {
            return true;
        }
        Set<Land> reached = new HashSet<>();
        Deque<Land> toVisit = new ArrayDeque<>();
        toVisit.add(lands.iterator().next());
        while (!toVisit.isEmpty()) {
            Land here = toVisit.remove();
            if (reached.add(here)) {
                for (Bridge bridge : bridges) {
                    if (bridge.touches(here)) {
                        toVisit.add(bridge.otherSide(here));
                    }
                }
            }
        }
        return reached.equals(lands);
    }

    /**
     * Finds a walk without trying them all. Walk until you are stuck. Then go back, and wherever a bridge is left, make a detour.
     */
    static List<Bridge> findWalk(Set<Bridge> bridges) {
        if (!isPossible(bridges)) {
            throw new IllegalArgumentException("Euler says that this is impossible");
        }
        if (bridges.isEmpty()) {
            // Nothing to cross, so the walk is done before it starts
            return List.of();
        }
        record Step(Bridge bridge, Land arrival) {
        }
        List<Land> odd = oddLands(bridges);
        Land start = odd.isEmpty() ? lands(bridges).iterator().next() : odd.getFirst();

        Set<Bridge> left = new HashSet<>(bridges);
        Deque<Step> path = new ArrayDeque<>();
        path.push(new Step(null, start));
        List<Bridge> walk = new ArrayList<>();
        while (!path.isEmpty()) {
            Land here = path.peek().arrival();
            Bridge next = left.stream().filter(bridge -> bridge.touches(here)).findFirst().orElse(null);
            if (next != null) {
                left.remove(next);
                path.push(new Step(next, next.otherSide(here)));
            } else {
                Bridge last = path.pop().bridge();
                if (last != null) {
                    walk.addFirst(last);
                }
            }
        }
        return walk;
    }

    /**
     * Extra challenge: how many bridges a postman crosses who must see every bridge at least once. To cross a bridge again is
     * the same as a second bridge next to it. So add as few of those as possible, until Euler says that there is a walk.
     */
    static int postman(Set<Bridge> city, boolean backHome) {
        if (!isConnected(city)) {
            throw new IllegalArgumentException("The postman can't reach every bridge");
        }
        int again = 0;
        while (!canWithExtra(city, city, again, backHome)) {
            again++;
        }
        return city.size() + again;
    }

    private static boolean canWithExtra(Set<Bridge> city, Set<Bridge> bridges, int again, boolean backHome) {
        if (again == 0) {
            return backHome ? oddLands(bridges).isEmpty() : isPossible(bridges);
        }
        for (Bridge bridge : city) {
            Set<Bridge> more = new HashSet<>(bridges);
            more.add(new Bridge(bridge.name() + " again " + again, bridge.one(), bridge.two()));
            if (canWithExtra(city, more, again - 1, backHome)) {
                return true;
            }
        }
        return false;
    }

    private static Set<Bridge> house() {
        Land leftBottom = new Land("left bottom");
        Land rightBottom = new Land("right bottom");
        Land leftTop = new Land("left top");
        Land rightTop = new Land("right top");
        Land roof = new Land("roof");
        return Set.of(new Bridge("floor", leftBottom, rightBottom), new Bridge("left wall", leftBottom, leftTop),
                new Bridge("right wall", rightBottom, rightTop), new Bridge("ceiling", leftTop, rightTop),
                new Bridge("cross 1", leftBottom, rightTop), new Bridge("cross 2", rightBottom, leftTop),
                new Bridge("left roof", leftTop, roof), new Bridge("right roof", rightTop, roof));
    }

    /** A city with a bridge between every two pieces of land. */
    static Set<Bridge> everyPair(int size) {
        Set<Bridge> bridges = new HashSet<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < i; j++) {
                bridges.add(new Bridge(i + "-" + j, new Land("land " + i), new Land("land " + j)));
            }
        }
        return bridges;
    }
}
