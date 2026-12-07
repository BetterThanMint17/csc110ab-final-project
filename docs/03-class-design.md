# Class Design (Data Design)
<!-- Keep this TRUE as the code changes: Claude reads it before every feature. -->

## Big picture
`GameManager` is the one object the UI talks to. It owns the list of completed games (`history`) and
the `currentGame`. Each `Game` has two player names, a mode, a `Board`, and its move history.
The UI calls `GameManager` methods and shows the messages they return. `GameFileStore` saves and loads
everything to `data/games.txt` after every move. Totals are **calculated** from history, never saved.

## Class diagram
```mermaid
classDiagram
    class GameManager {
        -ArrayList~Game~ history
        -Game currentGame
        -boolean player1GoesFirstNext
        +checkNames(name1, name2, mode) String
        +startGame(name1, name2, mode, size) String
        +makeMove(square) String
        +playComputerIfItsTurn() void
        -pickComputerSquare() int
        -findWinningSquare(mark) int
        +forfeitCurrentGame() void
        +filterGames(name, mode) ArrayList~Game~
        +getTotals() ArrayList~PlayerTotals~
    }
    class Game {
        -String xName
        -String oName
        -String mode
        -Board board
        -ArrayList~Integer~ moves
        -String result
        -String winnerName
        -ArrayList~Block~ blocks
        -ArrayList~String~ extras
        +makeMove(square) String
        +eraseSquare(square) String
        +blockSquare(square) String
        +forfeit() void
        +getCurrentPlayerName() String
        +isOver() boolean
        +hasPlayer(name) boolean
    }
    class Board {
        -String[] squares
        +isEmpty(square) boolean
        +place(square, mark) void
        +findWinnerMark() String
        +isFull() boolean
        +getEmptySquares() ArrayList~Integer~
    }
    class PlayerTotals {
        -String name
        -int wins
        -int draws
        -int losses
    }
    class Block {
        -int square
        -String ownerMark
        -int movesLeft
        +countDown() void
        +isExpired() boolean
    }
    class GameFileStore {
        +save(GameManager) String
        +load() GameManager
    }
    class MainWindow
    class StartPanel
    class BoardPanel
    class HistoryPanel
    class RulesPanel

    GameManager "1" o-- "*" Game : history + currentGame
    Game "1" *-- "1" Board
    Game "1" o-- "*" Block : blocks in effect
    MainWindow --> RulesPanel
    GameManager ..> PlayerTotals : builds
    GameFileStore ..> GameManager : saves / loads
    MainWindow --> GameManager
    MainWindow --> StartPanel
    MainWindow --> BoardPanel
    MainWindow --> HistoryPanel
```

## Classes

### `Board` — model
**Responsibility:** The squares of one game: 3x3 (3 in a row wins) or 8x8 (5 in a row wins) (D12). Squares are numbered left to right, top to bottom: `square = row * size + column`. On 3x3:
```
0 | 1 | 2
3 | 4 | 5
6 | 7 | 8
```

| Fields (all private) | Type | Meaning |
|---|---|---|
| `size` | `int` | 3 or 8 |
| `winLength` | `int` | 3 on a 3x3 board, 5 on 8x8 |
| `squares` | `String[]` (length size * size) | `""` = empty, otherwise `"X"` or `"O"` |

