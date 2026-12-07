import java.util.ArrayList;

// One game of tic-tac-toe, in progress or finished. Knows whose turn it is,
// accepts or rejects moves and erases, and records the result and the winner.
// A turn is either placing a piece or erasing one of the opponent's pieces (2 erases each).
// Blocking a square is extra: it doesn't use a turn (see blockSquare).
// In the moves list, a placement is the square number (0, 1, 2...) and an erase is stored
// as a negative number: erasing square s is saved as -(s + 1), so erasing square 0 is -1.
public class Game {
    public static final String TWO_PLAYERS = "Two Players";
    // Computer difficulties (F10). The difficulty is part of the mode, so it shows in history.
    public static final String VS_COMPUTER_EASY = "Vs Computer (Easy)";
    public static final String VS_COMPUTER_INTERMEDIATE = "Vs Computer (Intermediate)";
    public static final String VS_COMPUTER_HARD = "Vs Computer (Hard)";
    // Chaos plays like Hard, but sometimes quietly erases or moves one of your pieces.
    public static final String VS_COMPUTER_CHAOS = "Vs Computer (Chaos)";
    public static final String IN_PROGRESS = "in progress";
    public static final String WIN = "win";
    public static final String DRAW = "draw";
    public static final String FORFEIT = "forfeit"; // someone quit; the other player wins
    public static final int ERASES_PER_PLAYER = 2;
    public static final int CHAOS_CHEATS_3X3 = 5;
    public static final int CHAOS_CHEATS_8X8 = 8;
    public static final int BLOCK_LENGTH = 3; // a blocked square stays blocked this many moves
    public static final int BLOCKS_PER_PLAYER_3X3 = 2; // squares each player may block per game
    public static final int BLOCKS_PER_PLAYER_8X8 = 4;

    private String xName;
    private String oName;
    private String mode;
    private Board board;
    private ArrayList<Integer> moves;
    private String result;
    private String winnerName;
    private int xErasesLeft;
    private int oErasesLeft;
    private int lockedSquare; // the square erased last turn, or -1 if none is locked
    private int chaosCheatsLeft; // how many more sneaky changes the Chaos computer may make
    private ArrayList<Block> blocks; // blocks still in effect
    private int xBlocksLeft;
    private int oBlocksLeft;
    // Things that change the board but aren't turns (blocks and Chaos changes), in the order
    // they happened. Only used to save and reload a game exactly. Each one is text like
    // "3:B:8" = before turn 3 (the first turn is 0), Block square 8. "E" = Chaos erased a
    // square, and "3:M:4:7" = Chaos moved a piece from square 4 to square 7.
    private ArrayList<String> extras;

    // size is 3 (3x3 board) or 8 (8x8 board).
    public Game(String xName, String oName, String mode, int size) {
        this.xName = xName;
        this.oName = oName;
        this.mode = mode;
        this.board = new Board(size);
        this.moves = new ArrayList<Integer>();
        this.result = IN_PROGRESS;
        this.winnerName = "";
        this.xErasesLeft = ERASES_PER_PLAYER;
        this.oErasesLeft = ERASES_PER_PLAYER;
        this.lockedSquare = -1;
        this.blocks = new ArrayList<Block>();
        this.extras = new ArrayList<String>();
        if (size == 3) {
            this.chaosCheatsLeft = CHAOS_CHEATS_3X3;
            this.xBlocksLeft = BLOCKS_PER_PLAYER_3X3;
        } else {
            this.chaosCheatsLeft = CHAOS_CHEATS_8X8;
            this.xBlocksLeft = BLOCKS_PER_PLAYER_8X8;
        }
        this.oBlocksLeft = xBlocksLeft;
    }

    // X plays when an even number of moves have been made (0, 2, 4...), O otherwise.
    public String getCurrentMark() {
        if (moves.size() % 2 == 0) {
            return "X";
        }
        return "O";
    }

