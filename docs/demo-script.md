# Demo Script

About 3 minutes. The story: **Ana and Ben are roommates who play tic-tac-toe to decide who does the
dishes, and they want the app to keep score.**

**Reset before demo:** copy the sample file over the live save file, so the demo starts the same every time.
- Git Bash: `cp data/sample-games.txt data/games.txt`
- Windows Command Prompt: `copy data\sample-games.txt data\games.txt`

Then start the app: `bash run.sh` (or double-click `run.bat`).

The board is numbered like this:
```
0 | 1 | 2
3 | 4 | 5
6 | 7 | 8
```

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | Start the app. It opens on Ana's unfinished game against the computer. | "The app opens right where Ana left off, because every move is saved to a text file." | Reopen an unfinished game |
| 2 | Click the top-middle square (1). The computer answers. | "This is Vs Computer mode: the computer always answers with a legal move." | Computer opponent, legal moves |
| 3 | Click **History**. Point at the list of games and the totals. Read Ana's wins out loud. | "Every finished game is kept, and the wins, draws, and losses are counted from that list." | Record of completed games, calculated totals |
| 4 | Click **New Game**. The "Are you sure?" pop-up appears. Click **Yes**. | "Quitting a game in the middle counts as a loss, so the app warns you first." | Restart without deleting past results |
| 5 | On the Start screen choose **Two Players**. Type `Ana` and `ana`. Click **Start**. | "Two players can't have the same name, so the app rejects it and tells me why." | **Error case** (bad input) |
| 6 | Change the second name to `Ben`. Click **Start**. Point at the turn banner: Ben goes first. | "Ben goes first this time, because the first player switches every game." | Two-player mode, visible game state |
| 7 | Ben clicks 0. Ana clicks 4. Ben clicks 1. Ana clicks **1 again** (taken). | "That square is taken, so the move is rejected and it is still Ana's turn." | **Error case** (illegal move) |
| 8 | Ana clicks 2. Ben clicks 3. Ana clicks 6. "Ana wins" shows. | "Ana gets three in a row on the diagonal, and the board stops taking clicks." | Win detection, alternating turns |
| 9 | Click **History**. The new game is in the list. Read Ana's wins again: one higher than in step 3. | "The game was added once, and Ana's wins went up by one." | **Summary updating**, each game counted once |
| 10 | Type `Ben` in the player filter. Then click one game to show its moves. | "I can filter by player or mode, and review the moves of any past game." | Filter history, review moves |
| 11 | Click **New Game**, enter `Ana` and `Ben` again, click **Start**. Make 3 moves. | "Now Ana goes first. I'll make three moves and then close the app." | Alternating first player |
| 12 | **Close the app. Run it again.** Same board, same names, same turn. Click **History**. | "Everything came back: the unfinished game, the history, and the totals." | **Save → close → reopen** |

**If you have 20 extra seconds:** on the Start screen show the 8x8 board option and the Chaos difficulty,
without playing them.

## Backup plan
- Put a screenshot of the board, the History screen, and one error message in the slides.
- If the app won't start: run `bash test.sh` to show the 31 tests pass, and talk through the screenshots.
- If the save file looks wrong: close the app, run the reset command above, and start again.
- If the computer's random move surprises you in step 2, it doesn't matter. You quit that game in step 4.
