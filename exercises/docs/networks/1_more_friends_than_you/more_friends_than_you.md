# More friends than you

**Your friends probably have more friends than you do. That's true for most people. How is that possible?**

![Eight girls as dots, with lines between friends. Sue and Alice in the middle have four lines, Betty and Tina at the ends have one](girls.svg)

- **Level:** 1, from about 13 years old
- **Maths:** networks, and the mean
- **Java:** a loop over a set, a method, a simulation
- **You get:** an empty file, and the library to make a network

Don't worry, it's not about you. It's about how friendship works. And if you understand it, you can see an outbreak of the flu coming, days before it is everywhere.

**Guess first:** a school has 1000 students, and 300 vaccines against the flu. You can give them to 300 random students. Or you ask random students for the name of one friend, and give them to 300 of those *friends*. How many students get ill in the second way, compared with the first: **just as many**, **about half as many** or **less than a fifth**?

## Step 1: eight girls

In the picture are eight girls at a real American school, around 1960. Only their names are invented. A line means that two girls are friends. In maths, this is a **network**, or a *graph*. The girls are the *nodes*, and the lines are the *links*.

The library has a type for it. You need these imports: `jquanta.maths.graphs.Graph` and `jquanta.maths.graphs.Link`.

```java
static final Graph<String> GIRLS = Graph.undirected(List.of(
        new Link<>("Betty", "Sue"),
        new Link<>("Sue", "Alice"),
        // and the other eight
));
```

*Undirected* means that a link works both ways: if Sue is a friend of Betty, then Betty is a friend of Sue.

Work in `exercises/src/main/java/jquanta/maths/exercises/networks/MoreFriendsThanYou.java`. `GIRLS.degree("Sue")` tells how many friends Sue has. How many friends does a girl have on average?

<details>
<summary>The answer</summary>

```java
static double meanFriends(Graph<String> graph) {
    int sum = 0;
    for (String girl : graph.nodes()) {
        sum += graph.degree(girl);
    }
    return (double) sum / graph.nodes().size();
}
```

**2.5 friends**. There are 10 friendships, and each of them counts for two girls. So together they have 20 friends, and 20 / 8 = 2.5.

</details>

## Step 2: the friends of your friends

Now ask every girl: how many friends do *your friends* have, on average? `graph.neighbors(girl)` gives you all friends of a girl. Write a method `friendsOfFriends` for one girl, and print the answer for all eight.

<details>
<summary>The answer</summary>

```java
static double friendsOfFriends(String girl, Graph<String> graph) {
    int sum = 0;
    for (String friend : graph.neighbors(girl)) {
        sum += graph.degree(friend);
    }
    return (double) sum / graph.degree(girl);
}
```

| Girl | Her friends | Her friends have, on average |
|---|---|---|
| Betty | 1 | 4 |
| Sue | 4 | 2.75 |
| Alice | 4 | 3 |
| Jane | 2 | 3.5 |
| Dale | 3 | 3.33 |
| Pam | 3 | 3.33 |
| Carol | 2 | 2 |
| Tina | 1 | 2 |

The mean of the last column is **2.99**, and that is more than 2.5. Five of the eight girls have fewer friends than their friends have. Only Sue and Alice have more.

</details>

## Step 3: why?

Nobody cheats, and still "the friends" win. Look at how often each girl is in the second question. How often do you count Sue, and how often do you count Betty?

<details>
<summary>The answer</summary>

You count Sue four times, because four girls call her a friend. You count Betty only once. So popular girls count more often, *because* they are popular.

You see the same thing in other places. Most buses are half empty, but you are usually in a full one. That's because a full bus has many people in it who can tell you so.

</details>

## Step 4: a whole school

Eight girls are not many. Let's make a school of 1000 students. In real life, somebody who knows many people also meets new people more easily. So every new student makes three friends, and students with many friends are chosen more often:

```java
static Graph<Integer> school(int students, Random random) {
    List<Link<Integer>> links = new ArrayList<>(List.of(
            new Link<>(0, 1), new Link<>(1, 2), new Link<>(2, 0)));
    for (int student = 3; student < students; student++) {
        Set<Integer> friends = new HashSet<>();
        while (friends.size() < 3) {
            int place = random.nextInt(links.size());
            Link<Integer> link = links.get(place);
            friends.add(random.nextBoolean() ? link.from() : link.to());
        }
        for (int friend : friends) {
            links.add(new Link<>(student, friend));
        }
    }
    return Graph.undirected(links);
}
```

The trick is in the middle: it takes a random *friendship*, and then one of the two friends. Why is that a popular student more often?

Your methods want a `Graph<String>`, but the students are numbers. Write `<N>` in front of the type that a method gives back, and `N` instead of `String`. Then it works for every type of node.

