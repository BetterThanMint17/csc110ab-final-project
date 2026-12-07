import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

// The app's window: a teal header with the tabs (Play, New Game, History, Rules) and one screen below it.
// Holds the GameManager so every screen uses the same games.
// BEYOND CSC110: "extends JFrame" is inheritance; this class IS a Swing window.
public class MainWindow extends JFrame {
    private static final Color ACCENT = new Color(0x0d9488);

    private static final String SAVE_FILE = "data/games.txt";

    private GameManager manager;
    private GameFileStore store;
    private boolean saveErrorShown; // so a save problem is reported once, not after every move
    private BoardPanel boardPanel;
    private HistoryPanel historyPanel;
    private JPanel screens;
    // BEYOND CSC110: CardLayout stacks screens like cards and shows one at a time.
    private CardLayout cards;

    public MainWindow() {
        super("Tic-Tac-Toe");
        store = new GameFileStore(SAVE_FILE);
        manager = store.load(); // past games and any unfinished game from last time
        boardPanel = new BoardPanel(this);
        historyPanel = new HistoryPanel(this);
        cards = new CardLayout();
        screens = new JPanel(cards);
        // BEYOND CSC110: a scroll pane adds a scroll bar if the Start screen is taller than the window.
        JScrollPane startScroll = new JScrollPane(new StartPanel(this));
        startScroll.setBorder(null);
        startScroll.getViewport().setBackground(new Color(0xf4f6f8)); // same grey as the screens
        startScroll.getVerticalScrollBar().setUnitIncrement(16);
        screens.add(startScroll, "start");
        screens.add(boardPanel, "board");
        screens.add(historyPanel, "history");
        screens.add(new RulesPanel(), "rules");

        setLayout(new BorderLayout());
        add(makeHeader(), BorderLayout.NORTH);
        add(screens, BorderLayout.CENTER);
        // BEYOND CSC110: asks Windows how much room the screen has above the taskbar,
        // so the window is never taller than the screen.
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(640, Math.min(700, screen.height));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        resumeSavedGame();
    }

    // If the save file had an unfinished game, open straight to its board.
    // Piece colors aren't saved, so a resumed game uses Red and Blue.
    private void resumeSavedGame() {
        if (!manager.hasGameInProgress()) {
            return;
        }
        Game game = manager.getCurrentGame();
        // The first player switches each game, so this tells us who player 1 was.
        String player1Name = game.getXName();
        if (manager.isPlayer1GoesFirstNext()) {
            player1Name = game.getOName();
        }
        showBoard(player1Name, "Red", "Blue");
    }

    // Writes every game to the save file. Called after each start, move, and forfeit.
    public void saveNow() {
        String error = store.save(manager);
        if (!error.isEmpty() && !saveErrorShown) {
            saveErrorShown = true;
            JOptionPane.showMessageDialog(this, error);
        }
    }

    private JPanel makeHeader() {
        // BEYOND CSC110: a label can show simple HTML; the <span>s make a tiny pink X and a
        // tiny blue O (written as Unicode codes) in place of the dashes.
        String piece = "<span style='font-family: Segoe UI Symbol; font-size: 11px; color: ";
        JLabel title = new JLabel("<html>TIC " + piece + "#fecaca'>✕</span> TAC "
                + piece + "#bfdbfe'>◯</span> TOE</html>");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tabs.setBackground(ACCENT);
        // BEYOND CSC110: lambdas; each tab runs one method when clicked.
        tabs.add(makeTab("Play", () -> showPlay()));
        tabs.add(makeTab("New Game", () -> showStart()));
        tabs.add(makeTab("History", () -> showHistory()));
        tabs.add(makeTab("Rules", () -> cards.show(screens, "rules")));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ACCENT);
        header.add(title, BorderLayout.WEST);
        header.add(tabs, BorderLayout.EAST);
        return header;
    }

    // A flat white-text button that sits on the teal header.
    // BEYOND CSC110: Runnable is "a piece of code to run later" (here, which screen to show).
    private JButton makeTab(String text, Runnable action) {
        JButton tab = new JButton(text);
        tab.setForeground(Color.WHITE);
        tab.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tab.setContentAreaFilled(false);
        tab.setBorderPainted(false);
        tab.setFocusPainted(false);
        tab.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        tab.addActionListener(e -> action.run());
        return tab;
    }

    public GameManager getManager() {
        return manager;
    }

    // Going to the Start screen quits the game that is going. If that would count as a
    // loss, ask first, and stay on the current screen if the player says no.
    public void showStart() {
        if (manager.quittingCountsAsLoss()) {
            // BEYOND CSC110: JOptionPane shows a pop-up with Yes / No buttons and waits for a click.
            int answer = JOptionPane.showConfirmDialog(this,
                    "Are you sure? This counts as a loss for "
                    + manager.getCurrentGame().getForfeitLoserName() + ".",
                    "Quit this game?", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        manager.forfeitCurrentGame();
        boardPanel.cancelPause();
        saveNow();
        cards.show(screens, "start");
    }

    // Play goes back to the current game, or to the Start screen if there isn't one yet.
    public void showPlay() {
        if (manager.getCurrentGame() == null) {
            showStart();
        } else {
            cards.show(screens, "board");
        }
    }

    public void showHistory() {
        historyPanel.refresh();
        cards.show(screens, "history");
    }

    // player1Name tells the board which player owns color1 (player 1 isn't always X).
    public void showBoard(String player1Name, String color1, String color2) {
        boardPanel.showGame(player1Name, color1, color2);
        saveNow();
        cards.show(screens, "board");
    }
}
