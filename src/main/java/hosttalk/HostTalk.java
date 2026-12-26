package hosttalk;

import javax.swing.*;

// Starts the program
public class HostTalk {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            }
            new StartFrame();
        });
    }
}
