package com.studyassistant;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Handles persistent storage of study tasks using a local text file.
 * Tasks are serialized/deserialized as pipe-delimited lines.
 */
public class TaskStorage {
    private static final String STORAGE_DIR = System.getProperty("user.home") + "/.studyassistant";
    private static final String TASKS_FILE = STORAGE_DIR + "/tasks.txt";

    private final List<StudyTask> tasks = new ArrayList<>();

    public TaskStorage() {
        ensureStorageExists();
        loadTasks();
    }

    private void ensureStorageExists() {
        try {
            Files.createDirectories(Path.of(STORAGE_DIR));
            if (!Files.exists(Path.of(TASKS_FILE))) {
                Files.createFile(Path.of(TASKS_FILE));
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not create storage directory. " + e.getMessage());
        }
    }

    /** Loads all tasks from the file into memory. */
    private void loadTasks() {
        tasks.clear();
        try {
            List<String> lines = Files.readAllLines(Path.of(TASKS_FILE));
            for (String line : lines) {
                if (line.isBlank()) continue;
                try {
                    tasks.add(StudyTask.fromFileString(line));
                } catch (Exception e) {
                    System.err.println("Skipping malformed task line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load tasks. " + e.getMessage());
        }
    }

    /** Writes all tasks back to the file. */
    public void saveTasks() {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(TASKS_FILE))) {
            for (StudyTask task : tasks) {
                writer.write(task.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }

    public void addTask(StudyTask task) {
        tasks.add(task);
        saveTasks();
    }

    public void removeTask(int taskId) {
        tasks.removeIf(t -> t.getId() == taskId);
        saveTasks();
    }

    public StudyTask getTask(int taskId) {
        return tasks.stream().filter(t -> t.getId() == taskId).findFirst().orElse(null);
    }

    public List<StudyTask> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<StudyTask> getTasksByDate(LocalDate date) {
        return tasks.stream()
                .filter(t -> t.getDueDate().equals(date))
                .sorted(Comparator.comparingInt(StudyTask::getPriority))
                .toList();
    }

    public List<StudyTask> getTasksBySubject(String subject) {
        return tasks.stream()
                .filter(t -> t.getSubject().equalsIgnoreCase(subject))
                .toList();
    }

    public List<StudyTask> getPendingTasks() {
        return tasks.stream()
                .filter(t -> !t.isCompleted())
                .sorted(Comparator.comparingInt(StudyTask::getPriority))
                .toList();
    }

    public void markCompleted(int taskId, boolean completed) {
        StudyTask task = getTask(taskId);
        if (task != null) {
            task.setCompleted(completed);
            saveTasks();
        }
    }

    /** Returns all unique subjects across tasks. */
    public Set<String> getAllSubjects() {
        Set<String> subjects = new LinkedHashSet<>();
        for (StudyTask t : tasks) {
            subjects.add(t.getSubject());
        }
        return subjects;
    }
}
