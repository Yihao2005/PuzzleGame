package ui;

import javax.swing.*;

public class RegisterJFrame extends JFrame {
    public RegisterJFrame() {
        initJFrame();
        this.setVisible(true);
    }

    private void initJFrame() {
        this.setSize(488,500);
        this.setTitle("Register Page");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
