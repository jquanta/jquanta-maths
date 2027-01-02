# The most important page

**You search for "cats", and there are millions of pages. Somebody has to choose which one comes first, without reading them. How?**

![Nine pages with arrows between them, for the links. Six arrows go to the encyclopedia, and none to the cats and the dogs](web.svg)

- **Level:** 2, from about 15 years old
- **Maths:** chance, and a network with one-way links
- **Java:** a `Map`, a simulation, a drawing
- **You get:** an empty file, and the library to make a network

In 1996, two students in California, Larry Page and Sergey Brin, had an idea. If somebody puts a link to your page on theirs, they think that it's worth a visit. So a link is a kind of vote. They built a search engine with it, and called it Google.

But who may vote? And can you cheat?

**Guess first:** in the picture, nobody has a link to the cats or to the dogs. Then the cats get five links, from five new pages that their owner made. The dogs get one link, from the encyclopedia. Which page is more important now: **the cats**, **the dogs**, or **both the same**?

## Step 1: count the links

Here is a very small web:

| Page | Has links to |
|---|---|
| Encyclopedia | News, School |
| News | Encyclopedia, Weather, Videos |
| Weather | News |
| Videos | Shop, Encyclopedia |
| Shop | Videos |
| School | Encyclopedia, Weather |
| Recipes | Encyclopedia, Shop, Videos |
| Cats | Encyclopedia, Videos |
| Dogs | Encyclopedia, Videos |

A link works one way: the cats have a link to the encyclopedia, but the encyclopedia doesn't have one to the cats. So this time you need `Graph.directed(...)`, with a [`Link`](https://github.com/jquanta/jquanta-maths/blob/master/lib/src/main/java/jquanta/maths/graphs/Link.java) for each of them.

How many links go *to* each page? `web.comingFrom(page)` gives you the pages that have one.

Work in `exercises/src/main/java/jquanta/maths/exercises/networks/TheMostImportantPage.java`.

<details>
<summary>The answer</summary>

| Page | Links to it |
|---|---|
| Encyclopedia | 6 |
| Videos | 5 |
| News | 2 |
| Weather | 2 |
| Shop | 2 |
| School | 1 |
| Recipes, Cats, Dogs | 0 |

</details>

## Step 2: a surfer without a plan

Is every vote worth the same? A link from the encyclopedia, which everybody visits, should count for more than one from the dogs. But then you first have to know which pages are important, and that was the question!

Page and Brin found a way out. Think of somebody who surfs without any plan. They click on a random link, and then on a random link on the next page, and so on. On which pages is this surfer most often?

Sometimes, the surfer gets bored, and types the address of a random page. Let that happen in 15% of the steps. In the other 85%, they click on a link.

Write a method `surf` that takes a million steps, and counts how often the surfer is on each page. Give back a `Map<String, Probability>`.

<details>
<summary>Hint: one step</summary>

```java
List<String> choices = random.nextDouble() < 0.85
        ? links.get(here) : pages;
here = choices.get(random.nextInt(choices.size()));
visits.merge(here, 1, Integer::sum);
```

Here, `links` is a `Map` with a list of links for every page. If you make those lists once, before you start, it's much faster.

</details>

<details>
<summary>The answer</summary>

| Page | The surfer is there |
|---|---|
| Encyclopedia | 22.0% |
| News | 21.6% |
| Videos | 18.0% |
| Weather | 12.5% |
| School | 11.0% |
| Shop | 9.8% |
| Recipes, Cats, Dogs | 1.7% each |

This is the **PageRank** of the page. Look at the news: only two pages have a link to it, and still it is almost as important as the encyclopedia. One of the two *is* the encyclopedia, which has only two links to give. The videos have five links, but most of them come from pages that nobody visits.

</details>

## Step 3: why get bored?

Take away one link: the one from the videos to the encyclopedia. Let the surfer never get bored, so they always click. What happens?

<details>
<summary>The answer</summary>

The videos and the shop get 50% each, and all others 0%. These two only have links to each other. So as soon as the surfer is there, they never get out. It's a trap!

With 15% random jumps, the surfer always gets out again. Then the videos have about 32%, and the encyclopedia still has 9%.

</details>

## Step 4: without luck

