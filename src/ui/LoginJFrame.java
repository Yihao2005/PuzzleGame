package ui;

import domain.User;
import util.PasswordUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Random;

public class LoginJFrame extends JFrame implements ActionListener {
    JTextField name = new JTextField();
    JPasswordField password = new JPasswordField();
    JTextField verification = new JTextField();
    JLabel vCodeLabel = new JLabel(generateVerificationCode());

    JButton loginButton = new JButton("Login");
    JButton registerButton = new JButton("Register");

    JLabel nameError = new JLabel();
    JLabel passwordError = new JLabel();
    JLabel verificationError = new JLabel();

    ArrayList<User> users;

    public LoginJFrame(ArrayList<User> users) {
        this.users = users;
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
        this.getContentPane().removeAll();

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

        password.setBounds(200, 160, 176, 35);
        JButton showPassword = new PasswordRevealButton(this, password);
        showPassword.setBounds(378, 160, 52, 35);
        this.getContentPane().add(showPassword);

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

        Font errorFont = new Font("Arial", Font.PLAIN, 13);

        // Username error
        nameError.setBounds(200, 135, 270, 20);
        nameError.setFont(errorFont);
        nameError.setForeground(Color.RED);

        // Password error
        passwordError.setBounds(200, 195, 270, 20);
        passwordError.setFont(errorFont);
        passwordError.setForeground(Color.RED);

        // Verification error
        verificationError.setBounds(200, 255, 270, 20);
        verificationError.setFont(errorFont);
        verificationError.setForeground(Color.RED);

        this.getContentPane().add(nameError);
        this.getContentPane().add(passwordError);
        this.getContentPane().add(verificationError);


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

        this.repaint();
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
        sb.insert(r.nextInt(len), r.nextInt(10));
        return sb.toString();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == loginButton){
            try {
                if (verifyTextFields()) {
                    this.setVisible(false);
                    new GameJFrame(users);
                }
            } catch (GeneralSecurityException ex) {
                throw new RuntimeException(ex);
            }
        }else if (source == registerButton){


            this.setVisible(false);
            new RegisterJFrame(users);
        }
    }

    private boolean verifyTextFields() throws GeneralSecurityException {

        // Clear previous error messages
        nameError.setText("");
        passwordError.setText("");
        verificationError.setText("");

        boolean valid = true;

        if (name.getText().isBlank()) {
            nameError.setText("Please enter your name!");
            valid = false;
        }

        if (password.getPassword().length == 0) {
            passwordError.setText("Please enter your password!");
            valid = false;
        }

        if (verification.getText().isBlank()) {
            verificationError.setText("Please enter your verification code!");
            valid = false;
        }

        // Check whether all fields are filled
        if (!valid) {
            return false;
        }

        // Verify verification code
        if (!verification.getText().equalsIgnoreCase(vCodeLabel.getText())) {
            verificationError.setText("Incorrect verification code!");
            vCodeLabel.setText(generateVerificationCode());
            verification.setText("");
            return false;
        }

        // Verify username and password
        if (!verifyPassword(name.getText(), new String(password.getPassword()))) {
            passwordError.setText("Incorrect username or password!");
            return false;
        }

        return true;
    }

    private boolean verifyPassword(String name, String password) throws GeneralSecurityException {
        for (User user : users) {
            if (user.getUsername().equals(name)) {
                if (PasswordUtil.verifyPassword(password.toCharArray(),user.getPasswordHash())) {
                    return true;
                }
            }
        }
        return false;
    }
}
