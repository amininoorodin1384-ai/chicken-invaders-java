package com.chickeninvaders.ui;

import com.chickeninvaders.GameMain;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class HowToPlayPanel extends AbstractMenuPanel {
    public HowToPlayPanel(GameMain main) {
        super("How To Play");

        Color cardBg = new Color(8, 14, 28); // fully opaque dark background

        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setOpaque(true);
        cardPanel.setBackground(cardBg);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 150, 255), 2),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        cardPanel.setMaximumSize(new Dimension(650, 360));

        JEditorPane editorPane = new JEditorPane();
        editorPane.setContentType("text/html");
        editorPane.setEditable(false);
        editorPane.setOpaque(true);
        editorPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true);
        editorPane.setFont(new Font("SansSerif", Font.PLAIN, 16));
        editorPane.setBackground(cardBg);
        editorPane.setForeground(Color.WHITE);

        editorPane.setText(
                "<html>" +
                        "<body style='font-family:SansSerif; color:#EAF2FF; background-color:#080E1C; margin:0; padding:0;'>" +

                        "<div style='font-size:15px; line-height:1.8;'>" +
                        "Welcome to the battle zone!<br>" +
                        "Your mission is to destroy invading chickens, dodge eggs and enemy shots " +
                        "and defeat the bosses in Levels 4 and 8." +
                        "<br><br>" +

                        "<span style='font-size:18px; font-weight:bold; color:#8FD3FF;'>Controls</span><br>" +
                        "• <b>A</b> or <b>Left Arrow</b> : Move left<br>" +
                        "• <b>D</b> or <b>Right Arrow</b> : Move right<br>" +
                        "• <b>W</b> or <b>Up Arrow</b> : Move up<br>" +
                        "• <b>S</b> or <b>Down Arrow</b> : Move down<br>" +
                        "• <b>Space</b> : Shoot<br>" +
                        "• <b>P</b> : Pause / Resume<br>" +
                        "• <b>M</b> : Open the settings menu during gameplay<br>" +
                        "• <b>Esc</b> : Return to main menu" +
                        "<br><br>" +

                        "<span style='font-size:18px; font-weight:bold; color:#8FD3FF;'>Power-Ups</span><br>" +
                        "• <b>Add Fire</b> : Increases the number of bullets fired at the same time<br>" +
                        "• <b>Rapid Fire</b> : Increases shooting speed for a short time<br>" +
                        "• <b>Extra Life</b> : Grants one extra life<br>" +
                        "• <b>Shield</b> : Protects you from enemy attacks for a limited time<br>" +
                        "• <b>Freeze Bomb</b> : Freezes enemies and enemy projectiles briefly<br>" +
                        "• <b>Bomb shot</b> : For 1 second, your bullets explode on impact and destroy nearby enemies." +
                        "<br><br>" +

                        "<span style='font-size:18px; font-weight:bold; color:#8FD3FF;'>Important Tip</span><br>" +
                        "Avoid enemy eggs, enemy bullets, and direct contact with chickens or bosses. " +
                        "Do not let any chicken move past the bottom of the screen.<br>" +
                        "Stay mobile, collect upgrades, and survive through all 9 levels!" +
                        "</div>" +

                        "</body></html>"
        );

        JScrollPane scrollPane = new JScrollPane(editorPane);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(true);
        scrollPane.setBackground(cardBg);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(cardBg);

        editorPane.setCaretPosition(0);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        add(cardPanel);
        add(Box.createRigidArea(new Dimension(0, 18)));

        JButton backButton = createMenuButton("Back");
        backButton.addActionListener(e -> main.showMainMenu());
        add(backButton);
    }
}