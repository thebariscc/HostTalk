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
        String ip = JOptionPane.showInputDialog("Server IP:", "127.0.0.1");
        if (ip == null) {
            return;
        }
        String username = JOptionPane.showInputDialog("Username:");
        if (username == null) {
            return;
        }

        try {
            ChatClient client = new ChatClient(ip);
            String[] answer = client.login(username);
            if (answer[0].equals("OK")) {
                client.setFrame(new ClientFrame(client, username));
                client.start();
            } else {
                JOptionPane.showMessageDialog(null, answer[1]);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not connect to " + ip);
        }
    }
}