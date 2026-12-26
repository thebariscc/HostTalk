package hosttalk;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;

// Server window: shows the address, all users and the logs
public class ServerFrame extends JFrame {

    private final JList<User> userList = new JList<>();
    private final JTextArea logArea = new JTextArea();

    // Builds the window
    public ServerFrame() {
        userList.setCellRenderer(new UserCell());
        userList.setFixedCellWidth(280);
        userList.setFixedCellHeight(58);
        userList.setBackground(Style.SIDEBAR);
        userList.setEnabled(false);
        JScrollPane userPane = new JScrollPane(userList);
        userPane.setBorder(null);
        userPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JLabel usersLabel = Style.label("Users", Font.BOLD, 18, Style.TEXT);
        usersLabel.setBorder(BorderFactory.createEmptyBorder(18, 16, 12, 16));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Style.SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Style.LINE));
        sidebar.add(usersLabel, BorderLayout.NORTH);
        sidebar.add(userPane, BorderLayout.CENTER);

        RoundPanel addressPanel = new RoundPanel(Style.SELECTED, 26);
        addressPanel.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        addressPanel.add(Style.label("IP: " + ChatServer.getLocalIp() + "   Port: " + ChatServer.PORT,
                Font.PLAIN, 12, Style.ACCENT));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Style.LINE),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        header.add(Style.label("Logs", Font.BOLD, 18, Style.TEXT), BorderLayout.WEST);
        header.add(addressPanel, BorderLayout.EAST);

        logArea.setEditable(false);
        logArea.setFont(Style.font(Font.PLAIN, 13));
        logArea.setForeground(Style.TEXT);
        logArea.setMargin(new Insets(12, 20, 12, 20));
        JScrollPane logPane = new JScrollPane(logArea);
        logPane.setBorder(null);

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.add(header, BorderLayout.NORTH);
        logPanel.add(logPane, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(logPanel, BorderLayout.CENTER);

        setTitle("HostTalk Server");
        setSize(900, 580);
        setMinimumSize(new Dimension(760, 420));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            // Asks before the server is closed
            @Override
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(ServerFrame.this, "Are you sure?", "HostTalk",
                        JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        setVisible(true);
    }

    // Adds a line with the time to the logs, server threads can call it too
    public void log(String message) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        SwingUtilities.invokeLater(() -> logArea.append(time + "   " + message + "\n"));
    }

    // Shows the new user list
    public void showUsers(java.util.List<User> users) {
        SwingUtilities.invokeLater(() -> userList.setListData(users.toArray(new User[0])));
    }
}
