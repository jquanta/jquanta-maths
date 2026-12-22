# JQuanta Maths

**Maths that you can play with, in Java.** In the exercises, you make your own types that can't be wrong. This project has just started. Part of [Learn and play with science, in Java](https://jquanta.dev/).

| Exercise | Level | The question |
|---|---|---|
| [Three doors](exercises/docs/level-1/1_three_doors/three_doors.md) | 1 | You may change your mind. Should you? |
| [The same birthday](exercises/docs/level-1/2_the_same_birthday/the_same_birthday.md) | 1 | How many people do you need, until two of them probably have the same one? |
| [A computer that can't add](exercises/docs/level-1/3_a_computer_that_cant_add/a_computer_that_cant_add.md) | 1 | 0.1 + 0.2 is not 0.3. Can you do better? |
| [Secret messages](exercises/docs/level-1/4_secret_messages/secret_messages.md) | 1 | Can you read a secret without the key? |
| [Draw a star](exercises/docs/level-1/5_draw_a_star/draw_a_star.md) | 1 | Which stars can you draw without lifting your pen? |
| [Dice that beat each other](exercises/docs/level-2/1_dice_that_beat_each_other/dice_that_beat_each_other.md) | 2 | Which of these three dice is the best? |
| [The game that stopped](exercises/docs/level-2/2_the_game_that_stopped/the_game_that_stopped.md) | 2 | It's 2–1, and you have to stop. How do you share the money? |
| [Is the test right?](exercises/docs/level-2/3_is_the_test_right/is_the_test_right.md) | 2 | A test says that you are ill. Are you? |
| [Find pi with random dots](exercises/docs/level-2/4_find_pi/find_pi.md) | 2 | Can you find pi if you only throw dots? |
| [Shuffle the cards](exercises/docs/level-2/5_shuffle_the_cards/shuffle_the_cards.md) | 2 | How often must you shuffle, until the cards are really mixed? |
| [How many teeth?](exercises/docs/level-2/6_how_many_teeth/how_many_teeth.md) | 2 | Which wheels did Huygens need for his planets? |
| [Rabbits and foxes](exercises/docs/level-2/7_rabbits_and_foxes/rabbits_and_foxes.md) | 2 | Foxes eat rabbits. Why do both go up and down in waves? |
| [The bridges of Königsberg](exercises/docs/level-3/1_the_bridges/the_bridges.md) | 3 | Can you cross every bridge exactly once? |
| [A secret that everybody may see](exercises/docs/level-3/2_a_public_secret/a_public_secret.md) | 3 | How can everybody send you a secret, if they all know your key? |

- **Pages:** the homepage is `index.html`. There is also a page [for teachers](docs/for_teachers.md), and one about [charts and drawings](exercises/docs/charts_and_drawings.md).
- **Start:** open `exercises/src/main/java/jquanta/maths/exercises/level1/ThreeDoors.java`. You need Java 25 or newer.
- **Library:** [JQuanta Common](https://github.com/jquanta/jquanta-common) has the types that more than one exercise needs, such as `Probability` and `Fraction`. The rule is: you make a type yourself once, and after that you get it from the library. The folder `lib` is for types that only maths needs, and is still empty.
- **Solution:** on the branch `solutions`, with its tests.
- **After changing the text:** `sh exercises/docs/make-html.sh` makes the pages again. The homepage has no `.md` version, so change that one directly.

Free to use, change and share under the [BSD 3-Clause license](LICENSE).
