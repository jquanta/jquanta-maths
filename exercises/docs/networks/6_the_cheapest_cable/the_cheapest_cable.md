# The cheapest cable

**You have to connect eleven cities, with as little cable as possible. There are more than two billion ways. How do you find the best one in a moment? And is the cheapest one really the best?**

![Eleven cities in Friesland as dots, with a cable from Leeuwarden to each of the other ten](cables.svg)

- **Level:** 3, from about 17 years old
- **Maths:** trees in a network, and why always taking the cheapest works here
- **Java:** `enum` with data, sorting, types with units, a search
- **You get:** an empty file, and fewer hints

Friesland, in the north of the Netherlands, has eleven old cities. In a very cold winter, people skate past all of them in one day: the *Elfstedentocht*, almost 200 km. Now all eleven get a new cable for fast internet. Cable is expensive, so you want as few kilometers as possible.

**Guess first:** in the cheapest network, one cut is enough to split it into two. How much longer is the shortest network that survives *every* single cut: **about 10%**, **about half as much again** or **about twice as long**?

| City | North | East |
|---|---|---|
| Leeuwarden | 53.20 | 5.80 |
| Sneek | 53.03 | 5.66 |
| IJlst | 53.01 | 5.62 |
| Sloten | 52.89 | 5.65 |
| Stavoren | 52.88 | 5.36 |
| Hindeloopen | 52.94 | 5.40 |
| Workum | 52.98 | 5.45 |
| Bolsward | 53.07 | 5.53 |
| Harlingen | 53.17 | 5.42 |
| Franeker | 53.19 | 5.54 |
| Dokkum | 53.33 | 6.00 |

## Step 1: all possible cables

Make an `enum City`, in which each city has a `GeoPlace`. That's a type from JQuanta Common, in `jquanta.common.maps`. Its method `distanceTo` gives you a `Length`.

Then make a list with a `WeightedLink<City, Length>` for every two cities. We dig in a straight line. How many cables are in your list?

Work in `exercises/src/main/java/jquanta/maths/exercises/networks/TheCheapestCable.java`.

<details>
<summary>The answer</summary>

**55**: each of the 11 cities with 10 others, and then divided by 2, because every cable has two ends.

</details>

## Step 2: how many do you need?

How many cables do you need at least, to connect eleven cities? And why is there never a circle in the cheapest network?

<details>
<summary>The answer</summary>

**10**. You start with eleven separate cities. Every cable makes at most one group less, and you want to end with one.

If there is a circle, you can take away one of its cables, and everybody is still connected. So it wasn't the cheapest yet. A network without a circle, in which everything is connected, is called a **tree**.

</details>

You could try all trees. For *n* cities, there are *n*<sup>*n* − 2</sup> of them, says the formula of Cayley. So for eleven cities, that is 11<sup>9</sup>, or 2,357,947,691. For 30 cities, no computer on Earth would ever finish.

## Step 3: be greedy

Try something simple. Always take the shortest cable that is left. Skip it if its two cities are connected already. Stop when everything is connected.

Write a method `cheapest`. How many kilometers do you need?

<details>
<summary>Hint: connected already?</summary>

Give every city its own group number. If you add a cable between two groups, they become one: give everybody in the second group the number of the first one. Two cities with the same number are connected.

</details>

<details>
<summary>The answer</summary>

| Cable | Length |
|---|---|
| Sneek – IJlst | 3.5 km |
| Hindeloopen – Workum | 5.6 km |
| Stavoren – Hindeloopen | 7.2 km |
| Harlingen – Franeker | 8.3 km |
| IJlst – Bolsward | 9.0 km |
| Workum – Bolsward | 11.3 km |
| Bolsward – Harlingen | 13.3 km |
| IJlst – Sloten | 13.5 km |
| Leeuwarden – Franeker | 17.4 km |
| Leeuwarden – Dokkum | 19.6 km |

Together **108.7 km**. If you dig a cable from Leeuwarden to every other city, as in the picture at the top, you need 286 km.

![The same cities, connected by the ten cables of the table](tree.svg)

The library can do it too: `WeightedGraph.undirected(cables).minimumSpanningTree()`. Its total is a `Length`, just like the cables.

</details>

## Step 4: why does that work?

Usually, being greedy is not smart. If you always eat the nicest thing first, dinner ends badly. So why can't you regret a cable here? Try to prove it.

<details>
<summary>Hint</summary>

Suppose that somebody has a cheaper network, *without* your shortest cable. What happens if you add that cable to it?

</details>

<details>
<summary>The answer</summary>

Then there is a circle in it. Take away another cable of that circle. Everybody is still connected, and the network didn't get longer, because your cable was the shortest one of all. So there is always a best network that has the shortest cable in it.

You can repeat this for the next cable. Look at one of the two groups that it connects. Every network needs *some* cable from that group to the rest, and you took the shortest one there is.

</details>