What are the two means now? And for how many students is it true that their friends have more friends?

<details>
<summary>The answer</summary>

The students have **6** friends, and their friends have about **16**. For about **9 out of 10** students, their friends have more. The most popular one has about a hundred friends.

</details>

## Step 5: who gets the flu first?

One random student comes to school with the flu. This student is ill for four days. On each day, every friend has a chance of 5% to catch it. Those friends are ill for four days too, and so on. After that, you can't get it again.

You are the school doctor, and you want to know early that something is going on. But you can only test 50 students every day. Compare two groups:

- 50 random students
- 50 *friends* of random students: ask a random student for the name of one friend, and test that friend

On which day has a tenth of each group been ill? Do it for many outbreaks, and take the mean.

<details>
<summary>Hint: an outbreak, day by day</summary>

Make a list with, for every day, the `Set` of students who get ill on that day. For a new day, look at the last four days in the list. Keep another `Set` with everybody who has had it.

Many outbreaks stop after a few students, just by luck. Leave out those that one of your groups never notices.

</details>

<details>
<summary>The answer</summary>

The friends are earlier: after about **12 days**, against almost **15 days** for the random students.

![Two lines that go up. The line of the friends is above the line of the random students, and goes up earlier](outbreak.png)

And you don't need to know the network at all. You don't need a list of who is popular, only one question: "Can you give me the name of a friend?"

This has been tested. In the autumn of 2009, two scientists followed 744 students at Harvard during a real outbreak of the flu. The group of friends got ill about **two weeks** earlier.

</details>

## Step 6: 300 vaccines

There are 300 vaccines for 1000 students. Who gets them: random students, or friends of random students? Which part of the school gets ill in the end?

<details>
<summary>The answer</summary>

| Vaccines for | Get ill |
|---|---|
| Nobody | about 16% |
| 300 random students | about 3% |
| 300 friends of random students | about 0.2% |

That is the mean over all outbreaks, with the ones that stop right away. With the same number of vaccines, the friends protect the school much better: **less than a fifth** gets ill. If a very popular student can't get ill, the flu loses its fastest way.

</details>

## How sure is this?

- **Exact:** the numbers of the eight girls. And in any network, the mean of the friends is never lower than the other mean: that is proved. For one person, it can be the other way around.
- **From real sources:** the friendships of the eight girls, and the flu at Harvard.
- **Our choice:** the school, the 5%, the four days and the 300 vaccines.

**Left out:**

- **Classes.** In a real school, most of your friends are in your own class. In our school, they can be anybody.
- **Normal numbers of friends.** Hardly anybody has a hundred. So in a real school, the difference between the two means is smaller.
- **Vaccines that don't always work.** Ours do.

So the paradox is certain, but the number of days is not. At Harvard, everything went slower than in our school, and the friends were two weeks earlier instead of a few days. That was only one outbreak, at one university.

## Extra challenges

- **Is it always true?** Make a network in which it isn't: everybody has exactly as many friends as their friends have.
- **Online:** on many websites, you can follow somebody who doesn't follow you. That's a `Graph.directed`. Do the people that you follow have more followers than you?
- **The one in the middle:** `Centrality.BETWEENNESS.of(GIRLS)` tells who is most often on the shortest way between two others. Guess first. Is it Sue or Alice?

<details>
<summary>Some answers</summary>

- **Is it always true?** Sit in a circle, and be friends with the two next to you. Everybody has 2 friends, and so do their friends. As soon as two friends don't have the same number of friends, the friends win.
- **Online:** yes, usually. Popular people have more followers, so you probably follow a few of them. Researchers checked it on Twitter in 2013, and it was true for more than 98% of the users.
- **The one in the middle:** it's Pam, with only three friends! Everybody who wants to reach Carol or Tina needs her.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The paradox and the eight girls:** Scott Feld, [Why your friends have more friends than you do](https://www.jstor.org/stable/2781907), American Journal of Sociology, 1991. The friendships are from a study by James Coleman, from 1961.
- **The flu at Harvard:** Nicholas Christakis and James Fowler, [Social network sensors for early detection of contagious outbreaks](https://pmc.ncbi.nlm.nih.gov/articles/PMC2939797), 2010.
- **More about it:** [Friendship paradox](https://en.wikipedia.org/wiki/Friendship_paradox) on Wikipedia.
- **Twitter:** Nathan Hodas, Farshad Kooti and Kristina Lerman, [Friendship paradox redux: your friends are more interesting than you](https://arxiv.org/abs/1304.3480), 2013.

**Next:** [Six steps away](../2_six_steps_away/six_steps_away.md)
