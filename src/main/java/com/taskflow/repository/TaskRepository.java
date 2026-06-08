package com.taskflow.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + ".taskflow";
    private static final String DATA_FILE = DATA_DIR + File.separator + "tasks.json";
    private final Gson gson;

    public TaskRepository() {
        gson = new GsonBuilder().setPrettyPrinting().create();
        ensureDataDir();
    }

    private void ensureDataDir() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    public List<Task> loadAll() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return getSampleTasks();
        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<Task>>() {}.getType();
            List<Task> tasks = gson.fromJson(reader, listType);
            return tasks != null ? tasks : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Failed to load tasks: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void saveAll(List<Task> tasks) {
        try (Writer writer = new FileWriter(DATA_FILE)) {
            gson.toJson(tasks, writer);
        } catch (IOException e) {
            System.err.println("Failed to save tasks: " + e.getMessage());
        }
    }

    private List<Task> getSampleTasks() {
        List<Task> samples = new ArrayList<>();
        samples.add(new Task("Complete project documentation", "Write comprehensive docs for all API endpoints and data models", Priority.HIGH, "Work", LocalDate.now().plusDays(2)));
        samples.add(new Task("Review pull requests", "Review feature branch before merging to main", Priority.CRITICAL, "Work", LocalDate.now()));
        samples.add(new Task("Schedule team standup", "Set up recurring meeting for sprint planning", Priority.MEDIUM, "Work", LocalDate.now().plusDays(5)));
        samples.add(new Task("Read Clean Code chapters 4-6", "Focus on functions and comments sections", Priority.MEDIUM, "Study", LocalDate.now().plusDays(7)));
        samples.add(new Task("Buy groceries", "Milk, eggs, bread, coffee", Priority.LOW, "Personal", LocalDate.now().plusDays(1)));
        samples.add(new Task("Update portfolio website", "Add TaskFlow project with screenshots and tech stack", Priority.HIGH, "Personal", LocalDate.now().plusDays(10)));

        Task done = new Task("Set up development environment", "Install JDK 21, Maven, and IDE plugins", Priority.LOW, "Work", null);
        done.setCompleted(true);
        samples.add(done);

        return samples;
    }
}
