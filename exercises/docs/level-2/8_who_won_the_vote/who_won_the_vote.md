# Who won the vote?

**55 students vote about the school trip, and everybody is honest. Five teachers count the same votes, and find five different winners. Who made a mistake?**

![One ballot box, with arrows to five winners: the aquarium, the beach, the castle, dancing and the escape room](five_winners.svg)

- **Level:** 2, from about 15 years old
- **Maths:** counting in different ways, and what "the most popular" means
- **Java:** an `enum`, loops in loops, an `Optional`, and a simulation
- **You get:** an empty file, and the library to count ballots

There are five plans: the Aquarium, the Beach, the Castle, Dancing and the Escape room. Every student puts all five in order, the best one first. In this table, we only write the first letter of each plan:

| Voters | 1st | 2nd | 3rd | 4th | 5th |
|---|---|---|---|---|---|
| 18 | A | D | E | C | B |
| 12 | B | E | D | C | A |
| 10 | C | B | E | D | A |
| 9 | D | C | E | B | A |
| 4 | E | B | D | C | A |
| 2 | E | C | D | B | A |

So 18 students like the Aquarium best, then Dancing, and so on.

**Guess first:** look at the table. Which plan should win: the **Aquarium**, the **Beach**, the **Castle**, **Dancing** or the **Escape room**? Write it down, and also *why*.

## Step 1: the most votes

Work in `exercises/src/main/java/jquanta/maths/exercises/level2/WhoWonTheVote.java`. Make an `enum Trip` with the five plans, and put the table in [`Ballots`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/voting/Ballots.java) from the library. You need this import: `jquanta.maths.voting.Ballots`.

```java
static final Ballots<Trip> SCHOOL = Ballots.of(Map.of(
        List.of(AQUARIUM, DANCING, ESCAPE_ROOM, CASTLE, BEACH), 18,
        // and the other five
));
```

The first teacher only looks at the first choices: `SCHOOL.firstChoices()` counts them for you. Write a method `mostVotes`, that finds the trip with the most. Which one is it? And how many students have that trip in the *last* place?

<details>
<summary>The answer</summary>

The **Aquarium**, with 18 votes. But 37 of the 55 students like it the least of all! The others only split their votes over four plans.

Many countries choose their parliament like this, in every district. In English, it's called *first past the post*.

</details>

## Step 2: a second round

The second teacher says: the winner should have more than half. So the best two of step 1 go to a second round. Write a method `twoRounds`.

<details>
<summary>Hint</summary>

`ballots.only(...)` gives you the same voters, as if only some trips take part. Everybody below them moves up.

```java
List<Trip> two = ballots.firstChoices().top(2);
Ballots<Trip> secondRound = ballots.only(two::contains);
```

</details>

<details>
<summary>The answer</summary>

The Aquarium and the Beach go to the second round. There, the **Beach** wins with 37 to 18. France chooses its president in this way.

</details>

## Step 3: one leaves every time

The third teacher thinks that it's too early to send three plans home at once. Only the plan with the fewest first choices leaves. Those voters go to their next choice. Then you count again, until there is one left. Write a method `lastOneLeaves`.

<details>
<summary>The answer</summary>

The **Castle** wins.

| Round | A | B | C | D | E |
|---|---|---|---|---|---|
| 1 | 18 | 12 | 10 | 9 | 6 |
| 2 | 18 | 16 | 12 | 9 | |
| 3 | 18 | 16 | 21 | | |
| 4 | 18 | | 37 | | |

In round 1, the Castle was only third. Australia chooses the members of its House of Representatives like this. It's called *instant runoff*.

</details>

## Step 4: points

The fourth teacher wants to use the *whole* ballot. With five plans, your first choice gets 4 points, the second one 3, and the last one 0. Write a method `points`, that gives back a `Tally<Trip>`.

<details>
<summary>The answer</summary>

| Plan | Points |
|---|---|
| Aquarium | 72 |
| Beach | 101 |
| Castle | 107 |
| Dancing | **136** |
| Escape room | 134 |

**Dancing** wins. Jean-Charles de Borda from France published this in 1784.

</details>

## Step 5: two by two

There is one plan left that never won. The fifth teacher lets every plan play a match against every other plan: who likes which of the two better? `ballots.prefer(one, other)` counts the voters who like the first one better.

Is there a plan that wins *all* its matches? Write a method `beatsEverybody`. What should it give back if there is no such plan?

<details>
<summary>Hint: maybe there is nobody</summary>

Don't return `null`: whoever uses your method will forget to check it. An `Optional<Trip>` says in its type that there may be nothing inside. Return `Optional.of(trip)`, or `Optional.empty()`.

</details>

<details>
<summary>The answer</summary>

The **Escape room** beats all others: the Aquarium with 37 to 18, the Beach with 33 to 22, the Castle with 36 to 19, and Dancing with 28 to 27. Yet it has the fewest first choices, and it was the first one to leave in step 3.

