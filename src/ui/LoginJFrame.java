package ui;

import javax.swing.*;

public class LoginJFrame extends JFrame {
    public LoginJFrame() {
        initJFrame();
        this.setVisible(true);
    }

    private void initJFrame() {
        this.setSize(488,430);
        this.setTitle("Login Page");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setLayout(null);
    }
}
