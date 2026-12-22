package hosttalk;

import javax.swing.*;
import java.awt.*;
import java.util.List;

// Server window: shows the address, all users and a log
public class ServerFrame extends JFrame {

    private final JList<User> userList = new JList<>();
    private final JTextArea logArea = new JTextArea();

    public ServerFrame() {
        setTitle("HostTalk Server");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        userList.setFont(font);
        logArea.setFont(font);

        userList.setFixedCellWidth(280);
        userList.setFixedCellHeight(28);
        userList.setBackground(new Color(240, 240, 240));
        // this list is only for looking, so a selected row looks like the others
        userList.setFocusable(false);
        userList.setSelectionBackground(userList.getBackground());
        userList.setSelectionForeground(userList.getForeground());
        JScrollPane userPane = new JScrollPane(userList);
        userPane.setBorder(null);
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

    private JLabel createTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return title;
    }

    // Called from server threads, so the text is added on the Swing thread
    public void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }

    public void showUsers(List<User> users) {
        SwingUtilities.invokeLater(() -> userList.setListData(users.toArray(new User[0])));
    }
}
