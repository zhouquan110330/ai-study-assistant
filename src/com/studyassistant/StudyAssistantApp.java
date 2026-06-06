package com.studyassistant;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Main console application for the AI Study Assistant.
 * Provides an interactive interface for managing study tasks.
 */
public class StudyAssistantApp {
    private final TaskStorage storage;
    private final ReminderManager reminderManager;
    private final ReportGenerator reportGenerator;
    private final Scanner scanner;

    public StudyAssistantApp() {
        this.storage = new TaskStorage();
        this.reminderManager = new ReminderManager();
        this.reportGenerator = new ReportGenerator(storage);
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("========================================");
        System.out.println("      AI STUDY ASSISTANT v1.0           ");
        System.out.println("========================================");

        // Show reminders on startup
        reminderManager.showReminders(storage);

        while (true) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addStudyTask();
                case "2" -> listTasks();
                case "3" -> markTaskComplete();
                case "4" -> deleteTask();
                case "5" -> showReminders();
                case "6" -> reportGenerator.generateDailyReport();
                case "7" -> reportGenerator.generateWeeklyReport();
                case "8" -> searchTasks();
                case "9" -> {
                    System.out.println("Stay focused! Goodbye.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Add Study Task");
        System.out.println("2. List All Tasks");
        System.out.println("3. Mark Task as Complete");
        System.out.println("4. Delete a Task");
        System.out.println("5. Show Reminders");
        System.out.println("6. Daily Report");
        System.out.println("7. Weekly Summary");
        System.out.println("8. Search Tasks");
        System.out.println("9. Exit");
        System.out.print("Enter your choice: ");
    }

    private void addStudyTask() {
        System.out.println("\n--- Add New Study Task ---");

        System.out.print("Subject (e.g. Math, Physics): ");
        String subject = scanner.nextLine().trim();
        if (subject.isEmpty()) {
            System.out.println("Subject is required.");
            return;
        }

        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Title is required.");
            return;
        }

        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        LocalDate dueDate = promptForDate("Due date (yyyy-MM-dd) [default: today]: ");
        if (dueDate == null) dueDate = LocalDate.now();

        LocalTime reminderTime = promptForTime("Reminder time (HH:mm) [optional, press Enter to skip]: ");

        int priority = promptForPriority();

        StudyTask task = new StudyTask(subject, title, description, dueDate, reminderTime, priority);
        storage.addTask(task);
        System.out.println("Task added successfully! ID: " + task.getId());
    }

    private void listTasks() {
        List<StudyTask> tasks = storage.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks recorded yet.");
            return;
        }

        System.out.println("\n========== ALL STUDY TASKS ==========");
        tasks.sort(Comparator.comparing(StudyTask::isCompleted)
                .thenComparingInt(StudyTask::getPriority));
        for (StudyTask task : tasks) {
            System.out.println("  " + task);
        }
        System.out.println("======================================");

        long completed = tasks.stream().filter(StudyTask::isCompleted).count();
        System.out.printf("  %d/%d tasks completed (%.1f%%)%n%n",
                completed, tasks.size(),
                100.0 * completed / tasks.size());
    }

    private void markTaskComplete() {
        System.out.print("Enter task ID to mark as complete: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }

        StudyTask task = storage.getTask(id);
        if (task == null) {
            System.out.println("Task not found.");
            return;
        }

        if (task.isCompleted()) {
            System.out.print("Task is already completed. Mark as incomplete? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                storage.markCompleted(id, false);
                System.out.println("Task marked as incomplete.");
            }
        } else {
            storage.markCompleted(id, true);
            System.out.println("Task marked as complete! Well done!");
        }
    }

    private void deleteTask() {
        System.out.print("Enter task ID to delete: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }

        StudyTask task = storage.getTask(id);
        if (task == null) {
            System.out.println("Task not found.");
            return;
        }

        System.out.printf("Delete task \"%s - %s\"? (y/n): ", task.getSubject(), task.getTitle());
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            storage.removeTask(id);
            System.out.println("Task deleted.");
        }
    }

    private void showReminders() {
        reminderManager.showReminders(storage);
    }

    private void searchTasks() {
        System.out.println("\n--- Search Tasks ---");
        System.out.println("1. By subject");
        System.out.println("2. By date");
        System.out.println("3. Pending only");
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1" -> {
                System.out.print("Enter subject: ");
                String subject = scanner.nextLine().trim();
                List<StudyTask> results = storage.getTasksBySubject(subject);
                displaySearchResults(results, "subject: " + subject);
            }
            case "2" -> {
                LocalDate date = promptForDate("Enter date (yyyy-MM-dd): ");
                if (date == null) return;
                List<StudyTask> results = storage.getTasksByDate(date);
                displaySearchResults(results, "date: " + date);
            }
            case "3" -> {
                List<StudyTask> results = storage.getPendingTasks();
                displaySearchResults(results, "pending tasks");
            }
            default -> System.out.println("Invalid choice.");
        }
    }

    private void displaySearchResults(List<StudyTask> results, String criteria) {
        System.out.println("\n--- Results for " + criteria + " (" + results.size() + " found) ---");
        for (StudyTask t : results) {
            System.out.println("  " + t);
        }
        System.out.println();
    }

    private LocalDate promptForDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return null;
            try {
                return LocalDate.parse(input, DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use yyyy-MM-dd.");
            }
        }
    }

    private LocalTime promptForTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return null;
            try {
                return LocalTime.parse(input, DateTimeFormatter.ofPattern("HH:mm"));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time format. Use HH:mm (e.g. 14:30).");
            }
        }
    }

    private int promptForPriority() {
        while (true) {
            System.out.print("Priority (1=High, 2=Medium, 3=Low) [default: 2]: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return 2;
            try {
                int p = Integer.parseInt(input);
                if (p >= 1 && p <= 3) return p;
                System.out.println("Priority must be 1, 2, or 3.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number.");
            }
        }
    }

    public static void main(String[] args) {
        new StudyAssistantApp().run();
    }
}
