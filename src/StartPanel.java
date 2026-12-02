import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// The screen before each game: game mode, board size, player names, and each player's piece color.
// Start asks GameManager to start the game; if the names are bad it shows the error instead.
// BEYOND CSC110: "extends JPanel" is inheritance; this class IS a Swing panel.
public class StartPanel extends JPanel {
    private static final Color BACKGROUND = new Color(0xf4f6f8);
    private static final Color ERROR = new Color(0xdc2626);
    private static final String VS_COMPUTER_CHOICE = "Vs Computer";
    // DIFFICULTY_MODES[i] is the game mode for the difficulty named DIFFICULTY_NAMES[i].
    private static final String[] DIFFICULTY_NAMES = {"Easy", "Intermediate", "Hard", "Chaos"};
    private static final String[] DIFFICULTY_MODES = {Game.VS_COMPUTER_EASY,
        Game.VS_COMPUTER_INTERMEDIATE, Game.VS_COMPUTER_HARD, Game.VS_COMPUTER_CHAOS};


    private MainWindow window;
    private JTextField name1Field;
    private JTextField name2Field;
    // BEYOND CSC110: JComboBox<String> is a drop-down list of Strings (like ArrayList<String>).
    private JComboBox<String> modeBox;
    private JComboBox<String> sizeBox;
    private JComboBox<String> difficultyBox;
    private JPanel difficultyRow;
    private JComboBox<String> color1Box;
    private JComboBox<String> color2Box;
    private JLabel errorLabel;

    public StartPanel(MainWindow window) {
        this.window = window;
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        // BEYOND CSC110: BoxLayout stacks the parts top to bottom.
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        name1Field = new JTextField();
        name2Field = new JTextField();
        modeBox = new JComboBox<String>(new String[] {Game.TWO_PLAYERS, VS_COMPUTER_CHOICE});
        difficultyBox = new JComboBox<String>(DIFFICULTY_NAMES);
        sizeBox = new JComboBox<String>(new String[] {"3 x 3  (3 in a row wins)", "8 x 8  (5 in a row wins)"});
        color1Box = new JComboBox<String>(PieceColors.NAMES);
        color2Box = new JComboBox<String>(PieceColors.NAMES);
        color2Box.setSelectedIndex(1); // Player 2 starts as Blue so the pieces look different
        // BEYOND CSC110: a lambda; "when the mode changes, run modeChanged()".
        modeBox.addActionListener(e -> modeChanged());
        Style.styleTextField(name1Field);
        Style.styleTextField(name2Field);
        Style.styleDropdown(modeBox);
        Style.styleDropdown(difficultyBox);
        Style.styleDropdown(sizeBox);
        Style.styleDropdown(color1Box);
        Style.styleDropdown(color2Box);

        addRow("Game mode", modeBox);
        difficultyRow = addRow("Computer difficulty", difficultyBox);
        difficultyRow.setVisible(false); // only shown in Vs Computer mode
        addRow("Board size", sizeBox);
        // Each player's name and color sit side by side, so the screen fits on small laptops.
        addPairRow(makeField("Player 1 name", name1Field), makeField("Player 1 color", color1Box));
        addPairRow(makeField("Player 2 name", name2Field), makeField("Player 2 color", color2Box));
        add(makeBottom());
    }

    // A label with its input under it.
    private JPanel makeField(String labelText, Component input) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JPanel field = new JPanel(new GridLayout(2, 1, 0, 4));
        field.setBackground(BACKGROUND);
        field.add(label);
        field.add(input);
        return field;
    }

    // Adds one full-width field, and returns the row so it can be hidden later.
    private JPanel addRow(String labelText, Component input) {
        JPanel row = makeField(labelText, input);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        row.setMaximumSize(new Dimension(400, 70));
        add(row);
        return row;
    }

    // Adds two fields next to each other in one row.
    private void addPairRow(JPanel left, JPanel right) {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setBackground(BACKGROUND);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        row.setMaximumSize(new Dimension(400, 70));
        row.add(left);
        row.add(right);
        add(row);
    }

    private JPanel makeBottom() {
        errorLabel = new JLabel(" ");
        errorLabel.setForeground(ERROR);
        errorLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JButton startButton = new JButton("Start Game");
        startButton.addActionListener(e -> startClicked());
        Style.styleButton(startButton, true);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 6));
        bottom.setBackground(BACKGROUND);
        bottom.setMaximumSize(new Dimension(400, 70));
        bottom.add(errorLabel);
        bottom.add(startButton);
        return bottom;
    }

    // Vs Computer: player 2 is always "Computer", so that name box is locked.
    private void modeChanged() {
        if (isVsComputer()) {
            name2Field.setText(GameManager.COMPUTER_NAME);
            name2Field.setEnabled(false);
        } else {
            name2Field.setText("");
            name2Field.setEnabled(true);
        }
        difficultyRow.setVisible(isVsComputer());
    }

    private boolean isVsComputer() {
        return modeBox.getSelectedItem().equals(VS_COMPUTER_CHOICE);
    }

    private void startClicked() {
        String mode = Game.TWO_PLAYERS;
        if (isVsComputer()) {
            mode = DIFFICULTY_MODES[difficultyBox.getSelectedIndex()];
        }
        int size = 3;
        if (sizeBox.getSelectedIndex() == 1) {
            size = 8;
        }
        String error = window.getManager().startGame(
                name1Field.getText(), name2Field.getText(), mode, size);
        if (!error.isEmpty()) {
            errorLabel.setText(error);
            return;
        }
        errorLabel.setText(" ");
        String color1 = (String) color1Box.getSelectedItem();
        String color2 = (String) color2Box.getSelectedItem();
        window.showBoard(name1Field.getText().trim(), color1, color2);
    }
}
