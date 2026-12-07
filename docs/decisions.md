# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: Tic-tac-toe instead of Snake
**Decided:** Build the Arcade Game as tic-tac-toe, with two modes: two local players, or vs. a computer that makes random legal moves.
**Why:** Tic-tac-toe has simple rules and a small fixed board, so it's easy to save and resume. That leaves more time for the parts worth the most points: game history, filters, totals, and explaining the code.
**Other options:** Snake (its moving, growing body makes saving and resuming harder).

## D2: How player names are compared
**Decided:** Names are trimmed and compared ignoring capital letters ("carlos" and "Carlos " are the same player). Blank names are rejected, and so are two players with the same name in one game.
**Why:** Otherwise one person's totals could split into two players, and history filters would miss games.
**Other options:** Exact matching (simpler, but "Carlos" and "carlos" would count as different players).

## D3: First player switches every game
**Decided:** The player who goes first switches every new game, no matter who is playing. Whoever goes first plays X. The app saves who starts next.
**Why:** Fairer than Player 1 always going first, and it only needs one saved value.
**Other options:** Player 1 always first (simplest); switching only when the same two players play again (needs a list of every matchup).

## D4: Quitting a game is a forfeit
**Decided:** Clicking New Game during a game asks "Are you sure? This counts as a loss." If yes, the player whose turn it is loses (in Vs Computer mode, the human). The game is recorded with the result "forfeit". A game with no moves is thrown away and not counted.
**Why:** Stops players from quitting to avoid a loss, and the confirmation stops accidental losses.
**Other options:** Throwing away unfinished games with no penalty; asking who is quitting (more UI to build).

## D5: The computer is a player named "Computer"
**Decided:** In Vs Computer mode the computer is a normal player named "Computer", with its own totals and history filter. Humans can't use that name.
**Why:** Every game always has two players, so the code stays simpler, and "how often does the computer beat me?" is a fun stat.
**Other options:** Not tracking the computer at all.

## D6: The board is a 1D array of 9 squares
**Decided:** `Board` stores `String[9]`, with squares numbered 0–8 (left to right, top to bottom). A move is just a square number.
**Why:** Uses arrays I already know, and a move history saves as a short list like "0,4,8".
**Other options:** A 2D array `String[3][3]` (closer to how the board looks, but harder to save and not covered in class yet).

## D7: One `Game` class for current and past games, rebuilt from moves on load
**Decided:** The same `Game` class holds the game being played and every completed game. The save file stores only the move list, and loading replays the moves to rebuild the board and result.
**Why:** One less class, past games can show their moves for free, and replaying catches broken save lines.
**Other options:** A separate `GameRecord` class for finished games; saving the board squares directly.

## D8: Computer moves right after loading if it's its turn
**Decided:** If the app reopens on the computer's turn (for example, it closed right after the human moved), the computer moves immediately.
**Why:** Same rule as "the computer moves right away when it goes first", so it's one method, `GameManager.playComputerIfItsTurn()`.
**Other options:** Waiting for the human to click (the board would look stuck).

## D9: Names can't contain "|"
**Decided:** `GameManager.checkNames` rejects names with the `|` character.
**Why:** `|` separates fields in the save file, so a name containing it would break that line.

## D10: Computer difficulty is part of the mode
**Decided:** Vs Computer has three difficulties. Easy picks a random square. Hard wins if it can, otherwise blocks the human's win, otherwise picks a random square. Medium plays like Hard half the time and randomly the other half. The difficulty is saved as part of the mode ("Vs Computer (Easy)", "Vs Computer (Medium)", "Vs Computer (Hard)"). "Computer" stays one player in the totals for all difficulties. Priority: Should.
**Why:** Putting the difficulty in the mode means the mode filter and the save file work without a new field. Hard only needs loops and if/else, so I can explain it.
**Other options:** A separate difficulty field (more code); an unbeatable computer (needs recursion, beyond CSC110); separate totals per difficulty (three fake players).

