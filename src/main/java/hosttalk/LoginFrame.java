package hosttalk;

import javax.swing.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.io.*;
import java.util.*;

// Login form, opens the chat window when the login works
public class LoginFrame extends JFrame {

    private final JLabel serverLabel = Style.label("Server (searching...)", Font.PLAIN, 12, Style.MUTED);
    private final JComboBox<String> serverField = new JComboBox<>();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final RoundButton loginButton = new RoundButton("Login", true);
    private final RoundButton registerButton = new RoundButton("Register", false);

    // Builds the window
    public LoginFrame() {
        serverField.setUI(new BasicComboBoxUI() {
            // Replaces the default arrow with a simple one
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("▾");
                button.setUI(new BasicButtonUI());
                button.setForeground(Style.MUTED);
                button.setBackground(Color.WHITE);
                button.setBorder(null);
                return button;
            }
        });
        serverField.setEditable(true);
        JTextField serverInput = (JTextField) serverField.getEditor().getEditorComponent();
        serverInput.setBorder(null);

        Style.roundField(serverField, serverInput);
        Style.roundField(usernameField, usernameField);
        Style.roundField(passwordField, passwordField);

        loginButton.addActionListener(e -> login("LOGIN"));
        registerButton.addActionListener(e -> login("REGISTER"));
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(registerButton);
        buttonPanel.add(loginButton);

        JButton changeButton = new JButton("Change password");
        changeButton.setUI(new BasicButtonUI());
        changeButton.setFont(Style.font(Font.PLAIN, 13));
        changeButton.setForeground(Style.ACCENT);
        changeButton.setBorder(null);
        changeButton.setContentAreaFilled(false);
        changeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        changeButton.addActionListener(e -> new ChangePasswordFrame(getServer()));

        FormPanel form = new FormPanel();
        form.addRow(Style.label("Join Chat", Font.BOLD, 20, Style.TEXT), 0);
        form.addField(serverLabel, serverField);
        form.addField(Style.label("Username", Font.PLAIN, 12, Style.MUTED), usernameField);
        form.addField(Style.label("Password", Font.PLAIN, 12, Style.MUTED), passwordField);
        form.addRow(buttonPanel, 22);
        form.addRow(changeButton, 16);
        add(form);

        setTitle("HostTalk");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        getRootPane().setDefaultButton(loginButton);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        usernameField.requestFocusInWindow();
        new Thread(this::findServers).start();
    }

    // Fills the server list in the background, keeps the address if the user has already typed one
    private void findServers() {
        Set<String> servers = Discovery.findServers();
        if (servers.isEmpty()) {
            servers.add("127.0.0.1");
        }
        SwingUtilities.invokeLater(() -> {
            String typed = getServer();
            servers.forEach(serverField::addItem);
            if (!typed.isEmpty()) {
                serverField.getEditor().setItem(typed);
            }
            serverLabel.setText("Server");
        });
    }

    // Returns the selected or typed address
    private String getServer() {
        return serverField.getEditor().getItem().toString().trim();
    }

    // Connects in the background, so the window does not freeze if the server is not there
    private void login(String command) {
        String server = getServer();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        loginButton.setEnabled(false);
        registerButton.setEnabled(false);

        new Thread(() -> {
            try {
                ChatClient client = new ChatClient(server);
                String[] answer = client.request(command, username, password);
                if (answer[0].equals("OK")) {
                    SwingUtilities.invokeLater(() -> openChat(client, username, answer[1]));
                } else {
                    client.close();
                    showError(answer[1]);
                }
            } catch (IOException e) {
                showError("Could not connect to the server");
            }
        }).start();
    }

    // Replaces the login form with the chat window
    private void openChat(ChatClient client, String username, String key) {
        dispose();
        client.setFrame(new ClientFrame(client, username, new Encryption(key)));
        client.start();
    }

    // Shows what went wrong and lets the user try again
    private void showError(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message, "HostTalk", JOptionPane.PLAIN_MESSAGE);
            loginButton.setEnabled(true);
            registerButton.setEnabled(true);
        });
    }
}
