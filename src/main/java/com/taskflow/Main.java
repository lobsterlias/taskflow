package com.taskflow;

import com.formdev.flatlaf.FlatDarkLaf;
import com.taskflow.controller.TaskController;
import com.taskflow.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            FlatDarkLaf.setup();
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
        } catch (Exception e) {
            System.err.println("Could not apply look and feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            TaskController controller = new TaskController();
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}
