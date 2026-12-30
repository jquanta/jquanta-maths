package jquanta.maths.exercises.networks;

import jquanta.common.charts.SimpleChart;
import jquanta.maths.graphs.Link;
import jquanta.maths.graphs.Path;
import jquanta.maths.graphs.WeightedGraph;
import jquanta.maths.graphs.WeightedLink;
import org.djunits.quantity.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static jquanta.maths.exercises.networks.CloseARoad.Place.*;

/**
 * Solution: a new road makes everybody late. How can that happen?
 *
 * The assignment is in exercises/docs/networks/3_close_a_road.
 */
public class CloseARoad {

    enum Place {
        HOME, NORTH, SOUTH, WORK
    }

    /** A road from one place to another. On a narrow one, every car makes it slower. On a wide one, it always takes as long. */
    record Road(Place from, Place to, Duration empty, Duration perCar) {

        Duration time(int cars) {
            return empty.add(perCar.scaleBy(cars));
        }

        Link<Place> link() {
            return new Link<>(from, to);
        }
    }

    static final Road TO_NORTH = narrow(HOME, NORTH);
    static final Road FROM_NORTH = wide(NORTH, WORK, 45);
    static final Road TO_SOUTH = wide(HOME, SOUTH, 45);
    static final Road FROM_SOUTH = narrow(SOUTH, WORK);
    static final Road SHORTCUT = wide(NORTH, SOUTH, 1);

    static final List<Road> OLD = List.of(TO_NORTH, FROM_NORTH, TO_SOUTH, FROM_SOUTH);
    static final List<Road> NEW = List.of(TO_NORTH, FROM_NORTH, TO_SOUTH, FROM_SOUTH, SHORTCUT);

    static final int DRIVERS = 4000;

    public static void main(String[] args) {
        for (List<Road> roads : List.of(OLD, NEW)) {
            Traffic traffic = new Traffic(roads, DRIVERS);
            traffic.untilNobodyChanges();
            System.out.println(roads.size() + " roads: " + traffic.routes() + ", mean " + traffic.mean().si() / 60 + " min");
        }

        Traffic promise = new Traffic(NEW, DRIVERS);
        promise.halfNorthHalfSouth();
        System.out.println("Everybody keeps the promise: " + promise.mean().si() / 60 + " min. The first one who doesn't: "
                + promise.bestRoute(0).weight().si() / 60 + " min, through " + promise.bestRoute(0).nodes());

        for (int drivers = 500; drivers <= 10_000; drivers += 500) {
            System.out.printf("%d drivers: %.1f min without, %.1f min with the shortcut%n", drivers,
                    minutes(OLD, drivers), minutes(NEW, drivers));
        }
        for (int drivers : new int[] {DRIVERS, 2 * DRIVERS}) {
            System.out.printf("With narrow roads that are twice as fast, %d drivers: %.1f min with the bridge, %.1f min without%n",
                    drivers, minutes(better(NEW), drivers), minutes(better(OLD), drivers));
        }
        drawDrivers().show();
    }

    /** The same roads, but every car makes a narrow one only half as much slower. */
    static List<Road> better(List<Road> roads) {
        return roads.stream().map(road -> new Road(road.from(), road.to(), road.empty(), road.perCar().scaleBy(0.5))).toList();
    }

    static Road narrow(Place from, Place to) {
        // 100 cars more make it a minute slower
        return new Road(from, to, new Duration(0, Duration.Unit.min), new Duration(0.01, Duration.Unit.min));
    }

    static Road wide(Place from, Place to, double minutes) {
        return new Road(from, to, new Duration(minutes, Duration.Unit.min), new Duration(0, Duration.Unit.min));
    }

    /** All drivers, and the route of each of them. */
    static final class Traffic {

        private final List<Road> roads;
        private final List<List<Place>> routes = new ArrayList<>();
        private final Map<Link<Place>, Integer> cars = new HashMap<>();

        /** In the beginning, everybody goes through the north. */
        Traffic(List<Road> roads, int drivers) {
            this.roads = roads;
            for (int driver = 0; driver < drivers; driver++) {
                routes.add(List.of(HOME, NORTH, WORK));
                count(routes.getLast(), 1);
            }
        }

        private void count(List<Place> route, int change) {
            for (int i = 1; i < route.size(); i++) {
                cars.merge(new Link<>(route.get(i - 1), route.get(i)), change, Integer::sum);
            }
        }

        /** The fastest route for this driver, if all others stay where they are. */
        Path<Place, Duration> bestRoute(int driver) {
            count(routes.get(driver), -1);
            List<WeightedLink<Place, Duration>> times = new ArrayList<>();
            for (Road road : roads) {
                // This driver is one car more
                times.add(new WeightedLink<>(road.from(), road.to(), road.time(cars.getOrDefault(road.link(), 0) + 1)));
            }
            count(routes.get(driver), 1);
            return WeightedGraph.directed(times).shortestPath(HOME, WORK).orElseThrow();
        }

        Duration time(List<Place> route) {
            Duration time = new Duration(0, Duration.Unit.min);
            for (Road road : roads) {
                int start = route.indexOf(road.from());
                if (start >= 0 && start + 1 < route.size() && route.get(start + 1) == road.to()) {
                    time = time.add(road.time(cars.getOrDefault(road.link(), 0)));
                }
            }
            return time;
        }

        /** One by one, every driver takes a faster route, if there is one. How many did? */
        int oneRound() {
            int changed = 0;
            for (int driver = 0; driver < routes.size(); driver++) {
                var best = bestRoute(driver);
                // A little bit less is only a rounding mistake
                if (best.weight().si() < time(routes.get(driver)).si() - 1e-6) {
                    change(driver, best.nodes());
                    changed++;
                }
            }
            return changed;
        }

        void untilNobodyChanges() {
            while (oneRound() > 0) {
                // The next round
            }
        }

        void change(int driver, List<Place> route) {
            count(routes.get(driver), -1);
            routes.set(driver, route);
            count(route, 1);
        }

        void halfNorthHalfSouth() {
            for (int driver = 0; driver < routes.size(); driver++) {
                change(driver, driver % 2 == 0 ? List.of(HOME, NORTH, WORK) : List.of(HOME, SOUTH, WORK));
            }
        }

        /** How many drivers take each route. */
        Map<List<Place>, Integer> routes() {
            Map<List<Place>, Integer> result = new HashMap<>();
            routes.forEach(route -> result.merge(route, 1, Integer::sum));
            return Collections.unmodifiableMap(result);
        }

        Duration mean() {
            Duration sum = new Duration(0, Duration.Unit.min);
            for (Map.Entry<List<Place>, Integer> route : routes().entrySet()) {
                sum = sum.add(time(route.getKey()).scaleBy(route.getValue()));
            }
            return sum.divideBy(routes.size());
        }
    }

    static double minutes(List<Road> roads, int drivers) {
        Traffic traffic = new Traffic(roads, drivers);
        traffic.untilNobodyChanges();
        return traffic.mean().si() / 60;
    }

    static SimpleChart drawDrivers() {
        SimpleChart chart = new SimpleChart("When does the shortcut help?");
        chart.setXAxis("Drivers");
        chart.setYAxis("Time to work (minutes)");
        for (int drivers = 250; drivers <= 10_000; drivers += 250) {
            chart.addPoint("With the shortcut", drivers, minutes(NEW, drivers));
            chart.addPoint("Without", drivers, minutes(OLD, drivers));
        }
        return chart;
    }
}
