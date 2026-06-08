# TaskFlow — Task Manager

A modern desktop task management application built with **Java Swing** and a clean **MVC architecture**. Features a dark UI powered by FlatLaf, JSON-based data persistence, real-time search, and priority-based task organization.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.9-blue?logo=apachemaven)
![FlatLaf](https://img.shields.io/badge/FlatLaf-3.4-blueviolet)
![License](https://img.shields.io/badge/license-MIT-green)

## Features

- **Dashboard** — live stats for Active, Completed, Overdue, and High-Priority tasks
- **CRUD** — add, edit, delete, and toggle tasks complete
- **Priority system** — Low / Medium / High / Critical with color-coded indicators
- **Categories** — tag tasks with custom categories (Work, Personal, Study, etc.)
- **Due dates** — overdue and due-today tasks are highlighted automatically
- **Search** — instant full-text search across title, description, and category
- **Filter tabs** — switch between All, Active, Completed, and Overdue views
- **Persistence** — tasks are saved as JSON to `~/.taskflow/tasks.json`
- **Dark theme** — FlatDarkLaf with custom accent colors

## Architecture

```
com.taskflow/
├── Main.java                   # Entry point, configures look-and-feel
├── model/
│   ├── Task.java               # Domain model (title, priority, due date, …)
│   └── Priority.java           # Enum with display name and accent color
├── repository/
│   └── TaskRepository.java     # Gson-based JSON serialization / deserialization
├── controller/
│   └── TaskController.java     # Business logic, observer pattern for UI updates
└── ui/
    ├── MainFrame.java          # Root window (header + stats + task list)
    ├── StatsBar.java           # Four stat cards at the top
    ├── TaskListPanel.java      # Filter tabs + scrollable task list
    ├── TaskCard.java           # Individual task row with actions
    └── AddEditTaskDialog.java  # Modal dialog for creating / editing tasks
```

**Patterns used:** MVC, Observer (change listeners), Repository

## Getting Started

### Prerequisites
- JDK 11 or higher
- Maven 3.6+

### Build & Run

```bash
# Clone the repo
git clone https://github.com/eliasayad0/taskflow.git
cd taskflow

# Build a fat JAR
mvn package

# Run
java -jar target/taskflow-1.0.0.jar
```

### Tech Stack

| Dependency | Purpose |
|---|---|
| [FlatLaf 3.4](https://www.formdev.com/flatlaf/) | Modern dark look-and-feel for Swing |
| [Gson 2.10](https://github.com/google/gson) | JSON serialization for data persistence |
| Maven Shade Plugin | Single executable fat JAR |

## License

MIT
