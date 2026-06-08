package com.taskflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Task {
    private String id;
    private String title;
    private String description;
    private Priority priority;
    private String category;
    private String dueDateStr;
    private String createdAtStr;
    private String completedAtStr;
    private boolean completed;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Task(String title, String description, Priority priority, String category, LocalDate dueDate) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.dueDateStr = dueDate != null ? dueDate.format(DATE_FMT) : null;
        this.createdAtStr = LocalDateTime.now().format(DATETIME_FMT);
        this.completed = false;
    }

    public String getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getDueDate() {
        return dueDateStr != null ? LocalDate.parse(dueDateStr, DATE_FMT) : null;
    }
    public void setDueDate(LocalDate date) {
        this.dueDateStr = date != null ? date.format(DATE_FMT) : null;
    }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) {
        this.completed = completed;
        this.completedAtStr = completed ? LocalDateTime.now().format(DATETIME_FMT) : null;
    }

    public LocalDateTime getCreatedAt() {
        return createdAtStr != null ? LocalDateTime.parse(createdAtStr, DATETIME_FMT) : null;
    }
    public LocalDateTime getCompletedAt() {
        return completedAtStr != null ? LocalDateTime.parse(completedAtStr, DATETIME_FMT) : null;
    }

    public boolean isOverdue() {
        if (completed || getDueDate() == null) return false;
        return LocalDate.now().isAfter(getDueDate());
    }

    public boolean isDueToday() {
        if (completed || getDueDate() == null) return false;
        return LocalDate.now().equals(getDueDate());
    }
}
