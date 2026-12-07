import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

// The Play screen: a turn banner, who's playing, the grid of squares (3x3 or 8x8), and buttons.
// It draws the current Game in each player's chosen color and passes clicks to GameManager.
// After each turn it pauses briefly so players can see whose turn it is.
// BEYOND CSC110: "extends JPanel" is inheritance; this class IS a Swing panel with extra parts.
public class BoardPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xf4f6f8);
    private static final Color MUTED = new Color(0x64748b);
    private static final Color ERROR = new Color(0xdc2626);
    private static final Color HINT = new Color(0x0f766e);
    // The emoji pieces, written as Unicode codes so every computer reads the file the same way.
    private static final String X_EMOJI = "❌";
    private static final String O_EMOJI = "⭕";
    private static final int COMPUTER_DELAY_MS = 1000; // the computer "thinks" for 1 second
    private static final int PLAYER_DELAY_MS = 500; // Two Players: half a second between turns

    private MainWindow window;
    private JPanel grid;
    private SquareButton[] squareButtons;
    private TurnBanner banner;
    // BEYOND CSC110: a Swing Timer runs a method once after a delay, without freezing the window.
    private Timer turnTimer;
    private boolean waiting; // true during the pause between turns: clicks are ignored
    private JLabel matchupLabel;
    private JLabel messageLabel;
    private String xColorName;
    private String oColorName;
    private JButton eraseButton;
    private boolean eraseMode; // true after clicking Erase: the next square click erases
    private JButton blockButton;
    private boolean blockMode; // true after clicking Block: the next square click blocks it

    public BoardPanel(MainWindow window) {
        this.window = window;
        xColorName = "Red";
        oColorName = "Blue";
        turnTimer = new Timer(COMPUTER_DELAY_MS, e -> pauseOver());
        turnTimer.setRepeats(false); // run once per pause, not over and over
        setLayout(new BorderLayout(0, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(makeTop(), BorderLayout.NORTH);
        add(makeGrid(), BorderLayout.CENTER);
        add(makeBottom(), BorderLayout.SOUTH);
    }

    private JPanel makeTop() {
        banner = new TurnBanner();
        matchupLabel = new JLabel(" ", SwingConstants.CENTER);
        matchupLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        matchupLabel.setForeground(MUTED);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setBackground(BACKGROUND);
        top.add(banner, BorderLayout.CENTER);
        top.add(matchupLabel, BorderLayout.SOUTH);
        return top;
    }

    private JPanel makeGrid() {
        grid = new JPanel();
        grid.setBackground(BACKGROUND);
        buildSquares(3);
        return grid;
    }

    // Throws away the old squares and makes size x size new ones (9 for 3x3, 64 for 8x8).
    private void buildSquares(int size) {
        grid.removeAll();
        grid.setLayout(new GridLayout(size, size, 4, 4));
        squareButtons = new SquareButton[size * size];
        for (int i = 0; i < squareButtons.length; i++) {
            squareButtons[i] = new SquareButton();
            int square = i;
            // BEYOND CSC110: a lambda; "when this square is clicked, run squareClicked(square)".
            squareButtons[i].addActionListener(e -> squareClicked(square));
            grid.add(squareButtons[i]);
        }
        grid.revalidate(); // BEYOND CSC110: tells Swing to lay out the new squares
    }

    private JPanel makeBottom() {
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(ERROR);
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JButton hintButton = new JButton("Hint");
        eraseButton = new JButton("Erase");
        blockButton = new JButton("Block");
        JButton newGameButton = new JButton("New Game");
        // BEYOND CSC110: lambda listeners; each button runs one method when clicked.
        hintButton.addActionListener(e -> hintClicked());
        eraseButton.addActionListener(e -> eraseClicked());
        blockButton.addActionListener(e -> blockClicked());
        newGameButton.addActionListener(e -> window.showStart());
        Style.styleButton(hintButton, false);
        Style.styleButton(eraseButton, false);
        Style.styleButton(blockButton, false);
        Style.styleButton(newGameButton, true);

        JPanel buttons = new JPanel(new GridLayout(1, 4, 8, 0));
        buttons.setBackground(BACKGROUND);
        buttons.add(hintButton);
        buttons.add(eraseButton);
        buttons.add(blockButton);
        buttons.add(newGameButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setBackground(BACKGROUND);
        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        return bottom;
    }

    // Called when a game starts. Player 1 isn't always X (first player switches),
    // so we check who X is to give each piece its owner's color.
    public void showGame(String player1Name, String player1Color, String player2Color) {
        Game game = window.getManager().getCurrentGame();
        int squareCount = game.getBoard().getSquareCount();
        if (squareCount != squareButtons.length) {
            buildSquares(game.getBoard().getSize());
        }
        if (game.getXName().equals(player1Name)) {
            xColorName = player1Color;
            oColorName = player2Color;
        } else {
            xColorName = player2Color;
            oColorName = player1Color;
        }
        messageLabel.setText(" ");
        eraseMode = false;
        blockMode = false;
        turnTimer.stop(); // a pause from the last game shouldn't carry over
        waiting = false;
        refresh();
        if (window.getManager().isComputersTurn()) {
            startPause(COMPUTER_DELAY_MS); // the computer goes first this game
        }
    }

    // After a turn: the computer "thinks" before it moves; in Two Players the board
    // waits a moment so the next player sees the banner.
    private void startPauseAfterTurn() {
        Game game = window.getManager().getCurrentGame();
        if (game.isOver()) {
            return;
        }
        if (window.getManager().isComputersTurn()) {
            startPause(COMPUTER_DELAY_MS);
        } else if (!game.isVsComputer()) {
            startPause(PLAYER_DELAY_MS);
        }
    }

    private void startPause(int delayMs) {
        waiting = true;
        turnTimer.setInitialDelay(delayMs);
        turnTimer.restart();
        refresh();
    }

    // Called when the player leaves the game, so a pause that is still counting down
    // doesn't fire after the game is gone.
    public void cancelPause() {
        turnTimer.stop();
        waiting = false;
    }

    // The Timer calls this when the pause ends. If it's the computer's turn, it moves now.
    private void pauseOver() {
        waiting = false;
        window.getManager().playComputerIfItsTurn();
        window.saveNow();
        refresh();
    }

    // Turns block mode on (the next empty square clicked gets blocked) or off again.
    private void blockClicked() {
        if (waiting) {
            return;
        }
        blockMode = !blockMode;
        eraseMode = false;
        if (blockMode) {
            showMessage("Block: click an empty square (this doesn't use your turn).", HINT);
        } else {
            messageLabel.setText(" ");
        }
        refresh();
    }

    // Turns erase mode on (the next square click erases) or off again.
    private void eraseClicked() {
        if (waiting) {
            return;
        }
        eraseMode = !eraseMode;
        blockMode = false;
        if (eraseMode) {
            Game game = window.getManager().getCurrentGame();
            String opponent = game.getXName();
            if (game.getCurrentMark().equals("X")) {
                opponent = game.getOName();
            }
            showMessage("Erase: click one of " + opponent + "'s pieces (or Cancel).", HINT);
        } else {
            messageLabel.setText(" ");
        }
        refresh();
    }

    // Highlights the strongest square for the player whose turn it is (rules in GameManager).
    private void hintClicked() {
        if (waiting) {
            return;
        }
        int square = window.getManager().getHintSquare();
        if (square == -1) {
            showMessage("The game is over. Start a new game.", ERROR);
            return;
        }
        refresh();
        squareButtons[square].setHighlighted(true);
        int size = window.getManager().getCurrentGame().getBoard().getSize();
        showMessage("Hint: try row " + (square / size + 1) + ", column " + (square % size + 1), HINT);
    }

    private void showMessage(String text, Color color) {
        messageLabel.setForeground(color);
        messageLabel.setText(text);
    }

    // In block mode a click picks a square to block; in erase mode it erases that piece;
    // otherwise it places the current player's piece.
    // Blocking doesn't use a turn, so only a placed piece or an erase starts the pause.
    private void squareClicked(int square) {
        if (waiting) {
            return; // the pause between turns: wait for the banner
        }
        String error;
        boolean turnUsed = false;
        if (blockMode) {
            error = window.getManager().blockSquare(square);
            if (error.isEmpty()) {
                blockMode = false; // click Block again to block another square
            }
        } else if (eraseMode) {
            error = window.getManager().eraseSquare(square);
            if (error.isEmpty()) {
                eraseMode = false; // stays on after a wrong click so you can try again
                turnUsed = true;
            }
        } else {
            error = window.getManager().makeMove(square);
            turnUsed = error.isEmpty();
        }
        if (error.isEmpty()) {
            messageLabel.setText(" ");
        } else {
            showMessage(error, ERROR);
        }
        window.saveNow();
        refresh();
        if (turnUsed) {
            startPauseAfterTurn();
        }
    }

    // Redraws every square, the status line, and the matchup from the current Game.
    private void refresh() {
        Game game = window.getManager().getCurrentGame();
        Board board = game.getBoard();
        for (int i = 0; i < squareButtons.length; i++) {
            String mark = board.getMark(i);
            squareButtons[i].setHighlighted(false);
            if (mark.equals("X")) {
                squareButtons[i].showPiece(X_EMOJI, "X", xColorName);
            } else if (mark.equals("O")) {
                squareButtons[i].showPiece(O_EMOJI, "O", oColorName);
            } else {
                squareButtons[i].showPiece("", "", xColorName);
            }
            if (i == game.getLockedSquare()) {
                squareButtons[i].showLocked();
            }
            if (game.isBlocked(i)) {
                squareButtons[i].showBlocked(game.getBlockMovesLeft(i));
            }
        }
        refreshEraseButton(game);
        refreshBlockButton(game);
        refreshBanner(game);
        matchupLabel.setText(game.getXName() + " (X, " + xColorName + ")  vs  "
                + game.getOName() + " (O, " + oColorName + ")  -  " + game.getMode()
                + "  -  " + board.getWinLength() + " in a row wins");
    }

    // The banner shows whose turn it is in that player's color, the winner in their color,
    // or a grey "Draw!". While the computer waits, it says the computer is thinking.
    private void refreshBanner(Game game) {
        String text = game.getStatusText();
        String colorName = xColorName;
        if (game.getResult().equals(Game.DRAW)) {
            colorName = "Grey";
        } else if (game.isOver()) { // a win or a forfeit: use the winner's color
            if (game.getWinnerName().equals(game.getOName())) {
                colorName = oColorName;
            }
        } else if (game.getCurrentMark().equals("O")) {
            colorName = oColorName;
        }
        if (window.getManager().isComputersTurn()) {
            text = "Computer is thinking...";
        }
        banner.showTurn(text, colorName);
    }

    // Shows how many erases the current player has left; greyed out when they can't erase.
    private void refreshEraseButton(Game game) {
        int erasesLeft = game.getErasesLeft(game.getCurrentMark());
        if (eraseMode) {
            eraseButton.setText("Cancel erase");
        } else {
            eraseButton.setText("Erase (" + erasesLeft + " left)");
        }
        eraseButton.setEnabled(!game.isOver() && !waiting && erasesLeft > 0);
    }

    // Shows how many blocks the current player has left; greyed out when they have none.
    private void refreshBlockButton(Game game) {
        int blocksLeft = game.getBlocksLeft(game.getCurrentMark());
        if (blockMode) {
            blockButton.setText("Cancel block");
        } else {
            blockButton.setText("Block (" + blocksLeft + " left)");
        }
        blockButton.setEnabled(!game.isOver() && !waiting && blocksLeft > 0);
    }
}
