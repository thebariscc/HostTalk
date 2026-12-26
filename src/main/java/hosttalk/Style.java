package hosttalk;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Colors, fonts and helpers that all windows share
public class Style {

    public static final Color ACCENT = new Color(0x2F6FED);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color LINE = new Color(0xD8DCE2);
    public static final Color SIDEBAR = new Color(0xF7F8FA);
    public static final Color SELECTED = new Color(0xE4ECFC);
    public static final Color BUBBLE = new Color(0xEFF1F4);
    public static final Color ONLINE = new Color(0x22A55B);

    // Returns the font of the app
    public static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    // Creates a text in the given size and color
    public static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    // Gives an input field round corners, the line turns blue while the user writes
    public static void roundField(JComponent field, Component input) {
        input.setFont(font(Font.PLAIN, 14));
        field.setBackground(Color.WHITE);
        field.setBorder(new RoundBorder(input));
        input.addFocusListener(new FocusListener() {
            // Draws the blue line
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            // Draws the gray line again
            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
    }

    // Returns a copy of the graphics that draws without rough edges
    public static Graphics2D smooth(Graphics g) {
        Graphics2D smooth = (Graphics2D) g.create();
        smooth.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        smooth.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        smooth.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return smooth;
    }
}
