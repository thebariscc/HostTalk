package hosttalk;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.Map;
import java.util.TreeMap;

// Chat window: all users on the left, the selected chat on the right
public class ClientFrame extends JFrame {

    private final ChatClient client;
    private final String username;
    private final Encryption encryption;
    private final Map<Integer, Message> messages = new TreeMap<>();

    private final DefaultListModel<User> users = new DefaultListModel<>();
    private final JList<User> userList = new JList<>(users);
    private final JTextArea chatArea = new JTextArea();
    private final JTextField messageField = new JTextField();
    private final JLabel typingLabel = new JLabel(" ");
    private final Timer typingTimer = new Timer(2000, e -> typingLabel.setText(" "));

    public ClientFrame(ChatClient client, String username, Encryption encryption) {
        this.client = client;
        this.username = username;
        this.encryption = encryption;

        setTitle("HostTalk - " + username);
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        userList.setFixedCellWidth(250);
        userList.addListSelectionListener(e -> {
            typingLabel.setText(" ");
            showChat();
        });
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearChat());
        JPanel topPanel = new JPanel();
        topPanel.add(clearButton);

        JButton sendButton = new JButton("Send");
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());
        messageField.addCaretListener(e -> sendTyping());
        typingTimer.setRepeats(false);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(typingLabel, BorderLayout.NORTH);
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(userList), BorderLayout.WEST);
        add(new JScrollPane(chatArea), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    public void receive(String[] parts) {
        if (parts[0].equals("USER")) {
            updateUser(new User(parts[1], parts[2], countUnread(parts[1])));
        } else if (parts[0].equals("MSG")) {
            int id = Integer.parseInt(parts[1]);
            int status = Integer.parseInt(parts[4]);
            String text = encryption.decrypt(parts[5]);
            messages.put(id, new Message(id, parts[2], parts[3], status, text));
            typingLabel.setText(" ");
            showChat();
        } else if (parts[0].equals("STATUS")) {
            int id = Integer.parseInt(parts[1]);
            int status = Integer.parseInt(parts[2]);
            messages.put(id, messages.get(id).withStatus(status));
            showChat();
        } else if (parts[0].equals("TYPING")) {
            showTyping(parts[1]);
        } else if (parts[0].equals("CLEAR")) {
            messages.values().removeIf(m -> m.sender().equals(parts[1]) || m.receiver().equals(parts[1]));
            showChat();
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

    private int countUnread(String sender) {
        int count = 0;
        for (Message message : messages.values()) {
            if (message.sender().equals(sender) && message.status() != Message.READ) {
                count++;
            }
        }
        return count;
    }

    private void updateUnreadCounts() {
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            users.set(i, new User(user.name(), user.status(), countUnread(user.name())));
        }
    }

    // The text disappears after 2 seconds without a new TYPING message
    private void showTyping(String name) {
        User selected = userList.getSelectedValue();
        if (selected != null && selected.name().equals(name)) {
            typingLabel.setText(name + " is typing...");
            typingTimer.restart();
        }
    }

    private void sendTyping() {
        User receiver = userList.getSelectedValue();
        if (receiver != null && !messageField.getText().isEmpty()) {
            client.send("TYPING", receiver.name());
        }
    }

    private void sendMessage() {
        User receiver = userList.getSelectedValue();
        String text = messageField.getText().trim();
        if (receiver == null || text.isEmpty()) {
            return;
        }
        client.send("MSG", receiver.name(), encryption.encrypt(text));
        messageField.setText("");
    }

    // Deletes the messages with the selected user, for both users
    private void clearChat() {
        User selected = userList.getSelectedValue();
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete all messages with " + selected.name() + " for both of you?",
                "Clear", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            client.send("CLEAR", selected.name());
        }
    }

    // Shows the messages with the selected user, own messages start with their ticks
    private void showChat() {
        User selected = userList.getSelectedValue();
        if (selected == null) {
            return;
        }
        markAsRead(selected.name());
        updateUnreadCounts();

        StringBuilder chat = new StringBuilder();
        for (Message message : messages.values()) {
            if (message.receiver().equals(selected.name())) {
                String ticks = "✓".repeat(message.status());
                chat.append("[" + ticks + "] Me: " + message.text() + "\n");
            } else if (message.sender().equals(selected.name())) {
                chat.append(message.sender() + ": " + message.text() + "\n");
            }
        }
        chatArea.setText(chat.toString());
    }

    // Tells the server that the messages of this sender were seen
    private void markAsRead(String sender) {
        if (countUnread(sender) == 0) {
            return;
        }
        for (Message message : messages.values()) {
            if (message.sender().equals(sender)) {
                messages.put(message.id(), message.withStatus(Message.READ));
            }
        }
        client.send("READ", sender);
    }
}
