import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// The Play screen: status line, who's playing, the grid of squares (3x3 or 8x8), and a New Game button.
// It draws the current Game in each player's chosen color and passes clicks to GameManager.
// BEYOND CSC110: "extends JPanel" is inheritance; this class IS a Swing panel with extra parts.
public class BoardPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xf4f6f8);
    private static final Color MUTED = new Color(0x64748b);
    private static final Color ERROR = new Color(0xdc2626);
    // The emoji pieces, written as Unicode codes so every computer reads the file the same way.
    private static final String X_EMOJI = "❌";
    private static final String O_EMOJI = "⭕";

    private MainWindow window;
    private JPanel grid;
    private SquareButton[] squareButtons;
    private JLabel statusLabel;
    private JLabel matchupLabel;
    private JLabel errorLabel;
    private String xColorName;
    private String oColorName;

    public BoardPanel(MainWindow window) {
        this.window = window;
        xColorName = "Red";
        oColorName = "Blue";
        setLayout(new BorderLayout(0, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(makeTop(), BorderLayout.NORTH);
        add(makeGrid(), BorderLayout.CENTER);
        add(makeBottom(), BorderLayout.SOUTH);
    }

    private JPanel makeTop() {
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        matchupLabel = new JLabel(" ", SwingConstants.CENTER);
        matchupLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        matchupLabel.setForeground(MUTED);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.setBackground(BACKGROUND);
        top.add(statusLabel);
        top.add(matchupLabel);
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
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setForeground(ERROR);
        errorLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JButton newGameButton = new JButton("New Game");
        // BEYOND CSC110: a lambda listener; goes to the Start screen to pick options again.
        newGameButton.addActionListener(e -> window.showStart());

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setBackground(BACKGROUND);
        bottom.add(errorLabel, BorderLayout.NORTH);
        bottom.add(newGameButton, BorderLayout.SOUTH);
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
        errorLabel.setText(" ");
        refresh();
    }

    private void squareClicked(int square) {
        String error = window.getManager().makeMove(square);
        if (error.isEmpty()) {
            errorLabel.setText(" ");
        } else {
            errorLabel.setText(error);
        }
        refresh();
    }

    // Redraws every square, the status line, and the matchup from the current Game.
    private void refresh() {
        Game game = window.getManager().getCurrentGame();
        Board board = game.getBoard();
        for (int i = 0; i < squareButtons.length; i++) {
            String mark = board.getMark(i);
            if (mark.equals("X")) {
                squareButtons[i].showPiece(X_EMOJI, "X", xColorName);
            } else if (mark.equals("O")) {
                squareButtons[i].showPiece(O_EMOJI, "O", oColorName);
            } else {
                squareButtons[i].showPiece("", "", xColorName);
            }
        }
        statusLabel.setText(game.getStatusText());
        matchupLabel.setText(game.getXName() + " (X, " + xColorName + ")  vs  "
                + game.getOName() + " (O, " + oColorName + ")  -  " + game.getMode()
                + "  -  " + board.getWinLength() + " in a row wins");
    }
}
