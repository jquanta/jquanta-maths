package jquanta.maths.exercises.networks;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleDrawing;
import jquanta.maths.graphs.Graph;
import jquanta.maths.graphs.Link;
import jquanta.maths.graphs.PageRank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Solution: which page is the most important one, if nobody can read them all?
 *
 * The assignment is in exercises/docs/networks/4_the_most_important_page.
 */
public class TheMostImportantPage {

    /** A small web. Nobody has a link to the cats or the dogs yet. */
    static final Graph<String> WEB = Graph.directed(List.of(
            new Link<>("Encyclopedia", "News"), new Link<>("Encyclopedia", "School"),
            new Link<>("News", "Encyclopedia"), new Link<>("News", "Weather"), new Link<>("News", "Videos"),
            new Link<>("Weather", "News"),
            new Link<>("Videos", "Shop"), new Link<>("Videos", "Encyclopedia"),
            new Link<>("Shop", "Videos"),
            new Link<>("School", "Encyclopedia"), new Link<>("School", "Weather"),
            new Link<>("Recipes", "Encyclopedia"), new Link<>("Recipes", "Shop"), new Link<>("Recipes", "Videos"),
            new Link<>("Cats", "Encyclopedia"), new Link<>("Cats", "Videos"),
            new Link<>("Dogs", "Encyclopedia"), new Link<>("Dogs", "Videos")));

    static final int STEPS = 1_000_000;

    static final int FARM = 5;

    public static void main(String[] args) {
        System.out.println("Links to each page: " + linksTo(WEB));
        Random random = new Random(1);
        print("The surfer", surf(WEB, "Cats", STEPS, PageRank.USUAL, random));
        print("The library", PageRank.of(WEB).ranks());

        Graph<String> trap = trap();
        print("Without a jump, in a trap", surf(trap, "Cats", STEPS, new Probability(1), random));
        print("With a jump, in a trap", surf(trap, "Cats", STEPS, PageRank.USUAL, random));

        Graph<String> both = farm(WEB.with(new Link<>("Encyclopedia", "Dogs")), FARM);
        System.out.println("Links to each page: cats " + linksTo(both).get("Cats") + ", dogs " + linksTo(both).get("Dogs"));
        print("Five farm pages for the cats, one good link for the dogs", PageRank.of(both).ranks());
        System.out.println("So many farm pages beat one good link: " + farmPagesNeeded());
        Graph<String> circle = circle(FARM);
        System.out.println("If the cats link back to the farm: " + PageRank.of(circle).ranks().get("Cats"));
        System.out.println("If Google ignores the farm: "
                + PageRank.of(WEB.with(new Link<>("Encyclopedia", "Dogs"))).ranks().get("Cats"));

        print("A surfer who jumps in half of the steps", PageRank.of(WEB, new Probability(0.5)).ranks());
        print("A surfer who jumps in 1% of the steps", PageRank.of(WEB, new Probability(0.99)).ranks());

        draw(WEB, PageRank.of(WEB).ranks()).show();
    }

    static void print(String title, Map<String, Probability> ranks) {
        System.out.println(title + ":");
        order(ranks).stream().filter(page -> !page.startsWith("Farm"))
                .forEach(page -> System.out.println("  " + page + " " + ranks.get(page)));
    }

    static List<String> order(Map<String, Probability> ranks) {
        return ranks.keySet().stream()
                .sorted(Comparator.comparingDouble((String page) -> ranks.get(page).value()).reversed()).toList();
    }

    /** Step 1: only count. */
    static Map<String, Integer> linksTo(Graph<String> web) {
        Map<String, Integer> links = new LinkedHashMap<>();
        for (String page : web.nodes()) {
            links.put(page, web.comingFrom(page).size());
        }
        return links;
    }

    /** Steps 2 and 3: somebody surfs without a plan. Which part of the time are they on each page? */
    static Map<String, Probability> surf(Graph<String> web, String start, int steps, Probability follow, Random random) {
        List<String> pages = List.copyOf(web.nodes());
        Map<String, List<String>> links = new HashMap<>();
        pages.forEach(page -> links.put(page, List.copyOf(web.neighbors(page))));
        Map<String, Integer> visits = new LinkedHashMap<>();
        pages.forEach(page -> visits.put(page, 0));
        String here = start;
        for (int i = 0; i < steps; i++) {
            List<String> choices = links.get(here).isEmpty() || random.nextDouble() >= follow.value() ? pages : links.get(here);
            here = choices.get(random.nextInt(choices.size()));
            visits.merge(here, 1, Integer::sum);
        }
        Map<String, Probability> part = new LinkedHashMap<>();
        visits.forEach((page, times) -> part.put(page, Probability.of(times, steps)));
        return Collections.unmodifiableMap(part);
    }

    /** The videos and the shop only have links to each other. */
    static Graph<String> trap() {
        return WEB.without(new Link<>("Videos", "Encyclopedia"));
    }

    /** So many new pages, with one link each: to the cats. */
    static Graph<String> farm(Graph<String> web, int pages) {
        List<Link<String>> links = new ArrayList<>(web.links());
        for (int i = 1; i <= pages; i++) {
            links.add(new Link<>("Farm " + i, "Cats"));
        }
        return Graph.directed(links);
    }

    /** The cats have no links anymore, except to the farm. So a surfer who comes there stays for a while. */
    static Graph<String> circle(int pages) {
        Graph<String> web = farm(WEB.with(new Link<>("Encyclopedia", "Dogs")), pages)
                .without(new Link<>("Cats", "Encyclopedia")).without(new Link<>("Cats", "Videos"));
        for (int i = 1; i <= pages; i++) {
            web = web.with(new Link<>("Cats", "Farm " + i));
        }
        return web;
    }

    /** How large must the farm be, before the cats get past the dogs? */
    static int farmPagesNeeded() {
        Graph<String> web = WEB.with(new Link<>("Encyclopedia", "Dogs"));
        int pages = 0;
        while (true) {
            Map<String, Probability> ranks = PageRank.of(farm(web, pages)).ranks();
            if (ranks.get("Cats").value() > ranks.get("Dogs").value()) {
                return pages;
            }
            pages++;
        }
    }

    /** The pages in a circle. The more important a page is, the larger it is. */
    static SimpleDrawing draw(Graph<String> web, Map<String, Probability> ranks) {
        SimpleDrawing drawing = new SimpleDrawing("Who is important?");
        List<String> pages = List.copyOf(web.nodes());
        for (Link<String> link : web.links()) {
            for (String page : List.of(link.from(), link.to())) {
                double angle = 2 * Math.PI * pages.indexOf(page) / pages.size();
                drawing.addPoint(link.toString(), Math.sin(angle), Math.cos(angle));
            }
        }
        for (String page : pages) {
            double middle = 2 * Math.PI * pages.indexOf(page) / pages.size();
            // Four times as important is four times the area, so twice the radius
            double radius = 0.4 * Math.sqrt(ranks.get(page).value());
            for (int degrees = 0; degrees <= 360; degrees += 5) {
                double angle = Math.toRadians(degrees);
                drawing.addPoint(page, Math.sin(middle) + radius * Math.sin(angle), Math.cos(middle) + radius * Math.cos(angle));
            }
        }
        return drawing;
    }
}
