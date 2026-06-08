package com.taskflow.ui;

import com.taskflow.controller.TaskController;
import com.taskflow.model.Task;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TaskListPanel extends JPanel {
    public enum Filter { ALL, ACTIVE, COMPLETED, OVERDUE }

    private final TaskController controller;
    private final MainFrame parent;
    private Filter currentFilter = Filter.ACTIVE;
    private String searchQuery = null;

    private JPanel taskContainer;
    private JButton[] filterButtons;

    public TaskListPanel(TaskController controller, MainFrame parent) {
        this.controller = controller;
        this.parent = parent;
        setLayout(new BorderLayout(0, 8));
        setOpaque(false);
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        tabBar.setOpaque(false);

        String[] labels = {"All", "Active", "Completed", "Overdue"};
        Filter[] filters = Filter.values();
        filterButtons = new JButton[filters.length];

        for (int i = 0; i < filters.length; i++) {
            final Filter f = filters[i];
            final int idx = i;
            JButton btn = new JButton(labels[i]);
            btn.putClientProperty("JButton.buttonType", "roundRect");
            btn.addActionListener(e -> {
                searchQuery = null;
                showFilter(f);
                updateTabSelection(idx);
            });
            filterButtons[i] = btn;
            tabBar.add(btn);
        }
        add(tabBar, BorderLayout.NORTH);
        updateTabSelection(1); // Active selected by default

        taskContainer = new JPanel();
        taskContainer.setLayout(new BoxLayout(taskContainer, BoxLayout.Y_AXIS));
        taskContainer.setOpaque(false);

        JScrollPane scroll = new JScrollPane(taskContainer);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private void updateTabSelection(int selectedIdx) {
        for (int i = 0; i < filterButtons.length; i++) {
            filterButtons[i].putClientProperty("JButton.buttonType",
                i == selectedIdx ? "default" : "roundRect");
            filterButtons[i].repaint();
        }
    }

    public void showFilter(Filter filter) {
        this.currentFilter = filter;
        this.searchQuery = null;
        refresh();
    }

    public void showSearch(String query) {
        this.searchQuery = query;
        refresh();
    }

    public void refresh() {
        List<Task> tasks;
        if (searchQuery != null && !searchQuery.isEmpty()) {
            tasks = controller.searchTasks(searchQuery);
        } else {
            switch (currentFilter) {
                case ACTIVE:    tasks = controller.getActiveTasks();    break;
                case COMPLETED: tasks = controller.getCompletedTasks(); break;
                case OVERDUE:   tasks = controller.getOverdueTasks();   break;
                default:        tasks = controller.getAllTasks();        break;
            }
        }
        tasks = controller.getSortedByPriority(tasks);

        taskContainer.removeAll();

        if (tasks.isEmpty()) {
            taskContainer.add(buildEmptyState());
        } else {
            for (Task task : tasks) {
                TaskCard card = new TaskCard(task, controller, parent);
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                taskContainer.add(card);
                taskContainer.add(Box.createRigidArea(new Dimension(0, 6)));
            }
        }

        taskContainer.revalidate();
        taskContainer.repaint();
    }

    private JPanel buildEmptyState() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(400, 200));
        JLabel msg = new JLabel("No tasks here. Click \"+ Add Task\" to get started!");
        msg.setForeground(Color.GRAY);
        msg.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        panel.add(msg);
        return panel;
    }
}
