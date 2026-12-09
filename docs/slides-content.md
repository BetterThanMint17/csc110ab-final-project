# Slide Content

Build these 7 slides in Google Slides, PowerPoint, or Canva. Export a PDF to `docs/slides.pdf` and upload
it to Canvas. Slides plus the live demo take about 5 minutes, then about 3 minutes of Q&A.

Repo: https://github.com/BetterThanMint17/csc110ab-final-project

The speaker notes are a starting point. Say them in your own words.

**Built deck (Dec 7):** https://claude.ai/artifact/9qbMQa5usyrkysRyG2tA8A. It follows the updated outline in
`docs/reference/slide-deck-outline.md`: 1 the app · 2 features (then the demo) · 3 who goes first ·
4 Intermediate + Chaos · 5 connecting it to class (my top 3 concepts) · 6 what I learned · 7 Questions? ·
appendix: my classes, my data. The content below is the draft it was built from.

---

## Slide 1: The app & the user
**Title:** Tic-Tac-Toe

**Bullets:**
- Two players, or you vs computer
- 3x3 or 8x8 board
- Keeps every game and the score
- By (your name)

**Image:** a screenshot of the board in the middle of a game.

**Speaker notes:** "This is a tic-tac-toe game for two people on one computer, or one person against the
computer. It remembers every game you finish and keeps a win, draw, and loss count for each player. Let me
show you." **Then switch to the live demo (`docs/demo-script.md`, about 3 minutes).**

---

## Slide 2: My classes at a glance
**Title:** My classes at a glance

**Model (data + rules, no Swing):**
| Class | One line |
|---|---|
| [`GameManager`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/GameManager.java) | Owns the list of finished games and the current game |
| [`Game`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/Game.java) | One game: names, mode, moves, result |
| [`Board`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/Board.java) | The squares, and finding a winner |
| [`Block`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/Block.java) | One blocked square and its countdown |
| [`PlayerTotals`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/PlayerTotals.java) | One player's wins, draws, losses |
| [`GameFileStore`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/GameFileStore.java) | Saves and loads the text file |

**UI (Swing screens, no rules):**
| Class | One line |
|---|---|
| [`Main`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/Main.java) | Starts the app |
| [`MainWindow`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/MainWindow.java) | The window and its tabs |
| [`StartPanel`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/StartPanel.java) | Names, mode, board size, colors |
| [`BoardPanel`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/BoardPanel.java) | The Play screen |
| [`HistoryPanel`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/HistoryPanel.java) | Past games, filters, totals |
| [`RulesPanel`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/RulesPanel.java) | How to play |
| [`SquareButton`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/SquareButton.java) | One square, draws its piece |
| [`TurnBanner`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/TurnBanner.java) | Shows whose turn it is |
| [`PieceColors`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/PieceColors.java) | The piece color choices |
| [`Style`](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/Style.java) | Colors, fonts, rounded buttons |

**Speaker notes:** "I have 16 classes in two groups. The six model classes hold the data and all the rules,
and they never use Swing. The screens only show things and call the model. `GameManager` is the one object
the screens talk to: it owns the list of finished games, and each `Game` owns its own board and moves."

---

## Slide 3: Steering → code: who goes first
**Title:** I made the first player switch

**Bullets:**
- Claude suggested: Player 1 always first
- I changed: switch every game
- Why: fairer, especially on 8x8
- So now: `GameManager.startGame()`
- CSC110 concept: `if / else` + a `boolean` field

