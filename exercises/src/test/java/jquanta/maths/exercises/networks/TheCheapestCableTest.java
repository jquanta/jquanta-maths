package jquanta.maths.exercises.networks;

import jquanta.maths.graphs.Link;
import jquanta.maths.graphs.WeightedGraph;
import jquanta.maths.graphs.WeightedLink;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static jquanta.maths.exercises.networks.TheCheapestCable.*;
import static jquanta.maths.exercises.networks.TheCheapestCable.City.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheCheapestCableTest {

    private static final WeightedGraph<City, Length> CHEAPEST = WeightedGraph.undirected(cheapest(allCables()));

    @Test
    public void testCheapest() {
        assertEquals(55, allCables().size());
        assertEquals(BigInteger.valueOf(2_357_947_691L), possibleTrees(11));
        assertEquals(List.of(new Link<>(SNEEK, IJLST), new Link<>(HINDELOOPEN, WORKUM), new Link<>(STAVOREN, HINDELOOPEN),
                new Link<>(HARLINGEN, FRANEKER), new Link<>(IJLST, BOLSWARD), new Link<>(WORKUM, BOLSWARD),
                new Link<>(BOLSWARD, HARLINGEN), new Link<>(IJLST, SLOTEN), new Link<>(LEEUWARDEN, FRANEKER),
                new Link<>(LEEUWARDEN, DOKKUM)), CHEAPEST.links().stream().map(WeightedLink::link).toList());
        double[] lengths = {3.5, 5.6, 7.2, 8.3, 9.0, 11.3, 13.3, 13.5, 17.4, 19.6};
        for (int i = 0; i < lengths.length; i++) {
            assertEquals(lengths[i], km(CHEAPEST.links().get(i).weight()), 0.05);
        }
        assertEquals(108.7, km(CHEAPEST.total()), 0.05);
        assertEquals(286, km(star(LEEUWARDEN).total()), 0.5);
    }

    @Test
    public void testLibraryFindsTheSame() {
        assertEquals(CHEAPEST.links(), WeightedGraph.undirected(allCables()).minimumSpanningTree().links());
    }

    @Test
    public void testEveryCutSplits() {
        assertEquals(10, CHEAPEST.graph().bridges().size());
        assertEquals(Set.of(LEEUWARDEN, FRANEKER, HARLINGEN, DOKKUM),
                CHEAPEST.graph().without(new Link<>(BOLSWARD, HARLINGEN)).parts().get(1));
        CHEAPEST.graph().links().forEach(cable -> assertTrue(CHEAPEST.graph().without(cable).parts().get(1).size() <= 4));
        assertEquals(Set.of(SNEEK, SLOTEN, STAVOREN, DOKKUM), Arrays.stream(City.values())
                .filter(city -> CHEAPEST.graph().degree(city) == 1).collect(Collectors.toSet()));
    }

    @Test
    public void testBackup() {
        List<WeightedLink<City, Length>> backup = cheapestBackup(CHEAPEST);
        assertEquals(Set.of(new Link<>(SLOTEN, STAVOREN), new Link<>(SNEEK, DOKKUM)),
                backup.stream().map(WeightedLink::link).collect(Collectors.toSet()));
        assertEquals(19.5, km(cable(SLOTEN, STAVOREN).weight()), 0.05);
        assertEquals(40.3, km(cable(SNEEK, DOKKUM).weight()), 0.05);
        WeightedGraph<City, Length> safe = with(CHEAPEST, backup);
        assertEquals(168.5, km(safe.total()), 0.05);
        assertEquals(0, safe.graph().bridges().size());
        assertEquals(46.6, km(CHEAPEST.shortestPath(STAVOREN, SLOTEN).orElseThrow().weight()), 0.05);
        assertEquals(19.5, km(safe.shortestPath(STAVOREN, SLOTEN).orElseThrow().weight()), 0.05);
    }

    /** The skaters have the shortest ring already. */
    @Test
    public void testTour() {
        assertEquals(157.3, km(tour().total()), 0.05);
        assertEquals(0, tour().graph().bridges().size());
        assertEquals(tour().total().si(), shortestRing().weight().si(), 1e-6);
    }

    /** And no other shape is shorter, if one cut may never split the network. */
    @Test
    public void testNoSafeNetworkIsShorter() {
        WeightedGraph<City, Length> best = shortestSafe();
        assertEquals(tour().total().si(), best.total().si(), 1e-6);
        assertEquals(Set.copyOf(tour().graph().links()), Set.copyOf(best.graph().links()));
    }
}
