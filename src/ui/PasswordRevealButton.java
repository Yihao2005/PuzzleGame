package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

final class PasswordRevealButton extends JButton {
    PasswordRevealButton(JFrame owner, JPasswordField field) {
        super("Show");
        setToolTipText("Hold to show password");
        setFont(new Font("Arial", Font.BOLD, 12));
        setForeground(new Color(0x086680));
        setMargin(new Insets(0, 0, 0, 0));
        setBorder(BorderFactory.createEmptyBorder());
        setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        char mask = field.getEchoChar();
        ButtonModel model = getModel();
        model.addChangeListener(e -> {
            boolean reveal = model.isPressed() && model.isArmed();
            field.setEchoChar(reveal ? (char) 0 : mask);
        });

        owner.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                model.setArmed(false);
                model.setPressed(false);
                field.setEchoChar(mask);
            }
        });
    }
}
