package hosttalk;

import javax.swing.*;
import java.awt.*;

// White panel that puts its parts under each other, used by the small windows
public class FormPanel extends JPanel {

    // Creates an empty form, the first row only sets the width
    public FormPanel() {
        super(new GridBagLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 28, 32));
        addRow(Box.createHorizontalStrut(290), 0);
    }

    // Adds a part with some space above it
    public void addRow(Component part, int space) {
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(space, 0, 0, 0);
        add(part, row);
    }

    // Adds an input field with its name above it
    public void addField(JLabel name, JComponent field) {
        addRow(name, 12);
        addRow(field, 5);
    }
}
