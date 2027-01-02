# The average income

**In this street, people earn half a million euros a year, on average. But nobody there is rich, except one. What is wrong with the average?**

![A row of nine small houses and one very large villa. A line for the mean is far above all the small houses](street.svg)

- **Level:** 1, from about 13 years old
- **Maths:** the mean and the median
- **Java:** your own type with `record`, a list, sorting
- **You get:** an empty file

You read it in the news all the time: the average income, the average price of a house, the average wealth. It sounds like what a normal person has. Often it isn't. In this exercise, you find out when you can trust an average, and what you can use instead.

**Guess first:** suppose that everybody in the Netherlands puts everything they own together, and shares it equally. Now look at a household in the middle: half of the others own more, and half own less. How much does it own today, compared with that equal share: **about as much**, **about three quarters** or **less than half**?

## Step 1: a type for an income

In a street are nine houses. This is what the people earn in a year. We invented the numbers:

36,000 · 24,000 · 47,000 · 31,000 · 53,000 · 28,000 · 39,000 · 33,000 · 42,000 euros

Make a type `Income`, in whole euros. Which incomes are impossible? Then put all nine in a list.

Work in `exercises/src/main/java/jquanta/maths/exercises/statistics/TheAverageIncome.java`.

<details>
<summary>The answer</summary>

You can't earn less than nothing, so your type refuses that.

```java
record Income(long euros) {

    Income {
        if (euros < 0) {
            throw new IllegalArgumentException(
                    "An income is 0 or more, not " + euros);
        }
    }
}
```

</details>

## Step 2: the average

There is more than one kind of average. The best known is the **mean**: put all the money together, and give everybody the same. Write a method `mean`, that gets a list of incomes and gives back an `Income`.

<details>
<summary>The answer</summary>

```java
static Income mean(List<Income> incomes) {
    long sum = 0;
    for (Income income : incomes) {
        sum += income.euros();
    }
    return new Income(Math.round((double) sum / incomes.size()));
}
```

The mean is **37,000 euros**. That looks right: five people earn less, and four earn more.

</details>

## Step 3: a new neighbor

A football player buys the empty house at the end of the street. The football player earns 5,000,000 euros a year. Guess first: what is the mean now? How many of the ten people earn less than that?

<details>
<summary>The answer</summary>

The mean is **533,300 euros**. And 9 of the 10 people earn less, so **90%** is "below average".

Nobody in the street earns anything like 533,300 euros. The mean is right, but it doesn't describe anybody.

</details>

## Step 4: the one in the middle

Here is another kind of average. Put everybody in a row, from the lowest income to the highest, and take the one in the middle. That is the **median**. With an even number of people, there are two in the middle: take the mean of those two.

Write a method `median`. What is it before and after the football player comes?

<details>
<summary>Hint: sorting</summary>

`incomes.stream().sorted().toList()` gives you a new, sorted list. But Java has to know which of two incomes comes first. So your type needs this:

```java
record Income(long euros) implements Comparable<Income> {

    @Override
    public int compareTo(Income other) {
        return Long.compare(euros, other.euros);
    }
}
```

</details>

<details>
<summary>The answer</summary>

```java
static Income median(List<Income> incomes) {
    List<Income> row = incomes.stream().sorted().toList();
    int middle = row.size() / 2;
    if (row.size() % 2 == 1) {
        return row.get(middle);
    }
    return mean(List.of(row.get(middle - 1), row.get(middle)));
}
```

Before, it is **36,000 euros**, and after, it is **37,500 euros**. The football player hardly changes it.

</details>

Now draw a [chart](../../charts_and_drawings.md). Let the new neighbor earn from 0 to a million euros. What happens to the mean and to the median?

<details>
<summary>The answer</summary>

![The line of the mean goes up all the time, from 33 to 133 thousand euros. The line of the median stops at 37.5 thousand euros](mean_median.png)

The mean goes up with every euro. The median stops: it only looks at *who* is in the middle, and not at how much the richest one earns.

</details>

## Step 5: can this happen with your height?

You made the mean and the median yourself, so from now on you may use the library. A [`Sample`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/stats/Sample.java) is a list of measured values that belong together. It knows the unit, so the mean of lengths is a `Length`:

