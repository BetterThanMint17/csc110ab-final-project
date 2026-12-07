# Tic-Tac-Toe

A Java Swing tic-tac-toe game for two players or one player against the computer, with saved game history and win / draw / loss totals.

![Screenshot](docs/images/screenshot.png)

## How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh`

The app comes with sample games in `data/games.txt`, so the History tab has something to show right away.
To reset it, copy `data/sample-games.txt` over `data/games.txt`.

## Features
- Two Players or Vs Computer (Easy, Intermediate, Hard, and Chaos)
- 3x3 board (3 in a row wins) or 8x8 board (5 in a row wins)
- Clear messages for bad input: taken squares, blank or duplicate names, the reserved name "Computer"
- Extra moves: Hint, Erase (remove one opponent piece), and Block (close a square for 3 moves)
- Quitting a game in progress counts as a forfeit, after an "Are you sure?" pop-up
- History of every finished game, filtered by player or mode, with each game's moves
- Win / draw / loss totals for every player, counted from the history
- Saves after every move: close the app and reopen it to keep playing the same game
- Piece colors for each player, a turn banner, and a Rules tab

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md) · [Decisions](docs/decisions.md)

Built for CSC110 with Claude Code as a pair programmer.
