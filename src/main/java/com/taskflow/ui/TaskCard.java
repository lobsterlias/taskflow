package com.taskflow.ui;

import com.taskflow.controller.TaskController;
import com.taskflow.model.Task;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class TaskCard extends JPanel {
    private final Task task;
    private final TaskController controller;
    private final MainFrame parent;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    public TaskCard(Task task, TaskController controller, MainFrame parent) {
        this.task = task;
        this.controller = controller;
        this.parent = parent;
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 0));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        Color bg = UIManager.getColor("Panel.background");
        setBackground(bg != null ? bg.brighter() : new Color(49, 50, 68));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(task.getPriority().getColor().darker(), 1),
            BorderFactory.createEmptyBorder(10, 0, 10, 14)
        ));

        // Priority color bar on the left edge
        JPanel priorityBar = new JPanel();
        priorityBar.setPreferredSize(new Dimension(5, 0));
        priorityBar.setBackground(task.getPriority().getColor());
        add(priorityBar, BorderLayout.WEST);

        // Center: title + metadata row
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 3));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JLabel titleLabel = buildTitleLabel();
        JPanel metaPanel = buildMetaPanel();

        center.add(titleLabel);
        center.add(metaPanel);
        add(center, BorderLayout.CENTER);

        // Right: actions
        add(buildActions(), BorderLayout.EAST);
    }

    private JLabel buildTitleLabel() {
        JLabel label;
        if (task.isCompleted()) {
            label = new JLabel("<html><strike>" + task.getTitle() + "</strike></html>");
            label.setForeground(Color.GRAY);
        } else {
            label = new JLabel(task.getTitle());
        }
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return label;
    }

    private JPanel buildMetaPanel() {
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        meta.setOpaque(false);

        JLabel priority = new JLabel(task.getPriority().getDisplayName());
        priority.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        priority.setForeground(task.getPriority().getColor());
        meta.add(priority);

        if (task.getCategory() != null && !task.getCategory().isBlank()) {
            JLabel cat = new JLabel("• " + task.getCategory());
            cat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            cat.setForeground(Color.GRAY);
            meta.add(cat);
        }

        if (task.getDueDate() != null) {
            String text;
            Color color;
            if (task.isOverdue()) {
                text = "• Overdue: " + task.getDueDate().format(DATE_FMT);
                color = new Color(243, 139, 168);
            } else if (task.isDueToday()) {
                text = "• Due Today";
                color = new Color(249, 226, 175);
            } else {
                text = "• Due " + task.getDueDate().format(DATE_FMT);
                color = Color.GRAY;
            }
            JLabel due = new JLabel(text);
            due.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            due.setForeground(color);
            meta.add(due);
        }

        return meta;
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);

        JCheckBox checkbox = new JCheckBox();
        checkbox.setSelected(task.isCompleted());
        checkbox.setOpaque(false);
        checkbox.setToolTipText(task.isCompleted() ? "Mark as active" : "Mark as complete");
        checkbox.addActionListener(e -> controller.toggleComplete(task.getId()));

        JButton editBtn = new JButton("Edit");
        editBtn.putClientProperty("JButton.buttonType", "roundRect");
        editBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        editBtn.addActionListener(e -> {
            AddEditTaskDialog dialog = new AddEditTaskDialog(parent, controller, task);
            dialog.setVisible(true);
        });

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.putClientProperty("JButton.buttonType", "roundRect");
        deleteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        deleteBtn.setForeground(new Color(243, 139, 168));
        deleteBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(parent,
                "Delete \"" + task.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) controller.deleteTask(task.getId());
        });

        actions.add(checkbox);
        actions.add(editBtn);
        actions.add(deleteBtn);
        return actions;
    }
}
