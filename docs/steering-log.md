# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-11-25: Proposal and project plan
- **Goal:** Pick a project and write the proposal, then turn it into a project plan with rules, build order and test checklist.
- **What I asked for:** Help choosing a project. I like games, so I picked the Arcade Game (tic-tac-toe). Then I asked for a plan that covers every requirement.
- **How I steered / corrected Claude:**
  - Claude recommended one stretch goal (a smarter computer). I asked if I could have more than one, and chose replaying moves and a 4×4 board instead.
  - I didn't lock in a theme yet. I want to decide it during the prototype.
  - Claude recommended Player 1 always going first. I chose to switch who goes first every game.
  - Claude recommended throwing away unfinished games when you click New Game. I decided quitting should count as a loss, but the app has to warn the player first with an "Are you sure?" message.
  - Before saving, I asked Claude to list any unanswered questions so nothing was skipped.
- **What I learned:**
  - Tic-tac-toe is easier to save and resume than Snake.
  - A plan has to decide rules the assignment leaves open, like who goes first and what quitting means.
  - A Git tag is a snapshot of my work on the due date.
- **Next:** Pick a theme, then `/class-design` and `/ui-prototype` (due Mon Nov 30).

## 2026-11-30: Class design and UI prototype
- **Goal:** Finish the class design and build a clickable HTML prototype for the Nov 30 deliverable.
- **What I asked for:** A prototype of the whole app: board, new game screen and history.
- **How I steered / corrected Claude:**
  - Claude recommended plain X / O pieces. I chose emoji pieces (❌ / ⭕) as my theme instead.
  - I chose to open the app on the board when a game is unfinished, and to show errors as a red line instead of pop-ups.
  - I decided to push my work now and finish the prototype write-up (`04-ui-prototype.md`, screenshots) later.
- **What I learned:** A prototype is a cheap rough draft for finding problems before writing Java. A deliverable is turned in by pushing to GitHub and tagging it, not by emailing it.
- **Next:** Click through the prototype using my test checklist, write my findings in `docs/04-ui-prototype.md`, add screenshots, then `/build-feature`.

## 2026-11-30: Computer difficulty, full-window layout, and style
- **Goal:** Improve the prototype before finishing the Nov 30 write-up.
- **What I asked for:** A difficulty option for the computer, a prototype that fills the whole screen instead of a small website-style box, and more style.
- **How I steered / corrected Claude:**
  - Adding difficulty was my idea. Claude recommended only Easy + Hard. I chose Easy + Medium + Hard.
  - I agreed with Claude's ideas to make difficulty a Should feature and save it as part of the mode ("Vs Computer (Hard)").
  - I chose a "clean modern" style with a teal accent, plus hover colors on empty squares and a score bar on the board.
  - I asked Claude what it meant that my prototype write-up was "empty".
- **What I learned:**
  - The clickable prototype and the write-up (`04-ui-prototype.md`) are two separate parts of the deliverable.
  - The prototype's style has to be something I can really build in Swing (colors, fonts, borders: yes; glows and animations: hard).
  - Hard mode only needs loops and if/else: win if you can, otherwise block, otherwise pick a random square.
- **Next:** Click through the new prototype, take screenshots, and fill in `docs/04-ui-prototype.md`.

## 2026-11-30: First Java build (board, Start screen, piece colors, History)
- **Goal:** Start building the real Swing app.
- **What I asked for:** Color options for the X and O pieces, then a playable app with names,
  a computer opponent, colors, and History.
- **How I steered / corrected Claude:**
  - I asked for players to pick colors for X and O. Claude said emoji can't be recolored and
    suggested plain letters. I chose to keep the emoji with color options anyway.
  - I asked Claude to always ask if I want to see the app after every change.
  - The first build was only a bare board. I pushed back: no names, no CPU mode, no colors,
    no History, no "Are you sure?" warning. I told Claude to give players the options on a
    screen before the game starts.
  - I picked the color list (Cyan, Mint, Red, Blue, Yellow, Green, Black, Silver, Grey) and
    then added a Rainbow gradient option.
  - I asked for the Java app to look like my HTML prototype, with the full History screen.
  - I decided to try an 8×8 board with 5 in a row, as a choice on the Start screen, on a
    separate branch so I don't lose my working 3×3 game.
- **What I learned:**
  - "F1", "F2"... are feature numbers in my plan, not keyboard keys.
  - The HTML prototype and the Java app are separate. The Java app is built one feature at a time.
  - A Git tag like `plan-design-prototype` is a fixed snapshot, so it doesn't show newer work.
- **Next:** Try the 8×8 board on a branch. Still to do: F4 "Are you sure?", F9 saving, F10 difficulty.

## 2026-12-02: Chaos difficulty, Blocking, Rules tab, modern look, turn banner
- **Goal:** Add gimmick features and make the app feel like a modern game.
- **What I asked for:** A Block move that holds empty squares for 3 turns, a sneaky "cheating" CPU
  difficulty, a Rules tab, a less 2000s-looking UI, a window that fits the screen, and a banner
  that shows whose turn it is with a short pause between turns.
- **How I steered / corrected Claude:**
  - Claude suggested Chaos should show a message like "CPU stole your square!". I said no: it has
    to be subtle, with no message. I set the odds: 1 in 4, at most 5 cheats on 3x3 and 8 on 8x8.
  - I chose the Block rules: it doesn't use your turn, lasts 3 moves total, the opponent gets the
    first chance at the square when it runs out, and blocks can overlap.
  - Claude built Chaos first and waited on Blocking. I pointed out Blocking was missing and asked for it.
  - Claude built blocks as 2 squares picked together. I changed it so players can use their
    blocks one square at a time.
  - I asked that the CPU not place on the square it just cheated on, so a cheat can't set up an
    instant win and I get a chance to react.
  - I asked for a Rules tab that leaves Chaos out, so it stays a surprise.
  - I said the UI looked like the 2000s (boxy dropdowns, gradient arrow, plain title) and asked
    for a modern look with a tiny X and O in the title. I kept the teal colors.
  - I noticed the Start Game button was cut off when the app opened and asked for the UI to fit the screen.
  - I asked for a turn banner and a pause so the game doesn't feel rushed, and for the banner to
    use each player's chosen color.
