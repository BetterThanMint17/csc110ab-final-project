import java.util.ArrayList;
import java.util.Random;

// The one object the screens talk to. Owns the current game and the list of finished games,
// checks player names, decides who goes first, and plays the computer's moves.
public class GameManager {
    public static final String COMPUTER_NAME = "Computer";
    public static final String ALL_MODES = "All";

    private ArrayList<Game> history;
    private Game currentGame;
    private boolean player1GoesFirstNext;
    private Random random;

    public GameManager() {
        history = new ArrayList<Game>();
        currentGame = null;
        player1GoesFirstNext = true;
        random = new Random();
    }

    // Returns "" if the names are OK, otherwise a message saying what's wrong.
    // In Vs Computer mode, player 2 is always the computer, so name2 is ignored.
    public String checkNames(String name1, String name2, String mode) {
        name1 = name1.trim();
        name2 = name2.trim();
        if (!mode.equals(Game.TWO_PLAYERS)) {
            name2 = COMPUTER_NAME;
        }
        if (name1.isEmpty() || name2.isEmpty()) {
            return "Please enter a name for each player.";
        }
        if (name1.contains("|") || name2.contains("|")) {
            return "Names can't contain the | character.";
        }
        if (name1.equalsIgnoreCase(COMPUTER_NAME)
                || (mode.equals(Game.TWO_PLAYERS) && name2.equalsIgnoreCase(COMPUTER_NAME))) {
            return "\"Computer\" is saved for the computer player. Pick another name.";
        }
        if (name1.equalsIgnoreCase(name2)) {
            return "The two players need different names.";
        }
        return "";
    }

    // Starts a new game if the names are OK. Whoever goes first plays X,
    // and the first player switches every game. size is 3 or 8. Returns "" or an error message.
    public String startGame(String name1, String name2, String mode, int size) {
        String error = checkNames(name1, name2, mode);
        if (!error.isEmpty()) {
            return error;
        }
        name1 = name1.trim();
        name2 = name2.trim();
        if (!mode.equals(Game.TWO_PLAYERS)) {
            name2 = COMPUTER_NAME;
        }
        if (player1GoesFirstNext) {
            currentGame = new Game(name1, name2, mode, size);
        } else {
            currentGame = new Game(name2, name1, mode, size);
        }
        player1GoesFirstNext = !player1GoesFirstNext;
        return "";
    }

    // A human clicks a square. Returns "" or the error from Game (taken square, game over...).
    // The computer does NOT answer here: the screen pauses first, then calls playComputerIfItsTurn.
    public String makeMove(int square) {
        if (currentGame == null) {
            return "Start a game first.";
        }
        String error = currentGame.makeMove(square);
        if (!error.isEmpty()) {
            return error;
        }
        saveToHistoryIfOver();
        return "";
    }

    // A human erases one of the other player's pieces (uses their turn). The computer
    // never erases. Returns "" or the error from Game.
    public String eraseSquare(int square) {
        if (currentGame == null) {
            return "Start a game first.";
        }
        String error = currentGame.eraseSquare(square);
        return error;
    }

    // A human blocks one empty square. Blocking doesn't use a turn, so the computer
    // doesn't answer yet. Returns "" or the error from Game.
    public String blockSquare(int square) {
        if (currentGame == null) {
            return "Start a game first.";
        }
        return currentGame.blockSquare(square);
    }

    // True if a Vs Computer game is going and it's the computer's turn.
    public boolean isComputersTurn() {
        return currentGame != null && currentGame.isVsComputer() && !currentGame.isOver()
                && currentGame.getCurrentPlayerName().equals(COMPUTER_NAME);
    }

    // If it's the computer's turn, the computer moves (Chaos may sneak in a cheat first).
    public void playComputerIfItsTurn() {
        if (!isComputersTurn()) {
            return;
        }
        if (currentGame.getMode().equals(Game.VS_COMPUTER_CHAOS)) {
            maybeCheat();
        }
        currentGame.makeMove(pickComputerSquare());
        saveToHistoryIfOver();
    }

    // CHAOS: a 1 in 4 chance (while cheats are left) to quietly erase or move one of the
    // human's pieces, chosen at random, before the computer places its own piece.
    // If a move isn't allowed (it would give the human a win), the piece is erased instead.
    private void maybeCheat() {
        if (currentGame.getChaosCheatsLeft() == 0 || random.nextInt(4) != 0) {
            return;
        }
        ArrayList<Integer> theirPieces =
            currentGame.getBoard().getSquaresWithMark(currentGame.getOtherMark());
        if (theirPieces.isEmpty()) {
            return;
        }
        int from = theirPieces.get(random.nextInt(theirPieces.size()));
        ArrayList<Integer> emptySquares = currentGame.getPlayableSquares();
        boolean moved = false;
        // A move fills one open square and locks another, so it needs 2 open squares
        // or the computer would be left with nowhere to place.
        if (random.nextBoolean() && emptySquares.size() >= 2) {
            int to = emptySquares.get(random.nextInt(emptySquares.size()));
            moved = currentGame.chaosMove(from, to);
        }
        if (!moved) {
            currentGame.chaosErase(from);
        }
    }

