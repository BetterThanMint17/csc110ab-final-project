# Concept Map
<!-- Filled by /final-writeup (Part 1). Mark your top 3 with ⭐ for the slides. -->

## CSC110 concepts in my code
| Concept | Where (File → method) | How it's used here |
|---|---|---|
| ⭐ Classes & objects | `Game.java:9` → class `Game`; `GameManager.java:59` → `startGame()` | Each game is its own `Game` object. `startGame()` makes one with `new Game(...)` every time a game starts. |
| Objects that hold other objects | `Game.java:31` and `Game.java:53` → `Game()` constructor | A `Game` has a `Board` field and an `ArrayList<Block>`. The `GameManager` has an `ArrayList<Game>`. |
| ⭐ Constructors | `Game.java:49` → `Game(xName, oName, mode, size)`; `Board.java:11` → `Board(size)` | The constructor sets every field to its starting value (empty move list, "in progress", 2 erases each). `Board` fills its array with `""`. |
| `this` | `PlayerTotals.java:10` → `PlayerTotals(name)` | `this.name = name` tells the field apart from the parameter with the same name. |
| Encapsulation (`private` + getters/setters) | `PlayerTotals.java:4-7` and `:16-42`; `GameManager.java:10` | The win/draw/loss counts are `private`. Other classes can only read them with getters or add one with `addWin()`, so nothing can set a wrong total. The history list is private to `GameManager`. |
| `toString` / helper methods | `PlayerTotals.java:48` → `toString()`; `Board.java:64` → `lineFrom()` | `toString()` builds "Ana: 2 W / 1 D / 0 L". `lineFrom()` is a private helper that `findWinnerMark()` calls four times, once per direction. |
| Methods with parameters & return values | `Game.java:96` → `makeMove(int square)`; `GameManager.java:24` → `checkNames()` | Both return a `String`: `""` means it worked, anything else is the error message to show. The screen just displays what comes back. |
| `if / else` validation | `Game.java:97-111` → `makeMove()`; `GameManager.java:30-42` → `checkNames()` | `makeMove()` rejects a move if the game is over, the square doesn't exist, is taken, is locked, or is blocked. `checkNames()` rejects blank, duplicate, and reserved ("Computer") names. |
| Boolean logic (`&&`, `\|\|`, `!`) | `GameManager.java:251-253` → `filterGames()`; `Board.java:72` → `lineFrom()` | The filter keeps a game only if `nameOk && modeOk`. `lineFrom()` uses `\|\|` to check if a line runs off any edge of the board. |
| Loops (`for`, for-each, `while`) | `Board.java:51-52` → `findWinnerMark()` (nested `for`); `GameManager.java:250` → `filterGames()` (for-each); `GameFileStore.java:87` → `load()` (`while`) | Nested loops visit every row and column to look for a win. A for-each goes through the history. The `while` loop reads the save file one line at a time until there are no more lines. |
| Looping backwards to remove | `Game.java:153` → `countDownBlocks()` | Goes through the blocks from the last to the first, so removing one doesn't skip the next. |
| ⭐ `ArrayList` (add / remove / get / size) | `Game.java:114` → `makeMove()` (`add`); `Game.java:154-156` → `countDownBlocks()` (`get`, `remove`); `Game.java:74` → `getCurrentMark()` (`size`) | Every move is added to `moves`. The number of moves (`size`) decides whose turn it is: even = X, odd = O. Finished blocks are removed. |
| Searching / filtering a list | `GameManager.java:248` → `filterGames()`; `GameManager.java:279` → `findTotals()` | `filterGames()` builds a new list with only the matching games. `findTotals()` searches a list for a player by name and adds them if they aren't there yet. |
| Arrays (1D or 2D) | `Board.java:9` and `:18` → `Board()`; `Board.java:55` → `findWinnerMark()` | The board is a 1D `String[]` of size × size squares. A row and column are turned into one index with `row * size + col`. No 2D array is used. |
| `String` methods | `GameManager.java:25-40` → `checkNames()`; `Game.java:327` → `hasPlayer()` | `trim()` removes extra spaces, `isEmpty()` catches blank names, `equalsIgnoreCase()` makes "Ana" and "ana" the same player, `contains("\|")` blocks the character the save file uses. |
| Calculations / accumulators | `GameManager.java:262` → `getTotals()` with `PlayerTotals.java:16-26`; `GameManager.java:180` → `pickBestScoredSquare()`; `Board.java:119` → `distanceFromCenter()` | Totals are counters (`wins++`) added up from the history each time. The hint keeps a "best so far" square while it loops. `/` and `%` turn a square number back into a row and column. |
| Constants for statuses | `Game.java:10-20` | Modes and results are named `String` constants (`Game.WIN`, `Game.DRAW`, `Game.FORFEIT`), so the text is typed in one place only. |
| Testing with JUnit | `test/GameTest.java:33` → `threeInARowWinsAndEndsTheGame()`; `test/GameManagerTest.java:54` → `totalsCountEachGameOnceForBothPlayers()` | Each test plays a few moves on the model and uses assertions to check the result. No screen is needed. |
| `do-while`, `break`, casting, `Scanner` keyboard input | Not used | The app gets input from clicks and text boxes, not the keyboard. A `Scanner` is used only to read the save file (see below). No loop needed `do-while` or `break`. |

## Beyond CSC110 (Claude wrote these; I can describe what they do)
| Topic | Where | What it does |
|---|---|---|
| Swing GUI | `MainWindow.java`, `StartPanel.java`, `BoardPanel.java`, `HistoryPanel.java`, `RulesPanel.java` | The window and its four screens. They only show things and call model methods like `manager.makeMove(square)`; no rules live here. |
| Inheritance (`extends`) | `MainWindow.java:18` (`extends JFrame`), `BoardPanel.java:15` (`extends JPanel`), `SquareButton.java:12` (`extends JButton`) | "This class IS a Swing window / panel / button, plus my extra parts." |
| Custom drawing | `SquareButton.java:65`, `TurnBanner.java:33` → `paintComponent()`; `Style.java`; `PieceColors.java:27` | Draws the X and O pieces, the turn banner, and the modern look (rounded buttons, piece colors, rainbow gradient) without any library. |
| File saving / loading | `GameFileStore.java:20` → `save()`; `GameFileStore.java:82` → `load()` | `save()` writes one line per game with `\|` between fields. `load()` reads the lines back and replays each game's moves through the normal rules to rebuild it. |
| Exceptions (`try/catch`) | `GameFileStore.java:26`, `:84`, `:127` | If the file can't be written, is missing, or has a broken line, the app shows a message or skips that line instead of crashing. |
| Lambdas in button listeners | `BoardPanel.java:85` and `:100`, `MainWindow.java:99`, `StartPanel.java:54` | "When this is clicked, run this method." |
| Swing Timer | `BoardPanel.java:31` | Waits a moment before the computer moves, without freezing the window. |
| `static final` constants and `Random` | `Game.java:10-26`, `GameManager.java:13` | Fixed values shared by the whole class, and the random number maker for the Easy computer. |

## My top 3 ⭐ and why they matter (in my words)
<!-- YOU write this part. Put a ⭐ in front of three concepts in the first table, then say why each one mattered in this project. -->
1. **Classes & objects:** It's handy and ultimately important because each new `Game` is its own thing, an object. Each one plays out differently, with different moves, but it is the same game.
2. **Constructors:** Constructors matter because they set the board for the next game.
3. **`ArrayList`:** The game tracks the history of games played and the moves made by players.