This is the way of the Marquis de Condorcet, from 1785.

</details>

So nobody made a mistake. "What do most people want?" isn't one question, but at least five. And whatever you guessed, there is a teacher who agrees with you. Is your reason also the reason of that teacher?

The library can do all of this too, with `SingleWinner` and `Condorcet`. Does it find the same five winners?

## Step 6: rock, paper, scissors

The last way seems very fair. But now three friends vote, only about the Aquarium, the Beach and the Castle:

| Voter | 1st | 2nd | 3rd |
|---|---|---|---|
| Ann | A | B | C |
| Bob | B | C | A |
| Cas | C | A | B |

What does your method say?

<details>
<summary>The answer</summary>

Nothing: the `Optional` is empty. Two of the three like the Aquarium better than the Beach. Two like the Beach better than the Castle. And two like the Castle better than the Aquarium! They go around in a circle, just like the [dice that beat each other](../1_dice_that_beat_each_other/dice_that_beat_each_other.md).

Every friend has a clear order. But all of them together have none. This is the **paradox of Condorcet**.

</details>

How often does that happen? Let 101 voters put three trips in a completely random order, and do that 5000 times. And what if there are more trips?

<details>
<summary>The answer</summary>

With three trips, it happens in about **9%** of the votes. With five trips, it's about 25%, and with ten trips about half.

![A line that goes up from 0% for two trips to almost 50% for ten trips](no_winner.png)

Real voters aren't random. People who like one plan often like the same other plans too. So in real elections with many voters, it is rare: of 189 elections in the United States, only one had such a circle.

</details>

## Step 7: don't tell the truth

The fourth teacher will count, with points. The 12 fans of the beach know that Dancing will win, and that is only their third choice. So they talk about it, and change *one* thing on their ballots: they put Dancing in the last place. What happens?

<details>
<summary>The answer</summary>

Dancing loses 24 points, and has 112 now. The **Escape room** wins with 134 points. That is the second choice of these 12 students. So it helps to lie!

Is there a way to vote where lying never helps? In the 1970s, Allan Gibbard and Mark Satterthwaite proved that there is none, if there are three choices or more. There is one exception, and nobody likes it: one voter decides everything. Only if you draw lots, the proof doesn't work.

</details>

## Try it for real

Let your class choose something with five options, and let everybody write down the whole order. Count in all five ways. Decide *before* you count which one is the real one. Why is that important?

## How sure is this?

- **From real sources:** the numbers of voters in the table, the names of the five ways, and that only one of 189 elections had a circle.
- **Our choice:** the five plans, and the random voters of step 6.

**Left out:**

- **How special this table is.** Nobody voted like this. A mathematician chose these numbers, so that every way gives another winner. With other ballots, several ways can choose the same winner.
- **What else matters.** A simple way is easier to understand and easier to check. That is worth something too.

The counting is exact. But which way is the best one? Maths can't tell you that. It only shows what each way does.

## Extra challenges

- **The castle is closed.** The fourth teacher finds out that the Castle is closed this year. It was only third, so it can't matter. Can it?
- **More than half.** Three voters like the Aquarium best, then the Beach, then the Castle. Two voters like the Beach best, then the Castle, then the Aquarium. So more than half of them like the Aquarium best. Does it win in all five ways?
- **Fewer voters.** Do step 6 again with only 3 voters. Does the circle appear more often, or less?
- **Your own way.** Think of another way to count. For example, everybody may approve as many trips as they want. Who wins, if every voter approves the first two?

<details>
<summary>Some answers</summary>

- **The castle is closed:** without the Castle, the Escape room gets 98 points, and Dancing 93. So now the Escape room wins! A plan that can't win still decides who does.
- **More than half:** no! With points, the Beach wins with 7, and the Aquarium gets only 6. The other four ways choose the Aquarium. The Aquarium is loved by three and hated by two. The Beach is fine for everybody. Who should win?
- **Fewer voters:** less often, in only 5.6% of the votes. You can also count that exactly, because there are 6 × 6 × 6 = 216 cases.
- **Your own way:** with the first two, Dancing gets 27 votes. Then come the Beach with 26, the Castle with 21, and the Aquarium and the Escape room with 18.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Five ways, five winners:** the mathematician Joseph Malkevitch shows these numbers of voters in [The process of electing a president](https://www.ams.org/publicoutreach/feature-column/fcarc-elections), of the American Mathematical Society.
- **The circle, and how often it happens in real elections:** [Condorcet paradox](https://en.wikipedia.org/wiki/Condorcet_paradox) on Wikipedia.
- **The points:** [Borda count](https://en.wikipedia.org/wiki/Borda_count) on Wikipedia.
- **Why lying can always help:** [Gibbard–Satterthwaite theorem](https://en.wikipedia.org/wiki/Gibbard%E2%80%93Satterthwaite_theorem) on Wikipedia.

**Next:** [The best room](../9_the_best_room/the_best_room.md)
