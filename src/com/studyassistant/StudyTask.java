package com.studyassistant;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single study task with scheduling and completion tracking.
 */
public class StudyTask {
    private static int nextId = 1;

    private final int id;
    private final String subject;
    private final String title;
    private final String description;
    private final LocalDate dueDate;
    private final LocalTime reminderTime;
    private final int priority; // 1=High, 2=Medium, 3=Low
    private boolean completed;

    public StudyTask(String subject, String title, String description,
                     LocalDate dueDate, LocalTime reminderTime, int priority) {
        this.id = nextId++;
        this.subject = subject;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.reminderTime = reminderTime;
        this.priority = priority;
        this.completed = false;
    }

    // --- Getters and setters ---

    public int getId() { return id; }
    public String getSubject() { return subject; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalTime getReminderTime() { return reminderTime; }
    public int getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getPriorityLabel() {
        return switch (priority) {
            case 1 -> "HIGH";
            case 2 -> "MEDIUM";
            default -> "LOW";
        };
    }

    /** Serializes this task to a line for file storage. */
    public String toFileString() {
        DateTimeFormatter dateFmt = DateTimeFormatter.ISO_LOCAL_DATE;
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
        return String.join("|",
                String.valueOf(id),
                subject,
                title,
                description.replace("|", "\\|"),
                dueDate.format(dateFmt),
                reminderTime != null ? reminderTime.format(timeFmt) : "",
                String.valueOf(priority),
                String.valueOf(completed)
        );
    }

    /** Deserializes a task from a line read from file storage. */
    public static StudyTask fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        int id = Integer.parseInt(parts[0]);
        String subject = parts[1];
        String title = parts[2];
        String description = parts[3].replace("\\|", "|");
        LocalDate dueDate = LocalDate.parse(parts[4], DateTimeFormatter.ISO_LOCAL_DATE);
        LocalTime reminderTime = parts[5].isEmpty() ? null
                : LocalTime.parse(parts[5], DateTimeFormatter.ofPattern("HH:mm"));
        int priority = Integer.parseInt(parts[6]);
        boolean completed = Boolean.parseBoolean(parts[7]);

        StudyTask task = new StudyTask(subject, title, description, dueDate, reminderTime, priority);
        // Restore the original ID instead of auto-generating a new one
        // We use reflection-style hack: reset static counter and restore ID
        task.restoreId(id);
        task.setCompleted(completed);
        return task;
    }

    /** Restores the original ID from file (internal use). */
    private void restoreId(int originalId) {
        try {
            java.lang.reflect.Field field = StudyTask.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(this, originalId);
            // Ensure nextId is beyond this restored ID
            if (originalId >= nextId) {
                java.lang.reflect.Field nextIdField = StudyTask.class.getDeclaredField("nextId");
                nextIdField.setAccessible(true);
                nextIdField.set(null, originalId + 1);
            }
        } catch (ReflectiveOperationException e) {
            // Fallback: keep auto-generated ID
        }
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s | Due: %s | Reminder: %s | %s %s",
                id, subject, title, getPriorityLabel(),
                dueDate, reminderTime != null ? reminderTime : "none",
                completed ? "[DONE]" : "[PENDING]",
                description.isEmpty() ? "" : "| " + description);
    }
}
