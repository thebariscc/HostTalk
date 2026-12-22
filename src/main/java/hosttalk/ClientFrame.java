package hosttalk;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.HashMap;
import java.util.Map;

// Chat window: users on the left, the selected chat on the right
public class ClientFrame extends JFrame {

    private final ChatClient client;
    private final String username;
    private final Map<String, String> chats = new HashMap<>();

    private final DefaultListModel<String> users = new DefaultListModel<>();
    private final JList<String> userList = new JList<>(users);
    private final JTextArea chatArea = new JTextArea();
    private final JTextField messageField = new JTextField();

    public ClientFrame(ChatClient client, String username) {
        this.client = client;
        this.username = username;

        setTitle("HostTalk - " + username);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        userList.setFixedCellWidth(150);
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
        if (parts[0].equals("USERS")) {
            updateUsers(parts[1].split(","));
        } else if (parts[0].equals("MSG")) {
            addMessage(parts[1], parts[1] + ": " + parts[2]);
        } else if (parts[0].equals("SENT")) {
            addMessage(parts[1], "Me: " + parts[2]);
        }
    }

    private void updateUsers(String[] names) {
        String selected = userList.getSelectedValue();
        users.clear();
        for (String name : names) {
            if (!name.equals(username)) {
                users.addElement(name);
            }
        }
        userList.setSelectedValue(selected, true);
        if (userList.isSelectionEmpty()) {
            userList.setSelectedIndex(0);
        }
    }

    private void sendMessage() {
        String receiver = userList.getSelectedValue();
        String text = messageField.getText().trim();
        if (receiver == null || text.isEmpty()) {
            return;
        }
        client.send("MSG", receiver, text);
        addMessage(receiver, "Me: " + text);
        messageField.setText("");
    }

    private void addMessage(String user, String line) {
        chats.put(user, chats.getOrDefault(user, "") + line + "\n");
        showChat();
    }

    private void showChat() {
        chatArea.setText(chats.getOrDefault(userList.getSelectedValue(), ""));
    }
}