```java
Sample<Length> heights = Sample.of(
        new Length(171, Length.Unit.cm),
        new Length(158, Length.Unit.cm));
System.out.println(heights.mean());
System.out.println(heights.median());
```

The nine people in the street are 171, 158, 186, 165, 178, 162, 174, 168 and 181 cm tall. Now Robert Wadlow comes to live there: with 272 cm, he was the tallest person ever measured. What do the mean and the median do now?

<details>
<summary>The answer</summary>

| | Mean | Median |
|---|---|---|
| Nine people | 171.4 cm | 171.0 cm |
| With Robert Wadlow | 181.5 cm | 172.5 cm |

Even the tallest person ever changes the mean by only 10 cm. Nobody can be a hundred times as tall as you. But somebody can earn a hundred times as much. So for heights, the mean is fine. For money, look at the median too.

</details>

## Step 6: a real country

These are the real numbers of the Netherlands, for 2024:

- All households *together* have 2754 billion euros. That is everything they own, such as a house and savings. What they still have to pay back is taken off.
- There are 8.3 million households.
- The household in the middle has 135,500 euros.

How much is the mean? And how many times the median is that?

<details>
<summary>The answer</summary>

The mean is about **332,000 euros**, and that's **2.4 times** as much as the median. The household in the middle has only 41% of the equal share, so **less than half**. Most households have much less than the average.

For income, the difference is smaller. The mean is 41,900 euros and the median is 36,500 euros.

</details>

## Step 7: which one should you use?

Choose the mean or the median:

1. You want to know if a normal family can buy a house in your town.
2. A town wants to know how much tax it gets from all houses together.
3. Your teacher wants to know if the test was too difficult.

<details>
<summary>The answer</summary>

1. The **median**. A few villas don't change it.
2. The **mean**. Times the number of houses, it gives exactly what all houses are worth together. The median can't do that.
3. Look at **both**. If they are far apart, something special is going on. Maybe a few students didn't understand the question at all.

Neither of them lies. But if somebody only tells you "the average", ask which one it is.

</details>

## How sure is this?

- **Exact:** the mean and the median of the street.
- **From real sources:** the numbers of the Netherlands, and how tall Robert Wadlow was.
- **Our choice:** the street, its people and the football player.

**Left out:**

- **What things are worth.** Nobody knows exactly what a house or a company is worth, until somebody buys it.
- **How many people share it.** A family of five needs more money than one person. Statistics Netherlands corrects the incomes for that. In our street, we didn't.
- **A bad year.** Somebody with their own company can lose money, and earn *less* than nothing. Our type `Income` refuses that.

The real numbers for 2024 can still change a little. But the mean wealth is more than twice the median, and a small change doesn't alter that.

## Extra challenges

- **Almost everybody above average:** can 9 out of 10 people earn *more* than the mean? Find ten incomes for that.
- **More legs than average:** why do almost all people have more legs than the average person?
- **The middle half:** a `Sample` also has `iqr()`, which tells how wide the middle half of the values is. Compare it with `stdDev()`, before and after the football player. Use `Sample.ofNumbers(...)` for the money.

<details>
<summary>Some answers</summary>

- **Almost everybody above average:** yes. For example, nine people earn 40,000 euros, and one earns nothing. The mean is 36,000.
- **More legs than average:** a few people have one leg or none, and almost nobody has three. So the mean is a tiny bit less than 2.
- **The middle half:** it is 11,000 euros wide before the football player comes, and 14,250 euros after. But `stdDev()`, which tells how far the values usually are from the mean, goes from about 9,300 to about 1,570,000 euros! So `iqr()` belongs with the median: one very rich neighbor hardly changes it.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Income and wealth in the Netherlands:** [Materiële welvaart](https://www.cbs.nl/nl-nl/visualisaties/monitor-brede-welvaart-en-de-sustainable-development-goals/verdeling/verdeling-materiele-welvaart) by Statistics Netherlands (in Dutch). It has the medians, the mean income, and the total wealth. We calculated the mean wealth.
- **The tallest person:** [Robert Wadlow](https://en.wikipedia.org/wiki/Robert_Wadlow) on Wikipedia.

**Next:** [Ask a thousand people](../2_ask_a_thousand/ask_a_thousand.md)
