package hosttalk;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.Set;

// Server window: shows the address, connected users and a log
public class ServerFrame extends JFrame {

    private final JList<String> userList = new JList<>();
    private final JTextArea logArea = new JTextArea();

    public ServerFrame() {
        setTitle("HostTalk Server");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        userList.setFixedCellWidth(150);
        JScrollPane userPane = new JScrollPane(userList);
        userPane.setColumnHeaderView(new JLabel("Connected users"));

        logArea.setEditable(false);
        add(new JLabel("IP: " + ChatServer.getLocalIp() + "   Port: " + ChatServer.PORT), BorderLayout.NORTH);
        add(userPane, BorderLayout.WEST);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        setVisible(true);
    }

    // Called from server threads, so the text is added on the Swing thread
    public void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }

    public void showUsers(Set<String> names) {
        String[] list = names.toArray(new String[0]);
        SwingUtilities.invokeLater(() -> userList.setListData(list));
    }
}
