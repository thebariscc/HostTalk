package hosttalk;

import javax.swing.*;
import java.awt.*;

// Panel with round corners
public class RoundPanel extends JPanel {

    private final int corner;

    // Takes the color and the size of the corners
    public RoundPanel(Color color, int corner) {
        super(new BorderLayout(8, 0));
        this.corner = corner;
        setBackground(color);
        setOpaque(false);
    }

    // Draws the background
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D smooth = Style.smooth(g);
        smooth.setColor(getBackground());
        smooth.fillRoundRect(0, 0, getWidth(), getHeight(), corner, corner);
        smooth.dispose();
    }
}
