# Final Write-up
<!-- Due Wed Dec 9. Sections marked (YOU) must be in your own words. -->

**Name:** Carlos · **Project:** Arcade Game (Tic-Tac-Toe) · **Repo:** https://github.com/BetterThanMint17/csc110ab-final-project

## 1. Overview
Tic-Tac-Toe is a Java Swing desktop game for two people sharing one computer, or one person playing against
the computer. It checks every move, shows whose turn it is, and detects wins, draws, and forfeits. Every
finished game is kept in a history that can be filtered by player or mode, with each game's moves and each
player's win / draw / loss totals. On top of the basic game it adds an 8x8 board (5 in a row wins), four
computer difficulties, a Hint button, and two extra moves: Erase and Block.

## 2. Requirements and how I met them
| Requirement | How it's met | How to test it |
|---|---|---|
| Correct rules: legal moves, alternating turns, row / column / diagonal wins, draws | `Game.makeMove` checks the move, `Game.getCurrentMark` picks the turn from the number of moves, `Board.findWinnerMark` and `Board.isFull` find wins and draws | Two Players, "Ana" and "Ben". Play X across the top row: "Ana wins!" and the board stops taking clicks. Fill a board with no line: "Draw!" |
| Visible game state | `BoardPanel` shows the board, the colored turn banner, and a status line from `Game.getStatusText` | Watch the banner and status line change after every click |
| Two modes: two local players, or a computer making legal moves | The Start screen picks the mode. `GameManager.playComputerIfItsTurn` plays for the computer, choosing only from `Game.getPlayableSquares` | Start Vs Computer (Easy) and make a few moves. The computer answers each one on an open square |
| Restart without deleting past results | The New Game tab calls `GameManager.forfeitCurrentGame`, which only touches the current game. History is a separate list | Make 2 moves, click New Game, confirm. Open History: old games are still there plus one "forfeit" |
| Record of completed games: names, mode, result, move history | Each finished `Game` object is added to `GameManager.history` with its names, mode, result, and `moves` list | Finish a game, open History, and find it in the list |
| Filter results by player or mode | `GameManager.filterGames(name, mode)` builds a new list of matching games | In History type "Ana", then pick "Vs Computer (Hard)". Only matching games show |
| Review a game's moves | `Game.getMoveDescriptions` turns the saved moves into numbered lines | In History click a game. Its moves are listed in order |
| Win / draw / loss totals, each completed game counted once | `GameManager.getTotals` counts fresh from history every time. Totals are never stored | Note a player's totals in History, finish one more game, and check that exactly one number went up by 1 |
| Reject bad input with clear messages | `Game.makeMove` (taken, locked, or blocked square; game over) and `GameManager.checkNames` (blank, duplicate, "Computer", or `\|` in a name) return the message the screen shows | Click a taken square. Start with a blank name, with "Ana" and "ana", and with "Computer" |
| Save and reopen the unfinished game and past results | `GameFileStore.save` runs after every move, start, and forfeit. `GameFileStore.load` runs when the app opens and replays each game's moves | Make 3 moves, close the window, run the app again: same board, same names, same turn, same history |
| Data in classes / objects and `ArrayList`s | `GameManager` owns `ArrayList<Game>`. Each `Game` has a `Board`, an `ArrayList<Integer>` of moves, and an `ArrayList<Block>` | See `docs/03-class-design.md` and `docs/concept-map.md` |

## 3. Architecture
Full design: [docs/03-class-design.md](03-class-design.md).

- **Model (no Swing):** `GameManager` is the one object the screens talk to. It owns the history list and the
  current game. `Game` is one game: names, mode, a `Board`, the move list, and the result. `Board` is the
  squares and the win check. `Block` is one blocked square. `PlayerTotals` is one player's W / D / L.
- **Save / load:** `GameFileStore` writes and reads `data/games.txt`.
- **Screens (Swing):** `MainWindow` holds the tabs and switches between `StartPanel`, `BoardPanel`,
  `HistoryPanel`, and `RulesPanel`. `SquareButton`, `TurnBanner`, `Style`, and `PieceColors` are drawing helpers.
  The screens only show things and call model methods; all the rules are in the model so they can be tested.

**What changed from the original design, and why** (details in [docs/decisions.md](decisions.md)):
- The board went from always 3x3 to "size 3 or 8" so an 8x8, 5-in-a-row game could be added (D12).
- The computer went from random only to Easy / Intermediate / Hard, with Hard reusing the Hint rules (D10, D13, D14),
  and later a Chaos difficulty that quietly cheats (D16).
- Erase (D15) and Block (D17) were added as extra moves. Block needed a new class, `Block`.
- A Rules tab (D18), a turn banner with a short pause (D19), and a modern look were added to the screens.
- The save file grew two fields, the board size and the "extras" (blocks and Chaos changes), so a game with
  those features reloads exactly (D20).

## 4. How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** open a terminal in this folder → `bash run.sh`
- **Sample data:** the app reads `data/games.txt`, which comes with past games already in it, so History and
  the totals show something right away. `data/sample-games.txt` is a clean copy: to reset, copy it over
  `data/games.txt`.