    // The mark of the player who is NOT moving right now.
    public String getOtherMark() {
        if (getCurrentMark().equals("X")) {
            return "O";
        }
        return "X";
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
        if (square == lockedSquare) {
            return "That square was just erased. It's locked for this turn.";
        }
        if (isBlocked(square)) {
            return "That square is blocked. Wait until the block runs out.";
        }
        String playerName = getCurrentPlayerName();
        board.place(square, getCurrentMark());
        moves.add(square);
        lockedSquare = -1; // the lock only lasts one turn
        countDownBlocks();
        checkForEnd(playerName);
        return "";
    }

    // The current player blocks one empty square. This does NOT use up their turn, so they
    // can block another square (if they have any left) before placing a piece.
    // A block lasts BLOCK_LENGTH moves; it ends on the other player's turn, so they get the
    // first chance to play there. Returns "" if it worked, or a message explaining why not.
    public String blockSquare(int square) {
        String mark = getCurrentMark();
        if (isOver()) {
            return "The game is over. Start a new game.";
        }
        if (getBlocksLeft(mark) == 0) {
            return "You have no blocks left.";
        }
        if (!isPlayable(square)) {
            return "Pick an empty square that isn't blocked or locked.";
        }
        // Leave enough open squares for the next moves, so nobody gets stuck with no move.
        if (getPlayableSquares().size() - 1 < BLOCK_LENGTH) {
            return "Not enough open squares left to block.";
        }
        blocks.add(new Block(square, mark, BLOCK_LENGTH));
        extras.add(moves.size() + ":B:" + square);
        if (mark.equals("X")) {
            xBlocksLeft--;
        } else {
            oBlocksLeft--;
        }
        return "";
    }

    // After every turn, each block counts down by 1, and blocks that run out are removed.
    // Goes backwards through the list so removing one doesn't skip the next.
    private void countDownBlocks() {
        for (int i = blocks.size() - 1; i >= 0; i--) {
            blocks.get(i).countDown();
            if (blocks.get(i).isExpired()) {
                blocks.remove(i);
            }
        }
    }

    public boolean isBlocked(int square) {
        return getBlockMovesLeft(square) > 0;
    }

    // How many more moves the block on this square lasts, or 0 if it isn't blocked.
    public int getBlockMovesLeft(int square) {
        for (Block block : blocks) {
            if (block.getSquare() == square) {
                return block.getMovesLeft();
            }
        }
        return 0;
    }

    public int getBlocksLeft(String mark) {
        if (mark.equals("X")) {
            return xBlocksLeft;
        }
        return oBlocksLeft;
    }

    // True if the square exists, is empty, and isn't locked or blocked.
    private boolean isPlayable(int square) {
        return square >= 0 && square < board.getSquareCount() && board.isEmpty(square)
                && square != lockedSquare && !isBlocked(square);
    }

    // The current player erases one of the OTHER player's pieces. This uses up their turn,
    // and the square is locked so the other player can't place there on their next turn.
    // Returns "" if it worked, or a message explaining why not.
    public String eraseSquare(int square) {
        if (isOver()) {
            return "The game is over. Start a new game.";
        }
        if (square < 0 || square >= board.getSquareCount()) {
            return "That square doesn't exist.";
        }
        String mark = getCurrentMark();
        if (getErasesLeft(mark) == 0) {
            return "You have no erases left.";
        }
        if (board.isEmpty(square) || board.getMark(square).equals(mark)) {
            return "You can only erase the other player's pieces.";
        }
        board.clear(square);
        moves.add(-(square + 1));
        countDownBlocks(); // an erase is a turn too
        lockedSquare = square;
        if (mark.equals("X")) {
            xErasesLeft--;
        } else {
            oErasesLeft--;
        }
        return "";
    }

