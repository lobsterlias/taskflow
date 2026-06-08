package com.taskflow.controller;

import com.taskflow.model.Task;
import com.taskflow.repository.TaskRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TaskController {
    private final TaskRepository repository;
    private List<Task> tasks;
    private final List<Runnable> changeListeners = new ArrayList<>();

    public TaskController() {
        repository = new TaskRepository();
        tasks = repository.loadAll();
    }

    public void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    private void notifyChange() {
        repository.saveAll(tasks);
        changeListeners.forEach(Runnable::run);
    }

    public void addTask(Task task) {
        tasks.add(task);
        notifyChange();
    }

    public void updateTask(Task updated) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(updated.getId())) {
                tasks.set(i, updated);
                break;
            }
        }
        notifyChange();
    }

    public void deleteTask(String id) {
        tasks.removeIf(t -> t.getId().equals(id));
        notifyChange();
    }

    public void toggleComplete(String id) {
        tasks.stream()
             .filter(t -> t.getId().equals(id))
             .findFirst()
             .ifPresent(t -> {
                 t.setCompleted(!t.isCompleted());
                 notifyChange();
             });
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getActiveTasks() {
        return tasks.stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());
    }

    public List<Task> getCompletedTasks() {
        return tasks.stream().filter(Task::isCompleted).collect(Collectors.toList());
    }

    public List<Task> getOverdueTasks() {
        return tasks.stream().filter(Task::isOverdue).collect(Collectors.toList());
    }

    public List<Task> searchTasks(String query) {
        String q = query.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(q)
                        || (t.getDescription() != null && t.getDescription().toLowerCase().contains(q))
                        || (t.getCategory() != null && t.getCategory().toLowerCase().contains(q)))
                .collect(Collectors.toList());
    }

    public List<Task> getSortedByPriority(List<Task> list) {
        return list.stream()
                .sorted(Comparator.comparingInt(t -> -t.getPriority().ordinal()))
                .collect(Collectors.toList());
    }

    public long countActive()      { return tasks.stream().filter(t -> !t.isCompleted()).count(); }
    public long countCompleted()   { return tasks.stream().filter(Task::isCompleted).count(); }
    public long countOverdue()     { return tasks.stream().filter(Task::isOverdue).count(); }
    public long countHighPriority(){ return tasks.stream().filter(t -> !t.isCompleted() && t.getPriority().ordinal() >= 2).count(); }
}