    // The strongest square for the player whose turn it is, or -1 if no game is going.
    // Rules, in order: 1) win now, 2) block the opponent's win, 3) best-scoring square.
    public int getHintSquare() {
        if (currentGame == null || currentGame.isOver()) {
            return -1;
        }
        String me = currentGame.getCurrentMark();
        String them = currentGame.getOtherMark();
        int win = findWinningSquare(me);
        if (win != -1) {
            return win;
        }
        int block = findWinningSquare(them);
        if (block != -1) {
            return block;
        }
        return pickBestScoredSquare(me, them);
    }

    // Tries this mark on every empty square and takes it back. Returns the first
    // square that would make mark win, or -1 if there isn't one.
    private int findWinningSquare(String mark) {
        Board board = currentGame.getBoard();
        for (int square : currentGame.getPlayableSquares()) {
            board.place(square, mark);
            boolean wins = board.findWinnerMark().equals(mark);
            board.clear(square);
            if (wins) {
                return square;
            }
        }
        return -1;
    }

    // The empty square that best builds my lines AND blocks theirs.
    // On a tie, the square closer to the center wins (center squares are in more lines).
    private int pickBestScoredSquare(String me, String them) {
        Board board = currentGame.getBoard();
        int bestSquare = -1;
        int bestScore = -1;
        int bestDistance = 0;
        for (int square : currentGame.getPlayableSquares()) {
            int score = board.scoreSquare(square, me) + board.scoreSquare(square, them);
            int distance = board.distanceFromCenter(square);
            if (score > bestScore || (score == bestScore && distance < bestDistance)) {
                bestSquare = square;
                bestScore = score;
                bestDistance = distance;
            }
        }
        return bestSquare;
    }

    // Easy: random. Hard and Chaos: the same smart rules as the Hint button.
    // Intermediate: Hard's choice half the time, random the other half.
    private int pickComputerSquare() {
        String mode = currentGame.getMode();
        if (mode.equals(Game.VS_COMPUTER_HARD) || mode.equals(Game.VS_COMPUTER_CHAOS)) {
            return getHintSquare();
        }
        if (mode.equals(Game.VS_COMPUTER_INTERMEDIATE) && random.nextBoolean()) {
            return getHintSquare();
        }
        return pickRandomSquare();
    }

    private int pickRandomSquare() {
        ArrayList<Integer> empty = currentGame.getPlayableSquares();
        return empty.get(random.nextInt(empty.size()));
    }

    // True if a game has started and nobody has won, drawn, or quit yet.
    public boolean hasGameInProgress() {
        return currentGame != null && !currentGame.isOver();
    }

    // True if quitting right now would be recorded as a loss (a game is going and
    // at least one move has been made). The screen uses this to decide whether to warn.
    public boolean quittingCountsAsLoss() {
        return hasGameInProgress() && !currentGame.getMoves().isEmpty();
    }

    // Quits the game that is going. With no moves made, the game is thrown away and
    // nothing is recorded. Otherwise it is a forfeit and goes into history.
    public void forfeitCurrentGame() {
        if (!hasGameInProgress()) {
            return;
        }
        if (currentGame.getMoves().isEmpty()) {
            currentGame = null;
            return;
        }
        currentGame.forfeit();
        saveToHistoryIfOver();
    }

    // Only finished games go into history.
    private void saveToHistoryIfOver() {
        if (currentGame.isOver()) {
            history.add(currentGame);
        }
    }

    // Finished games that match both filters. A blank name or ALL_MODES means "don't filter by that".
    public ArrayList<Game> filterGames(String name, String mode) {
        ArrayList<Game> matches = new ArrayList<Game>();
        for (Game game : history) {
            boolean nameOk = name.trim().isEmpty() || game.hasPlayer(name);
            boolean modeOk = mode.equals(ALL_MODES) || game.getMode().equals(mode);
            if (nameOk && modeOk) {
                matches.add(game);
            }
        }
        return matches;
    }

    // Wins, draws, and losses for every player, counted fresh from history.
    // Each finished game adds one result to BOTH of its players.
    public ArrayList<PlayerTotals> getTotals() {
        ArrayList<PlayerTotals> totals = new ArrayList<PlayerTotals>();
        for (Game game : history) {
            PlayerTotals x = findTotals(totals, game.getXName());
            PlayerTotals o = findTotals(totals, game.getOName());
            if (game.getResult().equals(Game.DRAW)) {
                x.addDraw();
                o.addDraw();
            } else {
                findTotals(totals, game.getWinnerName()).addWin();
                findTotals(totals, game.getLoserName()).addLoss();
            }
        }
        return totals;
    }

    // Finds this player's totals in the list (ignoring case), or adds a new one at 0/0/0.
    private PlayerTotals findTotals(ArrayList<PlayerTotals> totals, String name) {
        for (PlayerTotals playerTotals : totals) {
            if (playerTotals.getName().equalsIgnoreCase(name)) {
                return playerTotals;
            }
        }
        PlayerTotals newTotals = new PlayerTotals(name);
        totals.add(newTotals);
        return newTotals;
    }

    public ArrayList<Game> getHistory() {
        return history;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public boolean isPlayer1GoesFirstNext() {
        return player1GoesFirstNext;
    }

    // The next three are only used by GameFileStore when it loads the save file.
    public void addToHistory(Game game) {
        history.add(game);
    }

    public void setCurrentGame(Game game) {
        currentGame = game;
    }

    public void setPlayer1GoesFirstNext(boolean player1GoesFirstNext) {
        this.player1GoesFirstNext = player1GoesFirstNext;
    }
}