    // CHAOS: the current player quietly removes one of the other player's pieces.
    // It is NOT added to the moves list, so it doesn't use a turn and history never shows it.
    // The emptied square is locked, so the cheater can't place there this turn (no instant win).
    // Returns true if it happened, false if not allowed (no cheats left, not their piece,
    // or a square is already locked by an Erase).
    public boolean chaosErase(int square) {
        if (chaosCheatsLeft == 0 || lockedSquare != -1
                || !board.getMark(square).equals(getOtherMark())) {
            return false;
        }
        board.clear(square);
        lockedSquare = square;
        chaosCheatsLeft--;
        extras.add(moves.size() + ":E:" + square);
        return true;
    }

    // CHAOS: quietly moves one of the other player's pieces to an empty square.
    // Refused (and nothing changes) if the move would give that player a winning line.
    // Like chaosErase, the square the piece left is locked for the cheater this turn.
    public boolean chaosMove(int from, int to) {
        String theirMark = getOtherMark();
        if (chaosCheatsLeft == 0 || lockedSquare != -1 || !board.getMark(from).equals(theirMark)
                || !isPlayable(to)) {
            return false;
        }
        board.clear(from);
        board.place(to, theirMark);
        if (board.findWinnerMark().equals(theirMark)) {
            board.clear(to); // undo: never hand the other player a win
            board.place(from, theirMark);
            return false;
        }
        lockedSquare = from;
        chaosCheatsLeft--;
        extras.add(moves.size() + ":M:" + from + ":" + to);
        return true;
    }

    public int getChaosCheatsLeft() {
        return chaosCheatsLeft;
    }

    public int getErasesLeft(String mark) {
        if (mark.equals("X")) {
            return xErasesLeft;
        }
        return oErasesLeft;
    }

    public int getLockedSquare() {
        return lockedSquare;
    }

    // Empty squares the current player is allowed to place on (every empty square
    // except the locked one and blocked ones). The computer and the Hint pick from these.
    public ArrayList<Integer> getPlayableSquares() {
        ArrayList<Integer> playable = new ArrayList<Integer>();
        for (int square : board.getEmptySquares()) {
            if (isPlayable(square)) {
                playable.add(square);
            }
        }
        return playable;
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

    // Who takes the loss if the game is quit right now: the player whose turn it is.
    // Against the computer only the human can quit, so it is always the human.
    public String getForfeitLoserName() {
        if (!isVsComputer()) {
            return getCurrentPlayerName();
        }
        if (xName.equals(GameManager.COMPUTER_NAME)) {
            return oName;
        }
        return xName;
    }

    // Quitting a game that is still going: the other player is recorded as the winner.
    public void forfeit() {
        if (isOver()) {
            return;
        }
        if (getForfeitLoserName().equals(xName)) {
            winnerName = oName;
        } else {
            winnerName = xName;
        }
        result = FORFEIT;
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

    // Every turn in order, e.g. "1. Ana (X): row 2, column 2" or "4. Ben (O): erased row 1, column 1".
    // X always plays turns 1, 3, 5... Rows and columns are counted from 1 so they read naturally.
    public ArrayList<String> getMoveDescriptions() {
        ArrayList<String> descriptions = new ArrayList<String>();
        for (int i = 0; i < moves.size(); i++) {
            String who = xName + " (X)";
            if (i % 2 == 1) {
                who = oName + " (O)";
            }
            int square = moves.get(i);
            String action = "";
            if (square < 0) {
                square = -square - 1; // undo the -(s + 1) used to store an erase
                action = "erased ";
            }
            int row = square / board.getSize() + 1;
            int column = square % board.getSize() + 1;
            descriptions.add((i + 1) + ". " + who + ": " + action + "row " + row + ", column " + column);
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
        if (result.equals(FORFEIT)) {
            return getLoserName() + " forfeited. " + winnerName + " wins!";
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

    public ArrayList<String> getExtras() {
        return extras;
    }

    public String getResult() {
        return result;
    }

    public String getWinnerName() {
        return winnerName;
    }
}