In 1926, a mathematician in what is now the Czech Republic, Otakar Borůvka, was the first one to publish a solution. A friend who worked for a power company had asked him: how do you connect the towns of Moravia to electricity with as little cable as possible? That was long before the first computer.

## Step 5: a digger in the wrong place

One day, somebody digs a hole and cuts one cable. For each of the ten cables: which cities can't reach each other anymore? Is there a cable that you can miss?

<details>
<summary>The answer</summary>

No, not one. In a tree, there is only one way from one city to another. So every cut splits the network into two. The worst one is between Bolsward and Harlingen: then four cities in the north lose the other seven.

`network.graph().bridges()` finds all links that you can't miss, and it finds ten.

The cheapest network is also the weakest one. You saved on everything that you don't need on a normal day.

</details>

## Step 6: a backup

Add cables, so that *one* cut never splits the network. Add as few kilometers as possible. How long is the network now?

<details>
<summary>Hint: how many extra cables?</summary>

Some cities have only one cable, and each of them needs a second one. Which cities are they? So how many extra cables do you need at least?

Then try all groups of two cables. If that doesn't work, try three.

</details>

<details>
<summary>The answer</summary>

Four cities have only one cable: Sneek, Sloten, Stavoren and Dokkum. A cable has two ends, so you need at least two. And two are enough:

- Sloten – Stavoren, 19.5 km
- Sneek – Dokkum, 40.3 km

Now the network is **168.5 km**, so 55% longer than the cheapest one.

</details>

## Step 7: ask the skaters

Is that the shortest *safe* network? Not at all! You kept all ten old cables, but nobody asked you to do that. A ring is safe too: after one cut, you can always go around the other way.

Take the ring of the Elfstedentocht, in the order of the table, and back to Leeuwarden. How long is it, in straight lines? And can you find a shorter ring?

<details>
<summary>The answer</summary>

**157.3 km**, so 11 km shorter than the cheapest tree with a backup! It's 45% longer than the cheapest network, so **about half as much again**. Whoever knows from the start that it must be safe, builds something else than somebody who repairs it later.

And there is no shorter ring. The skaters have been going around in the best possible order all the time. Finding that out is much harder than step 3, because being greedy doesn't work for a ring. Our solution tries all orders, but stops as soon as one gets too long.

</details>

## How sure is this?

- **Exact:** the cheapest network and the shortest ring, for these places and straight lines.
- **From real sources:** where the cities are, and the story of Borůvka.
- **Our choice:** cables in a straight line, and one cut at a time.

**Left out:**

- **Lakes and houses.** Our lines go straight through them. The real tour is longer too, because ice doesn't go in a straight line.
- **Rounded places.** We rounded them to 0.01 degree, so a distance can be up to a kilometer wrong.
- **Two cuts at the same time.** Then the ring falls apart as well.

So a real network would have other lengths. But the choice is real: cheap or safe. Cables for the internet often lie in a ring, for exactly this reason.

## Extra challenges

- **Faster:** in the tree, a message from Stavoren to Sloten goes a long way around. How long is it? And after the backup of step 6?
- **Another shape:** a safe network doesn't have to be a ring. Is there one that is shorter than the ring of the skaters?
- **Your own country:** take ten cities that you know. Look up where they are, and find the cheapest network.
- **Money:** a cable costs less if you dig next to a road that is open anyway. Make a weight that isn't a `Length`. What has to change in your program?

<details>
<summary>Some answers</summary>

- **Faster:** 46.6 km through the tree, and 19.5 km with the backup.
- **Another shape:** no! In a safe network, every city needs at least two cables. So take the two shortest cables of each city, add them all, and divide by 2, because every cable has two ends. No safe network can be shorter than that. With this limit, our program can skip most networks without looking at them. It finds nothing shorter than 157.3 km. So the skaters have the shortest safe network of *any* shape.
- **Money:** almost nothing, if your methods work for every kind of weight, just like the library.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The first solution:** [Borůvka's algorithm](https://en.wikipedia.org/wiki/Bor%C5%AFvka%27s_algorithm) and [Otakar Borůvka](https://en.wikipedia.org/wiki/Otakar_Bor%C5%AFvka) on Wikipedia. Our way in step 3 is the one of Joseph Kruskal, from 1956.
- **Real cables in a ring:** [Self-healing ring](https://en.wikipedia.org/wiki/Self-healing_ring) on Wikipedia.
- **How many trees there are:** [Cayley's formula](https://en.wikipedia.org/wiki/Cayley%27s_formula) on Wikipedia.
- **The eleven cities:** [Elfstedentocht](https://en.wikipedia.org/wiki/Elfstedentocht) on Wikipedia. The places are from the pages of the cities and from [GeoNames](https://www.geonames.org/), which everybody may use under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). We rounded them.

These were the exercises about networks. Did you know that they began with a walk through a city? Read about it in [The bridges of Königsberg](../../level-3/1_the_bridges/the_bridges.md).