**Snippet:** [`GameManager.java` lines 58-63](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/GameManager.java#L58-L63)
```java
        if (player1GoesFirstNext) {
            currentGame = new Game(name1, name2, mode, size);
        } else {
            currentGame = new Game(name2, name1, mode, size);
        }
        player1GoesFirstNext = !player1GoesFirstNext;   // ← key line: flips every game
```

**Speaker notes:** "Claude suggested Player 1 always goes first. I felt that wasn't balanced, and on the 8x8
board the first player would have an advantage every time. So there is a `boolean` called
`player1GoesFirstNext`. The `if / else` decides which name is passed to the `Game` constructor first, and
that player is X. The last line flips it for the next game. You saw this in the demo when Ben went first."

---

## Slide 4: Steering → code: a middle difficulty
**Title:** I added Intermediate

**Bullets:**
- Claude suggested: Easy and Hard only
- I changed: add Intermediate
- Why: a step between the two
- So now: `GameManager.pickComputerSquare()`
- CSC110 concept: `if / else` validation + Boolean logic (`&&`, `||`)

**Snippet:** [`GameManager.java` lines 201-207](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/GameManager.java#L201-L207)
```java
        if (mode.equals(Game.VS_COMPUTER_HARD) || mode.equals(Game.VS_COMPUTER_CHAOS)) {
            return getHintSquare();
        }
        if (mode.equals(Game.VS_COMPUTER_INTERMEDIATE) && random.nextBoolean()) {   // ← key line
            return getHintSquare();
        }
        return pickRandomSquare();
```

**Speaker notes:** "Claude suggested only Easy and Hard. I wanted a level for players who got past Easy but
were struggling against Hard. Hard always plays the smart square. Easy always plays a random one.
Intermediate flips a coin with `random.nextBoolean()`: half the time it plays smart, half the time random.
It only took one extra `if`."

---

## Slide 5: Steering → code: Chaos stays a secret
**Title:** I kept Chaos a surprise

**Bullets:**
- Claude suggested: "CPU stole your square!" message
- I changed: no message at all
- Why: a gag should surprise you
- So now: `Game.chaosErase()` returns a `boolean`
- CSC110 concept: methods with parameters & return values

**Snippet:** [`Game.java` lines 222-232](https://github.com/BetterThanMint17/csc110ab-final-project/blob/main/src/Game.java#L222-L232) (showing lines 227-231)
```java
        board.clear(square);
        lockedSquare = square;
        chaosCheatsLeft--;
        extras.add(moves.size() + ":E:" + square);
        return true;   // ← key line: true or false, never a message
```

**Speaker notes:** "Chaos is a hidden difficulty where the computer cheats by erasing or moving your pieces.
Claude suggested showing a message when it happens. I said no, because I wanted it to be a gag where the
player doesn't know what's going on. Most of my rule methods return a `String` error message for the screen
to show. This one returns only `true` or `false`, so there is nothing to show. The Rules tab leaves Chaos
out too."

---

## Slide 6: My data
**Title:** My data

**Bullets (key fields):**
- `moves`: `ArrayList<Integer>`, squares in order
- `history`: `ArrayList<Game>`, finished games
- `result`: `String` constant (win / draw / forfeit)
- Saved: names, mode, size, moves
- Calculated: board, winner, turn, totals

**Real lines from `data/sample-games.txt`:**
```
NEXT|player2
GAME|Ana|Ben|Two Players|3|win|0,4,1,5,2|-
GAME|Ben|Ana|Two Players|3|forfeit|4,0|-
CURRENT|Ana|Computer|Vs Computer (Easy)|3|4,0,8,2|-
```

**Speaker notes:** "One line per game, with a `|` between fields. The X player's name comes first. The most
important field is `moves`, a list of square numbers in the order they were played. I don't save the board or
the winner. When the app opens, it plays the saved moves again through the same `makeMove` method a click
uses, and that rebuilds the board and works out the winner. Totals are never saved either. They are counted
from `history` every time, so a game can't be counted twice."

---

## Slide 7 (optional): What I learned
**Title:** What I learned

**Bullets:**
- A lot happens under the hood
- More code than I expected
- Steering the AI is a skill
- AI isn't perfect: check its work

**Speaker notes:** Use your own words from section 4 of `docs/final-writeup.md`. One lesson about programming
and one about working with AI is enough. It's fine to say this out loud and skip the slide.

---

## Screenshots to take (also your backup if the app misbehaves)
Save these in `docs/images/`:
1. `screenshot.png`: the board in the middle of a game. The README already points to this file name.
2. The History screen with the totals.
3. An error message (for example, two players with the same name).
