# AI Study Assistant

A console-based study management tool built with Java. Helps students organize tasks, track progress, and stay on top of deadlines with reminders and reports.

## Features

- **Manage Study Tasks** — Add, list, complete, and delete tasks with subject, priority, due date, and optional reminder time.
- **Smart Reminders** — On startup, displays tasks that are due today or overdue, sorted by priority.
- **Daily & Weekly Reports** — Generates detailed daily reports with completion stats, overdue items, per-subject breakdowns, and a weekly completion summary.
- **Search & Filter** — Find tasks by subject, by date, or filter to pending-only.
- **Persistent Storage** — All tasks are saved to a local file (`~/.studyassistant/tasks.txt`) and survive application restarts.
- **Priority System** — Tasks can be marked High (1), Medium (2), or Low (3) priority.

## Project Structure

```
ai-study-assistant/
  README.md
  src/com/studyassistant/
    StudyTask.java         — Data model: task fields, serialization/deserialization
    TaskStorage.java       — File-based persistence layer (load/save/search)
    ReminderManager.java   — Checks for upcoming and overdue task reminders
    ReportGenerator.java   — Builds daily and weekly study reports
    StudyAssistantApp.java — Main class with interactive console menu
```

## How to Run

1. Ensure you have **JDK 17+** installed.
2. Navigate to the `src` directory:
   ```
   cd ai-study-assistant/src
   ```
3. Compile:
   ```
   javac com/studyassistant/*.java
   ```
4. Run:
   ```
   java com.studyassistant.StudyAssistantApp
   ```

## Usage Walkthrough

1. **Add Study Task** — Enter subject, title, optional description, due date, reminder time, and priority level.
2. **List All Tasks** — View all tasks sorted by completion status and priority.
3. **Mark Task as Complete** — Check off tasks when done. Can also toggle back to incomplete.
4. **Delete a Task** — Remove a task permanently after confirmation.
5. **Show Reminders** — View all active (due/overdue) reminders.
6. **Daily Report** — See today's tasks, overdue items, completion stats, and per-subject breakdown.
7. **Weekly Summary** — View a compact 7-day completion summary.
8. **Search Tasks** — Filter by subject, date, or show only pending tasks.

## Data Storage

Tasks are stored as pipe-delimited text in `~/.studyassistant/tasks.txt`. Each line represents one task with all fields serialized. The file is automatically created on first run.

## Technical Highlights

- Pure Java — no external dependencies.
- Object-oriented design: model (`StudyTask`), persistence (`TaskStorage`), services (`ReminderManager`, `ReportGenerator`), UI (`StudyAssistantApp`).
- File-based persistence using `java.nio.file` for cross-platform compatibility.
- Uses modern Java `java.time` API for date/time handling.
- Priority-based sorting and filtering via Stream API.
