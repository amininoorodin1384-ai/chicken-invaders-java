package com.chickeninvaders.ui;

import com.chickeninvaders.GameMain;
import com.chickeninvaders.model.SoundSettings;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

public class SettingsPanel extends AbstractMenuPanel {
    private final JCheckBox musicCheckBox = createCheckBox("Background Music");
    private final JCheckBox shotCheckBox = createCheckBox("Shot Sound");
    private final JCheckBox crashCheckBox = createCheckBox("Crash / Explosion Sound");
    private final JCheckBox endCheckBox = createCheckBox("Game Over / Win Sound");

    public SettingsPanel(GameMain main) {
        super("Settings");

        add(Box.createRigidArea(new Dimension(0, 25)));

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.setMaximumSize(new Dimension(420, 340));

        JLabel infoLabel = createInfoLabel("Guest changes are temporary until login.");
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel checkBoxPanel = new JPanel();
        checkBoxPanel.setOpaque(false);
        checkBoxPanel.setLayout(new BoxLayout(checkBoxPanel, BoxLayout.Y_AXIS));
        checkBoxPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        checkBoxPanel.add(musicCheckBox);
        checkBoxPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        checkBoxPanel.add(shotCheckBox);
        checkBoxPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        checkBoxPanel.add(crashCheckBox);
        checkBoxPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        checkBoxPanel.add(endCheckBox);

        JButton saveButton = createMenuButton("Save");
        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveButton.setMaximumSize(new Dimension(350, 52));
        saveButton.addActionListener(e -> {
            SoundSettings settings = new SoundSettings(
                    musicCheckBox.isSelected(),
                    shotCheckBox.isSelected(),
                    crashCheckBox.isSelected(),
                    endCheckBox.isSelected()
            );
            main.applySoundSettings(settings);
            JOptionPane.showMessageDialog(this, "Settings saved.");
            main.closeSettings();
        });

        JButton backButton = createMenuButton("Back");
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setMaximumSize(new Dimension(350, 52));
        backButton.addActionListener(e -> main.closeSettings());

        contentPanel.add(infoLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 28)));
        contentPanel.add(checkBoxPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 28)));
        contentPanel.add(saveButton);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        contentPanel.add(backButton);

        add(contentPanel);
    }

    public void loadSettings(SoundSettings settings) {
        musicCheckBox.setSelected(settings.isBackgroundMusicEnabled());
        shotCheckBox.setSelected(settings.isShotSoundEnabled());
        crashCheckBox.setSelected(settings.isCrashSoundEnabled());
        endCheckBox.setSelected(settings.isEndSoundEnabled());
    }

    private JCheckBox createCheckBox(String text) {
        JCheckBox checkBox = new JCheckBox(text);
        checkBox.setOpaque(false);
        checkBox.setForeground(Color.WHITE);
        checkBox.setFont(new Font("SansSerif", Font.BOLD, 16));
        checkBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkBox.setHorizontalAlignment(SwingConstants.CENTER);
        checkBox.setFocusPainted(false);
        checkBox.setMaximumSize(new Dimension(360, 34));
        return checkBox;
    }
}