package hosttalk;

import javax.swing.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.geom.*;

// Button with round corners, the main button of a window is blue
public class RoundButton extends JButton {

    private final boolean main;

    // Creates the button
    public RoundButton(String text, boolean main) {
        super(text);
        this.main = main;
        setUI(new BasicButtonUI());
        setFont(Style.font(main ? Font.BOLD : Font.PLAIN, 14));
        setForeground(main ? Color.WHITE : Style.TEXT);
        setBackground(main ? Style.ACCENT : Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRolloverEnabled(true);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
    }

    // Draws the background, a bit darker under the mouse
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D smooth = Style.smooth(g);
        Shape shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 12, 12);
        smooth.setColor(getBackground());
        smooth.fill(shape);
        if (getModel().isRollover()) {
            smooth.setColor(new Color(0, 0, 0, getModel().isPressed() ? 40 : 15));
            smooth.fill(shape);
        }
        if (isFocusOwner()) {
            smooth.setColor(main ? Style.TEXT : Style.ACCENT);
            smooth.draw(shape);
        } else if (!main) {
            smooth.setColor(Style.LINE);
            smooth.draw(shape);
        }
        smooth.dispose();
        super.paintComponent(g);
    }
}
