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
        playComputerIfItsTurn();
        return "";
    }

    // A human clicks a square. Returns "" or the error from Game (taken square, game over...).
    public String makeMove(int square) {
        if (currentGame == null) {
            return "Start a game first.";
        }
        String error = currentGame.makeMove(square);
        if (!error.isEmpty()) {
            return error;
        }
        saveToHistoryIfOver();
        playComputerIfItsTurn();
        return "";
    }

    // If it's a Vs Computer game that isn't over and it's the computer's turn, the computer moves.
    public void playComputerIfItsTurn() {
        if (currentGame == null || !currentGame.isVsComputer() || currentGame.isOver()) {
            return;
        }
        if (currentGame.getCurrentPlayerName().equals(COMPUTER_NAME)) {
            currentGame.makeMove(pickRandomSquare());
            saveToHistoryIfOver();
        }
    }

    private int pickRandomSquare() {
        ArrayList<Integer> empty = currentGame.getBoard().getEmptySquares();
        return empty.get(random.nextInt(empty.size()));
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
}