| Method | Purpose |
|---|---|
| `Board(int size)` constructor | Sets `winLength`; all squares start as `""` |
| `boolean isEmpty(int square)` | True if nobody has played there |
| `void place(int square, String mark)` | Puts `"X"` or `"O"` on a square (Game checks it's legal first) |
| `String getMark(int square)` | What's on a square (for drawing the board) |
| `String findWinnerMark()` | `"X"`, `"O"`, or `""`. From every square, checks `winLength` in a row to the right, down, and both diagonals |
| `private boolean lineFrom(row, col, rowStep, colStep)` | True if `winLength` squares in that direction hold the same non-empty mark |
| `void clear(int square)` | Empties a square (to try a move and take it back) |
| `int scoreSquare(int square, String mark)` | How well a square lines up with that mark's pieces (for Hint and Hard) |
| `int distanceFromCenter(int square)` | 0 = the center; breaks ties between equal hint squares |
| `boolean isFull()` | True if no empty squares are left |
| `ArrayList<Integer> getEmptySquares()` | Every empty square number (the computer picks from this) |

**CSC110 concepts shown:** arrays, for loops, `if/else`, methods with parameters and return values, `ArrayList<Integer>`.

### `Game` — model
**Responsibility:** One game of tic-tac-toe, in progress or completed. Knows whose turn it is,
accepts or rejects moves, and records the result. The same class is used for the current game and past games (D7).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `xName` | `String` | Player who goes first (plays X) |
| `oName` | `String` | Player who goes second (plays O) |
| `mode` | `String` | `TWO_PLAYERS`, `VS_COMPUTER_EASY`, `VS_COMPUTER_INTERMEDIATE`, `VS_COMPUTER_HARD`, or `VS_COMPUTER_CHAOS` (D10, D16) |
| `board` | `Board` | The squares |
| `moves` | `ArrayList<Integer>` | Move history: square numbers in the order played. X always plays move 1, 3, 5... |
| `result` | `String` | `IN_PROGRESS`, `WIN`, `DRAW`, or `FORFEIT` |
| `winnerName` | `String` | Who won (`""` while in progress or for a draw) |
| `xErasesLeft`, `oErasesLeft` | `int` | Erases each player has left (start at 2) (D15) |
| `lockedSquare` | `int` | The square erased last turn (can't be placed on this turn), or -1 (D15) |
| `blocks` | `ArrayList<Block>` | Blocks still in effect (D17) |
| `xBlocksLeft`, `oBlocksLeft` | `int` | Blocks each player has left (2 on 3x3, 4 on 8x8) (D17) |
| `chaosCheatsLeft` | `int` | Sneaky changes the Chaos computer may still make (5 on 3x3, 8 on 8x8) (D16) |
| `extras` | `ArrayList<String>` | Blocks and Chaos changes in the order they happened, kept only so a game can be saved and reloaded exactly (D20) |

Constants: `TWO_PLAYERS = "Two Players"`, `VS_COMPUTER_EASY = "Vs Computer (Easy)"`,
`VS_COMPUTER_INTERMEDIATE = "Vs Computer (Intermediate)"`, `VS_COMPUTER_HARD = "Vs Computer (Hard)"`, `IN_PROGRESS = "in progress"`,
`WIN = "win"`, `DRAW = "draw"`, `FORFEIT = "forfeit"`, `VS_COMPUTER_CHAOS = "Vs Computer (Chaos)"`.
Number constants: `ERASES_PER_PLAYER = 2`, `BLOCK_LENGTH = 3`, `BLOCKS_PER_PLAYER_3X3 = 2`,
`BLOCKS_PER_PLAYER_8X8 = 4`, `CHAOS_CHEATS_3X3 = 5`, `CHAOS_CHEATS_8X8 = 8`.

| Method | Purpose |
|---|---|
| `Game(String xName, String oName, String mode, int size)` constructor | New empty board (size 3 or 8), no moves, `IN_PROGRESS` |
| `String getCurrentMark()` | `"X"` if an even number of moves have been made, else `"O"` |
| `String getCurrentPlayerName()` | Name of the player whose turn it is |
| `String makeMove(int square)` | Rejects the move if the game is over, the square isn't on the board, or the square is taken, and returns an error message. Otherwise places the mark, adds it to `moves`, checks for a win or draw, and returns `""` |
| `String eraseSquare(int square)` | Current player erases one opponent piece: uses the turn, locks the square, stores `-(square + 1)` in `moves`. Returns an error or `""` (D15) |
| `String blockSquare(int square)` | Current player blocks an empty square for `BLOCK_LENGTH` moves. Does not use the turn. Returns an error or `""` (D17) |
| `boolean isBlocked(int square)`, `int getBlocksLeft(String mark)` | Used by the rules and for drawing the board (D17) |
| `boolean chaosErase(int square)`, `boolean chaosMove(int from, int to)` | The Chaos computer's sneaky changes. They never use a turn and never give anyone a win (D16) |
| `ArrayList<Integer> getPlayableSquares()` | Empty squares except locked and blocked ones (computer and Hint use this) |
| `String getForfeitLoserName()` | Who loses if the game is quit now: the player whose turn it is, or the human in Vs Computer mode (D4) |
| `void forfeit()` | `getForfeitLoserName()` loses: `result = FORFEIT`, the other player is `winnerName` |
| `boolean isOver()` | True unless `result` is `IN_PROGRESS` |
| `boolean isVsComputer()` | True for any of the three Vs Computer modes (`!mode.equals(TWO_PLAYERS)`) |
| `String getLoserName()` | The other player when there's a winner, `""` for a draw |
| `boolean hasPlayer(String name)` | True if `name` matches X or O, trimmed and ignoring case (D2) |
| `String getStatusText()` | e.g. "Ana's turn (X)", "Ana wins!", "Draw!", "Ben forfeited. Ana wins!" |
| `ArrayList<String> getMoveDescriptions()` | e.g. "1. Ana (X): square 4", for reviewing moves (F7) |
| getters | `getXName`, `getOName`, `getMode`, `getBoard`, `getMoves`, `getExtras`, `getResult`, `getWinnerName` (no setters) |

**CSC110 concepts shown:** classes and objects, private fields, constructor, getters, `String` constants,
an object holding another object (`Board`), `ArrayList`, validation that returns a message.

### `Block` — model
**Responsibility:** One blocked square: which square, who blocked it, and how many moves it has left (D17).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `square` | `int` | The blocked square number |
| `ownerMark` | `String` | `"X"` or `"O"`: who placed the block |
| `movesLeft` | `int` | Moves until the block runs out (starts at 3) |

| Method | Purpose |
|---|---|
| `Block(int square, String ownerMark, int movesLeft)` constructor | Sets the three fields |
| `void countDown()` | One move was made: `movesLeft` goes down by 1 |
| `boolean isExpired()` | True when no moves are left; `Game.countDownBlocks` then removes it |
| getters | `getSquare`, `getOwnerMark`, `getMovesLeft` |

**CSC110 concepts shown:** a small class with private fields, a constructor, and getters; objects stored in an `ArrayList`.

### `PlayerTotals` — model
**Responsibility:** One player's wins, draws, and losses. It's built fresh from history every time it's
needed, so a game can never be counted twice.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | Player name |
| `wins`, `draws`, `losses` | `int` | Counts |

| Method | Purpose |
|---|---|
| `PlayerTotals(String name)` constructor | All counts start at 0 |
| `addWin()`, `addDraw()`, `addLoss()` | Add 1 to a count |
| getters + `int getGamesPlayed()` | For the totals table |
| `String toString()` | "Ana: 3 W / 1 D / 2 L" |

**CSC110 concepts shown:** a simple class with private fields, constructor, getters, `toString`.

### `GameManager` — manager
**Responsibility:** Owns all the games and enforces the rules that involve more than one game:
names, starting a game, who goes first, the computer's moves, forfeits, filters, and totals.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `history` | `ArrayList<Game>` | Completed games, oldest first |
| `currentGame` | `Game` | The game on the board (`null` before the first game). Stays set after it ends so the board can show the winner |
| `player1GoesFirstNext` | `boolean` | Which name box goes first in the next game. Flips every time a game starts (D3) |
| `random` | `Random` | Picks random squares and makes Intermediate's 50/50 choice |

Constant: `COMPUTER_NAME = "Computer"`.

| Method | Purpose |
|---|---|
| `GameManager()` constructor | Empty history, no current game, player 1 first |
| `String checkNames(String name1, String name2, String mode)` | Returns an error for a blank name, a name containing `\|`, "Computer" typed as a human name, or two names that match ignoring case. Returns `""` if OK. In Vs Computer mode, `name2` is always "Computer" |
| `String startGame(String name1, String name2, String mode)` | Checks names. Uses `player1GoesFirstNext` to decide who is X, then flips it. Creates `currentGame`. If the computer is X, it moves right away. Returns an error or `""` |
| `String makeMove(int square)` | Passes the move to `currentGame`. If the game just ended, adds it to `history`. Otherwise lets the computer answer. Returns the error from `Game`, or `""` |
| `void playComputerIfItsTurn()` | If it's Vs Computer, the game isn't over, and it's the computer's turn, plays `pickComputerSquare()`. Also called right after loading (D8) |
| `private int pickComputerSquare()` | Easy: `pickRandomSquare()`. Hard: winning square, else blocking square, else random. Intermediate: random half the time, otherwise Hard's choice. Hard uses `getHintSquare()` (D10, D14) |
| `private int pickRandomSquare()` | A random square from the board's `getEmptySquares()` |
| `private int findWinningSquare(String mark)` | Loops over the 8 lines. If a line has 2 of `mark` and 1 empty square, returns that square. Otherwise `-1` |
| `boolean hasGameInProgress()` | True if there's a current game that isn't over and has at least 1 move (used for the "Are you sure?" pop-up) |
| `void forfeitCurrentGame()` | With no moves, throws the game away. Otherwise forfeits it (`Game.forfeit`) and adds it to `history` |
| `boolean quittingCountsAsLoss()` | True if a game is going and at least one move was made. The screen uses it to decide whether to show the warning |
| `ArrayList<Game> filterGames(String name, String mode)` | Games where `hasPlayer(name)` is true AND the mode matches. Blank name or `ALL_MODES` ("All") means no filter for that part |
| `ArrayList<PlayerTotals> getTotals()` | Loops over history and adds a win/draw/loss to both players in each game |
| `int getHintSquare()` | Strongest square for the current player: win, else block, else best `Board.scoreSquare` (closest to center on a tie). -1 if no game is going (D13) |
| `PlayerTotals getTotalsFor(String name)` | One player's totals (0 / 0 / 0 if they have no completed games). Used by the board's score bar |
| `private PlayerTotals findTotals(ArrayList<PlayerTotals> list, String name)` | Finds a player's totals in the list (ignoring case), or adds a new one |
| getters | `getHistory`, `getCurrentGame`, `isPlayer1GoesFirstNext` |
| for loading only | `addToHistory(Game)`, `setCurrentGame(Game)`, `setPlayer1GoesFirstNext(boolean)` |

**CSC110 concepts shown:** `ArrayList<Game>` of objects, for-each loops, searching a list,
building and returning a new list, `boolean` flags, methods that return error messages, `null` checks.

### `GameFileStore` — file store
**Responsibility:** Writes `GameManager`'s data to `data/games.txt` and reads it back.
The board is never saved. It's rebuilt by replaying the saved moves through `Game.makeMove` (D7).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `filePath` | `String` | `"data/games.txt"` |

| Method | Purpose |
|---|---|
| `GameFileStore(String filePath)` constructor | Tests can use a different file |
| `void save(GameManager manager)` | Writes the `NEXT` line, one `GAME` line per completed game, and a `CURRENT` line if a game is in progress |
| `GameManager load()` | Missing file → empty manager. Broken line → skipped. (The board screen makes the computer move after loading, if it is its turn) |
| `private Game rebuildGame(String[] parts, String movesText, String extrasText)` | Makes a `Game` and replays the moves and extras through the normal rules. Returns `null` if the line is broken. `readLine` then calls `forfeit()` for a saved forfeit and skips the game if the replayed result doesn't match the saved one |
| `private String movesText(Game game)`, `extrasText(Game game)` | `[0, 4, 8]` → `"0,4,8"`, or `-` if empty |

**CSC110 concepts shown:** `String` methods (`split`, `trim`), loops, building strings.
BEYOND CSC110: reading and writing files, `try/catch`, `Integer.parseInt`.

### UI classes (Swing; no rules in here)
| Class | Responsibility |
|---|---|
| `Main` | `main` method: opens `MainWindow` (which loads the save file with `GameFileStore`) |
| `MainWindow` (extends `JFrame`) | Teal header with tabs Play / New Game / History / Rules. Holds the `GameManager` and `GameFileStore`. Switches screens (`showStart`, `showBoard`, `showHistory`). `saveNow()` is called after every move, start, and forfeit |
| `StartPanel` (extends `JPanel`) | Two name boxes, a color choice per player (D11), a mode choice, and a difficulty choice (Easy/Intermediate/Hard, shown only for Vs Computer) that picks one of the three Vs Computer modes. Start calls `startGame` and shows the error, or goes to the board |
| `BoardPanel` (extends `JPanel`) | 9 buttons (empty ones change color on mouse hover), a status line (`getStatusText()`), the turn banner, and Hint / Erase / Block buttons. A click calls `makeMove(square)` and shows the error if there is one. New Game calls `MainWindow.showStart()`, which shows the "Are you sure?" pop-up when `quittingCountsAsLoss()` is true, then calls `forfeitCurrentGame()` |
| `HistoryPanel` (extends `JPanel`) | History list, player and mode filters, the selected game's moves, and the totals table |
| `PieceColors` | The piece color names (incl. Rainbow) and the Color or rainbow gradient for each (D11). UI only |
| `SquareButton` (extends `JButton`) | One board square. Draws its emoji piece itself in the player's color or a rainbow gradient |
| `RulesPanel` (extends `JPanel`) | The Rules tab: how to play, erases, and blocks. Leaves Chaos out on purpose (D18) |
| `TurnBanner` (extends `JPanel`) | The colored "whose turn" banner on the board, in that player's piece color (D19) |
| `Style` | The modern look: colors, fonts, rounded buttons and drop-downs. UI only |

## Where the rules live
| Rule | Class.method |
|---|---|
| Move must be on an empty square on the board while the game is going | `Game.makeMove` |
| Turns alternate, X first | `Game.getCurrentMark` (based on move count) |
| 3 in a row wins, full board with no winner is a draw | `Board.findWinnerMark`, `Board.isFull`, called by `Game.makeMove` |
| Names: not blank, no `\|`, not "Computer", not the same ignoring case | `GameManager.checkNames` |
| First player switches every new game. Whoever goes first plays X | `GameManager.startGame` |
| Computer plays a legal square, including right after start or load | `GameManager.playComputerIfItsTurn` |
| Difficulty: Easy is random; Hard plays the Hint move (win, else block, else best square); Intermediate plays like Hard half the time | `GameManager.pickComputerSquare`, `GameManager.findWinningSquare` |
| Erase: 2 per player, opponent's piece only, uses the turn, square locked for one turn (D15) | `Game.eraseSquare` |
| Block: free, lasts 3 moves, limited per player, must leave enough open squares (D17) | `Game.blockSquare`, `Game.countDownBlocks` |
| Chaos computer: limited sneaky erases and moves, never a turn, never an instant win (D16) | `GameManager.maybeCheat`, `Game.chaosErase`, `Game.chaosMove` |
| Forfeit: player whose turn it is loses (the human vs Computer). A game with no moves is thrown away | `GameManager.forfeitCurrentGame`, `Game.forfeit` |
| Only completed games go into history | `GameManager.makeMove`, `GameManager.forfeitCurrentGame` |
| Each completed game counted once, for both players | `GameManager.getTotals` (calculated, never stored) |
| Filter by player (ignoring case) and/or by mode | `GameManager.filterGames` |
| Missing file → empty history. Broken line → skipped | `GameFileStore.load`, `GameFileStore.rebuildGame` |

## Save file format
File: `data/games.txt`. One record per line, fields separated by `|`. Moves are square numbers separated by commas.
Names are written X player first, then O player.
```
NEXT|player1                                      ← who goes first next game: player1 or player2
GAME|xName|oName|mode|size|result|moves|extras    ← one per completed game (result: win, draw, forfeit)
CURRENT|xName|oName|mode|size|moves|extras        ← only if a game is in progress (at most one)
```
`size` is 3 or 8. A move that is an erase is saved as `-(square + 1)`. `extras` are the things that change
the board without being a turn (D20): `3:B:8` = before turn 3, Block square 8; `3:E:4` = Chaos erased square 4;
`3:M:4:7` = Chaos moved a piece from 4 to 7. An empty moves or extras list is written as `-`.

Example:
```
NEXT|player2
GAME|Ana|Ben|Two Players|3|win|0,4,1,5,2|-
GAME|Ben|Ana|Two Players|3|forfeit|4,0|-
GAME|Cleo|Ana|Two Players|3|win|4,0,-1,8,3,2,5|-
CURRENT|Ana|Computer|Vs Computer (Easy)|3|4,0,8,2|-
```
`data/games.txt` is the live save file. `data/sample-games.txt` is a clean copy to reset it from.
The winner isn't saved. Replaying the moves works it out (for a forfeit, the player whose turn it was loses),
and if the replay doesn't match the saved result, that line is skipped as broken.
