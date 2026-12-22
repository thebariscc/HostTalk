package hosttalk;

import javax.swing.*;
import java.awt.*;
import java.util.*;

// Server window: shows the address, all users and the logs
public class ServerFrame extends JFrame {

    private final JList<User> userList = new JList<>();
    private final JTextArea logArea = new JTextArea();

    // Builds the window
    public ServerFrame() {
        setTitle("HostTalk Server");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        userList.setFont(font);
        logArea.setFont(font);

        userList.setFixedCellWidth(320);
        userList.setFixedCellHeight(28);
        userList.setBackground(new Color(240, 240, 240));
        userList.setFocusable(false);
        userList.setSelectionBackground(userList.getBackground());
        userList.setSelectionForeground(userList.getForeground());
        JScrollPane userPane = new JScrollPane(userList);
        userPane.setBorder(null);
        userPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        userPane.setColumnHeaderView(createTitle("Users"));
        userPane.getColumnHeader().setBackground(userList.getBackground());

        logArea.setEditable(false);
        logArea.setMargin(new Insets(0, 10, 10, 10));
        JScrollPane logPane = new JScrollPane(logArea);
        logPane.setBorder(null);

        JLabel addressLabel = new JLabel("IP: " + ChatServer.getLocalIp() + "   Port: " + ChatServer.PORT);
        addressLabel.setFont(font);
        addressLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.add(createTitle("Logs"), BorderLayout.WEST);
        topPanel.add(addressLabel, BorderLayout.EAST);

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.add(topPanel, BorderLayout.NORTH);
        logPanel.add(logPane, BorderLayout.CENTER);

        add(userPane, BorderLayout.WEST);
        add(logPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // Creates the bold titles, Users and Logs
    private JLabel createTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return title;
    }

    // Adds a line to the logs, server threads can call it too
    public void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }

    // Shows the new user list
    public void showUsers(java.util.List<User> users) {
        SwingUtilities.invokeLater(() -> userList.setListData(users.toArray(new User[0])));
    }
}
