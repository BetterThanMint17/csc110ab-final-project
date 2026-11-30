import java.awt.Color;
import java.awt.LinearGradientPaint;
import java.awt.Paint;

// The colors players can pick for their pieces, including "Rainbow".
// Turns a color name like "Mint" into something Swing can paint with.
public class PieceColors {
    public static final String RAINBOW = "Rainbow";
    public static final String[] NAMES =
        {"Red", "Blue", "Cyan", "Mint", "Yellow", "Green", "Black", "Silver", "Grey", RAINBOW};

    // BEYOND CSC110: Color objects, made from hex color codes. VALUES[i] goes with NAMES[i].
    private static final Color[] VALUES = {
        new Color(0xdc2626), new Color(0x2563eb), new Color(0x06b6d4),
        new Color(0x3eb489), new Color(0xeab308), new Color(0x16a34a),
        new Color(0x111111), new Color(0xa8a9ad), new Color(0x6b7280)
    };
    private static final Color[] RAINBOW_COLORS = {
        new Color(0xef4444), new Color(0xf97316), new Color(0xeab308),
        new Color(0x22c55e), new Color(0x3b82f6), new Color(0xa855f7)
    };
    private static final float[] RAINBOW_STOPS = {0f, 0.2f, 0.4f, 0.6f, 0.8f, 1f};

    // What to paint a piece with. Rainbow fades left to right from startX to endX;
    // every other name is one solid color.
    // BEYOND CSC110: Paint is anything Swing can fill shapes with (a Color or a gradient).
    public static Paint paintFor(String name, int startX, int endX) {
        if (name.equals(RAINBOW)) {
            return new LinearGradientPaint(startX, 0, endX, 0, RAINBOW_STOPS, RAINBOW_COLORS);
        }
        for (int i = 0; i < VALUES.length; i++) {
            if (NAMES[i].equals(name)) {
                return VALUES[i];
            }
        }
        return Color.BLACK;
    }
}
