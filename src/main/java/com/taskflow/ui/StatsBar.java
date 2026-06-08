package com.taskflow.ui;

import com.taskflow.controller.TaskController;

import javax.swing.*;
import java.awt.*;

public class StatsBar extends JPanel {
    private final TaskController controller;
    private JLabel activeLabel, completedLabel, overdueLabel, highPriorityLabel;

    public StatsBar(TaskController controller) {
        this.controller = controller;
        setLayout(new GridLayout(1, 4, 12, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        buildCards();
        refresh();
    }

    private void buildCards() {
        activeLabel      = new JLabel();
        completedLabel   = new JLabel();
        overdueLabel     = new JLabel();
        highPriorityLabel = new JLabel();

        add(createStatCard("Active",        activeLabel,       new Color(137, 180, 250)));
        add(createStatCard("Completed",     completedLabel,    new Color(166, 227, 161)));
        add(createStatCard("Overdue",       overdueLabel,      new Color(243, 139, 168)));
        add(createStatCard("High Priority", highPriorityLabel, new Color(250, 179, 135)));
    }

    private JPanel createStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        Color bg = UIManager.getColor("Panel.background");
        card.setBackground(bg != null ? bg.darker() : new Color(30, 30, 46));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent.darker(), 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accent);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        return card;
    }

    public void refresh() {
        activeLabel.setText(String.valueOf(controller.countActive()));
        completedLabel.setText(String.valueOf(controller.countCompleted()));
        overdueLabel.setText(String.valueOf(controller.countOverdue()));
        highPriorityLabel.setText(String.valueOf(controller.countHighPriority()));
    }
}
