package com.chickeninvaders.ui;

import com.chickeninvaders.GameMain;

import javax.swing.Box;
import javax.swing.JLabel;
import java.awt.Dimension;

public class MainMenuPanel extends AbstractMenuPanel {
    private final JLabel welcomeLabel;

    public MainMenuPanel(GameMain main) {
        super("Main Menu", "assets/ui/main_menu_bg.png");

        welcomeLabel = createInfoLabel("Welcome");
        add(welcomeLabel);
        add(Box.createRigidArea(new Dimension(0, 12)));

        var newGameButton = createMenuButton("New Game");
        newGameButton.addActionListener(e -> main.requestNewGame());

        var highScoresButton = createMenuButton("High Scores");
        highScoresButton.addActionListener(e -> main.showHighScores());

        var storeButton = createMenuButton("Store");
        storeButton.addActionListener(e -> main.requestStore());

        var settingsButton = createMenuButton("Settings");
        settingsButton.addActionListener(e -> main.showSettings());

        var howToPlayButton = createMenuButton("How to Play");
        howToPlayButton.addActionListener(e -> main.showHowToPlay());

        var exitButton = createMenuButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        add(newGameButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(highScoresButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(storeButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(settingsButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(howToPlayButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(exitButton);
    }

    public void refreshUserLabel(String username) {
        welcomeLabel.setText(username == null ? "Guest mode" : "Logged in as: " + username);
    }
}