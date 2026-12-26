package hosttalk;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

// One message of the chat, own messages are blue and on the right
public class Bubble extends JPanel {

    private static final int MAX_WIDTH = 360;

    // Builds the bubble, long messages get more than one line
    public Bubble(Message message, boolean own) {
        super(new FlowLayout(own ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 18, 3, 18));

        JTextArea textArea = new JTextArea();
        ((DefaultCaret) textArea.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        textArea.setText(message.text());
        textArea.setFont(Style.font(Font.PLAIN, 14));
        textArea.setForeground(own ? Color.WHITE : Style.TEXT);
        textArea.setOpaque(false);
        textArea.setBorder(null);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        int width = textArea.getFontMetrics(textArea.getFont()).stringWidth(message.text()) + 4;
        textArea.setSize(Math.min(width, MAX_WIDTH), Short.MAX_VALUE);
        textArea.setPreferredSize(new Dimension(textArea.getWidth(), textArea.getPreferredSize().height));

        RoundPanel bubble = new RoundPanel(own ? Style.ACCENT : Style.BUBBLE, 18);
        bubble.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bubble.add(textArea, BorderLayout.CENTER);
        if (own) {
            JLabel ticks = Style.label("✓".repeat(message.status()), Font.PLAIN, 11, Style.SELECTED);
            ticks.setVerticalAlignment(SwingConstants.BOTTOM);
            bubble.add(ticks, BorderLayout.EAST);
        }
        add(bubble);
    }
}
