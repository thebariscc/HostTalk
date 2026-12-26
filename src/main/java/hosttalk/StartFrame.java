package hosttalk;

import javax.swing.*;
import java.awt.*;

// First window, asks whether to join a chat or start a server
public class StartFrame extends JFrame {

    // Builds the window
    public StartFrame() {
        JLabel nameLabel = Style.label("HostTalk", Font.BOLD, 28, Style.TEXT);
        JLabel sloganLabel = Style.label("Your server. Your messages.", Font.PLAIN, 14, Style.MUTED);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        sloganLabel.setHorizontalAlignment(SwingConstants.CENTER);

        RoundButton joinButton = new RoundButton("Join Chat", true);
        joinButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        RoundButton serverButton = new RoundButton("Start Server", false);
        serverButton.addActionListener(e -> {
            dispose();
            new ChatServer(new ServerFrame()).start();
        });

        FormPanel form = new FormPanel();
        form.addRow(nameLabel, 6);
        form.addRow(sloganLabel, 6);
        form.addRow(joinButton, 26);
        form.addRow(serverButton, 10);
        add(form);

        setTitle("HostTalk");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
