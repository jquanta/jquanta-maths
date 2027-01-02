# Six steps away

**You know somebody, who knows somebody, who knows somebody... After a few steps, you can reach almost everybody on Earth. How can that be, if most of your friends live close to you?**

![Two rings of dots. In the left one, only neighbors are connected. In the right one, a few lines go straight across](rings.svg)

- **Level:** 1, from about 13 years old
- **Maths:** networks, distances, the mean
- **Java:** loops, the remainder with `%`, a chart
- **You get:** an empty file, and the library to make a network

In the 1960s, the American psychologist Stanley Milgram gave letters to people in the middle of the United States. The letters were for somebody in Boston, far away. But you could only give a letter to a person that you really knew, who gave it to somebody they knew, and so on. 64 letters arrived. They needed only about six steps.

**Guess first:** 100 people stand in a large circle, and everybody only knows the people close by. Now some friendships move to a random place in the circle. How many of them must move, to make the average way from one person to another *half as long*: **5%**, **25%**, **50%** or **75%**?

## Step 1: a ring

Give the 100 people the numbers 0 to 99. Everybody knows the two nearest people on the left, and the two nearest on the right. So 0 knows 1, 2, 99 and 98.

Make this ring with a [`Graph`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/graphs/Graph.java) of the library. You need these imports: `jquanta.maths.graphs.Graph` and `jquanta.maths.graphs.Link`. How many friendships are there?

Work in `exercises/src/main/java/jquanta/maths/exercises/networks/SixStepsAway.java`.

<details>
<summary>Hint: what comes after 99?</summary>

After 99, you are back at 0. The remainder does that for you: `(99 + 1) % 100` is 0. And if everybody makes friends with the two on the right, then the two on the left come by themselves.

</details>

<details>
<summary>The answer</summary>

```java
static Graph<Integer> ring(int people) {
    List<Link<Integer>> links = new ArrayList<>();
    for (int person = 0; person < people; person++) {
        links.add(new Link<>(person, (person + 1) % people));
        links.add(new Link<>(person, (person + 2) % people));
    }
    return Graph.undirected(links);
}
```

There are **200 friendships**. Print the graph, and it tells you.

</details>

## Step 2: how far away?

Person 0 has a letter for person 50, on the other side. How many steps does it take? Think first, and then ask `ring.shortestPath(0, 50)`.

`ring.averageSteps()` takes the mean over all pairs of people. What is that?

<details>
<summary>The answer</summary>

**25 steps** to the other side, because every step brings you 2 places further. On average, it is **12.9 steps**.

With 1000 people, it would be 125 steps. For all people on Earth, you would need about a billion steps. So the real world can't be like this.

</details>

## Step 3: somebody moves

Take a random friendship. One of the two moves away. The friendship stops, and the other one makes a new friend, at a random place in the ring.

A graph never changes, but `without` and `with` give you a new one:

```java
graph = graph.without(link).with(new Link<>(link.from(), friend));
```

Do that for **10** of the 200 friendships, so 5%. What is the average number of steps now?

<details>
<summary>Hint: choose 10 different friendships</summary>

Put all links in a list, mix them with `Collections.shuffle`, and take the first 10. Before you add the new friend, check that it isn't the same person, and that they are not friends already: `graph.hasLink(one, other)`.

</details>

<details>
<summary>The answer</summary>

About **6 steps**, so less than half! Only **5%** of the friendships moved, and the other 190 are still the same.

The number is a bit different each time. Do it 100 times and take the mean, and you get about 6.2.

</details>

You can see why. Put the 100 people on a circle with `SimpleDrawing`, and draw a line for every friendship. The new ones go straight across.

<details>
<summary>Hint: the drawing</summary>

`SimpleDrawing` connects points with the same name. So give each friendship its own name:

```java
for (Link<Integer> link : graph.links()) {
    for (int person : List.of(link.from(), link.to())) {
        double angle = 2 * Math.PI * person / 100;
        drawing.addPoint(link.toString(),
                Math.sin(angle), Math.cos(angle));
    }
}
```

