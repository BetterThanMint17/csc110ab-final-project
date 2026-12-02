import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

// The Rules screen: explains how to play, so a new player can learn the game.
// It only shows text; it doesn't change any game.
// BEYOND CSC110: "extends JPanel" is inheritance; this class IS a Swing panel.
public class RulesPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xf4f6f8);

    // BEYOND CSC110: Swing labels can show simple HTML, which gives us headings and lists.
    private static final String RULES_HTML = "<html><body style='width: 520px; font-family: Segoe UI;"
        + " font-size: 12px'>"
        + "<h2>How to play</h2>"
        + "<p>Take turns placing your piece. X always goes first, and the player who goes"
        + " first switches every game.</p>"
        + "<ul><li><b>3x3 board:</b> get 3 in a row to win.</li>"
        + "<li><b>8x8 board:</b> get 5 in a row to win.</li>"
        + "<li>Rows, columns, and diagonals all count. A full board with no winner is a draw.</li></ul>"
        + "<h2>Erase</h2>"
        + "<p>Instead of placing a piece, you can erase one of the other player's pieces."
        + " This uses your turn. You get <b>2 erases</b> per game. The erased square is"
        + " locked, so the other player can't place a piece there on their next turn.</p>"
        + "<h2>Block</h2>"
        + "<p>Click <b>Block</b>, then click an empty square. Nobody can play on it"
        + " for the next <b>3 moves</b>. Blocking does <b>not</b> use your turn: you still"
        + " place a piece after.</p>"
        + "<ul><li>You can block <b>2 squares</b> per game on 3x3 and <b>4 squares</b> on 8x8.</li>"
        + "<li>Use them one at a time or several in the same turn: click Block again"
        + " for each square.</li>"
        + "<li>When a block runs out, it's your opponent's turn, so they get the first"
        + " chance to play on that square.</li>"
        + "<li>You can't block when too few open squares are left.</li></ul>"
        + "<h2>Hint</h2>"
        + "<p>Stuck? Click <b>Hint</b> and the best square for you lights up.</p>"
        + "<h2>Playing the computer</h2>"
        + "<ul><li><b>Easy:</b> plays randomly.</li>"
        + "<li><b>Intermediate:</b> sometimes smart, sometimes random.</li>"
        + "<li><b>Hard:</b> always picks the best move it can see.</li></ul>"
        + "<h2>History</h2>"
        + "<p>Every finished game is saved in <b>History</b>. You can filter by player"
        + " name or mode and see each player's wins, draws, and losses.</p>"
        + "</body></html>";

    public RulesPanel() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND);
        JLabel rules = new JLabel(RULES_HTML);
        rules.setVerticalAlignment(SwingConstants.TOP);
        rules.setBorder(BorderFactory.createEmptyBorder(8, 24, 24, 24));
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BACKGROUND);
        page.add(rules, BorderLayout.NORTH);
        // BEYOND CSC110: a scroll pane adds a scroll bar when the text is taller than the window.
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }
}
