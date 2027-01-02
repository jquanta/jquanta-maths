# Close a road

**A city builds a new road, a really fast one. From that day on, everybody comes home later. Nobody drives slower or takes a wrong turn. How can that happen?**

![Four places: home, north, south and work. Two narrow roads and two wide roads between them, and a short new bridge from north to south](map.svg)

- **Level:** 2, from about 15 years old
- **Maths:** networks, and what happens if everybody chooses the best for themselves
- **Java:** types with units, `record`, a loop until nothing changes
- **You get:** an empty file, and the library to find the fastest way

Every morning, 4000 people drive from home to work. There are two routes, one through the north and one through the south. Both have a narrow road and a wide road:

- **A narrow road** gets slower with every car. It takes 1 minute for every 100 cars on it.
- **A wide road** is longer, and always takes 45 minutes. It has room for everybody.

The route through the north has the narrow road first. The one through the south has the wide road first. The new road is a bridge between the north and the south.

**Guess first:** on a quiet Sunday, only 2000 people drive to work. What does the new bridge do to their time: **longer**, **no difference** or **shorter**?

## Step 1: roads with a time

Make an `enum Place` with `HOME`, `NORTH`, `SOUTH` and `WORK`, and a type `Road`. A road goes from one place to another, and it has a method `time(int cars)`, that gives back a `Duration`.

Why is a `Duration` better than a number here?

Work in `exercises/src/main/java/jquanta/maths/exercises/networks/CloseARoad.java`.

<details>
<summary>The answer</summary>

```java
record Road(Place from, Place to,
            Duration empty, Duration perCar) {

    Duration time(int cars) {
        return empty.add(perCar.scaleBy(cars));
    }
}
```

There are cars *and* minutes in this exercise, and both are numbers. With a `Duration`, you can't add 4000 cars to 45 minutes. And nobody has to guess if it was minutes or seconds.

</details>

First without a program: what is the best way to divide the 4000 drivers over the two routes? How long does everybody drive then?

<details>
<summary>The answer</summary>

Half and half. The narrow road takes 2000 / 100 = 20 minutes, and the wide one 45. Together that's **65 minutes**, for everybody.

</details>

## Step 2: everybody for themselves

Nobody divides the drivers in real life. Everybody chooses their own route, and wants to be home as soon as possible.

Let all 4000 drivers begin in the north. Then look at them one by one. Is there a faster route for this driver, if all others stay where they are? Then this driver changes. Repeat that, until nobody wants to change anymore. Where do they end up?

<details>
<summary>Hint: the fastest route</summary>

The library finds it for you. Make a [`WeightedLink`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/graphs/WeightedLink.java) for every road, with the time as its weight:

```java
Path<Place, Duration> best = WeightedGraph.directed(links)
        .shortestPath(HOME, WORK).orElseThrow();
```

*Directed* means that the links work one way only. `best.nodes()` is the route, and `best.weight()` is a `Duration` again.

Don't forget that a driver who comes to a new road is one car more on that road.

</details>

<details>
<summary>The answer</summary>

2000 in the north and 2000 in the south. So everybody drives **65 minutes**, and nobody can do better alone. Without a plan, they found the best solution by themselves!

When nobody can do better alone, it's called a *Nash equilibrium*, after the American mathematician John Nash.

</details>

## Step 3: the shortcut

The city builds a bridge from the north to the south. It takes only 1 minute, however many cars there are. How long do you think everybody drives now?

Add the road, and do step 2 again.

<details>
<summary>The answer</summary>

**81 minutes**. All 4000 drivers now take the route with two narrow roads: 40 + 1 + 40. That is **16 minutes longer** than before the bridge.

</details>

Is that really the end? Somebody could still go the old way. Why doesn't anybody do that?

<details>
<summary>The answer</summary>

The old route now takes 40 + 45 = 85 minutes, so it's even slower. Everybody makes the best choice, and everybody loses.