</details>

## Step 4: the chart

Draw a [chart](../../charts_and_drawings.md). Move 0, 1, 2, 3 and more friendships, and draw the average number of steps. What do you see?

<details>
<summary>The answer</summary>

![A line that drops very fast from 13 to 6 steps for the first 5 percent, and then slowly to 4](collapse.png)

| Friendships that moved | Average steps |
|---|---|
| 0 | 12.9 |
| 1 | 11 |
| 2 | 10 |
| 5 | 8 |
| 10 | 6 |
| 20 | 5 |
| 40 | 4 |

The first few make almost all the difference. One shortcut doesn't only help the two people at its ends. It also helps their neighbors, and the neighbors of their neighbors.

</details>

## Step 5: does it still feel like a village?

In the ring, many of your friends know each other too. Take two friends of the same person. How often are those two friends of each other? Compare the ring, the network after 10 moves, and the network after all 200 moved.

<details>
<summary>The answer</summary>

| Friendships that moved | Two of your friends know each other |
|---|---|
| 0 | 50% |
| 10 | about 42% |
| 200 | about 3% |

After 10 moves, almost nothing has changed for you. Your friends still know each other, and it still feels like a village. But everybody is suddenly close. That is called a **small world**.

You can't see it from the inside. That's why it is such a surprise when you meet somebody on holiday who knows your neighbor.

</details>

## Step 6: more people

Do it with 1000 people. Move 5% again, so 100 of the 2000 friendships. How many steps was it, and how many is it now?

<details>
<summary>The answer</summary>

From **125 steps** to about **12**. The larger the ring, the more the shortcuts help.

In the real world, you know many more than four people. In 2016, Facebook calculated it for its 1.6 billion users. The average number of people *between* two of them was only 3.6.

</details>

## How sure is this?

- **Exact:** the numbers of the ring, before anybody moves. After that, luck decides, so yours are a little bit different.
- **From real sources:** the letters, and the 3.6 people of Facebook.
- **Our choice:** 100 people who know four others.

**Left out:**

- **Real friendships.** They are not a ring, of course. The ring only shows that a *few* shortcuts are enough.
- **Finding the way.** Your computer sees the whole network, and takes the shortest way. The people with a letter had to guess which friend was the best choice.
- **Lost letters.** 232 of the 296 never arrived, probably also because people didn't feel like it. A long chain has more chances to break. So the letters that arrived took fewer steps than normal.

So nobody knows if it is exactly six. But later research, with e-mail and with Facebook, found small numbers too.

## Extra challenges

- **Only add:** nobody moves away, but 10 people make an extra friend. Does that work just as well?
- **Bad news travels fast:** with the flu, a shortcut isn't good news. Put an outbreak from [More friends than you](../1_more_friends_than_you/more_friends_than_you.md) in the ring. What changes after 10 moves?
- **Your own steps:** choose a famous person. How many steps are you away from them? Every step must be two people who really met.

<details>
<summary>Some answers</summary>

- **Only add:** yes, and even a tiny bit better: 5.9 steps instead of 6.2. The shortcuts do the work, and here nobody loses a friend.
- **Bad news travels fast:** we made this flu easier to catch, with a chance of 30% per day, because everybody has only four friends. In the ring, it takes about 32 days before half of the people have been ill. After 10 moves, it takes only 16 days.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The letters and the e-mails:** [Small-world experiment](https://en.wikipedia.org/wiki/Small-world_experiment) on Wikipedia.
- **Facebook:** [Three and a half degrees of separation](https://research.facebook.com/blog/2016/2/three-and-a-half-degrees-of-separation/), by its own researchers, 2016.
- **The ring in which some links move:** Duncan Watts and Steven Strogatz published it in 1998. See [Watts–Strogatz model](https://en.wikipedia.org/wiki/Watts%E2%80%93Strogatz_model) on Wikipedia.

**Next:** [Close a road](../3_close_a_road/close_a_road.md)
