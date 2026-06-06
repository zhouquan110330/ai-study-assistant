package com.studyassistant;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Generates daily and summary study reports based on task data.
 */
public class ReportGenerator {
    private final TaskStorage storage;

    public ReportGenerator(TaskStorage storage) {
        this.storage = storage;
    }

    /** Generates a report of today's tasks: pending, completed, and overdue. */
    public void generateDailyReport() {
        LocalDate today = LocalDate.now();
        List<StudyTask> todayTasks = storage.getTasksByDate(today);
        List<StudyTask> overdue = storage.getAllTasks().stream()
                .filter(t -> !t.isCompleted() && t.getDueDate().isBefore(today))
                .sorted(Comparator.comparingInt(StudyTask::getPriority))
                .toList();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");

        System.out.println("\n========================================");
        System.out.println("   DAILY STUDY REPORT - " + today.format(fmt));
        System.out.println("========================================");

        // Tasks due today
        System.out.println("\n--- Tasks Due Today (" + todayTasks.size() + ") ---");
        if (todayTasks.isEmpty()) {
            System.out.println("  No tasks scheduled for today.");
        } else {
            long completed = todayTasks.stream().filter(StudyTask::isCompleted).count();
            for (StudyTask t : todayTasks) {
                String status = t.isCompleted() ? "[DONE]" : "[PENDING]";
                System.out.printf("  %s %s | %s | %s%n", status, t.getSubject(), t.getTitle(), t.getPriorityLabel());
            }
            System.out.printf("\n  Progress: %d/%d completed%n", completed, todayTasks.size());
        }

        // Overdue tasks
        System.out.println("\n--- Overdue Tasks (" + overdue.size() + ") ---");
        if (overdue.isEmpty()) {
            System.out.println("  No overdue tasks. Keep it up!");
        } else {
            for (StudyTask t : overdue) {
                System.out.printf("  [OVERDUE] %s | %s | Due: %s | %s%n",
                        t.getSubject(), t.getTitle(), t.getDueDate(), t.getPriorityLabel());
            }
        }

        // Overall stats
        List<StudyTask> all = storage.getAllTasks();
        long totalCompleted = all.stream().filter(StudyTask::isCompleted).count();
        long totalPending = all.size() - totalCompleted;

        System.out.println("\n--- Overall Statistics ---");
        System.out.printf("  Total tasks: %d%n", all.size());
        System.out.printf("  Completed:   %d (%.1f%%)%n", totalCompleted,
                all.isEmpty() ? 0 : 100.0 * totalCompleted / all.size());
        System.out.printf("  Pending:     %d%n", totalPending);

        // Per-subject breakdown
        System.out.println("\n--- Subject Breakdown ---");
        Map<String, long[]> bySubject = new LinkedHashMap<>();
        for (StudyTask t : all) {
            bySubject.computeIfAbsent(t.getSubject(), k -> new long[2]);
            if (t.isCompleted()) bySubject.get(t.getSubject())[0]++;
            else bySubject.get(t.getSubject())[1]++;
        }
        for (Map.Entry<String, long[]> entry : bySubject.entrySet()) {
            long[] counts = entry.getValue();
            System.out.printf("  %-15s Done: %d | Pending: %d%n", entry.getKey(), counts[0], counts[1]);
        }

        System.out.println("========================================\n");
    }

    /** Generates a compact weekly summary. */
    public void generateWeeklyReport() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);

        List<StudyTask> weekTasks = storage.getAllTasks().stream()
                .filter(t -> !t.getDueDate().isBefore(weekAgo) && !t.getDueDate().isAfter(today))
                .toList();

        long completed = weekTasks.stream().filter(StudyTask::isCompleted).count();

        System.out.println("\n========== WEEKLY SUMMARY ==========");
        System.out.printf("  Period: %s to %s%n", weekAgo, today);
        System.out.printf("  Tasks due this week: %d%n", weekTasks.size());
        System.out.printf("  Completed: %d%n", completed);
        System.out.printf("  Completion rate: %.1f%%%n",
                weekTasks.isEmpty() ? 0 : 100.0 * completed / weekTasks.size());
        System.out.println("=====================================\n");
    }
}
