package hosttalk;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

// Chat window: all users on the left, the selected chat on the right
public class ClientFrame extends JFrame {

    private final ChatClient client;
    private final String username;
    private final Encryption encryption;
    private final Map<Integer, Message> messages = new TreeMap<>();
    private final Map<Message, Bubble> bubbles = new HashMap<>();

    private final DefaultListModel<User> users = new DefaultListModel<>();
    private final JList<User> userList = new JList<>(users);
    private final Avatar avatar = new Avatar(36);
    private final JLabel nameLabel = Style.label("No other users yet", Font.BOLD, 15, Style.TEXT);
    private final JLabel statusLabel = Style.label(" ", Font.PLAIN, 12, Style.MUTED);
    private final JPanel messagePanel = new JPanel();
    private final JScrollPane messagePane;
    private final JTextField messageField = new JTextField() {
        // Shows who gets the message while the field is empty
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !userList.isSelectionEmpty()) {
                Graphics2D smooth = Style.smooth(g);
                smooth.setColor(Style.MUTED);
                smooth.drawString("Message " + userList.getSelectedValue().name(), getInsets().left,
                        getBaseline(getWidth(), getHeight()));
                smooth.dispose();
            }
        }
    };
    private java.util.List<Message> shownMessages = java.util.List.of();

    private final javax.swing.Timer typingTimer = new javax.swing.Timer(2000, e -> showStatus());
    private final javax.swing.Timer refreshTimer = new javax.swing.Timer(50, e -> showChat());

    // Builds the window
    public ClientFrame(ChatClient client, String username, Encryption encryption) {
        this.client = client;
        this.username = username;
        this.encryption = encryption;
        typingTimer.setRepeats(false);
        refreshTimer.setRepeats(false);

        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBackground(Color.WHITE);
        messagePanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        JPanel topAligned = new JPanel(new BorderLayout());
        topAligned.setBackground(Color.WHITE);
        topAligned.add(messagePanel, BorderLayout.NORTH);
        messagePane = new JScrollPane(topAligned);
        messagePane.setBorder(null);
        messagePane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.add(createHeader(), BorderLayout.NORTH);
        chatPanel.add(messagePane, BorderLayout.CENTER);
        chatPanel.add(createMessageBar(), BorderLayout.SOUTH);

        add(createSidebar(), BorderLayout.WEST);
        add(chatPanel, BorderLayout.CENTER);

        setFocusTraversalPolicy(new LayoutFocusTraversalPolicy() {
            // The Tab key skips the messages
            @Override
            protected boolean accept(Component component) {
                return !(component instanceof JTextArea) && super.accept(component);
            }
        });
        setTitle("HostTalk - " + username);
        setSize(900, 580);
        setMinimumSize(new Dimension(760, 420));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            // Asks before the chat is closed
            @Override
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(ClientFrame.this, "Are you sure?", "HostTalk",
                        JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        setVisible(true);
        messageField.requestFocusInWindow();
    }

    // Creates the left side: all users and the own name below them
    private JPanel createSidebar() {
        userList.setCellRenderer(new UserCell());
        userList.setFixedCellWidth(280);
        userList.setFixedCellHeight(58);
        userList.setBackground(Style.SIDEBAR);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.addListSelectionListener(e -> {
            typingTimer.stop();
            showChat();
        });
        JScrollPane userPane = new JScrollPane(userList);
        userPane.setBorder(null);
        userPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JLabel titleLabel = Style.label("Chats", Font.BOLD, 18, Style.TEXT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(18, 16, 12, 16));

        Avatar ownAvatar = new Avatar(28);
        ownAvatar.setUser(username, false);
        JPanel ownPanel = new JPanel(new BorderLayout(10, 0));
        ownPanel.setOpaque(false);
        ownPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Style.LINE),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        ownPanel.add(ownAvatar, BorderLayout.WEST);
        ownPanel.add(Style.label(username, Font.BOLD, 14, Style.TEXT), BorderLayout.CENTER);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Style.SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Style.LINE));
        sidebar.add(titleLabel, BorderLayout.NORTH);
        sidebar.add(userPane, BorderLayout.CENTER);
        sidebar.add(ownPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    // Creates the top of the chat: the selected user and the Clear button
    private JPanel createHeader() {
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(nameLabel);
        textPanel.add(statusLabel);

        RoundButton clearButton = new RoundButton("Clear", false);
        clearButton.addActionListener(e -> clearChat());

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Style.LINE),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        header.add(avatar, BorderLayout.WEST);
        header.add(textPanel, BorderLayout.CENTER);
        header.add(clearButton, BorderLayout.EAST);
        return header;
    }

    // Creates the bottom of the chat: the message field and the Send button
    private JPanel createMessageBar() {
        Style.roundField(messageField, messageField);
        messageField.addCaretListener(e -> sendTyping());
        RoundButton sendButton = new RoundButton("Send", true);
        sendButton.addActionListener(e -> sendMessage());
        getRootPane().setDefaultButton(sendButton);

        JPanel messageBar = new JPanel(new BorderLayout(10, 0));
        messageBar.setBackground(Color.WHITE);
        messageBar.setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));
        messageBar.add(messageField, BorderLayout.CENTER);
        messageBar.add(sendButton, BorderLayout.EAST);
        return messageBar;
    }

    // Handles a line that came from the server
    public void receive(String[] parts) {
        if (parts[0].equals("USER")) {
            updateUser(new User(parts[1], parts[2], countUnread(parts[1])));
            showStatus();
        } else if (parts[0].equals("MSG")) {
            int id = Integer.parseInt(parts[1]);
            int status = Integer.parseInt(parts[4]);
            String text = encryption.decrypt(parts[5]);
            messages.put(id, new Message(id, parts[2], parts[3], status, text));
            typingTimer.stop();
            refreshTimer.start();
        } else if (parts[0].equals("STATUS")) {
            int id = Integer.parseInt(parts[1]);
            int status = Integer.parseInt(parts[2]);
            messages.put(id, messages.get(id).withStatus(status));
            refreshTimer.start();
        } else if (parts[0].equals("TYPING")) {
            showTyping(parts[1]);
        } else if (parts[0].equals("CLEAR")) {
            messages.values().removeIf(m -> m.sender().equals(parts[1]) || m.receiver().equals(parts[1]));
            refreshTimer.start();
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
            typingTimer.restart();
            showStatus();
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
                "HostTalk", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            client.send("CLEAR", selected.name());
        }
    }

    // Shows if the selected user is online or typing
    private void showStatus() {
        User selected = userList.getSelectedValue();
        if (selected == null) {
            return;
        }
        boolean typing = typingTimer.isRunning();
        avatar.setUser(selected.name(), selected.isOnline());
        nameLabel.setText(selected.name());
        statusLabel.setText(typing ? "typing..." : selected.status());
        statusLabel.setForeground(typing ? Style.ACCENT : Style.MUTED);
        messageField.repaint();
    }

    // Shows the messages with the selected user
    private void showChat() {
        User selected = userList.getSelectedValue();
        if (selected == null) {
            return;
        }
        String name = selected.name();
        showStatus();
        markAsRead(name);
        updateUnreadCounts();

        java.util.List<Message> chat = messages.values().stream()
                .filter(m -> m.sender().equals(name) || m.receiver().equals(name)).toList();
        if (chat.equals(shownMessages)) {
            return;
        }
        boolean newMessage = chat.isEmpty() || shownMessages.isEmpty()
                || chat.getLast().id() != shownMessages.getLast().id();
        shownMessages = chat;

        messagePanel.removeAll();
        for (Message message : chat) {
            messagePanel.add(bubbles.computeIfAbsent(message, m -> new Bubble(m, m.sender().equals(username))));
        }
        messagePanel.revalidate();
        messagePanel.repaint();
        if (newMessage) {
            JScrollBar scrollBar = messagePane.getVerticalScrollBar();
            SwingUtilities.invokeLater(() -> scrollBar.setValue(scrollBar.getMaximum()));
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