## 5. Testing
**JUnit (run `test.bat` or `bash test.sh`):** 31 tests, all passing on Dec 7. They only test the model.

| File | What the tests check |
|---|---|
| `GameTest` (13) | Turns alternate starting with X · a taken square is rejected and the turn stays · 3 in a row wins and ends the game · the 8x8 board needs 5 in a row · Erase removes an opponent piece, uses the turn, locks the square for one turn, can't be used on your own piece or more than twice · Block stops a square being played, doesn't use a turn, runs out after 3 moves, and is limited per player · Chaos erases without using a turn, never hands the other player a win, and stops when its cheats run out |
| `GameManagerTest` (13) | Bad names rejected, good ones accepted · first player switches each new game · filter matches a player (ignoring case) and a mode · totals count each game once for both players · Hint takes a win first, then blocks, starts in the center, skips a locked square · Hard computer blocks your win · the computer always answers with a legal move · forfeit gives the loss to the player whose turn it is, to the human vs the computer, and a game with no moves is thrown away |
| `GameFileStoreTest` (4) | Save then load gives back the same games · broken lines are skipped and good lines kept · a missing file starts with empty history · the sample file loads every game |
| `SetupCheckTest` (1) | JUnit itself runs |

**Manual checklist** (17 steps in [docs/02-project-plan.md](02-project-plan.md)):
16 of 16 steps I ran passed on Dec 7 (steps 1-14, 16, and 17). I played through each one in the app by hand.
Step 15 (run on a fresh download with the sample data) has not been run yet.

## 6. Known issues / not finished
- These "Should" ideas from the plan were not built: a W / D / L score bar on the board, highlighting the
  winning line, and a leaderboard sorted by wins. Totals are shown in History in the order players first appear.
- From the "Could" list, step-by-step replay and a 4x4 board were not built. (Piece colors and the 8x8 board were.)
- Piece colors are only for the current session. They are not saved, so after reopening the app the
  unfinished game comes back with the default colors.
- Only one unfinished game is saved at a time.
- The Swing screens have no automated tests; they were checked by hand.

## 7. Concept connections
My top 3 concepts:

| ⭐ Concept | Where in my code | Why it mattered (my words) |
|---|---|---|
| Classes & objects | `Game.java:9` → class `Game`; `GameManager.java:59` → `startGame()` | It's handy and ultimately important because each new `Game` is its own thing, an object. Each one plays out differently, with different moves, but it is the same game. |
| Constructors | `Game.java:49` → `Game(xName, oName, mode, size)` | Constructors matter because they set the board for the next game. |
| `ArrayList` | `Game.java:114` → `makeMove()` adds to `moves`; `GameManager.java:10` → `history` | The game tracks the history of games played and the moves made by players. |

Full map: [docs/concept-map.md](concept-map.md).

## 8. How I steered Claude (YOU)
**1. Who goes first (Nov 25).**
Claude suggested Player 1 goes first, but I chose to have players switch every game to add some fairness
between the players. I felt like Player 1 going first every time wasn't completely balanced, and on the
8x8 board Player 1 would have an advantage every time.
*What came out of it:* the `boolean` field `player1GoesFirstNext` in `GameManager`, which
`GameManager.startGame()` reads to decide who plays X and then flips. *Concept:* a `boolean` flag and `if/else`.

**2. A middle difficulty (Nov 30).**
Claude suggested only Easy and Hard. I wanted an Intermediate level so players who got past the Easy
difficulty but were struggling against the Hard CPU would have an opportunity to go against a CPU closer
to their skill level.
*What came out of it:* `GameManager.pickComputerSquare()`, where Intermediate plays a random square half
the time and Hard's choice the other half, and the constant `Game.VS_COMPUTER_INTERMEDIATE`.
*Concept:* `if/else` and `String` constants for the modes.

**3. Chaos stays a secret (Dec 2).**
I wanted to make the Chaos mode more of a gimmick and a gag, like you see in some games. Claude suggested
that the player receive a message notifying them that the CPU took or erased a square. I didn't want
that, mainly so the player would be surprised and go into the game not really knowing what would happen.
*What came out of it:* `Game.chaosErase()` and `Game.chaosMove()` return a `boolean` and show no message,
and the Rules tab (`RulesPanel`) leaves Chaos out on purpose. *Concept:* methods with return values.

## 9. What I learned (YOU)
What surprised me the most about making a whole app (mainly with Claude) is that there is a lot of work
underneath the hood, which I never expected. It is also a lot more code than I originally thought.
I am amazed that Claude can do it so quickly. I found out, though, that I lack a little creativity and
don't always know how to properly steer the AI to get the result I want. I also noticed that the AI isn't
completely perfect, because a couple of times it erased a feature I had asked it to add.

## 10. With one more week I would... (YOU)
With one more week, I would have liked to add a leaderboard system so players can see the rankings of
everyone who has played, similar to an arcade machine's leaderboard. I potentially would have also added
some different board sizes, such as 5x5, instead of sticking with just 3x3 and 8x8.

## Notes: "In my words" explanations (YOU, optional, from /explain-it)
