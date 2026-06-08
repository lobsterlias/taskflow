package com.taskflow.ui;

import com.taskflow.controller.TaskController;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class MainFrame extends JFrame {
    private final TaskController controller;
    private StatsBar statsBar;
    private TaskListPanel taskListPanel;
    private JTextField searchField;

    public MainFrame(TaskController controller) {
        this.controller = controller;
        setTitle("TaskFlow");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 680);
        setMinimumSize(new Dimension(720, 520));
        setLocationRelativeTo(null);

        buildUI();
        controller.addChangeListener(this::refresh);
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 0));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));

        statsBar = new StatsBar(controller);
        content.add(statsBar, BorderLayout.NORTH);

        taskListPanel = new TaskListPanel(controller, this);
        content.add(taskListPanel, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));
        header.setOpaque(false);

        JLabel title = new JLabel("TaskFlow");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(137, 180, 250));

        JLabel subtitle = new JLabel("  Task Manager");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        searchField = new JTextField(22);
        searchField.putClientProperty("JTextField.placeholderText", "Search tasks...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { onSearch(); }
            public void removeUpdate(DocumentEvent e)  { onSearch(); }
            public void changedUpdate(DocumentEvent e) { onSearch(); }
        });

        JButton addBtn = new JButton("+ Add Task");
        addBtn.putClientProperty("JButton.buttonType", "default");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addBtn.addActionListener(e -> {
            AddEditTaskDialog dialog = new AddEditTaskDialog(this, controller, null);
            dialog.setVisible(true);
        });

        rightPanel.add(searchField);
        rightPanel.add(addBtn);
        header.add(rightPanel, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(header, BorderLayout.CENTER);
        wrapper.add(new JSeparator(), BorderLayout.SOUTH);
        return wrapper;
    }

    private void onSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            taskListPanel.showFilter(TaskListPanel.Filter.ACTIVE);
        } else {
            taskListPanel.showSearch(query);
        }
    }

    public void refresh() {
        SwingUtilities.invokeLater(() -> {
            statsBar.refresh();
            taskListPanel.refresh();
        });
    }
}
