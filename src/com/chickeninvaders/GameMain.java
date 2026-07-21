package com.chickeninvaders;

import com.chickeninvaders.audio.SoundManager;
import com.chickeninvaders.game.GamePanel;
import com.chickeninvaders.model.GameRecord;
import com.chickeninvaders.model.SoundSettings;
import com.chickeninvaders.model.User;
import com.chickeninvaders.persistence.DatabaseManager;
import com.chickeninvaders.ui.HighScorePanel;
import com.chickeninvaders.ui.HowToPlayPanel;
import com.chickeninvaders.ui.LoginPanel;
import com.chickeninvaders.ui.MainMenuPanel;
import com.chickeninvaders.ui.RegisterPanel;
import com.chickeninvaders.ui.SettingsPanel;
import com.chickeninvaders.model.PlaneType;
import com.chickeninvaders.ui.StorePanel;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.io.File;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;


public class GameMain extends JFrame {
    private static final String CARD_MAIN = "main";
    private static final String CARD_LOGIN = "login";
    private static final String CARD_REGISTER = "register";
    private static final String CARD_SETTINGS = "settings";
    private static final String CARD_SCORES = "scores";
    private static final String CARD_HELP = "help";
    private static final String CARD_GAME = "game";
    private static final String CARD_STORE = "store";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final DatabaseManager databaseManager = new DatabaseManager(new File("data/game.db"));
    private final SoundManager soundManager = new SoundManager();

    private final MainMenuPanel mainMenuPanel;
    private final LoginPanel loginPanel;
    private final RegisterPanel registerPanel;
    private final SettingsPanel settingsPanel;
    private final HighScorePanel highScorePanel;
    private final HowToPlayPanel howToPlayPanel;
    private final StorePanel storePanel;

    private User currentUser;
    private SoundSettings guestSettings = SoundSettings.defaults();
    private GamePanel currentGamePanel;
    private boolean pendingNewGame;
    private boolean pendingStore;
    private boolean settingsOpenedFromGame;
    private String currentCard = CARD_MAIN;

    public GameMain() {
        super("MAIN MENU");

        databaseManager.initializeDatabase();
        soundManager.setSoundSettings(guestSettings);

        mainMenuPanel = new MainMenuPanel(this);
        loginPanel = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);
        settingsPanel = new SettingsPanel(this);
        highScorePanel = new HighScorePanel(this);
        howToPlayPanel = new HowToPlayPanel(this);
        storePanel = new StorePanel(this);


        cardPanel.add(mainMenuPanel, CARD_MAIN);
        cardPanel.add(loginPanel, CARD_LOGIN);
        cardPanel.add(registerPanel, CARD_REGISTER);
        cardPanel.add(storePanel, CARD_STORE);
        cardPanel.add(settingsPanel, CARD_SETTINGS);
        cardPanel.add(highScorePanel, CARD_SCORES);
        cardPanel.add(howToPlayPanel, CARD_HELP);

