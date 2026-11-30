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
