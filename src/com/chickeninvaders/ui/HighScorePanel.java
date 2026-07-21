package com.chickeninvaders.ui;

import com.chickeninvaders.GameMain;
import com.chickeninvaders.model.ScoreEntry;

import javax.swing.Box;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Dimension;
import java.util.List;

public class HighScorePanel extends AbstractMenuPanel {
    private final DefaultTableModel tableModel;

    public HighScorePanel(GameMain main) {
        super("High Scores");

        tableModel = new DefaultTableModel(new Object[]{"Username", "Score", "Level", "Played At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(235, 240, 250));
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setMaximumSize(new Dimension(620, 300));

        add(scrollPane);
        add(Box.createRigidArea(new Dimension(0, 14)));

        var refreshButton = createMenuButton("Refresh");
        refreshButton.addActionListener(e -> loadScores(main.getDatabaseManager().getHighScores(20)));
        var backButton = createMenuButton("Back");
        backButton.addActionListener(e -> main.showMainMenu());

        add(refreshButton);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(backButton);
    }

    public void loadScores(List<ScoreEntry> entries) {
        tableModel.setRowCount(0);
        for (ScoreEntry entry : entries) {
            tableModel.addRow(new Object[]{
                    entry.getUsername(),
                    entry.getScore(),
                    entry.getLevelReached(),
                    entry.getPlayedAt()
            });
        }
    }
}