        setContentPane(cardPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(800, 600);
        setLocationRelativeTo(null);

        showMainMenu();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameMain gameMain = new GameMain();
            gameMain.setVisible(true);
        });
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public SoundSettings getEffectiveSoundSettings() {
        return currentUser != null ? currentUser.getSoundSettings().copy() : guestSettings.copy();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void requestNewGame() {
        if (currentUser == null) {
            pendingNewGame = true;
            pendingStore = false;
            showLogin();
            return;
        }
        startNewGame();
    }

    public void startNewGame() {
        if (currentGamePanel != null) {
            currentGamePanel.stopGame();
            cardPanel.remove(currentGamePanel);
        }
        currentGamePanel = new GamePanel(this, currentUser);
        cardPanel.add(currentGamePanel, CARD_GAME);
        currentCard = CARD_GAME;
        cardLayout.show(cardPanel, CARD_GAME);
        setTitle("Chicken Invaders - " + currentUser.getUsername());
        soundManager.refreshMusic(true);
        revalidate();
        repaint();
        currentGamePanel.startGame();
        pendingNewGame = false;
    }

    public void completeLogin(User user) {
        currentUser = user;
        soundManager.setSoundSettings(user.getSoundSettings());
        mainMenuPanel.refreshUserLabel(user.getUsername());
        if (pendingNewGame) {
            startNewGame();
        } else if (pendingStore) {
            showStore();
            pendingStore = false;
        } else {
            showMainMenu();
        }
    }

    public void requestStore() {
        if (currentUser == null) {
            pendingStore = true;
            pendingNewGame = false;
            showLogin();
            return;
        }
        showStore();
    }

    public void applySoundSettings(SoundSettings settings) {
        if (currentUser != null) {
            currentUser.setSoundSettings(settings.copy());
            databaseManager.updateUserSoundSettings(currentUser.getUsername(), settings);
        } else {
            guestSettings = settings.copy();
        }
        soundManager.setSoundSettings(settings);
        soundManager.refreshMusic(CARD_GAME.equals(currentCard));
    }

    public void saveGameResult(int score, int lastLevelReached) {
        if (currentUser == null) {
            return;
        }
        if (score > currentUser.getHighScore()) {
            currentUser.setHighScore(score);
        }
        if (lastLevelReached > currentUser.getLastLevel()) {
            currentUser.setLastLevel(lastLevelReached);
        }
        currentUser.setSoundSettings(getEffectiveSoundSettings());
        databaseManager.updateUserProgress(currentUser);
        databaseManager.saveGameSession(new GameRecord(
                currentUser.getUsername(),
                score,
                lastLevelReached,
                LocalDateTime.now(),
                getEffectiveSoundSettings()
        ));
    }

    public void exitGameToMenu() {
        if (currentGamePanel != null) {
            currentGamePanel.stopGame();
        }
        showMainMenu();
    }

    public void showMainMenu() {
        currentCard = CARD_MAIN;
        mainMenuPanel.refreshUserLabel(currentUser == null ? null : currentUser.getUsername());
        cardLayout.show(cardPanel, CARD_MAIN);
        setTitle("ChickenInvaders");
        soundManager.refreshMusic(false);
    }

    public void showLogin() {
        currentCard = CARD_LOGIN;
        cardLayout.show(cardPanel, CARD_LOGIN);
        setTitle("ENTER");
        soundManager.refreshMusic(false);
    }

    public void showRegister() {
        currentCard = CARD_REGISTER;
        cardLayout.show(cardPanel, CARD_REGISTER);
        setTitle("REGISTRATION");
        soundManager.refreshMusic(false);
    }

    public void showStore() {
        currentCard = CARD_STORE;
        storePanel.refreshForUser(currentUser);
        cardLayout.show(cardPanel, CARD_STORE);
        setTitle("STORE");
        soundManager.refreshMusic(false);
    }

    public void selectPlaneFromStore(PlaneType planeType) {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Please login first.");
            showLogin();
            return;
        }
        if (!planeType.isAffordable(currentUser.getHighScore())) {
            JOptionPane.showMessageDialog(this,
                    "Not enough high score for " + planeType.getDisplayName() + ". Required: " + planeType.getCost());
            return;
        }
        currentUser.setSelectedPlane(planeType);
        databaseManager.updateSelectedPlane(currentUser.getUsername(), planeType);
        storePanel.refreshForUser(currentUser);
    }

    public void showSettings() {
        currentCard = CARD_SETTINGS;
        settingsPanel.loadSettings(getEffectiveSoundSettings());
        cardLayout.show(cardPanel, CARD_SETTINGS);
        setTitle("SETTINGS");
        soundManager.refreshMusic(false);
    }

    public void showHighScores() {
        currentCard = CARD_SCORES;
        highScorePanel.loadScores(databaseManager.getHighScores(20));
        cardLayout.show(cardPanel, CARD_SCORES);
        setTitle("HIGH SCORES");
        soundManager.refreshMusic(false);
    }

    public void showHowToPlay() {
        currentCard = CARD_HELP;
        cardLayout.show(cardPanel, CARD_HELP);
        setTitle("HOW TO PLAY");
        soundManager.refreshMusic(false);
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }

    public void showSettingsFromGame() {
        if (currentGamePanel != null) {
            currentGamePanel.pauseForSettingsMenu();
        }

        settingsOpenedFromGame = true;
        currentCard = CARD_SETTINGS;
        settingsPanel.loadSettings(getEffectiveSoundSettings());
        cardLayout.show(cardPanel, CARD_SETTINGS);
        setTitle("SETTINGS");
    }

    public void closeSettings() {
        if (settingsOpenedFromGame && currentGamePanel != null) {
            settingsOpenedFromGame = false;
            currentCard = CARD_GAME;
            cardLayout.show(cardPanel, CARD_GAME);
            setTitle("Chicken Invaders - " + currentUser.getUsername());
            currentGamePanel.resumeFromSettingsMenu();
            return;
        }

        settingsOpenedFromGame = false;
        showMainMenu();
    }
}