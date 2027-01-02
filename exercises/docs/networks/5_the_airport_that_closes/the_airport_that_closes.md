# The airport that closes

**Twenty of the 400 airports close because of a storm, and almost nobody is stuck. The next day, twenty others close, and the whole network falls apart. What is the difference?**

![On the left, a grid of dots with lines between neighbors. On the right, a few large hubs with many small airports around them](two_networks.svg)

- **Level:** 3, from about 17 years old
- **Maths:** networks, and the difference between bad luck and an attack
- **Java:** generating random networks, sets, a fair comparison
- **You get:** an empty file, and fewer hints

In March 2025, a fire in one building for electricity closed Heathrow, the large airport of London, for most of a day. Around 1350 flights and 200,000 passengers were in trouble, all over the world. If a small airport closes for a day, it isn't even in the news.

Airlines like *hubs*: large airports where you change planes. The internet has them too, and so have power grids, a little. Is that a good way to build something that we can't do without?

**Guess first:** a network has 400 airports, and a few of them are large hubs. You close the 20 airports with the most routes, so 5%. Which part of the other airports is still connected: **three quarters**, **half** or **a third**?

## Step 1: two networks

Make two networks of 400 airports, with a [`Graph`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/graphs/Graph.java) from the library:

- **The grid:** 20 rows of 20 airports. Each one only has routes to its neighbors in the north, east, south and west.
- **The hubs:** start with three airports that are all connected. Then the others open one by one. A new airport gets one route, and in 30% of the cases two. It chooses airports that have many routes already: with twice as many routes, the chance is twice as large.

For both, print the number of routes, and the average number of flights from one airport to another. Which network would you choose as a passenger? And as the owner of the airline?

Work in `exercises/src/main/java/jquanta/maths/exercises/networks/TheAirportThatCloses.java`.

<details>
<summary>Hint: popular airports</summary>

Choose a random *route* from your list, and then one of its two ends. An airport with twice as many routes is in that list twice as often.

</details>

<details>
<summary>The answer</summary>

| | Routes | Flights, on average |
|---|---|---|
| Grid | 760 | 13.3 |
| Hubs | about 520 | about 4.6 |

The hubs win twice: fewer routes to pay for, *and* fewer times that you have to change planes. The largest hub often has 40 routes or more, while about 4 out of 10 airports have only one. A network that grows like this is called *scale-free*.

</details>

## Step 2: what is "still working"?

If some airports close, the rest can fall apart into groups. Inside a group, you can still travel everywhere. Think of a number between 0 and 1 that tells how well the network still works. What should it be for a perfect network? And for one where nobody can go anywhere?

<details>
<summary>The answer</summary>

There is more than one good choice. We take the largest group, as a part of all airports that are still *open*:

```java
static double together(Graph<Integer> graph) {
    return (double) graph.parts().getFirst().size()
            / graph.nodes().size();
}
```

`parts()` gives you all groups, the largest one first. If you divide by all 400, you also count the airports that are closed, and then even a perfect network gets less than 1.

</details>

## Step 3: bad luck

Close 5% of the airports, so 20 of them, at random. How much is still connected? One try is not enough: make a new network each time, and take the mean of 200 tries.

<details>
<summary>The answer</summary>

| | Still connected |
|---|---|
| Grid | 100% |
| Hubs | about 97% |

Both survive it. With hubs, most airports are small, so a random one is almost always a small one. Nobody needs it to get to somewhere else.

</details>

## Step 4: an attack

Now somebody chooses the airports: the 20 with the most routes. `Centrality.DEGREE.order(graph)` puts them in order for you. What happens to both networks?

<details>
<summary>The answer</summary>

| | Bad luck | Attack |
|---|---|---|
| Grid | 100% | 100% |
| Hubs | about 97% | about **33%** |

It's the same network and the same number of airports, but now only **a third** is still connected.

</details>

Draw a [chart](../../charts_and_drawings.md) for 0% to 15% of the airports.

<details>
<summary>The answer</summary>

![The lines for bad luck stay near 100 percent. The line for an attack on the hubs drops to 33 percent at 5 percent of the airports, and to almost nothing at 10 percent](attack.png)

It isn't only true for people who want to do harm. The largest hubs are also the busiest ones, and a virus or a delay reaches them first.

</details>

## Step 5: is the grid safe?

An attack on the airports with the most routes does nothing to the grid. Does that prove that the grid is safe against *every* attack? You may choose 20 airports yourself.

<details>
<summary>The answer</summary>

No! Close one complete row, right through the middle. That's exactly 20 airports, and only **53%** is still connected.

Our attack was simply not smart enough for a grid, because almost all airports there have four routes. So be careful with "we attacked it, and nothing happened". It only tells you something about *that* attack.

</details>

## Step 6: repair it

You don't want to give up the hubs, because they are cheap and fast. But you may add some routes. Give every airport with only one route a second one, to a random other airport. How many routes does that cost, and what does the attack of step 4 do now?

<details>
<summary>The answer</summary>

It costs about 185 routes more, and then there are still fewer than in the grid. After the attack, about **93%** is still connected, instead of 33%.

The new routes don't make the hubs any stronger. They make sure that you don't always *need* a hub. On a normal day, they look like a waste of money, and that's why they are often missing.

</details>

## How sure is this?

- **From real sources:** the fire at Heathrow. The pattern is real too: strong against bad luck, weak against a planned attack. Researchers found it in maps of the real internet and of the web.
- **Our choice:** both networks, the second route in 30% of the cases, and the attacks.

**Left out:**

- **Routes between hubs.** Real large airports have direct routes to each other, much more often than in our model.
- **Another airport close by.** If one closes, some planes can land there.
- **Trouble that spreads.** In a power grid, a line that fails pushes its power to other lines. Then those can fail as well. And power grids look less like our hubs than people once thought.

So the percentages belong only to our model. But if a few points hold everything together, the order in which you lose them makes all the difference.

## Extra challenges

- **A smarter attack:** after every airport that you close, count the routes again before you choose the next one. Is that worse?
- **Another list:** `Centrality.BETWEENNESS` finds the airports that are most often on the shortest way between two others. Is that a better list for an attacker than the number of routes?
- **Protect a few:** you can guard five airports, so that nobody can close them. Which ones? How much does it help?

<details>
<summary>Some answers</summary>

- **A smarter attack:** yes, but only a little: 29% is still connected, instead of 33%.
- **Another list:** no. With this list, about 39% is still connected. The number of routes is easier to count, and here it's also the better list for an attacker.
- **Protect a few:** guard the five largest hubs. Then the attack closes the 20 airports after those, and about 74% is still connected, instead of 33%. So you don't have to guard everything.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Bad luck and attacks:** Réka Albert, Hawoong Jeong and Albert-László Barabási, [Error and attack tolerance of complex networks](https://arxiv.org/abs/cond-mat/0008064), 2000.
- **Heathrow:** [London's Heathrow airport shut down by fire](https://www.pbs.org/newshour/world/londons-heathrow-airport-shut-down-by-fire-disrupting-travel-for-hundreds-of-thousands) by PBS News.
- **How hubs grow:** [Barabási–Albert model](https://en.wikipedia.org/wiki/Barab%C3%A1si%E2%80%93Albert_model) on Wikipedia.

**Next:** [The cheapest cable](../6_the_cheapest_cable/the_cheapest_cable.md)
