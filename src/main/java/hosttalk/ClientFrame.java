package hosttalk;

import javax.swing.*;
import java.awt.*;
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
    private final JLabel nameLabel = new JLabel(" ");
    private final JLabel typingLabel = new JLabel(" ");
    private final Timer typingTimer = new Timer(2000, e -> typingLabel.setText(" "));

    // Builds the window
    public ClientFrame(ChatClient client, String username, Encryption encryption) {
        this.client = client;
        this.username = username;
        this.encryption = encryption;

        setTitle("HostTalk - " + username);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        userList.setFont(font);
        chatArea.setFont(font);
        messageField.setFont(font);
        nameLabel.setFont(font.deriveFont(Font.BOLD));

        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setFixedCellWidth(320);
        userList.setFixedCellHeight(28);
        userList.setBackground(new Color(240, 240, 240));
        userList.addListSelectionListener(e -> {
            typingLabel.setText(" ");
            showChat();
        });
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setMargin(new Insets(8, 10, 8, 10));

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearChat());
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(nameLabel, BorderLayout.WEST);
        topPanel.add(typingLabel, BorderLayout.CENTER);
        topPanel.add(clearButton, BorderLayout.EAST);

        JButton sendButton = new JButton("Send");
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());
        messageField.addCaretListener(e -> sendTyping());
        typingTimer.setRepeats(false);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 0));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        JLabel chatsLabel = new JLabel("Chats");
        chatsLabel.setFont(nameLabel.getFont());
        chatsLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        chatsLabel.setPreferredSize(new Dimension(0, topPanel.getPreferredSize().height));

        JScrollPane userPane = new JScrollPane(userList);
        userPane.setBorder(null);
        userPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        userPane.setColumnHeaderView(chatsLabel);
        userPane.getColumnHeader().setBackground(userList.getBackground());
        JScrollPane chatPane = new JScrollPane(chatArea);
        chatPane.setBorder(null);

        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.add(topPanel, BorderLayout.NORTH);
        chatPanel.add(chatPane, BorderLayout.CENTER);
        chatPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(userPane, BorderLayout.WEST);
        add(chatPanel, BorderLayout.CENTER);

        getRootPane().setDefaultButton(sendButton);
        setVisible(true);
    }

    // Handles a line that came from the server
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

    // Counts the messages of this sender that are not read yet
    private int countUnread(String sender) {
        int count = 0;
        for (Message message : messages.values()) {
            if (message.sender().equals(sender) && message.status() != Message.READ) {
                count++;
            }
        }
        return count;
    }

    // Refreshes the unread counts in the list
    private void updateUnreadCounts() {
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            users.set(i, new User(user.name(), user.status(), countUnread(user.name())));
        }
    }

    // Shows typing... until 2 seconds pass without a new key press
    private void showTyping(String name) {
        User selected = userList.getSelectedValue();
        if (selected != null && selected.name().equals(name)) {
            typingLabel.setText("typing...");
            typingTimer.restart();
        }
    }

    // Tells the selected user that a message is being written
    private void sendTyping() {
        User receiver = userList.getSelectedValue();
        if (receiver != null && !messageField.getText().isEmpty()) {
            client.send("TYPING", receiver.name());
        }
    }

    // Encrypts the text and sends it to the selected user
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
        nameLabel.setText(selected.name());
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
        if (!chat.toString().equals(chatArea.getText())) {
            chatArea.setText(chat.toString());
        }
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
