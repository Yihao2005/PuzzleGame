package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class LoginJFrame extends JFrame implements ActionListener {
    JTextField name = new JTextField();
    JPasswordField password = new JPasswordField();
    JTextField verification = new JTextField();
    JLabel vCodeLabel = new JLabel(generateVerificationCode());

    JButton loginButton = new JButton("Login");
    JButton registerButton = new JButton("Register");


    public LoginJFrame() {
        initJFrame();
        initJTextField();
        this.setVisible(true);
    }

    private void initJFrame() {
       this.getContentPane().setPreferredSize(new Dimension(488, 430));
       this.setResizable(false);
       this.pack();

        this.setTitle("Login Page");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setLayout(null);
    }

    private void initJTextField() {
        Font font = new Font("Arial", Font.BOLD, 18);

        //Username
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(font);
        nameLabel.setBounds(55, 100, 145, 35);

        name.setBounds(200, 100, 230, 35);

        //Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(font);
        passwordLabel.setBounds(55, 160, 145, 35);

        password.setBounds(200, 160, 230, 35);

        //Verification Code
        JLabel verificationLabel = new JLabel("Verification:");
        verificationLabel.setFont(font);
        verificationLabel.setBounds(55, 220, 145, 35);

        verification.setBounds(200, 220, 120, 35);

        vCodeLabel.setFont(font);
        vCodeLabel.setBounds(355, 220, 100, 35);
        vCodeLabel.setHorizontalAlignment(JLabel.CENTER);

        //Login and Register

        loginButton.setBounds(104, 305, 120, 40);
        registerButton.setBounds(264, 305, 120, 40);

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);

        this.getContentPane().add(nameLabel);
        this.getContentPane().add(name);
        this.getContentPane().add(passwordLabel);
        this.getContentPane().add(password);
        this.getContentPane().add(verificationLabel);
        this.getContentPane().add(verification);
        this.getContentPane().add(vCodeLabel);

        this.getContentPane().add(loginButton);
        this.getContentPane().add(registerButton);

        ImageIcon bg = new ImageIcon("image/login.png");
        JLabel bgLabel = new JLabel(bg);
        bgLabel.setBounds(0, 0, 488, 430);
        this.getContentPane().add(bgLabel);
    }

    private String generateVerificationCode() {
        final int len = 5;
        StringBuilder sb = new StringBuilder();
        Random r = new Random();
        for (int i = 0; i < len - 1; i++) {
            if (r.nextBoolean()) {
                sb.append((char) ('a' + r.nextInt(26)));
            }else{
                sb.append((char)('A' + r.nextInt(26)));
            }
        }
        sb.insert(r.nextInt(len - 1), r.nextInt(len - 1));
        return sb.toString();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == loginButton){

            this.setVisible(false);
            new GameJFrame();
        }else if (source == registerButton){
            this.setVisible(false);
            new RegisterJFrame();
        }
    }
}
