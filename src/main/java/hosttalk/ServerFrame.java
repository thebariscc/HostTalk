package hosttalk;

import javax.swing.*;
import java.awt.BorderLayout;

// Server window: shows the address and a log
public class ServerFrame extends JFrame {

    private final JTextArea logArea = new JTextArea();

    public ServerFrame() {
        setTitle("HostTalk Server");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        logArea.setEditable(false);
        add(new JLabel("IP: " + ChatServer.getLocalIp() + "   Port: " + ChatServer.PORT), BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        setVisible(true);
    }

    // Called from server threads, so the text is added on the Swing thread
    public void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }
}
