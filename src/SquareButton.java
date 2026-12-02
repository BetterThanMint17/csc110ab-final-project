import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

// One square on the board. Draws its piece (an emoji) itself so the piece can be
// any color, even a rainbow gradient.
// BEYOND CSC110: "extends JButton" is inheritance; this IS a button that draws its own piece.
public class SquareButton extends JButton {
    // "Segoe UI Symbol" draws emoji in ONE color, so we can paint them any color we want.
    private static final Font PIECE_FONT = new Font("Segoe UI Symbol", Font.PLAIN, 56);

    private String piece;
    private String colorName;

    public SquareButton() {
        piece = "";
        colorName = "Black";
        setBackground(Color.WHITE);
        setFocusPainted(false);
        setBorder(BorderFactory.createLineBorder(new Color(0xd8dee4)));
    }

    // piece is the emoji to show ("" for an empty square); colorName is from PieceColors.NAMES.
    public void showPiece(String emoji, String letter, String colorName) {
        if (emoji.isEmpty() || PIECE_FONT.canDisplayUpTo(emoji) == -1) {
            this.piece = emoji;
        } else {
            this.piece = letter; // this computer's font can't draw the emoji
        }
        this.colorName = colorName;
        setText(""); // clears a block countdown from the last redraw
        repaint();
    }

    // A hinted square turns light teal until the board is redrawn.
    public void setHighlighted(boolean highlighted) {
        if (highlighted) {
            setBackground(new Color(0xccfbf1));
        } else {
            setBackground(Color.WHITE);
            setToolTipText(null);
        }
    }

    // A locked square (erased last turn) is grey until the next piece is placed.
    public void showLocked() {
        setBackground(new Color(0xe2e8f0));
        setToolTipText("Just erased: locked for this turn");
    }

    // A blocked square is dark grey and shows how many moves the block has left.
    public void showBlocked(int movesLeft) {
        setBackground(new Color(0x94a3b8));
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 20));
        setText("" + movesLeft);
        setToolTipText("Blocked for " + movesLeft + " more move(s)");
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the button needs to be drawn.
    // We draw the normal button first, then the piece centered on top in its color.
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (piece.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        // The piece is 55% as tall as the square, so it fits on both 3x3 and 8x8 boards.
        g2.setFont(PIECE_FONT.deriveFont(getHeight() * 0.55f));
        FontMetrics metrics = g2.getFontMetrics();
        int width = metrics.stringWidth(piece);
        int x = (getWidth() - width) / 2;
        int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.setPaint(PieceColors.paintFor(colorName, x, x + width));
        g2.drawString(piece, x, y);
        g2.dispose();
    }
}
