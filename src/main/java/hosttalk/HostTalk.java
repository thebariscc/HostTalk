package hosttalk;

import javax.swing.*;
import java.io.*;

// Starts HostTalk as a server or as a chat client
public class HostTalk {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HostTalk::showLauncher);
    }

    // Asks whether to start a server or join a chat
    private static void showLauncher() {
        String[] options = {"Start Server", "Join Chat"};
        int choice = JOptionPane.showOptionDialog(
                null,
                "Your server. Your messages.",
                "HostTalk",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            ServerFrame frame = new ServerFrame();
            new ChatServer(frame).start();
        } else if (choice == 1) {
            joinChat();
        } else {
            System.exit(0);
        }
    }

    // Shows the login form until the login works or the form is closed
    public static void joinChat() {
        JComboBox<String> ipField = new JComboBox<>();
        for (String server : Discovery.findServers()) {
            ipField.addItem(server);
        }
        if (ipField.getItemCount() == 0) {
            ipField.addItem("127.0.0.1");
        }
        ipField.setEditable(true);

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        Object[] fields = {"Server IP:", ipField, "Username:", usernameField, "Password:", passwordField};
        String[] options = {"Login", "Register"};

        while (true) {
            int choice = JOptionPane.showOptionDialog(null, fields, "Join Chat",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == JOptionPane.CLOSED_OPTION) {
                System.exit(0);
            }

            String command = choice == 0 ? "LOGIN" : "REGISTER";
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            try {
                String ip = ipField.getEditor().getItem().toString().trim();
                ChatClient client = new ChatClient(ip);
                String[] answer = client.login(command, username, password);
                if (answer[0].equals("OK")) {
                    client.setFrame(new ClientFrame(client, username, new Encryption(answer[1])));
                    client.start();
                    return;
                }
                client.close();
                JOptionPane.showMessageDialog(null, answer[1]);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not connect to the server");
            }
        }
    }
}
