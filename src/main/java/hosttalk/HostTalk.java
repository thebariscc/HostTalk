package hosttalk;

import javax.swing.*;
import java.io.*;

// Starts HostTalk as a server or as a chat client
public class HostTalk {

    public static void main(String[] args) {
        // Swing should only be used from the event dispatch thread
        SwingUtilities.invokeLater(HostTalk::showLauncher);
    }

    private static void showLauncher() {
        String[] options = {"Start Server", "Join Chat"};
        int choice = JOptionPane.showOptionDialog(
                null,
                "What would you like to do?",
                "HostTalk: Your server. Your messages.",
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
        }
    }

    private static void joinChat() {
        // the servers on the network, or this computer if there is none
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

        // asks again until the login works or the dialog is closed
        while (true) {
            int choice = JOptionPane.showOptionDialog(null, fields, "Join Chat",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == JOptionPane.CLOSED_OPTION) {
                return;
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
