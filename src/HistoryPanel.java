import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// The History screen: one card per finished game (newest first, filtered by player and/or mode),
// the moves of the card you click, and every player's wins / draws / losses as colored badges.
// All data comes from GameManager.
// BEYOND CSC110: "extends JPanel" is inheritance; this class IS a Swing panel.
public class HistoryPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xf4f6f8);
    private static final Color CARD = Color.WHITE;
    private static final Color SELECTED = new Color(0xccfbf1);
    private static final Color LINE = new Color(0xd8dee4);
    private static final Color TEXT = new Color(0x1f2933);
    private static final Color MUTED = new Color(0x64748b);
    // Badge colors: light background + dark text of the same color.
    private static final Color WIN_BG = new Color(0xdcfce7);
    private static final Color WIN_TEXT = new Color(0x166534);
    private static final Color DRAW_BG = new Color(0xf1f5f9);
    private static final Color DRAW_TEXT = new Color(0x475569);
    private static final Color LOSS_BG = new Color(0xfee2e2);
    private static final Color LOSS_TEXT = new Color(0x991b1b);
    private static final String DOT = "  ·  "; // a small middle dot between details

    private MainWindow window;
    private JTextField playerFilter;
    private JComboBox<String> modeFilter;
    private JPanel gamesList;
    private JPanel totalsList;
    private JLabel movesTitle;
    private JTextArea movesArea;
    private ArrayList<Game> shownGames;
    private ArrayList<JPanel> gameCards; // gameCards.get(i) is the card for shownGames.get(i)

    public HistoryPanel(MainWindow window) {
        this.window = window;
        shownGames = new ArrayList<Game>();
        gameCards = new ArrayList<JPanel>();
        setLayout(new BorderLayout(0, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        add(makeFilters(), BorderLayout.NORTH);
        gamesList = makeList();
        add(scroll(gamesList), BorderLayout.CENTER);
        add(makeBottom(), BorderLayout.SOUTH);
    }

    private JPanel makeFilters() {
        playerFilter = new JTextField(10);
        modeFilter = new JComboBox<String>(new String[] {GameManager.ALL_MODES, Game.TWO_PLAYERS,
            Game.VS_COMPUTER_EASY, Game.VS_COMPUTER_INTERMEDIATE, Game.VS_COMPUTER_HARD,
            Game.VS_COMPUTER_CHAOS});
        JButton filterButton = new JButton("Filter");
        JButton showAllButton = new JButton("Show all");
        // BEYOND CSC110: lambda listeners; Enter in the name box also filters.
        filterButton.addActionListener(e -> refresh());
        playerFilter.addActionListener(e -> refresh());
        modeFilter.addActionListener(e -> refresh());
        showAllButton.addActionListener(e -> showAll());
        Style.styleTextField(playerFilter);
        Style.styleDropdown(modeFilter);
        Style.styleButton(filterButton, true);
        Style.styleButton(showAllButton, false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setBackground(BACKGROUND);
        filters.add(makeLabel("Player", Font.BOLD, 14, TEXT));
        filters.add(playerFilter);
        filters.add(makeLabel("Mode", Font.BOLD, 14, TEXT));
        filters.add(modeFilter);
        filters.add(filterButton);
        filters.add(showAllButton);
        return filters;
    }

    private JPanel makeBottom() {
        movesTitle = makeLabel("Moves", Font.BOLD, 15, TEXT);
        movesArea = new JTextArea();
        movesArea.setEditable(false);
        movesArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        movesArea.setForeground(TEXT);
        movesArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        totalsList = makeList();
        totalsList.setBackground(CARD);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 12, 0));
        bottom.setBackground(BACKGROUND);
        bottom.setPreferredSize(new Dimension(100, 220));
        bottom.add(titled(movesTitle, scroll(movesArea)));
        bottom.add(titled(makeLabel("Player totals", Font.BOLD, 15, TEXT), scroll(totalsList)));
        return bottom;
    }

    // A panel that stacks its parts top to bottom.
    // BEYOND CSC110: BoxLayout stacks the parts in a column.
    private JPanel makeList() {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(BACKGROUND);
        return list;
    }

    private JScrollPane scroll(Component content) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createLineBorder(LINE));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // smoother mouse-wheel scrolling
        return scrollPane;
    }

    private JPanel titled(JLabel title, JScrollPane content) {
        JPanel box = new JPanel(new BorderLayout(0, 6));
        box.setBackground(BACKGROUND);
        box.add(title, BorderLayout.NORTH);
        box.add(content, BorderLayout.CENTER);
        return box;
    }

    private JLabel makeLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        return label;
    }

    // A small colored tag, like "Ana won" or "3 W".
    private JLabel makeBadge(String text, Color background, Color textColor) {
        JLabel badge = makeLabel(text, Font.BOLD, 13, textColor);
        badge.setOpaque(true);
        badge.setBackground(background);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return badge;
    }

    private void showAll() {
        playerFilter.setText("");
        modeFilter.setSelectedIndex(0);
        refresh();
    }

    // Rebuilds the game cards and the totals from GameManager using the current filters.
    public void refresh() {
        shownGames = window.getManager().filterGames(
                playerFilter.getText(), (String) modeFilter.getSelectedItem());
        gameCards.clear();
        gamesList.removeAll();
        for (int i = 0; i < shownGames.size(); i++) {
            gameCards.add(makeGameCard(shownGames.get(i), i));
        }
        for (int i = gameCards.size() - 1; i >= 0; i--) { // newest game on top
            gamesList.add(gameCards.get(i));
        }
        if (shownGames.isEmpty()) {
            gamesList.add(makeEmptyMessage("No games to show yet. Finish a game, or clear the filters."));
        }
        refreshTotals();
        movesTitle.setText("Moves");
        movesArea.setText("Click a game to see its moves.");
        gamesList.revalidate(); // BEYOND CSC110: tells Swing to lay out and redraw the new cards
        gamesList.repaint();
    }

    // One card: who played, game number / mode / board size, and a colored result badge.
    private JPanel makeGameCard(Game game, int index) {
        int size = game.getBoard().getSize();
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(makeLabel(matchupText(game), Font.BOLD, 15, TEXT));
        text.add(makeLabel("Game " + (index + 1) + DOT + game.getMode() + DOT
                + size + "x" + size + " board", Font.PLAIN, 13, MUTED));

        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(text, BorderLayout.CENTER);
        card.add(centered(makeResultBadge(game)), BorderLayout.EAST);
        // BEYOND CSC110: an "anonymous class" that runs selectGame when the card is clicked.
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                selectGame(index);
            }
        });
        return card;
    }

    private String matchupText(Game game) {
        return game.getXName() + " (X)   vs   " + game.getOName() + " (O)";
    }

    private JLabel makeResultBadge(Game game) {
        if (game.getResult().equals(Game.DRAW)) {
            return makeBadge("Draw", DRAW_BG, DRAW_TEXT);
        }
        if (game.getResult().equals(Game.FORFEIT)) {
            return makeBadge(game.getWinnerName() + " won (forfeit)", WIN_BG, WIN_TEXT);
        }
        return makeBadge(game.getWinnerName() + " won", WIN_BG, WIN_TEXT);
    }

    // Puts a badge in the middle (top to bottom) of its space instead of stretching it.
    // BEYOND CSC110: GridBagLayout centers a single part by default.
    private JPanel centered(JLabel badge) {
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.add(badge);
        return holder;
    }

    private JLabel makeEmptyMessage(String text) {
        JLabel message = makeLabel(text, Font.PLAIN, 14, MUTED);
        message.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
        return message;
    }

    // Highlights the clicked card and lists that game's moves.
    private void selectGame(int index) {
        for (int i = 0; i < gameCards.size(); i++) {
            if (i == index) {
                gameCards.get(i).setBackground(SELECTED);
            } else {
                gameCards.get(i).setBackground(CARD);
            }
        }
        String text = "";
        for (String line : shownGames.get(index).getMoveDescriptions()) {
            text = text + line + "\n";
        }
        movesTitle.setText("Moves of game " + (index + 1));
        movesArea.setText(text);
        movesArea.setCaretPosition(0); // scroll the moves back to the top
    }

    // One row per player: the name, then green W, grey D, and red L badges.
    private void refreshTotals() {
        totalsList.removeAll();
        ArrayList<PlayerTotals> allTotals = window.getManager().getTotals();
        for (PlayerTotals totals : allTotals) {
            JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            badges.setOpaque(false);
            badges.add(makeBadge(totals.getWins() + " W", WIN_BG, WIN_TEXT));
            badges.add(makeBadge(totals.getDraws() + " D", DRAW_BG, DRAW_TEXT));
            badges.add(makeBadge(totals.getLosses() + " L", LOSS_BG, LOSS_TEXT));

            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(CARD);
            row.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 6));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.add(makeLabel(totals.getName(), Font.BOLD, 14, TEXT), BorderLayout.WEST);
            row.add(badges, BorderLayout.EAST);
            totalsList.add(row);
        }
        if (allTotals.isEmpty()) {
            totalsList.add(makeEmptyMessage("No players yet."));
        }
        totalsList.revalidate();
    }
}
