package com.chickeninvaders.ui;

import com.chickeninvaders.GameMain;
import com.chickeninvaders.model.User;

import javax.swing.Box;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import java.awt.Dimension;

public class LoginPanel extends AbstractMenuPanel {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginPanel(GameMain main) {
        super("Login");

        usernameField.setMaximumSize(new Dimension(280, 34));
        passwordField.setMaximumSize(new Dimension(280, 34));
        usernameField.setToolTipText("Username");
        passwordField.setToolTipText("Password");

        add(createInfoLabel("Enter your username and password"));
        add(Box.createRigidArea(new Dimension(0, 12)));
        add(usernameField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(passwordField);
        add(Box.createRigidArea(new Dimension(0, 14)));

        var loginButton = createMenuButton("Login");
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and password are required.");
                return;
            }
            User user = main.getDatabaseManager().login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
                return;
            }
            usernameField.setText("");
            passwordField.setText("");
            main.completeLogin(user);
        });

        var registerButton = createMenuButton("Go to Register");
        registerButton.addActionListener(e -> main.showRegister());

        var backButton = createMenuButton("Back");
        backButton.addActionListener(e -> main.showMainMenu());

        add(loginButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(registerButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(backButton);
    }
}