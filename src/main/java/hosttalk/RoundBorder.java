package hosttalk;

import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;

// Thin line with round corners around an input field
public class RoundBorder extends AbstractBorder {

    private final Component input;

    // Takes the part of the field that gets the focus
    public RoundBorder(Component input) {
        this.input = input;
    }

    // Draws the line
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D smooth = Style.smooth(g);
        smooth.setColor(input.isFocusOwner() ? Style.ACCENT : Style.LINE);
        smooth.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, width - 1, height - 1, 12, 12));
        smooth.dispose();
    }

    // Leaves some space between the line and the text
    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(8, 11, 8, 11);
        return insets;
    }
}
