import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

// The colored banner above the board that says whose turn it is (or who won).
// It is painted in that player's chosen piece color, even Rainbow.
// BEYOND CSC110: "extends JPanel" is inheritance; paintComponent draws the banner ourselves.
public class TurnBanner extends JPanel {
    private static final int MAX_WIDTH = 440;
    private static final Font FONT = new Font("Segoe UI", Font.BOLD, 22);

    private String text;
    private String colorName; // a name from PieceColors.NAMES

    public TurnBanner() {
        text = " ";
        colorName = "Grey";
        setOpaque(false);
        setPreferredSize(new Dimension(0, 50));
    }

    public void showTurn(String text, String colorName) {
        this.text = text;
        this.colorName = colorName;
        repaint();
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the banner needs to be drawn.
    // A rounded bar in the player's color, with white text and a soft shadow so it's
    // readable on light colors like Yellow too.
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int width = Math.min(getWidth(), MAX_WIDTH);
        int x = (getWidth() - width) / 2;
        g2.setPaint(PieceColors.paintFor(colorName, x, x + width));
        g2.fillRoundRect(x, 2, width, getHeight() - 4, 24, 24);

        g2.setFont(FONT);
        FontMetrics metrics = g2.getFontMetrics();
        int textX = (getWidth() - metrics.stringWidth(text)) / 2;
        int textY = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.setColor(new Color(0, 0, 0, 90)); // see-through black for the shadow
        g2.drawString(text, textX + 1, textY + 2);
        g2.setColor(Color.WHITE);
        g2.drawString(text, textX, textY);
        g2.dispose();
    }
}