This is **Braess's paradox**. The German mathematician Dietrich Braess described it in 1968.

</details>

## Step 4: can't we just agree?

Everybody promises not to use the bridge. Half of them go through the north, half through the south, and it takes 65 minutes again. Now *one* driver breaks the promise. How long does this driver need?

<details>
<summary>The answer</summary>

20 + 1 + 20 = **41 minutes**, so 24 minutes less! And the others hardly notice it, because one car more makes only 0.01 minute difference.

So tomorrow, a few others do the same. And the day after tomorrow, nobody keeps the promise anymore. The only thing that really helps is closing the bridge.

</details>

## Step 5: how many cars?

Is the bridge always a bad idea? Do it with 500 drivers, with 1000, and so on until 10,000. Draw a [chart](../../charts_and_drawings.md) with the time with and without the bridge.

<details>
<summary>The answer</summary>

![Two lines that cross at almost 3000 drivers. Before that, the shortcut is faster. After that, it is slower, until the lines meet at almost 9000 drivers](drivers.png)

- **Fewer than about 2900 drivers:** the bridge helps. With 2000 drivers, it takes 41 minutes instead of 55. So on a quiet Sunday, it is **shorter**.
- **From about 2900 to 8800 drivers:** the bridge makes it worse for everybody.
- **More than 8800 drivers:** the bridge doesn't matter anymore. The narrow roads are so full that nobody wants to take two of them.

So whoever tests a new road on a quiet day, finds out nothing about the busy ones.

</details>

## In real life

- **Stuttgart, 1969:** the city built new roads, but the traffic only got better after a part of a new road was closed again.
- **New York, 1990:** on Earth Day, 42nd Street was closed. Everybody expected chaos, but there were fewer traffic jams than usual.
- **Seoul:** the city took away a highway through the center and got its river back. The traffic around it went faster.

## How sure is this?

- **Exact:** the minutes, for these five roads.
- **From real sources:** the paradox and the three cities.
- **Our choice:** the bridge of 1 minute, and drivers who know everything.

**Left out:**

- **Wide roads that get full.** In real life, they get slower too.
- **What people don't know.** Nobody knows the time of every route before they leave.
- **People who don't drive.** If it takes too long, some of them stay at home or take the train.

So nobody can prove that a real city got faster *only* because of a closed road. In all three cities, more things changed at the same time, or it was only for one day. But it's not a rare trick with special numbers either. In 1983, two scientists calculated that in their model, a random new road makes it worse about as often as not.

## Extra challenges

- **A toll:** the bridge stays open, but you have to pay. How many minutes must the toll be worth to a driver, so that the bridge doesn't harm anybody?
- **A better narrow road:** the city makes the narrow roads twice as fast, and keeps the bridge. Is everybody happy now? What if there are twice as many cars after a year?
- **Your own city:** make a network with more places. Try to find a road that you should close.

<details>
<summary>Some answers</summary>

- **A toll:** 24 minutes is enough. Then the bridge takes 41 + 24 = 65 minutes for the first driver, just as long as the old way.
- **A better narrow road:** yes, everybody is happy. With 4000 drivers, it takes 41 minutes now, and it would take 55 without the bridge. But with 8000 drivers, it takes 81 minutes again, just as before all the work. And without the bridge, it would take only 65.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The paradox, and the three cities:** [Braess's paradox](https://en.wikipedia.org/wiki/Braess%27s_paradox) on Wikipedia. It uses almost the same numbers as we do.
- **More about it:** [Removing roads and traffic lights speeds urban travel](https://www.scientificamerican.com/article/removing-roads-and-traffic-lights/) in Scientific American.
- **When nobody can do better alone:** [Nash equilibrium](https://en.wikipedia.org/wiki/Nash_equilibrium) on Wikipedia.

**Next:** [The most important page](../4_the_most_important_page/the_most_important_page.md)