## D11: Players can pick colors for their emoji pieces (Could)
**Decided:** Keep the emoji pieces (❌ / ⭕). On the Start screen, each player picks a color for their piece from this list: Red, Blue, Cyan, Mint, Yellow, Green, Black, Silver, Grey, or Rainbow (a left-to-right rainbow gradient) (student's choice). The color is only used to draw the board. It isn't saved and it isn't a game rule, so it lives in the UI (`StartPanel`, `BoardPanel`). Priority: Could, built after F1 so there's a board to color.
**Why:** Players asked to personalize their pieces. The board draws the emoji with the "Segoe UI Symbol" font, which draws them in one color, so the text color recolors them. If a computer can't draw the emoji, the board shows plain "X" / "O" letters instead.
**Other options:** Bold letters instead of emoji (always recolorable, but loses the emoji look); saving the colors in `data/games.txt` (changes the save format for a small extra).

## D12: Try an 8x8 board (5 in a row) as a Start screen choice (experiment, branch `try-8x8`)
**Decided:** On the Start screen, players pick a 3x3 board (3 in a row wins) or an 8x8 board (5 in a row wins). `Board` takes a size, numbers squares as `row * size + column`, and checks for a win by looking right, down, and along both diagonals from every square. Moves are shown as "row 2, column 3". Built on the `try-8x8` branch so the 3x3 game on `main` stays safe until I decide to keep it.
**Why:** I wanted to try a bigger board. 3 in a row would be too easy on 8x8, so it uses Gomoku's 5 in a row. Keeping 3x3 as a choice keeps my working game, the tests, and the prototype.
**Other options:** Replacing 3x3 entirely; 3 or 4 in a row on 8x8. **Still open:** saving (F9) must store the board size; the computer is random only, so Hard mode (F10) needs a plan for 8x8.

## D13: Hint button with "smart rules"
**Decided:** The board has a Hint button. It highlights the strongest square for the player whose turn it is: 1) win now if possible, 2) otherwise block the opponent's win, 3) otherwise the square that best lines up with your pieces and blocks theirs (`Board.scoreSquare`), closest to the center on a tie. The rules live in `GameManager.getHintSquare` so they're tested, and the Hard computer (F10) can reuse them. Hints are unlimited and not saved. Also decided: keep the 8x8 board (merged into main).
**Why:** Works on both 3x3 and 8x8 and uses only loops and if/else, so I can explain it.
**Other options:** Minimax (perfect on 3x3, but uses recursion, which is beyond CSC110, and is too slow for 8x8).

## D14: Difficulties are Easy, Intermediate, and Hard; Hard uses the Hint rules
**Decided:** "Medium" is renamed "Intermediate". Easy picks a random square. Hard plays the same move the Hint button would (win, else block, else best-scoring square). Intermediate plays Hard's move half the time and a random square the other half. The difficulty choice only appears on the Start screen in Vs Computer mode. Updates D10.
**Why:** The student chose the name "Intermediate". Reusing `getHintSquare` means one set of smart rules, tested once, and the Hard computer is as strong as the hints.
**Other options:** Keeping D10's Hard (win, else block, else random), which is weaker than the Hint.

## D15: Each player gets 2 erases per game
**Decided:** On their turn, a player can erase ONE of the other player's pieces instead of placing a piece. Each player has 2 erases per game. The erased square is locked for one turn: the other player can't place there on their very next move. The computer never erases. The Hint and the computer skip the locked square (`Game.getPlayableSquares`). An erase is stored in the moves list as a negative number, `-(square + 1)`, so turns still alternate by counting moves and the save file (F9) can store erases without a new field. Rules live in `Game.eraseSquare` and `Game.makeMove` and are tested.
**Why:** The student wanted a comeback move. Making the erase use your whole turn and locking the square stops the opponent from just putting the piece right back.
**Other options:** Erasing any piece (including your own); erasing two pieces at once; both players skipping a turn; letting Hard use erases.

