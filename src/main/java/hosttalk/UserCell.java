package hosttalk;

import javax.swing.*;
import java.awt.*;

// Draws one row of the user list
public class UserCell extends JPanel implements ListCellRenderer<User> {

    private final Avatar avatar = new Avatar(38);
    private final JLabel nameLabel = Style.label("", Font.BOLD, 14, Style.TEXT);
    private final JLabel statusLabel = Style.label("", Font.PLAIN, 12, Style.MUTED);
    private final JLabel unreadLabel = Style.label("", Font.BOLD, 11, Color.WHITE);
    private final RoundPanel badge = new RoundPanel(Style.ACCENT, 20);

    // Puts the avatar on the left and the unread count on the right
    public UserCell() {
        super(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(nameLabel);
        textPanel.add(statusLabel);

        badge.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
        badge.add(unreadLabel);
        JPanel badgePanel = new JPanel(new GridBagLayout());
        badgePanel.setOpaque(false);
        badgePanel.add(badge);

        add(avatar, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);
        add(badgePanel, BorderLayout.EAST);
    }

    // Fills the row with the data of this user
    @Override
    public Component getListCellRendererComponent(JList<? extends User> list, User user, int index,
                                                  boolean selected, boolean focused) {
        setBackground(selected ? Style.SELECTED : Style.SIDEBAR);
        avatar.setUser(user.name(), user.isOnline());
        nameLabel.setText(user.name());
        statusLabel.setText(user.status());
        unreadLabel.setText(String.valueOf(user.unread()));
        badge.setVisible(user.unread() > 0);
        return this;
    }
}
