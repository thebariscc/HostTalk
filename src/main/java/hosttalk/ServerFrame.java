package hosttalk;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.List;

// Server window: shows the address, all users and a log
public class ServerFrame extends JFrame {

    private final JList<User> userList = new JList<>();
    private final JTextArea logArea = new JTextArea();

    public ServerFrame() {
        setTitle("HostTalk Server");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        userList.setFixedCellWidth(250);
        JScrollPane userPane = new JScrollPane(userList);
        userPane.setColumnHeaderView(new JLabel("Users"));

        logArea.setEditable(false);
        JScrollPane logPane = new JScrollPane(logArea);
        logPane.setColumnHeaderView(new JLabel("Log"));

        add(new JLabel("IP: " + ChatServer.getLocalIp() + "   Port: " + ChatServer.PORT), BorderLayout.NORTH);
        add(userPane, BorderLayout.WEST);
        add(logPane, BorderLayout.CENTER);

        setVisible(true);
    }

    // Called from server threads, so the text is added on the Swing thread
    public void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }

    public void showUsers(List<User> users) {
        SwingUtilities.invokeLater(() -> userList.setListData(users.toArray(new User[0])));
    }
}
