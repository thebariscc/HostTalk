package hosttalk;

import javax.swing.*;
import java.awt.*;
import java.io.*;

// Window for changing a password, it does not log in
public class ChangePasswordFrame extends JFrame {

    // Builds the window
    public ChangePasswordFrame(String server) {
        JTextField usernameField = new JTextField();
        JPasswordField oldField = new JPasswordField();
        JPasswordField newField = new JPasswordField();
        Style.roundField(usernameField, usernameField);
        Style.roundField(oldField, oldField);
        Style.roundField(newField, newField);

        RoundButton changeButton = new RoundButton("Change", true);
        changeButton.addActionListener(e -> {
            String passwords = Protocol.build(new String(oldField.getPassword()), new String(newField.getPassword()));
            try {
                ChatClient client = new ChatClient(server);
                String[] answer = client.request("PASSWORD", usernameField.getText().trim(), passwords);
                client.close();
                JOptionPane.showMessageDialog(this, answer[1], "HostTalk", JOptionPane.PLAIN_MESSAGE);
                if (answer[0].equals("OK")) {
                    dispose();
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not connect to the server", "HostTalk", JOptionPane.PLAIN_MESSAGE);
            }
        });

        FormPanel form = new FormPanel();
        form.addRow(Style.label("Change password", Font.BOLD, 20, Style.TEXT), 0);
        form.addField(Style.label("Username", Font.PLAIN, 12, Style.MUTED), usernameField);
        form.addField(Style.label("Old password", Font.PLAIN, 12, Style.MUTED), oldField);
        form.addField(Style.label("New password", Font.PLAIN, 12, Style.MUTED), newField);
        form.addRow(changeButton, 22);
        add(form);

        setTitle("HostTalk");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        getRootPane().setDefaultButton(changeButton);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
