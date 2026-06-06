package com.studyassistant;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * Checks for tasks with upcoming or overdue reminders.
 * Compares task due dates and reminder times against the current date/time.
 */
public class ReminderManager {

    /**
     * Returns tasks that have a reminder set and are due today (or overdue)
     * but not yet completed, sorted by priority.
     */
    public List<StudyTask> getActiveReminders(TaskStorage storage) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        return storage.getAllTasks().stream()
                .filter(t -> !t.isCompleted())
                .filter(t -> t.getReminderTime() != null)
                .filter(t -> t.getDueDate().isBefore(today)
                        || (t.getDueDate().isEqual(today) && t.getReminderTime().isBefore(now)))
                .sorted(Comparator.comparingInt(StudyTask::getPriority))
                .toList();
    }

    /** Shows a formatted reminder summary. */
    public void showReminders(TaskStorage storage) {
        List<StudyTask> reminders = getActiveReminders(storage);
        System.out.println("\n========== REMINDERS ==========");
        if (reminders.isEmpty()) {
            System.out.println("No pending reminders. Great job!");
        } else {
            for (StudyTask task : reminders) {
                String overdue = task.getDueDate().isBefore(LocalDate.now()) ? " [OVERDUE!]" : "";
                System.out.printf("  [%d] %s - %s (Due: %s)%s%n",
                        task.getId(), task.getSubject(), task.getTitle(),
                        task.getDueDate(), overdue);
            }
        }
        System.out.println("===============================\n");
    }
}
