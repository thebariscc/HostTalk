package hosttalk;

import javax.swing.*;
import java.awt.*;

// Colored circle with the first letter of a user and a green dot if the user is online
public class Avatar extends JComponent {

    private static final Color[] COLORS = {
            new Color(0x5B7BD5), new Color(0xC9705B), new Color(0x4F9D86), new Color(0x9A6FB8), new Color(0xB98A3C)};

    private final int size;
    private String name = "";
    private boolean online;

    // Takes the width of the circle
    public Avatar(int size) {
        this.size = size;
        setPreferredSize(new Dimension(size + 2, size + 2));
    }

    // Changes the user
    public void setUser(String name, boolean online) {
        this.name = name;
        this.online = online;
        repaint();
    }

    // Draws the circle, every name always gets the same color
    @Override
    protected void paintComponent(Graphics g) {
        if (name.isEmpty()) {
            return;
        }
        Graphics2D smooth = Style.smooth(g);
        int top = (getHeight() - size) / 2;
        smooth.setColor(COLORS[Math.floorMod(name.hashCode(), COLORS.length)]);
        smooth.fillOval(0, top, size, size);

        String letter = name.substring(0, 1).toUpperCase();
        smooth.setColor(Color.WHITE);
        smooth.setFont(Style.font(Font.BOLD, size * 2 / 5));
        FontMetrics metrics = smooth.getFontMetrics();
        smooth.drawString(letter, (size - metrics.stringWidth(letter)) / 2,
                top + (size - metrics.getHeight()) / 2 + metrics.getAscent());

        if (online) {
            int dot = size / 3;
            smooth.setColor(getParent().getBackground());
            smooth.fillOval(size - dot, top + size - dot, dot + 2, dot + 2);
            smooth.setColor(Style.ONLINE);
            smooth.fillOval(size - dot + 2, top + size - dot + 2, dot - 2, dot - 2);
        }
        smooth.dispose();
    }
}
