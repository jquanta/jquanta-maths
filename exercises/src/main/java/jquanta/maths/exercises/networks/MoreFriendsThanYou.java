package jquanta.maths.exercises.networks;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.maths.graphs.Graph;
import jquanta.maths.graphs.Link;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Solution: why do your friends have more friends than you? And how does that help against the flu?
 *
 * The assignment is in exercises/docs/networks/1_more_friends_than_you.
 */
public class MoreFriendsThanYou {

    /** Eight girls at a real school, around 1960. The names are not their own. */
    static final Graph<String> GIRLS = Graph.undirected(List.of(
            new Link<>("Betty", "Sue"), new Link<>("Sue", "Alice"), new Link<>("Sue", "Dale"), new Link<>("Sue", "Pam"),
            new Link<>("Alice", "Jane"), new Link<>("Alice", "Dale"), new Link<>("Alice", "Pam"), new Link<>("Dale", "Jane"),
            new Link<>("Pam", "Carol"), new Link<>("Carol", "Tina")));

    static final int STUDENTS = 1000;
    static final int WATCHED = 50;
    static final int VACCINES = 300;
    static final Probability CATCH = new Probability(0.05);

    /** How many days somebody can make others ill. */
    static final int ILL_DAYS = 4;

    static final int OUTBREAKS = 500;

    public static void main(String[] args) {
        System.out.println("The girls have " + meanFriends(GIRLS) + " friends, and their friends have " + meanOfFriends(GIRLS));
        for (String girl : GIRLS.nodes()) {
            System.out.printf("  %s has %d, and her friends have %.2f%n", girl, GIRLS.degree(girl), friendsOfFriends(girl, GIRLS));
        }

        Random random = new Random(1);
        Graph<Integer> school = school(STUDENTS, random);
        System.out.printf("School: %.2f friends, and their friends have %.2f. The most popular has %d%n",
                meanFriends(school), meanOfFriends(school), school.nodes().stream().mapToInt(school::degree).max().orElseThrow());
        System.out.println("Their friends have more: " + friendsHaveMore(school));

        Warning warning = warning(school, random);
        System.out.printf("A tenth is ill after %.1f days for random students, and %.1f days for their friends%n",
                warning.randomGroup(), warning.friendsGroup());
        System.out.printf("Ill in the end: %.1f%% without vaccines, %.1f%% if random students get them, %.1f%% for their friends%n",
                100 * illInTheEnd(school, Who.NOBODY, random), 100 * illInTheEnd(school, Who.RANDOM, random),
                100 * illInTheEnd(school, Who.FRIENDS, random));
        drawOutbreak(school, random).show();
    }

    static <N> double meanFriends(Graph<N> graph) {
        return graph.nodes().stream().mapToInt(graph::degree).average().orElseThrow();
    }

    /** How many friends the friends of this person have, on average. */
    static <N> double friendsOfFriends(N person, Graph<N> graph) {
        return graph.neighbors(person).stream().mapToInt(graph::degree).average().orElseThrow();
    }

    static <N> double meanOfFriends(Graph<N> graph) {
        return graph.nodes().stream().mapToDouble(person -> friendsOfFriends(person, graph)).average().orElseThrow();
    }

    /** For which part of the people do their friends have more friends than they have themselves? */
    static <N> Probability friendsHaveMore(Graph<N> graph) {
        int more = 0;
        for (N person : graph.nodes()) {
            more += friendsOfFriends(person, graph) > graph.degree(person) ? 1 : 0;
        }
        return Probability.of(more, graph.nodes().size());
    }

    /** Every new student makes three friends. Somebody who is in many friendships already is chosen more often. */
    static Graph<Integer> school(int students, Random random) {
        List<Link<Integer>> links = new ArrayList<>(List.of(new Link<>(0, 1), new Link<>(1, 2), new Link<>(2, 0)));
        for (int student = 3; student < students; student++) {
            Set<Integer> friends = new HashSet<>();
            while (friends.size() < 3) {
                Link<Integer> link = links.get(random.nextInt(links.size()));
                friends.add(random.nextBoolean() ? link.from() : link.to());
            }
            for (int friend : friends) {
                links.add(new Link<>(student, friend));
            }
        }
        return Graph.undirected(links);
    }

    static <T> T pick(Collection<T> all, Random random) {
        return List.copyOf(all).get(random.nextInt(all.size()));
    }

    /** Different random students. */
    static Set<Integer> randomStudents(int number, Graph<Integer> school, Random random) {
        Set<Integer> group = new HashSet<>();
        while (group.size() < number) {
            group.add(random.nextInt(school.nodes().size()));
        }
        return group;
    }

    /** Ask random students for the name of one friend, until you have enough different names. */
    static Set<Integer> theirFriends(int number, Graph<Integer> school, Random random) {
        Set<Integer> group = new HashSet<>();
        while (group.size() < number) {
            group.add(pick(school.neighbors(random.nextInt(school.nodes().size())), random));
        }
        return group;
    }

