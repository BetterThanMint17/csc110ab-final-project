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
