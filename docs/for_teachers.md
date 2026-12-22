# For teachers: choose a maths exercise

**Fourteen exercises in which students discover maths by programming it. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers](https://jquanta.dev/docs/for_teachers.html) tells you what is the same for every subject: how an exercise works, and what your school computers need.

**On this page:** [What is different in maths](#what-is-different-in-maths) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## What is different in maths

In the other subjects, Java checks the units. Maths mostly has no units, so here students make **their own types**, and decide what can't exist: a chance of 120%, a fraction with a zero at the bottom, or a deck with 51 cards. To write such a rule down, they first have to find out what a chance or a fraction really is.

A type that they have made once, such as `Probability`, they get from the library after that.

Several exercises first try something many thousands of times, and then ask for the *reason*. So students see the difference between an answer that is probably right, and one that you can prove.

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question. Some of the Java in the table comes later, such as the recursion in The game that stopped and the interface in Find pi.

### Level 1: from about 13 years old

| Exercise | Maths | Java | Stop after |
|---|---|---|---|
| [1. Three doors](../exercises/docs/level-1/1_three_doors/three_doors.md) | Chance, percentages | `enum`, `record`, `while` | Step 5 |
| [2. The same birthday](../exercises/docs/level-1/2_the_same_birthday/the_same_birthday.md) | Chance, counting pairs | A `Set`, a chart, types that exist already | Step 4 |
| [3. A computer that can't add](../exercises/docs/level-1/3_a_computer_that_cant_add/a_computer_that_cant_add.md) | Fractions | A type that can calculate | Step 4 |
| [4. Secret messages](../exercises/docs/level-1/4_secret_messages/secret_messages.md) | Counting in a circle, how often letters occur | `char`, loops, two types that you can't mix up | Step 4 |
| [5. Draw a star](../exercises/docs/level-1/5_draw_a_star/draw_a_star.md) | Angles, simplifying fractions. Sine and cosine are given | A loop, a type with methods that give back a new one | Step 4 |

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

### Level 3: from about 17 years old

| Exercise | Maths | Java | Stop after |
|---|---|---|---|
| [1. The bridges of Königsberg](../exercises/docs/level-3/1_the_bridges/the_bridges.md) | Graphs, a proof that something is impossible | Sets, recursion, testing one method with another | Step 3 |
| [2. A secret that everybody may see](../exercises/docs/level-3/2_a_public_secret/a_public_secret.md) | Prime numbers, powers, modular arithmetic | Very large numbers, two types that you can't mix up | Step 4 |

**They are new to Java:** no exercise here starts with a program that is almost finished. Begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. After that, do Three doors: it starts with an empty file, but the page helps with every step. In The same birthday, the methods are there already, and students only fill them in.

**Do these first:** it helps to do

- Three doors before The same birthday, and The same birthday before Is the test right?
- A computer that can't add before The game that stopped
- The game that stopped before The bridges of Königsberg, if recursion is new
- Secret messages before A secret that everybody may see

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| Three doors | Play 10 times and always stay, then 10 times and always switch. Add up the results of the whole class | Three cups, something small |
| The same birthday | Guess first, and then ask everybody | Nothing |
| Secret messages | Send a secret to another group, without the key | Paper |
| Draw a star | Be the turtle: somebody calls out the steps and the turns | Chalk, a large floor |
| Dice that beat each other | Let the other choose first, and play 25 rolls | Three dice, stickers |
| The game that stopped | Stop a game of heads or tails at 2–1, and let both players argue about the prize | A coin, 64 counters |
| Find pi with random dots | Drop grains of rice on a circle in a square, and count | Paper, rice |
| Shuffle the cards | Shuffle new cards three times, and look for the old order | A pack of cards |
| How many teeth? | Count the teeth at the pedals and at the back wheel, and predict how often the wheel turns | A bicycle |
| Rabbits and foxes | Find the tops in the real chart of hare and lynx furs, and count the years between them | The chart on the page about the Hudson Bay furs (see the sources) |
| The bridges of Königsberg | Walk over the bridges | Chalk |
| A secret that everybody may see | Send something in a box with an open padlock that only the other one can unlock | A box, a padlock with a key |

**Take care:** a birthday is personal, so let students decide if they want to share theirs. The illness in Is the test right? is invented, but somebody in your class may be waiting for a real result. And play for counters, not for money.

## Questions to discuss

**Guess, and then be surprised**

- **Three doors, step 7:** you see exactly the same as before: your door and a goat. Why is the chance still different?
- **The same birthday, step 6:** why do you need 23 people for *any* two, but 253 others for *your* birthday?
- **Is the test right?, step 3:** the test finds 80% of the ill people. Why is the answer only 7.5%?
- **The game that stopped, step 1:** Pacioli's rule sounds fair. When does it go wrong?

**Can you trust the computer?**

- **A computer that can't add, step 6:** what is worse, a program that stops, or one that goes on with a wrong answer?
- **Dice that beat each other, step 4:** Java tells you which die is the best. Who made the mistake, Java or you? What else can't you put in order?
- **Rabbits and foxes, step 4:** with big steps, the waves grow. How could you find out that this is a mistake, if nobody told you?
- **A secret that everybody may see, step 7:** the program works. Why should you still not use it for a real secret?

**When are you really sure?**

- **How many teeth?, step 5:** you can make better wheels than Huygens. But does that help, if you don't know the year of Mercury just as precisely?
- **Rabbits and foxes, step 6:** our waves take 9.8 years, and the real ones 9.6. Does that prove that the lynx cause the waves of the hares?
- **Find pi, step 6:** Archimedes needs four steps, and a million dots do worse. When would you still choose the dots?
- **Shuffle the cards, step 5:** after seven times, the cards look mixed. Does that prove it?
- **The bridges of Königsberg, step 4:** hundreds of random cities agree with the rule. What does a proof give you that this doesn't?

## Solutions and tests

The complete programs are on a separate branch on GitHub, with the name `solutions`.

- [See the solutions](https://github.com/jquanta/jquanta-maths/tree/solutions/exercises/src/main/java/jquanta/maths/exercises), in a folder for each level
- [See their tests](https://github.com/jquanta/jquanta-maths/tree/solutions/exercises/src/test/java/jquanta/maths/exercises)
- [Download everything with the solutions](https://github.com/jquanta/jquanta-maths/archive/refs/heads/solutions.zip), to run them yourself

The tests only fit our own programs, because students choose their own names for methods.
