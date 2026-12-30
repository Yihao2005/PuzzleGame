package ui;

import domain.User;
import service.RegistrationResult;
import service.UserService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RegisterJFrame extends JFrame implements ActionListener {
    JButton registerButton = new JButton("Create account");
    JButton backButton = new JButton("Back to login");

    JTextField username = new JTextField();
    JPasswordField password = new JPasswordField();
    JPasswordField confirmPassword = new JPasswordField();
    private final JButton showPassword = new PasswordRevealButton(this, password);
    private final JButton showConfirmation = new PasswordRevealButton(this, confirmPassword);

    JLabel titleLabel = new JLabel("Create your account");
    JLabel usernameLabel = new JLabel("Username");
    JLabel passwordLabel = new JLabel("Password");
    JLabel confirmPasswordLabel = new JLabel("Confirm Password");

    private JLabel nameError = new JLabel();
    private JLabel passwordError = new JLabel();
    private JLabel confirmError = new JLabel();

    private final UserService userService;

    public RegisterJFrame(UserService userService) {
        this.userService = userService;
        initJFrame();
        initView();
        this.setVisible(true);
    }

    private void initJFrame() {
        this.getContentPane().setPreferredSize(new Dimension(680, 500));
        this.setTitle("Register Page");
        this.setAlwaysOnTop(true);
        this.setLayout(null);
        this.setResizable(false);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void initView() {
        this.getContentPane().removeAll();

        initLabels();
        initErrorLabels();
        initTextFields();
        initButtons();
        initBackground();

        this.getContentPane().revalidate();
        this.getContentPane().repaint();
    }

    private void initLabels() {
        Color color = new Color(0x10344D);
        Font font = new Font("Arial", Font.BOLD, 14);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 25));
        titleLabel.setForeground(color);
        titleLabel.setBounds(340, 41, 310, 38);

        usernameLabel.setFont(font);
        usernameLabel.setForeground(color);
        usernameLabel.setBounds(340, 98, 300, 20);

        passwordLabel.setFont(font);
        passwordLabel.setForeground(color);
        passwordLabel.setBounds(340, 186, 300, 20);

        confirmPasswordLabel.setFont(font);
        confirmPasswordLabel.setForeground(color);
        confirmPasswordLabel.setBounds(340, 274, 300, 20);

        this.getContentPane().add(titleLabel);
        this.getContentPane().add(usernameLabel);
        this.getContentPane().add(passwordLabel);
        this.getContentPane().add(confirmPasswordLabel);
    }

    private void initErrorLabels() {
        Font font = new Font("Arial", Font.PLAIN, 12);
        Color color = new Color(0xA23421);

        nameError.setBounds(340, 163, 300, 19);
        passwordError.setBounds(340, 251, 300, 19);
        confirmError.setBounds(340, 339, 300, 19);

        nameError.setFont(font);
        passwordError.setFont(font);
        confirmError.setFont(font);

        nameError.setForeground(color);
        passwordError.setForeground(color);
        confirmError.setForeground(color);

        this.getContentPane().add(nameError);
        this.getContentPane().add(passwordError);
        this.getContentPane().add(confirmError);
    }

    private void initButtons() {
        registerButton.setBounds(340, 373, 300, 46);

        registerButton.setIcon(
                new ImageIcon("image/register/button.png"));

        registerButton.setRolloverIcon(
                new ImageIcon("image/register/hover.png"));

        registerButton.setPressedIcon(
                new ImageIcon("image/register/pressed.png"));

        registerButton.setHorizontalTextPosition(JButton.CENTER);
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 16));

        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setFocusPainted(false);

        backButton.setBounds(340, 432, 300, 36);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(new Color(0x086680));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        registerButton.addActionListener(this);
        backButton.addActionListener(this);

        this.getContentPane().add(registerButton);
        this.getContentPane().add(backButton);
    }

    private void initBackground() {
        ImageIcon bg = new ImageIcon("image/register/background.png");
        JLabel bgLabel = new JLabel(bg);

        bgLabel.setBounds(0, 0, 680, 500);

        this.getContentPane().add(bgLabel);
    }

    private void initTextFields() {
        username.setBounds(340, 122, 300, 40);
        password.setBounds(340, 210, 246, 40);
        confirmPassword.setBounds(340, 298, 246, 40);
        showPassword.setBounds(586, 210, 52, 40);
        showConfirmation.setBounds(586, 298, 52, 40);
        this.getContentPane().add(showPassword);
        this.getContentPane().add(showConfirmation);

        Font font = new Font("Arial", Font.PLAIN, 15);
        Color color = new Color(0x10344D);
        JTextField[] fields = {username, password, confirmPassword};
        for (JTextField field : fields) {
            field.setFont(font);
            field.setForeground(color);
            field.setCaretColor(color);
            field.setOpaque(false);
            field.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            this.getContentPane().add(field);
        }
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == registerButton) {
            handleRegistration();
        }else if (source == backButton) {
            returnToLogin();
        }

    }

    private boolean verifyTextFields() {

        // Clear previous error messages
        nameError.setText("");
        passwordError.setText("");
        confirmError.setText("");

        boolean valid = true;

        if (username.getText().isBlank()) {
            nameError.setText("Please enter your name!");
            valid = false;
        }

        if (password.getPassword().length == 0) {
            passwordError.setText("Please enter your password!");
            valid = false;
        }

        if (confirmPassword.getPassword().length == 0) {
            confirmError.setText("Please confirm your password!");
            valid = false;
        }

        // Check whether all fields are filled
        if (!valid) {
            return false;
        }


        // Verify username and password
        if (!Arrays.equals(password.getPassword(), confirmPassword.getPassword())) {
            confirmError.setText("Passwords do not match!");
            return false;
        }

        return true;
    }

    private void handleRegistration(){
        if (!verifyTextFields()){
            return;
        }

        try {
            RegistrationResult result = userService.registerUser(username.getText(), password.getPassword());
            switch (result) {
                case SUCCESS -> {
                    returnToLogin();
                }
                case INVALID_USERNAME -> {
                    nameError.setText("Invalid username!");
                }
                case INVALID_PASSWORD -> {
                    passwordError.setText("Invalid password!");
                }
                case USERNAME_ALREADY_EXISTS -> {
                    nameError.setText("Username already exists!");
                }
            }
        }  catch (GeneralSecurityException | IOException ex) {
            passwordError.setText("Please try again!");
        }
    }

    private void returnToLogin(){
        new LoginJFrame(userService);
        this.dispose();
    }

}
