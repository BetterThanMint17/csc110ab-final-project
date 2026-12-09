# Final Write-up

**Name:** Carlos · **Project:** Arcade Game (Tic-Tac-Toe) · **Repo:** https://github.com/BetterThanMint17/csc110ab-final-project

## 1. My app
Tic-Tac-Toe is a Java Swing game for two people sharing one computer, or one person playing against the
computer. It checks every move, keeps a history of every finished game, and counts each player's wins, draws,
and losses. It also has an 8x8 board, four computer difficulties, and Hint, Erase, and Block moves.

## 2. How I built it
**Who goes first.** Claude suggested Player 1 goes first, but I chose to have players switch every game to
add some fairness between the players. I felt like Player 1 going first every time wasn't completely
balanced, and on the 8x8 board Player 1 would have an advantage every time. Now `GameManager.startGame()`
flips a `boolean` after every game.

**A middle difficulty.** Claude suggested only Easy and Hard. I wanted an Intermediate level so players who
got past the Easy difficulty but were struggling against the Hard CPU would have an opportunity to go
against a CPU closer to their skill level. Now Intermediate plays Hard's move half the time and a random
one the other half.

**Chaos stays a secret.** I wanted to make the Chaos mode more of a gimmick and a gag, like you see in some
games. Claude suggested that the player receive a message notifying them that the CPU took or erased a
square. I didn't want that, mainly so the player would be surprised and go into the game not really
knowing what would happen. Now `Game.chaosErase()` shows no message, and the Rules tab leaves Chaos out.

## 3. Connecting it to class
- **Classes & objects** (`Game.java:9`): It's handy and ultimately important because each new `Game` is its
  own thing, an object. Each one plays out differently, with different moves, but it is the same game.
- **Constructors** (`Game.java:49`): Constructors matter because they set the board for the next game.
- **`ArrayList`** (`Game.java:114`, `GameManager.java:10`): The game tracks the history of games played and
  the moves made by players.

Every concept, with its file and method, is in [concept-map.md](concept-map.md).

## 4. What I learned
What surprised me the most about making a whole app (mainly with Claude) is that there is a lot of work
underneath the hood, which I never expected. It is also a lot more code than I originally thought.
I am amazed that Claude can do it so quickly. I found out, though, that I lack a little creativity and
don't always know how to properly steer the AI to get the result I want. I also noticed that the AI isn't
completely perfect, because a couple of times it erased a feature I had asked it to add.

## 5. What's next
With one more week, I would have liked to add a leaderboard system so players can see the rankings of
everyone who has played, similar to an arcade machine's leaderboard. I potentially would have also added
some different board sizes, such as 5x5, instead of sticking with just 3x3 and 8x8.

How to run it, the feature list, and the tests are in the [README](../README.md), the
[project plan](02-project-plan.md), and the [class design](03-class-design.md).
