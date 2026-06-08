package com.taskflow.ui;

import com.taskflow.controller.TaskController;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class AddEditTaskDialog extends JDialog {
    private final TaskController controller;
    private final Task existingTask;

    private JTextField titleField;
    private JTextArea descField;
    private JComboBox<Priority> priorityBox;
    private JTextField categoryField;
    private JTextField dueDateField;

    public AddEditTaskDialog(Frame parent, TaskController controller, Task existingTask) {
        super(parent, existingTask == null ? "Add Task" : "Edit Task", true);
        this.controller = controller;
        this.existingTask = existingTask;
        buildUI();
        if (existingTask != null) populate();
        pack();
        setMinimumSize(new Dimension(440, 380));
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        GridBagConstraints lc = new GridBagConstraints();
        lc.anchor = GridBagConstraints.NORTHWEST;
        lc.insets = new Insets(8, 0, 2, 12);
        lc.gridx = 0;

        GridBagConstraints fc = new GridBagConstraints();
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1.0;
        fc.insets = new Insets(8, 0, 2, 0);
        fc.gridx = 1;

        int row = 0;

        lc.gridy = row; fc.gridy = row++;
        form.add(new JLabel("Title *"), lc);
        titleField = new JTextField(22);
        form.add(titleField, fc);

        lc.gridy = row; fc.gridy = row++;
        form.add(new JLabel("Priority"), lc);
        priorityBox = new JComboBox<>(Priority.values());
        priorityBox.setSelectedItem(Priority.MEDIUM);
        form.add(priorityBox, fc);

        lc.gridy = row; fc.gridy = row++;
        form.add(new JLabel("Category"), lc);
        categoryField = new JTextField(22);
        categoryField.putClientProperty("JTextField.placeholderText", "e.g. Work, Personal, Study");
        form.add(categoryField, fc);

        lc.gridy = row; fc.gridy = row++;
        form.add(new JLabel("Due Date"), lc);
        dueDateField = new JTextField(22);
        dueDateField.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
        form.add(dueDateField, fc);

        lc.gridy = row; fc.gridy = row;
        fc.weighty = 1.0;
        fc.fill = GridBagConstraints.BOTH;
        form.add(new JLabel("Description"), lc);
        descField = new JTextArea(4, 22);
        descField.setLineWrap(true);
        descField.setWrapStyleWord(true);
        form.add(new JScrollPane(descField), fc);

        add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 8, 20));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.putClientProperty("JButton.buttonType", "roundRect");
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = new JButton(existingTask == null ? "Add Task" : "Save Changes");
        saveBtn.putClientProperty("JButton.buttonType", "default");
        saveBtn.addActionListener(e -> save());

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        add(btnPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveBtn);
    }

    private void populate() {
        titleField.setText(existingTask.getTitle());
        descField.setText(existingTask.getDescription() != null ? existingTask.getDescription() : "");
        priorityBox.setSelectedItem(existingTask.getPriority());
        categoryField.setText(existingTask.getCategory() != null ? existingTask.getCategory() : "");
        if (existingTask.getDueDate() != null) {
            dueDateField.setText(existingTask.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    private void save() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            titleField.requestFocus();
            return;
        }

        LocalDate dueDate = null;
        String dueDateText = dueDateField.getText().trim();
        if (!dueDateText.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dueDateText, DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date. Use format YYYY-MM-DD.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                dueDateField.requestFocus();
                return;
            }
        }

        Priority priority = (Priority) priorityBox.getSelectedItem();
        String category = categoryField.getText().trim();
        String description = descField.getText().trim();

        if (existingTask == null) {
            Task task = new Task(title, description.isEmpty() ? null : description, priority,
                                 category.isEmpty() ? null : category, dueDate);
            controller.addTask(task);
        } else {
            existingTask.setTitle(title);
            existingTask.setDescription(description.isEmpty() ? null : description);
            existingTask.setPriority(priority);
            existingTask.setCategory(category.isEmpty() ? null : category);
            existingTask.setDueDate(dueDate);
            controller.updateTask(existingTask);
        }
        dispose();
    }
}