## D16: Chaos difficulty, a computer that quietly cheats
**Decided:** A fourth difficulty, "Chaos," plays like Hard. On each computer turn, while it has cheats left, there is a 1 in 4 chance that it first erases or moves (picked at random) one of the human's pieces, chosen at random. It gets 5 cheats per game on 3x3 and 8 on 8x8. There is no message, and cheats are NOT stored in the moves list, so they never use a turn and never show in history. A move that would give the human a winning line is refused, and the piece is erased instead. Rules live in `Game.chaosErase` and `Game.chaosMove` (tested). The dice roll lives in `GameManager.maybeCheat`.
**Update:** After a cheat, the square the human's piece left is locked for the computer's placement that turn (reusing the Erase lock), so a cheat can never set up an instant win. Chaos doesn't cheat on a turn when the human's Erase has already locked a square.
**Why:** The student wanted a gimmick difficulty that feels "off" without the game ever saying why. Limiting the number of cheats keeps it beatable, and the lock gives the player a chance to answer.
**Other options:** Showing a "CPU stole your square!" message (the student turned this down because they want it subtle); naming it "Impossible"; cheating every turn.

## D17: Blocking squares for 3 moves
**Decided:** On their turn, a player may click Block and pick an empty square. Blocking does NOT use their turn. Nobody can play on a blocked square for the next 3 moves (placed pieces and erases both count). Because blocking is free and 3 is odd, a block always runs out on the OTHER player's turn, so they get first chance at that square without any extra rule. Each player may block 2 squares per game on 3x3 and 4 on 8x8, one at a time or several in the same turn, and blocks may overlap. (First version: blocks of exactly 2 squares picked together; the student changed it so squares can be used one at a time.) A block is refused if it would leave fewer than 3 open squares, so nobody is ever stuck with no legal move. The computer never blocks, and the computer and Hint skip blocked squares (`Game.getPlayableSquares`). Blocks aren't saved in the moves list. Rules live in `Game.blockSquares` and the new `Block` class (tested).
**Why:** The student wanted a strategy move that holds space without costing a turn, and that is fair to the opponent when it ends.
**Other options:** Making the block use a turn; counting 3 rounds instead of 3 moves; letting the computer block.

## D18: A Rules tab that leaves Chaos out
**Decided:** A new Rules tab (`RulesPanel`) explains winning, Erase, Block, Hint, the Easy/Intermediate/Hard computer, and History. It deliberately says nothing about Chaos.
**Why:** The student wants Chaos to stay a hidden surprise.
**Other options:** A pop-up Help dialog; listing Chaos without describing what it does.

## D19: A colored turn banner and a short pause between turns
**Decided:** The status line is now a banner (`TurnBanner`) in the current player's chosen color (Rainbow included). It shows the winner's color when someone wins and grey for a draw. After each placed piece or erase, the board pauses: the computer "thinks" for 1 second ("Computer is thinking..."), and Two Players pauses for half a second. Clicks are ignored during the pause. Blocking doesn't start a pause because it doesn't use a turn. To make this possible, `GameManager.makeMove` no longer answers with the computer's move right away. The screen calls `playComputerIfItsTurn` when the pause ends, using a new `isComputersTurn()` check.
**Why:** The student felt the game was rushed ("go go go") and wanted it to be clear whose turn it is.
**Other options:** A pop-up message every turn (too interrupting); a banner with no pause in Two Players.

## D20: The save file also keeps the board size and the "extras"
**Decided:** Each game line has two fields the first design didn't: the board `size` (3 or 8) and `extras`. Extras are the things that change the board without being a turn: Blocks and the Chaos computer's secret changes. `Game` records each one as text like `3:B:8` (before turn 3, Block square 8) in a new `extras` list, and `GameFileStore` replays them in order with the moves when it loads. Piece colors are still not saved (D11): a resumed game uses Red and Blue. `data/games.txt` is the live save file and `data/sample-games.txt` is a clean copy to reset it from.
**Why:** The board is rebuilt by replaying the moves (D7). Without the size, an 8x8 game can't be rebuilt. Without the extras, a Chaos game replays to a different board, so it would be skipped as a broken line and vanish from history, and a resumed game would forget its blocked squares. This replaces the part of D17 that said blocks aren't saved.
**Other options:** Saving the whole board square by square (then the winner and move list could disagree with it); not saving Chaos games at all.
