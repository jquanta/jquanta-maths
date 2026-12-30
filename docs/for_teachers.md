# For teachers: choose a maths exercise

**Forty-four exercises in which students discover maths by programming it. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers and parents](https://jquanta.dev/docs/for_teachers.html) has everything that is the same for every subject: how you can help, how to install it, and what the three levels mean.

**On this page:** [Where to start](#where-to-start) · [What is different in maths](#what-is-different-in-maths) · [What it covers](#what-it-covers) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## Where to start

- **They are new to Java:** no exercise here starts with a program that is almost finished. Begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. After that, do Three doors: it starts with an empty file, but the page helps with every step. In The same birthday, the methods are there already, and students only fill them in.
- **They know some Java:** choose what fits your lesson. The exercises about color, statistics, networks and information can start anywhere.

## What is different in maths

In the other subjects, Java checks the units. Maths mostly has no units, so here students make **their own types**, and decide what can't exist: a chance of 120%, a fraction with a zero at the bottom, or a deck with 51 cards. To write such a rule down, they first have to find out what a chance or a fraction really is.

A type that they have made once, such as `Probability`, they get from the library after that.

Several exercises first try something many thousands of times, and then ask for the *reason*. So students see the difference between an answer that is probably right, and one that you can prove.

## What it covers

The topics in this table are close to those of the [IB Diploma](https://www.ibo.org/globalassets/new-structure/programmes/dp/pdfs/sb_maths_analysis_en.pdf), because schools in many countries use it. Your own curriculum may put them in another order. An exercise shows one part of a topic, and doesn't replace a chapter. Networks, information, queues, voting, secret codes and color are extra: many schools don't teach them.

| Topic | Exercises | In the library |
|---|---|---|
| Numbers and fractions | [A computer that can't add](../exercises/docs/level-1/3_a_computer_that_cant_add/a_computer_that_cant_add.md), [How many teeth?](../exercises/docs/level-2/6_how_many_teeth/how_many_teeth.md) | `Fraction`, from JQuanta Common |
| Prime numbers and secret codes | [Secret messages](../exercises/docs/level-1/4_secret_messages/secret_messages.md), [A secret that everybody may see](../exercises/docs/level-3/2_a_public_secret/a_public_secret.md) |  |
| Geometry and angles | [Draw a star](../exercises/docs/level-1/5_draw_a_star/draw_a_star.md), [Find pi with random dots](../exercises/docs/level-2/4_find_pi/find_pi.md), [The map that lies](../exercises/docs/color/4_the_map_that_lies/the_map_that_lies.md) |  |
| Chance | [Three doors](../exercises/docs/level-1/1_three_doors/three_doors.md), [The same birthday](../exercises/docs/level-1/2_the_same_birthday/the_same_birthday.md), [Dice that beat each other](../exercises/docs/level-2/1_dice_that_beat_each_other/dice_that_beat_each_other.md), [The game that stopped](../exercises/docs/level-2/2_the_game_that_stopped/the_game_that_stopped.md), [Is the test right?](../exercises/docs/level-2/3_is_the_test_right/is_the_test_right.md), [Shuffle the cards](../exercises/docs/level-2/5_shuffle_the_cards/shuffle_the_cards.md), [When do you stop looking?](../exercises/docs/level-1/6_when_do_you_stop_looking/when_do_you_stop_looking.md) | `Probability`, from JQuanta Common |
| Statistics | [The average income](../exercises/docs/statistics/1_the_average_income/the_average_income.md), [Ask a thousand people](../exercises/docs/statistics/2_ask_a_thousand/ask_a_thousand.md), [Better or worse?](../exercises/docs/statistics/3_better_or_worse/better_or_worse.md), [The planes that came back](../exercises/docs/statistics/4_the_planes_that_came_back/the_planes_that_came_back.md), [Does the camera work?](../exercises/docs/statistics/5_does_the_camera_work/does_the_camera_work.md), [Twenty tries](../exercises/docs/statistics/6_twenty_tries/twenty_tries.md), [The same orange](../exercises/docs/color/6_the_same_orange/the_same_orange.md) | `Sample`, `ConfidenceInterval`, `Correlation`, `LinearFit`, `WelchTest` |
| Change, and adding up small pieces | [Rabbits and foxes](../exercises/docs/level-2/7_rabbits_and_foxes/rabbits_and_foxes.md), [A cozy lamp](../exercises/docs/color/5_a_cozy_lamp/a_cozy_lamp.md) |  |
| Powers and ratios | [Light and paint](../exercises/docs/color/1_light_and_paint/light_and_paint.md), [Can you read this?](../exercises/docs/color/2_can_you_read_this/can_you_read_this.md) | `Rgb`, `Luminance`, `ContrastRatio` |
| Matrices | [One in twelve](../exercises/docs/color/3_one_in_twelve/one_in_twelve.md), [A smaller photo](../exercises/docs/color/7_a_smaller_photo/a_smaller_photo.md) | `LinearRgb`, `YCbCr` |
| Networks and proofs | [The bridges of Königsberg](../exercises/docs/level-3/1_the_bridges/the_bridges.md), [More friends than you](../exercises/docs/networks/1_more_friends_than_you/more_friends_than_you.md), [Six steps away](../exercises/docs/networks/2_six_steps_away/six_steps_away.md), [Close a road](../exercises/docs/networks/3_close_a_road/close_a_road.md), [The most important page](../exercises/docs/networks/4_the_most_important_page/the_most_important_page.md), [The airport that closes](../exercises/docs/networks/5_the_airport_that_closes/the_airport_that_closes.md), [The cheapest cable](../exercises/docs/networks/6_the_cheapest_cable/the_cheapest_cable.md) | `Graph`, `WeightedGraph`, `Path`, `PageRank`, `Centrality` |
| Information: logarithms, codes and mistakes | [One wrong digit](../exercises/docs/information/1_one_wrong_digit/one_wrong_digit.md), [How strong is a password?](../exercises/docs/information/2_how_strong_is_a_password/how_strong_is_a_password.md), [Twenty questions](../exercises/docs/information/3_twenty_questions/twenty_questions.md), [One dot for E](../exercises/docs/information/4_one_dot_for_e/one_dot_for_e.md), [A message that repairs itself](../exercises/docs/information/5_a_message_that_repairs_itself/a_message_that_repairs_itself.md), [Whispers from Voyager](../exercises/docs/information/6_whispers_from_voyager/whispers_from_voyager.md) | `Information`, `Distribution`, `Bits`, `HuffmanCode`, `NoisyChannel`, `RepetitionCode`, `HammingCode` |
| Inequalities, and the best choice | [The best load](../exercises/docs/level-2/10_the_best_load/the_best_load.md) | `LinearProgram` |
| Queues | [The queue that explodes](../exercises/docs/level-3/3_the_queue_that_explodes/the_queue_that_explodes.md) | `WaitingLine` |
| Voting, and what is fair | [Who won the vote?](../exercises/docs/level-2/8_who_won_the_vote/who_won_the_vote.md), [The best room](../exercises/docs/level-2/9_the_best_room/the_best_room.md) | `Tally`, `Seats`, `Ballots`, `SingleWinner`, `Condorcet`, `WeightedVote`, `RentDivision`, `AdjustedWinner` |
| **Not yet** | Graphs of functions, quadratic equations, sequences, rules for derivatives and integrals, complex numbers |  |

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question. Some of the Java in the table comes later, such as the recursion in The game that stopped and the interface in Find pi. Seven exercises about [color](#color-one-subject-for-all-ages), six about [statistics](#statistics-right-numbers-that-fool-you), six about [networks](#networks-everything-is-connected) and six about [information](#information-messages-that-arrive) have their own tables.

### Level 1: from about 13 years old

| Exercise | Maths | Java | Stop after |
|---|---|---|---|
| [1. Three doors](../exercises/docs/level-1/1_three_doors/three_doors.md) | Chance, percentages | `enum`, `record`, `while` | Step 5 |
| [2. The same birthday](../exercises/docs/level-1/2_the_same_birthday/the_same_birthday.md) | Chance, counting pairs | A `Set`, a chart, types that exist already | Step 4 |
| [3. A computer that can't add](../exercises/docs/level-1/3_a_computer_that_cant_add/a_computer_that_cant_add.md) | Fractions | A type that can calculate | Step 4 |
| [4. Secret messages](../exercises/docs/level-1/4_secret_messages/secret_messages.md) | Counting in a circle, how often letters occur | `char`, loops, two types that you can't mix up | Step 4 |
| [5. Draw a star](../exercises/docs/level-1/5_draw_a_star/draw_a_star.md) | Angles, simplifying fractions. Sine and cosine are given | A loop, a type with methods that give back a new one | Step 4 |
| [6. When do you stop looking?](../exercises/docs/level-1/6_when_do_you_stop_looking/when_do_you_stop_looking.md) | Chance, choosing between two goals | A type that keeps a secret, a list, a simulation | Step 4 |

### Level 2: from about 15 years old

| Exercise | Maths | Java | Stop after |
|---|---|---|---|
| [1. Dice that beat each other](../exercises/docs/level-2/1_dice_that_beat_each_other/dice_that_beat_each_other.md) | Chance, what an order is | A list in a type, sorting | Step 3 |
| [2. The game that stopped](../exercises/docs/level-2/2_the_game_that_stopped/the_game_that_stopped.md) | Expected value, fractions | Recursion, a `Map` as a memory | Step 3 |
| [3. Is the test right?](../exercises/docs/level-2/3_is_the_test_right/is_the_test_right.md) | Conditional probability, Bayes' rule | A simulation, a chart | Step 3 |
| [4. Find pi with random dots](../exercises/docs/level-2/4_find_pi/find_pi.md) | Area of a circle, Pythagoras, how precise an answer is | An interface, a lambda | Step 3 |
| [5. Shuffle the cards](../exercises/docs/level-2/5_shuffle_the_cards/shuffle_the_cards.md) | Counting orders, what random means | `enum`, very large numbers | Step 5 |
| [6. How many teeth?](../exercises/docs/level-2/6_how_many_teeth/how_many_teeth.md) | Ratios, continued fractions | Two types that look the same, loops, lists | Step 4 |
| [7. Rabbits and foxes](../exercises/docs/level-2/7_rabbits_and_foxes/rabbits_and_foxes.md) | Rates of change, small steps in time, how mistakes grow | Your own type, loops, lists, charts | Step 4 |
| [8. Who won the vote?](../exercises/docs/level-2/8_who_won_the_vote/who_won_the_vote.md) | Counting in five ways, a paradox | `enum`, loops in loops, `Optional`, a simulation | Step 5 |
| [9. The best room](../exercises/docs/level-2/9_the_best_room/the_best_room.md) | Inequalities, trying all possibilities, fractions | Types that refuse mistakes, loops in loops | Step 4 |
| [10. The best load](../exercises/docs/level-2/10_the_best_load/the_best_load.md) | Inequalities, straight lines, corners | Types with units, loops in loops, a list of lists | Step 4 |

### Level 3: from about 17 years old

| Exercise | Maths | Java | Stop after |
|---|---|---|---|
| [1. The bridges of Königsberg](../exercises/docs/level-3/1_the_bridges/the_bridges.md) | Graphs, a proof that something is impossible | Sets, recursion, testing one method with another | Step 3 |
| [2. A secret that everybody may see](../exercises/docs/level-3/2_a_public_secret/a_public_secret.md) | Prime numbers, powers, modular arithmetic | Very large numbers, two types that you can't mix up | Step 4 |
| [3. The queue that explodes](../exercises/docs/level-3/3_the_queue_that_explodes/the_queue_that_explodes.md) | Exponential distribution, a balance, a geometric series | A simulation, types with units | Step 3 |

### Color: one subject for all ages

These seven belong together, and also fit in a lesson about art, physics or computer science. Later ones use types from earlier ones, but the library has those as well, so students can start anywhere.

| Exercise | Level | Maths | Java | Stop after |
|---|---|---|---|---|
| [1. Light and paint](../exercises/docs/color/1_light_and_paint/light_and_paint.md) | 1 | Adding, multiplying, parts between 0 and 1 | A type with methods that give back a new one | Step 4 |
| [2. Can you read this?](../exercises/docs/color/2_can_you_read_this/can_you_read_this.md) | 2 | Powers, ratios | Two types that you can't mix up, a list | Step 5 |
| [3. One in twelve](../exercises/docs/color/3_one_in_twelve/one_in_twelve.md) | 2 | A matrix, comparing all pairs | A type in a type, a `Map`, a loop in a loop | Step 4 |
| [4. The map that lies](../exercises/docs/color/4_the_map_that_lies/the_map_that_lies.md) | 2 | Pythagoras in three directions, a straight line between two points | An interface, a lambda | Step 5 |
| [5. A cozy lamp](../exercises/docs/color/5_a_cozy_lamp/a_cozy_lamp.md) | 3 | Powers of *e*, adding up small pieces, three equations with three unknowns | Methods as values, default methods | Step 4 |
| [6. The same orange](../exercises/docs/color/6_the_same_orange/the_same_orange.md) | 3 | Distances, chance, why "looks the same" isn't transitive | Simulation, `equals` and its promise | Step 4 |
| [7. A smaller photo](../exercises/docs/color/7_a_smaller_photo/a_smaller_photo.md) | 3 | A matrix, averages, cosines, rounding | Bytes, arrays in arrays | Step 3 |

### Statistics: right numbers that fool you

These six also fit in a lesson about society, health or the news. Every number in them is right, and still it is easy to draw the wrong conclusion. Students can start anywhere. The library has a `Sample`, that calculates a mean or a median with its unit.

| Exercise | Level | Maths | Java | Stop after |
|---|---|---|---|---|
| [1. The average income](../exercises/docs/statistics/1_the_average_income/the_average_income.md) | 1 | The mean and the median | A type that you can sort, a list | Step 4 |
| [2. Ask a thousand people](../exercises/docs/statistics/2_ask_a_thousand/ask_a_thousand.md) | 2 | Chance, the margin of error | A simulation, a histogram | Step 4 |
| [3. Better or worse?](../exercises/docs/statistics/3_better_or_worse/better_or_worse.md) | 2 | Percentages, weighted averages | A type in a type | Step 4 |
| [4. The planes that came back](../exercises/docs/statistics/4_the_planes_that_came_back/the_planes_that_came_back.md) | 2 | Parts of a whole, what is missing | `enum`, lists, a simulation | Step 3 |
| [5. Does the camera work?](../exercises/docs/statistics/5_does_the_camera_work/does_the_camera_work.md) | 2 | Averages, luck, a line through points | A simulation, sorting | Step 4 |
| [6. Twenty tries](../exercises/docs/statistics/6_twenty_tries/twenty_tries.md) | 3 | The p-value, testing many things | Types with units, shuffling | Step 4 |

### Networks: everything is connected

These six also fit in a lesson about society, geography or computer science. They are not about how a computer stores a network, but about what networks do to us: an outbreak, a traffic jam, a search engine. Students can start anywhere. The library has a `Graph`, so they can begin with the question right away.

| Exercise | Level | Maths | Java | Stop after |
|---|---|---|---|---|
| [1. More friends than you](../exercises/docs/networks/1_more_friends_than_you/more_friends_than_you.md) | 1 | The mean, counting links | A loop over a set, a simulation | Step 3 |
| [2. Six steps away](../exercises/docs/networks/2_six_steps_away/six_steps_away.md) | 1 | Distances in a network, the mean | The remainder with `%`, a chart | Step 4 |
| [3. Close a road](../exercises/docs/networks/3_close_a_road/close_a_road.md) | 2 | Choices that depend on each other | Types with units, a loop until nothing changes | Step 3 |
| [4. The most important page](../exercises/docs/networks/4_the_most_important_page/the_most_important_page.md) | 2 | Chance, one-way links | A `Map`, a simulation, a drawing | Step 5 |
| [5. The airport that closes](../exercises/docs/networks/5_the_airport_that_closes/the_airport_that_closes.md) | 3 | Random networks, comparing fairly | Sets, a simulation, choosing a measure | Step 4 |
| [6. The cheapest cable](../exercises/docs/networks/6_the_cheapest_cable/the_cheapest_cable.md) | 3 | Trees, a proof about always taking the cheapest | `enum` with data, sorting, a search | Step 5 |

### Information: messages that arrive

These six also fit in a lesson about computer science, languages or biology. They are about three questions: how much is in a message, how small can you make it, and how do you protect it against mistakes? The bit is the unit in all of them. Students meet the logarithm as "how often do you double?", so they don't need to know it before.

| Exercise | Level | Maths | Java | Stop after |
|---|---|---|---|---|
| [1. One wrong digit](../exercises/docs/information/1_one_wrong_digit/one_wrong_digit.md) | 1 | Remainders, prime numbers | A loop over a `String`, a `record` that refuses mistakes, a `Set` | Step 4 |
| [2. How strong is a password?](../exercises/docs/information/2_how_strong_is_a_password/how_strong_is_a_password.md) | 1 | Counting possibilities, doubling, powers | Methods, types with units | Step 5 |
| [3. Twenty questions](../exercises/docs/information/3_twenty_questions/twenty_questions.md) | 2 | Logarithms, chance, the mean | A `Map` with lists, a chart | Step 4 |
| [4. One dot for E](../exercises/docs/information/4_one_dot_for_e/one_dot_for_e.md) | 2 | Trees, always taking the smallest | A `sealed interface`, a `PriorityQueue`, recursion | Step 5 |
| [5. A message that repairs itself](../exercises/docs/information/5_a_message_that_repairs_itself/a_message_that_repairs_itself.md) | 3 | The binary system, a proof by trying everything | Methods that get a method, a picture | Step 5 |
| [6. Whispers from Voyager](../exercises/docs/information/6_whispers_from_voyager/whispers_from_voyager.md) | 3 | Chance, what reliability costs | An `interface` with several codes behind it, a simulation | Step 5 |

**Do these first:** it helps to do

- Three doors before The same birthday, and The same birthday before Is the test right?
- The same birthday before When do you stop looking?, because its page helps more with the first simulation
- A computer that can't add before The game that stopped
- When do you stop looking? before The queue that explodes, if a simulation is new
- The game that stopped before The bridges of Königsberg, if recursion is new
- Secret messages before A secret that everybody may see
- Light and paint before Can you read this?
- The average income before the other exercises about statistics, if the median is new
- Is the test right? before Twenty tries
- More friends than you before The airport that closes, because its popular students are the hubs
- Twenty questions before One dot for E, for the entropy, and A message that repairs itself before Whispers from Voyager
- One in twelve before The map that lies, and The map that lies before the three of level 3

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| Three doors | Play 10 times and always stay, then 10 times and always switch. Add up the results of the whole class | Three cups, something small |
| The same birthday | Guess first, and then ask everybody | Nothing |
| Secret messages | Send a secret to another group, without the key | Paper |
| Draw a star | Be the turtle: somebody calls out the steps and the turns | Chalk, a large floor |
| When do you stop looking? | Let one student write twenty different numbers on cards, as strange and as large as they like. Turn them over one by one. Another student says stop, and wants the highest one | Cards |
| Dice that beat each other | Let the other choose first, and play 25 rolls | Three dice, stickers |
| The game that stopped | Stop a game of heads or tails at 2–1, and let both players argue about the prize | A coin, 64 counters |
| Find pi with random dots | Drop grains of rice on a circle in a square, and count | Paper, rice |
| Shuffle the cards | Shuffle new cards three times, and look for the old order | A pack of cards |
| How many teeth? | Count the teeth at the pedals and at the back wheel, and predict how often the wheel turns | A bicycle |
| Rabbits and foxes | Find the tops in the real chart of hare and lynx furs, and count the years between them | The chart on the page about the Hudson Bay furs (see the sources) |
| Who won the vote? | Vote about something real with five options, and count in all five ways. Decide first which one is the real one | Paper |
| The best room | Three students divide 12 counters over three seats in the classroom: near the window, in the middle, at the door. Who sits where, and for how many counters? | Counters |
| The best load | Give each group the same box, and things that are heavy or large. Which group brings the most points, without breaking a limit? | A box, a kitchen scale |
| The bridges of Königsberg | Walk over the bridges | Chalk |
| A secret that everybody may see | Send something in a box with an open padlock that only the other one can unlock | A box, a padlock with a key |
| The queue that explodes | Count for a quarter of an hour how many people come to the canteen, and how many are waiting. Is Little's law right? | A stopwatch |
| Light and paint | Shine two lamps with colored plastic on one white wall. Then mix the same two colors of paint | Two lamps, colored plastic, paint |
| Can you read this? | Hang signs in the hall, and find out from how far you can read each of them | Printed signs, a tape measure |
| One in twelve | Print a chart in black and white. What can you still read? | A printer |
| The map that lies | Look for a sharp border on today's weather map, and find out how large the difference really is | A weather map |
| A cozy lamp | Look at the same tomato under different lamps | Lamps, tomatoes |
| The same orange | One student mixes a color, the next one copies it, and so on. Compare the first and the last | Paint, paper |
| A smaller photo | Save one photo with three qualities, and let others put them in order | A computer |
| The average income | Give everybody a card with an invented income, and stand in a row. Who is in the middle? Then give one student a card with 5 million | Cards |
| Ask a thousand people | Take 20 beads from a bag, count the red ones, and put them back. Compare the answers of the whole class | A bag, beads in two colors |
| Better or worse? | Throw paper balls at a bin, from near and from far. Some students choose mostly near, others mostly far | Paper, a bin |
| The planes that came back | Ask who took the bus today. Then ask who is not here because they missed it | Nothing |
| Does the camera work? | Everybody rolls two dice. Give the lowest five a "lucky" pen, and roll again | Dice, pens |
| Twenty tries | Everybody tosses a coin five times. Who has five the same has a "special talent". Test it again | Coins |
| More friends than you | Give everybody a card with an invented name and a list of invented friends. Who has fewer friends than their friends have? | Cards |
| Six steps away | Stand in a circle, and pass a ball to a neighbor until it is on the other side. Then give three pairs a rope across the circle, and do it again | A ball, ropes |
| Close a road | Everybody chooses a route on paper, and you announce the travel times. Repeat it five times, with and without the bridge | Paper |
| The most important page | Every student is a page with arrows to two others. One walks around as the surfer, with a die: a 6 is a jump. Count the visits | A die, paper |
| The airport that closes | Connect students with ropes, once as a grid and once with two hubs. Then let some of them let go | Ropes |
| The cheapest cable | Put eleven pins in a map, and connect them with as little thread as possible. Which group needs the least? | A map, pins, thread |
| One wrong digit | Everybody copies the ISBN of a book, and makes one mistake or none. Can the others find out, with only a pen? | Books |
| How strong is a password? | Choose six words with dice, and invent a story to remember them. Who still knows them next week? | Dice, a printed list of words |
| Twenty questions | Let the class guess a sentence letter by letter, and write the number of tries under every letter | A board |
| One dot for E | Build the tree of the first names in your class with cards, from the bottom up | Cards |
| A message that repairs itself | Draw the three circles. One student turns over a card while the others look away, and they find out which one | Chalk, cards with 0 and 1 |
| Whispers from Voyager | Whisper a row of zeros and ones across a noisy hall. Then do it again, and say everything three times | A noisy hall |

**Take care:** a birthday is personal, so let students decide if they want to share theirs. The illness in Is the test right? is invented, but somebody in your class may be waiting for a real result. And play for counters, not for money. In More friends than you, use invented friendships: never let a class count its own friends, because somebody may have none. In How strong is a password?, nobody says or types a password that they really use, not even an old one. In One wrong digit, nobody uses a real card or bank account. In The average income, use invented incomes, and never ask what somebody has at home.

In a class of 25, there is probably somebody who is color-blind, and they may not know it. So never test anybody in front of the others, and tell that One in twelve is not a medical test. If a student has questions about their own eyes, an optician can test them. For somebody who sees little difference between red and green, the exercises about color still work, because the program gives the numbers as well.

## Questions to discuss

**Guess, and then be surprised**

- **Three doors, step 7:** you see exactly the same as before: your door and a goat. Why is the chance still different?
- **The same birthday, step 6:** why do you need 23 people for *any* two, but 253 others for *your* birthday?
- **Is the test right?, step 3:** the test finds 80% of the ill people. Why is the answer only 7.5%?
- **The game that stopped, step 1:** Pacioli's rule sounds fair. When does it go wrong?
- **When do you stop looking?, step 6:** you can go for the very best, or for a good one. Which of the two would you choose for a room? And for a friend?
- **The queue that explodes, step 3:** the cashier has nothing to do for 20% of the time. Is that a waste?
- **Light and paint, step 5:** is brown a color of the light, or something that your brain makes?
- **A cozy lamp, step 6:** two lamps look exactly the same, and still they are different. What does that tell you about your eyes?

- **The average income, step 3:** nine out of ten people are below average. Is the average wrong?
- **More friends than you, step 2:** most girls have fewer friends than their friends have. Is something wrong with them?
- **Close a road, step 3:** everybody makes the best choice, and everybody is late. Who should solve that?
- **How strong is a password?, step 5:** a website says that Summer2026! is strong. What does it look at, and what can it never see?
- **Ask a thousand people, step 2:** why doesn't it matter how large the country is?
- **Who won the vote?, step 5:** all five teachers counted without a mistake. So what did the students want?

**Can you trust the computer?**

- **A computer that can't add, step 6:** what is worse, a program that stops, or one that goes on with a wrong answer?
- **Dice that beat each other, step 4:** Java tells you which die is the best. Who made the mistake, Java or you? What else can't you put in order?
- **Rabbits and foxes, step 4:** with big steps, the waves grow. How could you find out that this is a mistake, if nobody told you?
- **The map that lies, step 5:** every number on the rainbow map is right. Can a map with only right numbers still lie?
- **A smaller photo, step 5:** the program throws away most of the photo. When is that a bad idea?
- **A secret that everybody may see, step 7:** the program works. Why should you still not use it for a real secret?

- **The planes that came back, step 6:** which news did you see this week, where somebody is missing?
- **Better or worse?, step 6:** the numbers can't tell you if you must split. What else do you need?
- **The most important page, step 6:** you can fool a search engine. Should it be secret how it chooses?
- **The best room, step 6:** the library believes everything that Ann says. Can a computer be fair if people don't tell the truth?
- **The best load, step 5:** the computer found the most meals. What did nobody tell it?
- **Twenty questions, step 5:** the program predicts letters that are completely random. How can you find out if a computer really learned something?
- **A message that repairs itself, step 4:** sometimes, the receiver "repairs" something that was fine. Is that worse than doing nothing?

**When are you really sure?**

- **Rabbits and foxes, step 6:** shooting rabbits gives you more rabbits. What else can go wrong if you change only one thing in nature?
- **How many teeth?, step 5:** you can make better wheels than Huygens. But does that help, if you don't know the year of Mercury just as precisely?
- **Rabbits and foxes, step 7:** our waves take 9.8 years, and the real ones 9.6. Does that prove that the lynx cause the waves of the hares?
- **Find pi, step 6:** Archimedes needs four steps, and a million dots do worse. When would you still choose the dots?
- **Shuffle the cards, step 5:** after seven times, the cards look mixed. Does that prove it?
- **Can you read this?, step 5:** a contrast of 4.49 isn't allowed, and 4.50 is. Is a rule like that fair? What would you do instead?
- **The same orange, step 2:** two formulas choose a different winner. Which one is right, and how could you find out?
- **Does the camera work?, step 4:** half of the dangerous roads get no camera, so that you can compare. Is that fair to the people who live there?
- **Twenty tries, step 5:** a food has a p-value of 0.2%. Would you eat it? What would you want to know first?
- **The airport that closes, step 5:** you attacked the grid, and nothing happened. Is it safe now?
- **The cheapest cable, step 6:** a backup looks like a waste of money, until the day that you need it. Who should pay for it?
- **One wrong digit, step 6:** the check says that the account is good. What do you know now, and what not?
- **Whispers from Voyager, step 5:** Shannon proved that a code exists, and nobody knew one. What is a proof like that good for?
- **The best load, step 7:** the parcels fit on four bikes, and you can prove that three are not enough. How would you prove that for a hundred parcels?
- **Who won the vote?, step 6:** why must you choose the way of counting *before* the vote?
- **The bridges of Königsberg, step 4:** hundreds of random cities agree with the rule. What does a proof give you that this doesn't?

## Solutions and tests

The complete programs are on the branch `solutions`: [see the solutions](https://github.com/jquanta/jquanta-maths/tree/solutions/exercises/src/main/java/jquanta/maths/exercises), in a folder for each level, one for color, one for statistics, one for networks and one for information, [see their tests](https://github.com/jquanta/jquanta-maths/tree/solutions/exercises/src/test/java/jquanta/maths/exercises), or [download everything](https://github.com/jquanta/jquanta-maths/archive/refs/heads/solutions.zip) to run them yourself.

There are no tests for students, because they choose their own names for methods. The tests of the solutions only fit our own programs.