    /** One random student brings the flu. Who gets ill on which day? The place in the list is the day. */
    static List<Set<Integer>> outbreak(Graph<Integer> school, Set<Integer> vaccinated, Random random) {
        return outbreak(school, vaccinated, CATCH, random);
    }

    static List<Set<Integer>> outbreak(Graph<Integer> school, Set<Integer> vaccinated, Probability catchIt, Random random) {
        int first = random.nextInt(school.nodes().size());
        while (vaccinated.contains(first)) {
            first = random.nextInt(school.nodes().size());
        }
        Set<Integer> safe = new HashSet<>(vaccinated);
        safe.add(first);
        List<Set<Integer>> days = new ArrayList<>(List.of(Set.of(first)));
        for (int day = 1; days.subList(Math.max(0, day - ILL_DAYS), day).stream().anyMatch(ill -> !ill.isEmpty()); day++) {
            Set<Integer> today = new HashSet<>();
            for (Set<Integer> ill : days.subList(Math.max(0, day - ILL_DAYS), day)) {
                for (int student : ill) {
                    for (int friend : school.neighbors(student)) {
                        if (!safe.contains(friend) && random.nextDouble() < catchIt.value()) {
                            today.add(friend);
                            safe.add(friend);
                        }
                    }
                }
            }
            days.add(today);
        }
        return days;
    }

    /** The day on which a tenth of this group has been ill, or -1 if that never happens. */
    static int dayOfWarning(Set<Integer> group, List<Set<Integer>> outbreak) {
        int ill = 0;
        for (int day = 0; day < outbreak.size(); day++) {
            ill += (int) outbreak.get(day).stream().filter(group::contains).count();
            if (10 * ill >= group.size()) {
                return day;
            }
        }
        return -1;
    }

    /** The mean day of the warning, for both groups. */
    record Warning(double randomGroup, double friendsGroup) {
    }

    /** Counts only the outbreaks that both groups notice. The others die out by themselves. */
    static Warning warning(Graph<Integer> school, Random random) {
        int noticed = 0;
        int randomDays = 0;
        int friendsDays = 0;
        while (noticed < OUTBREAKS) {
            List<Set<Integer>> outbreak = outbreak(school, Set.of(), random);
            int randomDay = dayOfWarning(randomStudents(WATCHED, school, random), outbreak);
            int friendsDay = dayOfWarning(theirFriends(WATCHED, school, random), outbreak);
            if (randomDay >= 0 && friendsDay >= 0) {
                noticed++;
                randomDays += randomDay;
                friendsDays += friendsDay;
            }
        }
        return new Warning((double) randomDays / noticed, (double) friendsDays / noticed);
    }

    enum Who {
        NOBODY, RANDOM, FRIENDS
    }

    /** Which part of the whole school gets ill, on average? */
    static double illInTheEnd(Graph<Integer> school, Who who, Random random) {
        long ill = 0;
        for (int i = 0; i < OUTBREAKS; i++) {
            Set<Integer> vaccinated = switch (who) {
                case NOBODY -> Set.of();
                case RANDOM -> randomStudents(VACCINES, school, random);
                case FRIENDS -> theirFriends(VACCINES, school, random);
            };
            ill += outbreak(school, vaccinated, random).stream().mapToInt(Set::size).sum();
        }
        return (double) ill / OUTBREAKS / school.nodes().size();
    }

    /** How many of each group have been ill, day by day, over many outbreaks. */
    static SimpleChart drawOutbreak(Graph<Integer> school, Random random) {
        int days = 40;
        double[] randomIll = new double[days + 1];
        double[] friendsIll = new double[days + 1];
        for (int i = 0; i < OUTBREAKS; i++) {
            List<Set<Integer>> outbreak = outbreak(school, Set.of(), random);
            Set<Integer> randomGroup = randomStudents(WATCHED, school, random);
            Set<Integer> friendsGroup = theirFriends(WATCHED, school, random);
            for (int day = 0; day < Math.min(outbreak.size(), days + 1); day++) {
                for (int later = day; later <= days; later++) {
                    randomIll[later] += outbreak.get(day).stream().filter(randomGroup::contains).count();
                    friendsIll[later] += outbreak.get(day).stream().filter(friendsGroup::contains).count();
                }
            }
        }
        SimpleChart chart = new SimpleChart("Who gets the flu first?");
        chart.setXAxis("Day");
        chart.setYAxis("Has been ill (%)");
        for (int day = 0; day <= days; day++) {
            chart.addPoint("Friends of random students", day, 100 * friendsIll[day] / OUTBREAKS / WATCHED);
            chart.addPoint("Random students", day, 100 * randomIll[day] / OUTBREAKS / WATCHED);
        }
        return chart;
    }
}