- **What I learned:**
  - Making blocking free and lasting an odd number of moves (3) means it always runs out on the
    opponent's turn, so the "first chance" rule comes for free.
  - Swing's default look is "Metal". Restyling it without libraries means writing our own drawing code.
  - To pause before the computer moves, the screen (with a Swing Timer) has to decide when the
    computer plays, not the model.
- **Next:** F9 saving, the final write-up and concept map, and demo prep. The final is due Dec 9.

## 2026-12-07: Forfeit (F4) and save / reopen (F9)
- **Goal:** Finish the last two Must features on feature-freeze day.
- **What I asked for:** I asked Claude what was left and told it to get going. Claude listed F4
  (forfeit) and F9 (saving) as the missing requirements and built them in that order.
- **How I steered / corrected Claude:**
  - After F4 was written, I asked to see the app running before going on to the next feature.
  - I did not change Claude's design for these two features. Claude made these calls and told me:
    the "Are you sure?" pop-up only shows when quitting would count as a loss; the save file
    also stores the board size, Blocks, and the Chaos changes (D20), which is different from
    the plan Claude first gave me.
- **What I learned:**
  - The save file doesn't store the board or the winner. The app replays the saved moves
    through the normal rules to rebuild them, and skips a line if the replay doesn't match.
- **Next:** Check save → close → reopen on screen, run the manual test checklist, then the
  final write-up, concept map, slides, and demo practice. The final is due Dec 9.

## 2026-12-07: Concept map and write-up draft
- **Goal:** Start the final write-up after the last Must features were done.
- **What I asked for:** I asked Claude for the next step, then ran `/final-writeup`.
- **How I steered / corrected Claude:**
  - I did not change anything in this session. Claude filled in the concept map, drafted the factual
    parts of the write-up (sections 1-6) and the README, and updated the class design doc because
    it was missing `Block`, Chaos, and the Rules tab.
- **What I learned:**
  - The design doc had fallen behind the code. Features I added late (blocking, Chaos) were in
    `docs/decisions.md` but not in the class design.
- **Next:** Run the 17-step manual checklist, take a screenshot, pick my top 3 concepts, and write
  sections 8-10 in my own words. Then tag `final` and do `/demo-prep`. The final is due Dec 9.

## 2026-12-07: Finish the write-up, top 3 concepts, demo script and slide content
- **Goal:** Get the final write-up finished today so I can practice tomorrow.
- **What I asked for:** The next step, then explanations of several concepts, a run of the manual
  checklist, and `/demo-prep` for the demo script and slide content.
- **How I steered / corrected Claude:**
  - Claude started a quiz. I answered the first question, then asked to move it to tomorrow so I
    could finish the write-up today.
  - Claude suggested `ArrayList`, `if / else` validation, and calculations as my top 3 concepts. I asked
    it to explain constructors, calculations, classes & objects, objects holding objects, and methods
    first, then chose classes & objects, constructors, and `ArrayList` instead.
  - Out of five steering moments Claude listed, I picked three for the write-up and slides: who goes
    first, the Intermediate difficulty, and keeping Chaos a secret. I wrote the "why" for each.
  - I wrote sections 8-10 of the write-up and the three top-concept sentences. Claude fixed spelling
    and grammar only, and added the class and method names.
  - Claude told me the checklist was in section 7 of the write-up. It was really in the project plan,
    and Claude corrected itself when I asked it to open the file.
- **What I learned:**
  - A manual test means playing the app by hand and checking each step does what the checklist says.
  - I said the lists keep track of wins, losses, and draws. Claude corrected me: the lists hold the
    finished games (`history`) and the moves (`moves`), and the totals are counted from `history`.
  - The save file doesn't store the winner. Loading replays the moves through `Game.makeMove`.
- **Next:** Take screenshots, build the slides and export `docs/slides.pdf`, rehearse the demo script,
  test a fresh download of the repo, do the practice Q&A, then tag `final`. Due Dec 9.

## 2026-12-08: Build the slide deck, export the PowerPoint and PDF
- **Goal:** Get the slide deck built and uploaded before the Dec 9 presentation.
- **What I asked for:** Claude to build the slide deck from `docs/slides-content.md`, then a PowerPoint
  file I could open with my college's PowerPoint.
- **How I steered / corrected Claude:**
  - Claude first built the deck as an online page. The link said it didn't exist when I opened it, so
    I asked for a PowerPoint file instead. Claude built `docs/slides.pptx` on my computer.
  - I looked through the slides myself and said they look alright.
  - Claude kept listing an error-message screenshot as a to-do. I asked if it was required. It was only
    a backup, so I chose to skip it.
  - I exported `docs/slides.pdf` from PowerPoint and uploaded it to Canvas myself.
  - I asked Claude to confirm the concept map and write-up were complete. The write-up was about 1,890
    words, and the updated kit asks for one page with five sections, so I said yes to trimming it.
    Claude kept the parts I wrote word for word and cut the long tables.
- **What I learned:**
  - The slide outline changed in the kit update, so the deck is 7 slides plus a 2-slide appendix.
  - The PDF has to be in `docs/` and on Canvas, not only one of them.
- **Next:** Test a fresh download of the repo, do the practice Q&A, and rehearse the demo with a timer.
