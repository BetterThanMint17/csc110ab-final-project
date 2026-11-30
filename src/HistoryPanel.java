import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

// The History screen: finished games (filtered by player and/or mode), the moves of the
// game you click, and every player's wins / draws / losses. All data comes from GameManager.
// BEYOND CSC110: "extends JPanel" is inheritance; this class IS a Swing panel.
public class HistoryPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xf4f6f8);
    private static final String[] GAME_COLUMNS = {"#", "X player", "O player", "Mode", "Board", "Result", "Winner"};
    private static final String[] TOTAL_COLUMNS = {"Player", "W", "D", "L"};

    private MainWindow window;
    private JTextField playerFilter;
    private JComboBox<String> modeFilter;
    // BEYOND CSC110: a JTable shows rows and columns; its "model" holds the cell values.
    private DefaultTableModel gamesTable;
    private DefaultTableModel totalsTable;
    private JTable gamesView;
    private JTextArea movesArea;
    private ArrayList<Game> shownGames;

    public HistoryPanel(MainWindow window) {
        this.window = window;
        shownGames = new ArrayList<Game>();
        setLayout(new BorderLayout(0, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(makeFilters(), BorderLayout.NORTH);
        add(makeGamesTable(), BorderLayout.CENTER);
        add(makeBottom(), BorderLayout.SOUTH);
    }

    private JPanel makeFilters() {
        playerFilter = new JTextField(10);
        modeFilter = new JComboBox<String>(
                new String[] {GameManager.ALL_MODES, Game.TWO_PLAYERS, Game.VS_COMPUTER_EASY});
        JButton filterButton = new JButton("Filter");
        JButton showAllButton = new JButton("Show all");
        // BEYOND CSC110: lambda listeners; Enter in the name box also filters.
        filterButton.addActionListener(e -> refresh());
        playerFilter.addActionListener(e -> refresh());
        modeFilter.addActionListener(e -> refresh());
        showAllButton.addActionListener(e -> showAll());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.setBackground(BACKGROUND);
        filters.add(new JLabel("Player:"));
        filters.add(playerFilter);
        filters.add(new JLabel("Mode:"));
        filters.add(modeFilter);
        filters.add(filterButton);
        filters.add(showAllButton);
        return filters;
    }

    private JScrollPane makeGamesTable() {
        gamesTable = new DefaultTableModel(GAME_COLUMNS, 0);
        gamesView = new JTable(gamesTable);
        gamesView.setDefaultEditor(Object.class, null); // cells can't be typed into
        // BEYOND CSC110: a lambda that runs when a row is clicked.
        gamesView.getSelectionModel().addListSelectionListener(e -> showSelectedMoves());
        return new JScrollPane(gamesView);
    }

    private JPanel makeBottom() {
        movesArea = new JTextArea("Click a game above.");
        movesArea.setEditable(false);
        movesArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        totalsTable = new DefaultTableModel(TOTAL_COLUMNS, 0);
        JTable totalsView = new JTable(totalsTable);
        totalsView.setDefaultEditor(Object.class, null);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 10, 0));
        bottom.setBackground(BACKGROUND);
        bottom.setPreferredSize(new Dimension(100, 210));
        bottom.add(titled("Moves of selected game", new JScrollPane(movesArea)));
        bottom.add(titled("Player totals", new JScrollPane(totalsView)));
        return bottom;
    }

    private JPanel titled(String title, JScrollPane content) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JPanel box = new JPanel(new BorderLayout(0, 6));
        box.setBackground(BACKGROUND);
        box.add(label, BorderLayout.NORTH);
        box.add(content, BorderLayout.CENTER);
        return box;
    }

    private void showAll() {
        playerFilter.setText("");
        modeFilter.setSelectedIndex(0);
        refresh();
    }

    // Reloads both tables from GameManager using the current filters.
    public void refresh() {
        GameManager manager = window.getManager();
        shownGames = manager.filterGames(playerFilter.getText(), (String) modeFilter.getSelectedItem());
        gamesTable.setRowCount(0);
        for (int i = 0; i < shownGames.size(); i++) {
            Game game = shownGames.get(i);
            int size = game.getBoard().getSize();
            gamesTable.addRow(new Object[] {i + 1, game.getXName(), game.getOName(),
                game.getMode(), size + "x" + size, game.getResult(), game.getWinnerName()});
        }
        totalsTable.setRowCount(0);
        for (PlayerTotals totals : manager.getTotals()) {
            totalsTable.addRow(new Object[] {totals.getName(), totals.getWins(),
                totals.getDraws(), totals.getLosses()});
        }
        movesArea.setText("Click a game above.");
    }

    private void showSelectedMoves() {
        int row = gamesView.getSelectedRow();
        if (row < 0 || row >= shownGames.size()) {
            return;
        }
        String text = "";
        for (String line : shownGames.get(row).getMoveDescriptions()) {
            text = text + line + "\n";
        }
        movesArea.setText(text);
    }
}
