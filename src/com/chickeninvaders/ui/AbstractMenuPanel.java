package com.chickeninvaders.ui;

import com.chickeninvaders.assets.AssetManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public abstract class AbstractMenuPanel extends JPanel {
    private final BufferedImage backgroundImage;

    protected AbstractMenuPanel(String title) {
        this(title, "assets/ui/panels_bg.png");
    }

    protected AbstractMenuPanel(String title, String backgroundPath) {
        this.backgroundImage = AssetManager.getImage(backgroundPath);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(16, 20, 35));
        setBorder(BorderFactory.createEmptyBorder(24, 70, 24, 70));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 20)));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        }
    }

    protected JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(280, 42));
        button.setFocusPainted(false);
        button.setBackground(new Color(48, 94, 196));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        return button;
    }

    protected JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setForeground(new Color(220, 225, 240));
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return label;
    }
}