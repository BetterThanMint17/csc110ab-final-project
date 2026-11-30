import java.util.ArrayList;

// One game of tic-tac-toe, in progress or finished. Knows whose turn it is,
// accepts or rejects moves, and records the result and the winner.
public class Game {
    public static final String TWO_PLAYERS = "Two Players";
    // Medium and Hard come with the difficulty feature (F10); Easy is the random computer.
    public static final String VS_COMPUTER_EASY = "Vs Computer (Easy)";
    public static final String IN_PROGRESS = "in progress";
    public static final String WIN = "win";
    public static final String DRAW = "draw";

    private String xName;
    private String oName;
    private String mode;
    private Board board;
    private ArrayList<Integer> moves;
    private String result;
    private String winnerName;

    // size is 3 (3x3 board) or 8 (8x8 board).
    public Game(String xName, String oName, String mode, int size) {
        this.xName = xName;
        this.oName = oName;
        this.mode = mode;
        this.board = new Board(size);
        this.moves = new ArrayList<Integer>();
        this.result = IN_PROGRESS;
        this.winnerName = "";
    }

    // X plays when an even number of moves have been made (0, 2, 4...), O otherwise.
    public String getCurrentMark() {
        if (moves.size() % 2 == 0) {
            return "X";
        }
        return "O";
    }

    public String getCurrentPlayerName() {
        if (getCurrentMark().equals("X")) {
            return xName;
        }
        return oName;
    }

    // Returns "" if the move was made, or a message explaining why it wasn't.
    public String makeMove(int square) {
        if (isOver()) {
            return "The game is over. Start a new game.";
        }
        if (square < 0 || square >= board.getSquareCount()) {
            return "That square doesn't exist.";
        }
        if (!board.isEmpty(square)) {
            return "That square is taken. Pick an empty one.";
        }
        String playerName = getCurrentPlayerName();
        board.place(square, getCurrentMark());
        moves.add(square);
        checkForEnd(playerName);
        return "";
    }

    // After a move: 3 in a row means the mover wins; a full board with no winner is a draw.
    private void checkForEnd(String moverName) {
        if (!board.findWinnerMark().equals("")) {
            result = WIN;
            winnerName = moverName;
        } else if (board.isFull()) {
            result = DRAW;
        }
    }

    public boolean isOver() {
        return !result.equals(IN_PROGRESS);
    }

    public boolean isVsComputer() {
        return !mode.equals(TWO_PLAYERS);
    }

    // True if name matches the X or O player, ignoring spaces at the ends and upper/lower case.
    public boolean hasPlayer(String name) {
        String cleanName = name.trim();
        return xName.equalsIgnoreCase(cleanName) || oName.equalsIgnoreCase(cleanName);
    }

    // The player who didn't win, or "" for a draw or a game still going.
    public String getLoserName() {
        if (winnerName.equals("")) {
            return "";
        }
        if (winnerName.equals(xName)) {
            return oName;
        }
        return xName;
    }

    // Every move in order, e.g. "1. Ana (X): row 2, column 2". X always plays moves 1, 3, 5...
    // Rows and columns are counted from 1 so they read naturally.
    public ArrayList<String> getMoveDescriptions() {
        ArrayList<String> descriptions = new ArrayList<String>();
        for (int i = 0; i < moves.size(); i++) {
            String who = xName + " (X)";
            if (i % 2 == 1) {
                who = oName + " (O)";
            }
            int square = moves.get(i);
            int row = square / board.getSize() + 1;
            int column = square % board.getSize() + 1;
            descriptions.add((i + 1) + ". " + who + ": row " + row + ", column " + column);
        }
        return descriptions;
    }

    public String getStatusText() {
        if (result.equals(WIN)) {
            return winnerName + " wins!";
        }
        if (result.equals(DRAW)) {
            return "Draw!";
        }
        return getCurrentPlayerName() + "'s turn (" + getCurrentMark() + ")";
    }

    public String getXName() {
        return xName;
    }

    public String getOName() {
        return oName;
    }

    public String getMode() {
        return mode;
    }

    public Board getBoard() {
        return board;
    }

    public ArrayList<Integer> getMoves() {
        return moves;
    }

    public String getResult() {
        return result;
    }

    public String getWinnerName() {
        return winnerName;
    }
}
