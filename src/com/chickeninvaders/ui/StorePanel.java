package com.chickeninvaders.ui;

import com.chickeninvaders.GameMain;
import com.chickeninvaders.model.PlaneType;
import com.chickeninvaders.model.User;
import com.chickeninvaders.assets.AssetManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.image.BufferedImage;

public class StorePanel extends AbstractMenuPanel {
    private final GameMain main;
    private final JLabel summaryLabel;
    private final JPanel planesContainer;

    public StorePanel(GameMain main) {
        super("Store");
        this.main = main;

        summaryLabel = createInfoLabel("Login required");
        add(summaryLabel);
        add(Box.createRigidArea(new Dimension(0, 12)));

        planesContainer = new JPanel();
        planesContainer.setLayout(new BoxLayout(planesContainer, BoxLayout.Y_AXIS));
        planesContainer.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(planesContainer);
        scrollPane.setMaximumSize(new Dimension(650, 360));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 70, 100)));
        add(scrollPane);
        add(Box.createRigidArea(new Dimension(0, 14)));

        JButton backButton = createMenuButton("Back");
        backButton.addActionListener(e -> main.showMainMenu());
        add(backButton);
    }

    public void refreshForUser(User user) {
        planesContainer.removeAll();

        if (user == null) {
            summaryLabel.setText("Login required");
            revalidate();
            repaint();
            return;
        }

        summaryLabel.setText("User: " + user.getUsername() + " | High Score: " + user.getHighScore()
                + " | Active Plane: " + user.getSelectedPlane().getDisplayName());

        for (PlaneType planeType : PlaneType.values()) {
            planesContainer.add(createPlaneCard(user, planeType));
            planesContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        revalidate();
        repaint();
    }

    private JPanel createPlaneCard(User user, PlaneType planeType) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(new Color(28, 36, 58));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 90, 130)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        card.setMaximumSize(new Dimension(620, 130));

        JLabel imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(90, 90));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);

        BufferedImage planeImage = AssetManager.getImage(planeType.getImagePath());
        if (planeImage != null) {
            Image scaled = planeImage.getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaled));
        } else {
            imageLabel.setText("No Image");
            imageLabel.setForeground(Color.WHITE);
        }

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(planeType.getDisplayName() + "  |  Cost: " + planeType.getCost());
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statsLabel = new JLabel("Speed: " + planeType.getSpeed() +
                " | Shot CD: " + planeType.getShotCooldownMs() + "ms | Lives: " + planeType.getInitialLives());
        statsLabel.setForeground(new Color(225, 230, 245));
        statsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String bonusText = planeType.isDoubleBossDamage() ? "Special: Double boss damage" : "Special: None";
        JLabel bonusLabel = new JLabel(planeType.getDescription() + " | " + bonusText);
        bonusLabel.setForeground(new Color(190, 210, 255));
        bonusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoPanel.add(nameLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        infoPanel.add(statsLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        infoPanel.add(bonusLabel);

        JButton actionButton = new JButton();
        boolean selected = user.getSelectedPlane() == planeType;
        boolean affordable = planeType.isAffordable(user.getHighScore());

        if (selected) {
            actionButton.setText("Selected");
            actionButton.setEnabled(false);
        } else if (affordable) {
            actionButton.setText(planeType == PlaneType.DEFAULT ? "Use" : "Buy / Use");
            actionButton.setEnabled(true);
            actionButton.addActionListener(e -> {
                main.selectPlaneFromStore(planeType);
                JOptionPane.showMessageDialog(this,
                        planeType.getDisplayName() + " is now active for the next game.");
                refreshForUser(main.getCurrentUser());
            });
        } else {
            actionButton.setText("Need score: " + planeType.getCost());
            actionButton.setEnabled(false);
        }

        card.add(imageLabel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionButton, BorderLayout.EAST);
        return card;
    }
}