Your surfer needs a million steps, and is still a little bit wrong. With maths, you can find the exact answer. Give every page the same rank to begin with. Then let every page divide 85% of its rank over its links, and divide the rest over all pages. Do that again and again, until nothing changes anymore.

The library does that: `PageRank.of(web).ranks()`. Compare it with your surfer. Then draw the web with `SimpleDrawing`, with a circle for every page. The more important it is, the larger the circle.

<details>
<summary>Hint: how large?</summary>

If a page is four times as important, make the *area* of the circle four times as large. Then the radius is only twice as large, so use the square root. Otherwise, your drawing exaggerates.

</details>

<details>
<summary>The answer</summary>

The numbers are the same, up to about 0.1%. That's a good sign: two different ways give the same answer.

![The same nine pages, but now the encyclopedia, the news and the videos are the largest, and the recipes, the cats and the dogs are very small](ranks.svg)

</details>

## Step 5: cats against dogs

The owner of the cats wants to be higher up. They make five new pages about nothing, each with one link: to the cats. That is called a **link farm**.

The owner of the dogs writes something really good. The encyclopedia puts one link to it, next to the two that it has already.

Who counts more links? And who has the higher PageRank?

<details>
<summary>The answer</summary>

| | Links | PageRank |
|---|---|---|
| Cats | 5 | 5.6% |
| Dogs | 1 | **7.3%** |

So **the dogs** win. One good link beats five bad ones. Nobody has a link to the farm, so the surfer is almost never there. And a page that nobody visits has no vote to give.

</details>

## Step 6: a larger farm

Pages cost almost nothing. How many does the owner of the cats need, to win from the dogs after all?

And there is a second trick. What if the cats have links to nothing but their five farm pages?

<details>
<summary>The answer</summary>

With **9** pages, the cats are ahead. Every farm page still gets a few visits, from surfers who are bored.

The second trick is even better: with only five pages, the cats get **20%**, and they are the most important page of the whole web! The surfer walks around between the cats and the farm, just like in the trap of step 3.

</details>

So the idea of 1996 is clever, but you can fool it. People really did that, and so Google keeps changing its rules. Now its computers try to recognize farms, and links from there don't count at all. What are the cats worth then?

<details>
<summary>The answer</summary>

Only **1.7%**, exactly what they had when they began. All that work for nothing.

</details>

## How sure is this?

- **Exact:** the ranks of this small web.
- **From real sources:** the idea, the 85%, and what Google does against farms.
- **Our choice:** the nine pages and their links.

**Left out:**

- **The size of the real web.** In a web of only nine pages, a farm of nine is as large as everything else together. The real web has billions of pages, so one farm page is worth almost nothing there. People who cheated made farms of thousands of pages.
- **Everything else that Google looks at.** It still uses PageRank, but also many other things, such as the words on the page and where you are. Most of them are secret, also because of the farms.

So your program shows how the idea works, but it can't tell you which page is first in Google today.

## Extra challenges

- **Another surfer:** what if the surfer is bored in half of the steps? Or only in 1%? Which pages win, and which ones lose?
- **Not only pages:** you can rank everything with one-way links in this way. Take the results of a football competition: the loser of a match "links" to the winner. Is the number one of your PageRank also the champion?
- **A dead end:** make a page without any links. What does your program do? What should it do?

<details>
<summary>Some answers</summary>

- **Another surfer:** the more often they jump, the more equal all pages get. If they jump in half of the steps, the encyclopedia is still first with 18.7%, and the cats go up to 5.6%. With only 1%, the news is first, with 25.4%, and the cats have 0.1%. So the number one depends on how bored you think that people are!
- **A dead end:** `random.nextInt(0)` throws an exception. The surfer can only jump to a random page. That's what the library does too.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The idea, the 85% and the link farms:** [PageRank](https://en.wikipedia.org/wiki/PageRank) on Wikipedia.
- **How Google uses it now:** [The evolution of Google PageRank](https://ahrefs.com/blog/google-pagerank/) by Ahrefs, a company that studies search engines.
- **What Google does against farms:** [Link spam update](https://developers.google.com/search/blog/2022/12/december-22-link-spam-update) by Google, from 2022.

**Next:** [The airport that closes](../5_the_airport_that_closes/the_airport_that_closes.md)
