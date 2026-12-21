package hosttalk;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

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
            JOptionPane.showMessageDialog(null, "Client will start here.");
        }
    }
}