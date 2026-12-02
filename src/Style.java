import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

// The app's modern look, kept in one place: flat, rounded dropdowns, buttons, and text boxes
// in the app's teal colors. Only UI classes use it; the game rules never do.
// BEYOND CSC110: this class changes how Swing draws things. The small classes inside it
// "extend" Swing's drawing classes (inheritance) to replace Java's old 2000s look.
public class Style {
    public static final Color ACCENT = new Color(0x0d9488);
    public static final Color ACCENT_DARK = new Color(0x0f766e);
    public static final Color ACCENT_DARKER = new Color(0x115e59);
    public static final Color ACCENT_LIGHT = new Color(0xccfbf1);
    public static final Color ACCENT_LIGHTEST = new Color(0xf0fdfa);
    public static final Color BORDER = new Color(0xd8dee4);
    public static final Color TEXT = new Color(0x1e293b);
    public static final Color MUTED_TEXT = new Color(0x94a3b8);
    public static final Color DISABLED = new Color(0xcbd5e1);
    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final int RADIUS = 12; // how round the corners are

    // A flat white dropdown with rounded corners and a simple teal arrow.
    public static void styleDropdown(JComboBox<String> box) {
        box.setUI(new FlatComboBoxUI());
        box.setFont(FONT);
        box.setForeground(TEXT);
        box.setBackground(Color.WHITE);
        box.setBorder(new RoundedBorder(2, 4));
        box.setRenderer(new PaddedRenderer());
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // primary = filled teal with white text (main actions); otherwise white with teal text.
    public static void styleButton(JButton button, boolean primary) {
        button.setUI(new FlatButtonUI(primary));
        button.setFont(BOLD_FONT);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // A text box with rounded corners and room around the text.
    public static void styleTextField(JTextField field) {
        field.setFont(FONT);
        field.setForeground(TEXT);
        field.setBorder(new RoundedBorder(4, 10));
    }

    // Turns on smooth (anti-aliased) edges so curves and text don't look jagged.
    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // A thin grey outline with rounded corners. The 4 corners outside the curve are painted
    // in the parent's color, so the box looks rounded even though Swing boxes are rectangles.
    private static class RoundedBorder extends AbstractBorder {
        private int padTopBottom;
        private int padSides;

        RoundedBorder(int padTopBottom, int padSides) {
            this.padTopBottom = padTopBottom;
            this.padSides = padSides;
        }

        public Insets getBorderInsets(Component c, Insets insets) {
            insets.top = padTopBottom + 1;
            insets.bottom = padTopBottom + 1;
            insets.left = padSides + 1;
            insets.right = padSides + 1;
            return insets;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = smooth(g);
            RoundRectangle2D shape =
                new RoundRectangle2D.Float(x, y, width - 1, height - 1, RADIUS, RADIUS);
            Area corners = new Area(new Rectangle2D.Float(x, y, width, height));
            corners.subtract(new Area(shape));
            g2.setColor(c.getParent().getBackground());
            g2.fill(corners);
            g2.setColor(BORDER);
            g2.draw(shape);
            g2.dispose();
        }
    }

    // A dropdown that uses our arrow, never paints the chosen value blue, and opens a
    // plain list with a thin border.
    private static class FlatComboBoxUI extends BasicComboBoxUI {
        protected JButton createArrowButton() {
            return new ArrowButton();
        }

        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            super.paintCurrentValue(g, bounds, false);
        }

        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(BORDER));
            return popup;
        }
    }

    // The dropdown's arrow: a simple teal "v" with no box and no gradient.
    private static class ArrowButton extends JButton {
        ArrowButton() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusable(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(ACCENT);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            g2.drawLine(centerX - 5, centerY - 2, centerX, centerY + 3);
            g2.drawLine(centerX, centerY + 3, centerX + 5, centerY - 2);
            g2.dispose();
        }
    }

    // Gives each dropdown row some breathing room, and a light teal background when chosen.
    private static class PaddedRenderer extends DefaultListCellRenderer {
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, false);
            setFont(FONT);
            setForeground(TEXT);
            if (index == -1) {
                setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 4)); // the box itself
            } else {
                setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12)); // rows in the list
            }
            if (isSelected) {
                setBackground(ACCENT_LIGHT);
            } else {
                setBackground(Color.WHITE);
            }
            return this;
        }
    }

    // A flat button with rounded corners that gets darker when you hover or press it.
    private static class FlatButtonUI extends BasicButtonUI {
        private boolean primary;

        FlatButtonUI(boolean primary) {
            this.primary = primary;
        }

        public void paint(Graphics g, JComponent c) {
            AbstractButton button = (AbstractButton) c;
            Graphics2D g2 = smooth(g);
            g2.setColor(fillColor(button));
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, RADIUS, RADIUS);
            if (!primary) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, RADIUS, RADIUS);
            }
            g2.dispose();
            super.paint(g, c); // draws the text on top (see paintText)
        }

        protected void paintText(Graphics g, AbstractButton button, Rectangle textRect, String text) {
            Graphics2D g2 = smooth(g);
            g2.setFont(button.getFont());
            g2.setColor(textColor(button));
            FontMetrics metrics = g2.getFontMetrics();
            g2.drawString(text, textRect.x, textRect.y + metrics.getAscent());
            g2.dispose();
        }

        private Color fillColor(AbstractButton button) {
            ButtonModel model = button.getModel();
            if (!button.isEnabled()) {
                if (primary) {
                    return DISABLED;
                }
                return new Color(0xf1f5f9);
            }
            if (model.isPressed()) {
                if (primary) {
                    return ACCENT_DARKER;
                }
                return ACCENT_LIGHT;
            }
            if (model.isRollover()) {
                if (primary) {
                    return ACCENT_DARK;
                }
                return ACCENT_LIGHTEST;
            }
            if (primary) {
                return ACCENT;
            }
            return Color.WHITE;
        }

        private Color textColor(AbstractButton button) {
            if (primary) {
                return Color.WHITE;
            }
            if (button.isEnabled()) {
                return ACCENT_DARK;
            }
            return MUTED_TEXT;
        }
    }
}
