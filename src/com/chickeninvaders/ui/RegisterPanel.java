package com.chickeninvaders.ui;

import com.chickeninvaders.GameMain;

import javax.swing.Box;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import java.awt.Dimension;

public class RegisterPanel extends AbstractMenuPanel {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public RegisterPanel(GameMain main) {
        super("Register");

        usernameField.setMaximumSize(new Dimension(280, 34));
        passwordField.setMaximumSize(new Dimension(280, 34));

        add(createInfoLabel("Create a new account"));
        add(Box.createRigidArea(new Dimension(0, 12)));
        add(usernameField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(passwordField);
        add(Box.createRigidArea(new Dimension(0, 14)));

        var registerButton = createMenuButton("Register");
        registerButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and password are required.");
                return;
            }
            boolean created = main.getDatabaseManager().registerUser(username, password, main.getEffectiveSoundSettings());
            if (!created) {
                JOptionPane.showMessageDialog(this, "This username already exists.");
                return;
            }
            usernameField.setText("");
            passwordField.setText("");
            JOptionPane.showMessageDialog(this, "Registration successful. Please login.");
            main.showLogin();
        });

        var backButton = createMenuButton("Back");
        backButton.addActionListener(e -> main.showLogin());

        add(registerButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(backButton);
    }
}