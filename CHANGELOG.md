# What changed

Every version of JQuanta Maths, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.3.0

Not released yet.

### The exercises

- On many exercise pages, the names of data and of ready-made code are links now. One click shows you the numbers or the code on GitHub.
- All exercises are clearer. Each one starts with a question that you can guess, and tells you how sure the answer is, and what we left out. Most have an extra challenge as well.
- The same birthday has a new step with real birthdays: 62 million babies from the United States. Are all days really equal?
- A computer that can't add has a new step about a stock exchange that lost half of its points by rounding down.
- Secret messages has a new step: how long must a text be, before your computer can break it?
- Shuffle the cards has a new step, with a proof that five shuffles are not enough.
- Rabbits and foxes has a new step with hunters. They shoot rabbits, and still there are more of them. Why?
- The exercises about statistics and networks have answers for the extra challenges now. Is the ring of the Elfstedentocht the shortest safe network of any shape? How much does armor on an engine help? And how many students must you ask in a school of 800?
- A secret that everybody may see tells you about the largest numbers that people have cracked, in 2026.

### Uses

- JQuanta Common 0.7.0. The charts and animations work as before.

## 0.2.0 (29 December 2026)

Seven exercises about color, six about statistics, six about networks, six about information, two about voting and fair shares, three about queues and the best choice, and the first types that only maths needs.

### The exercises

- Seven new exercises about color: light and paint, contrast, color blindness, rainbow maps, warm and cold light, the same orange in every factory, and how JPEG makes a photo smaller. One is for level 1, three are for level 2 and three are for level 3.
- Six new exercises about statistics: the mean and the median, polls, Simpson's paradox, survivorship bias, regression to the mean, and testing too many things. One is for level 1, four are for level 2 and one is for level 3.
- Two new exercises for level 2: Who won the vote?, in which five ways to count the same votes give five winners, and The best room, about sharing the rent so that nobody is jealous.
- Six new exercises about networks: why your friends have more friends than you, small worlds, a road that makes everybody late, PageRank, airports that close, and the cheapest cable. Two are for each level.
- Six new exercises about information: check digits, the strength of a password, twenty questions, Huffman codes, messages that repair themselves, and the radio of Voyager. Two are for each level.
- Three new exercises about queues and the best choice, one for each level: When do you stop looking?, about the moment to say yes, The best load, about a van with two limits and parcels on bikes, and The queue that explodes, about why a little busier can mean waiting twice as long. There are 44 exercises now.
- The page about charts and drawings also explains `SimplePicture`.

### The website

- Each level on the homepage also has links to the exercises about color, statistics, networks and information for that age.
- [For teachers](https://jquanta.dev/maths/docs/for_teachers.html) shows which topics the exercises cover, and which ones are not there yet. What is the same for every subject moved to [For teachers and parents](https://jquanta.dev/docs/for_teachers.html).

### The library

- The library is on Maven Central now, as `dev.jquanta:jquanta-maths`, so you can use it in your own program.
- The first types in `lib`, for color: `Rgb`, `LinearRgb`, `Hsl`, `Cmyk`, `YCbCr`, `Oklab`, `Lab`, `Luminance`, `ContrastRatio`, `DeltaE` and `Kelvin`. Each way to write a color has its own type, so you can't mix them up.
- `SimplePicture` shows colors, words and pictures made of pixels in a window.
- Statistics that knows its units, in `jquanta.maths.stats`. A `Sample` of lengths has a mean, a median and a standard deviation that are lengths too. `ConfidenceInterval` and `Bootstrap` tell how sure you can be, `Correlation` and `LinearFit` compare two samples, and `WelchTest` tells if a difference can be luck. Every chance is a `Probability`.
- Elections and fair shares, in `jquanta.maths.voting`. `DivisorMethod` and `QuotaMethod` turn a `Tally` of votes into `Seats`, with the methods of D'Hondt, Sainte-Laguë, Hare, Droop, Huntington and Hill, and the one of Denmark. `SingleWinner`, `Condorcet` and `SingleTransferableVote` count `Ballots`. `WeightedVote` tells how much power each member has. `RentDivision` and `AdjustedWinner` share things without envy. If there is a tie, you get a `TieException`, and never a silent choice.
- Networks, in `jquanta.maths.graphs`. A `Graph` tells how many steps it takes to get somewhere, and what falls apart if you take something away. In a `WeightedGraph`, every link has a `Length`, a `Duration` or another quantity, and it finds the shortest `Path` and the cheapest way to connect everything. `PageRank` and `Centrality` tell who is important.
- Messages, in `jquanta.maths.information`. `Information` is an amount in bits, and a `Distribution` tells how much every symbol surprises you. A `HuffmanCode` makes `Bits` shorter. A `NoisyChannel` makes mistakes in them, and a `RepetitionCode` or a `HammingCode` repairs those.
- Queues, in `jquanta.maths.queues`. A `WaitingLine` tells how long people wait, for one server or for hundreds. How often they come is a `Frequency`, and how long it takes to help them is a `Duration`.
- The best choice, in `jquanta.maths.optimization`. A `LinearProgram` finds the most or the least, if there are limits. Every limit has its own unit, so you can't mix up kilograms and cubic meters.

### Uses

- JQuanta Common 0.6.1, so you can also use `HistogramAnimation` and the other new animations. The library uses it as well now, for the statistics, together with DJUnits and Apache Commons Statistics.
- You no longer need to install Maven. `./mvnw test`, or `.\mvnw test` on Windows, gets it for you and checks that everything works.

## 0.1.0 (23 December 2026)

The first version: 14 exercises.

### The exercises

- 14 exercises: 5 in level 1 (from about 13 years old), 7 in level 2 (from about 15) and 2 in level 3 (from about 17).
- In maths, you make your own types. After that, they come from a library: `Fraction` and `Probability` are in JQuanta Common.
- The answers and their tests are on the branch `solutions`.

### Uses

- Java 25, and JQuanta Common 0.3.0 for the charts, fractions and chances.
