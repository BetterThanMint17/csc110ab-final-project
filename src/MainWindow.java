import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

// The app's window: a teal header with the tabs (Play, New Game, History) and one screen below it.
// Holds the GameManager so every screen uses the same games.
// BEYOND CSC110: "extends JFrame" is inheritance; this class IS a Swing window.
public class MainWindow extends JFrame {
    private static final Color ACCENT = new Color(0x0d9488);

    private GameManager manager;
    private BoardPanel boardPanel;
    private HistoryPanel historyPanel;
    private JPanel screens;
    // BEYOND CSC110: CardLayout stacks screens like cards and shows one at a time.
    private CardLayout cards;

    public MainWindow() {
        super("Tic-Tac-Toe");
        manager = new GameManager();
        boardPanel = new BoardPanel(this);
        historyPanel = new HistoryPanel(this);
        cards = new CardLayout();
        screens = new JPanel(cards);
        screens.add(new StartPanel(this), "start");
        screens.add(boardPanel, "board");
        screens.add(historyPanel, "history");

        setLayout(new BorderLayout());
        add(makeHeader(), BorderLayout.NORTH);
        add(screens, BorderLayout.CENTER);
        setSize(640, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private JPanel makeHeader() {
        JLabel title = new JLabel("TIC-TAC-TOE");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tabs.setBackground(ACCENT);
        // BEYOND CSC110: lambdas; each tab runs one method when clicked.
        tabs.add(makeTab("Play", () -> showPlay()));
        tabs.add(makeTab("New Game", () -> showStart()));
        tabs.add(makeTab("History", () -> showHistory()));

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

    public void showStart() {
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
        cards.show(screens, "board");
    }
}
