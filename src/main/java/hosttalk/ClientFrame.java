package hosttalk;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.HashMap;
import java.util.Map;

// Chat window: all users on the left, the selected chat on the right
public class ClientFrame extends JFrame {

    private final ChatClient client;
    private final String username;
    private final Map<String, String> chats = new HashMap<>();

    private final DefaultListModel<User> users = new DefaultListModel<>();
    private final JList<User> userList = new JList<>(users);
    private final JTextArea chatArea = new JTextArea();
    private final JTextField messageField = new JTextField();

    public ClientFrame(ChatClient client, String username) {
        this.client = client;
        this.username = username;

        setTitle("HostTalk - " + username);
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        userList.setFixedCellWidth(250);
        userList.addListSelectionListener(e -> showChat());
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);

        JButton sendButton = new JButton("Send");
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(new JScrollPane(userList), BorderLayout.WEST);
        add(new JScrollPane(chatArea), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    public void receive(String[] parts) {
        if (parts[0].equals("USER")) {
            updateUser(new User(parts[1], parts[2]));
        } else if (parts[0].equals("MSG")) {
            addMessage(parts[1], parts[1] + ": " + parts[2]);
        } else if (parts[0].equals("SENT")) {
            addMessage(parts[1], "Me: " + parts[2]);
        }
    }

    // Replaces the old row of this user or adds a new one
    private void updateUser(User user) {
        if (user.name().equals(username)) {
            return;
        }
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).name().equals(user.name())) {
                users.set(i, user);
                return;
            }
        }
        users.addElement(user);
        if (userList.isSelectionEmpty()) {
            userList.setSelectedIndex(0);
        }
    }

    private void sendMessage() {
        User receiver = userList.getSelectedValue();
        String text = messageField.getText().trim();
        if (receiver == null || text.isEmpty()) {
            return;
        }
        client.send("MSG", receiver.name(), text);
        addMessage(receiver.name(), "Me: " + text);
        messageField.setText("");
    }

    private void addMessage(String user, String line) {
        chats.put(user, chats.getOrDefault(user, "") + line + "\n");
        showChat();
    }

    private void showChat() {
        User selected = userList.getSelectedValue();
        if (selected != null) {
            chatArea.setText(chats.getOrDefault(selected.name(), ""));
        }
    }
}
