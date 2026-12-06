# GradeTrack Pro — Student Grade Tracker

A modern, desktop-based **Student Grade Management System** built in **Java (Swing)** for the **CodeAlpha Java Programming Internship**. Designed with clean Object-Oriented Programming (OOP) principles, `ArrayList` and array data structures, input validation, local serialization persistence, and a polished white-and-blue analytics dashboard.

---

## Table of Contents

- [Project Description](#project-description)
- [Features](#features)
- [Grading Scale](#grading-scale)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Screenshots](#screenshots)
- [Installation & Setup](#installation--setup)
- [How to Run the Application](#how-to-run-the-application)
- [Running Automated Tests](#running-automated-tests)
- [Future Improvements](#future-improvements)

---

## Project Description

**GradeTrack Pro** enables educators, coordinators, and students to register student records, enter marks across multiple customizable subjects, automatically compute totals, averages, highest/lowest scores, and letter grades, visualize class-wide performance on a real-time dashboard, and generate exportable student academic reports.

All records are automatically saved locally using Java Object Serialization (`data/students.dat`), ensuring data persists across application restarts.

---

## Features

### Student Management
- Add multiple students with a unique **Student ID** and **Full Name**.
- Enter marks for multiple customizable subjects (add/remove subjects dynamically).
- Live calculation preview while entering subject marks.
- View all registered students in a clean, styled directory table.
- Search students in real time by **Student ID** or **Name**.
- Update existing student information and subject marks.
- Delete individual student records (with confirmation prompt) or clear all records.

### Grade Calculation & Validation
- Automatically calculates **Total Marks**, **Average Percentage**, **Highest Mark**, and **Lowest Mark**.
- Validates that marks are numeric and strictly between `0` and `100`.
- Prevents duplicate Student IDs (case-insensitive) and duplicate subject names per student.
- Handles empty fields, invalid numeric inputs, and file I/O errors cleanly.

### Analytics Dashboard
- **Total Students** count.
- **Class Average** percentage and equivalent letter grade.
- **Highest Student Average** with top performer details.
- **Lowest Student Average** with student details.
- **Passed Students** count and pass rate percentage.
- **Failed Students** count and fail rate percentage.
- Custom Java2D **Grade Distribution Chart** (`A+` to `F`) and sorted **Class Performance Leaderboard**.

### Student Academic Reports
- Complete student identity and result status summary (`PASSED` / `FAILED`).
- Subject-by-subject marks table with visual progress bars and subject grades.
- Formatted plain-text official academic report preview.
- One-click **Export Report (`.txt`)** and **Print Report** support.

---

## Grading Scale

| Grade | Percentage Range | Result Status |
| :---: | :---: | :---: |
| **A+** | 90 – 100 | Passed |
| **A** | 80 – 89.99 | Passed |
| **B** | 70 – 79.99 | Passed |
| **C** | 60 – 69.99 | Passed |
| **D** | 40 – 59.99 | Passed |
| **F** | Below 40 | Failed |

---

## Technology Stack

- **Language:** Java (JDK 17 or later)
- **GUI Framework:** Java Swing & Java2D
- **Core Concepts:** Object-Oriented Programming (Encapsulation, Modularity, Serialization)
- **Data Structures:** `ArrayList`, Primitive & Object Arrays
- **Persistence:** Java File I/O & Object Serialization (`ObjectOutputStream` / `ObjectInputStream`)
- **IDE Compatibility:** VS Code, IntelliJ IDEA, Eclipse

---

## Project Structure

```text
CodeAlpha_StudentGradeTracker/
│
├── src/
│   ├── Main.java               # Application entry point, sidebar navigation, main frame
│   ├── Student.java            # Student & SubjectMark domain models (Serializable)
│   ├── GradeCalculator.java    # Grade computation, validation, and class statistics
│   ├── StudentManager.java     # ArrayList CRUD manager, search, serialization, report export
│   ├── Dashboard.java          # KPI cards, Java2D grade distribution chart, leaderboard
│   ├── StudentForm.java        # Add/Update student form & searchable student directory
│   ├── ReportPanel.java        # Individual student transcript view, print & export
│   └── UITheme.java            # Modern white/blue theme, custom Swing components & renderers
│
├── test/
│   └── StudentGradeTrackerTest.java  # Automated unit & integration test suite
│
├── data/
│   └── .gitkeep                # Local storage folder (students.dat generated at runtime)
│
├── .gitignore
└── README.md
```

---

## Screenshots

> Add screenshots of your running application here before pushing to GitHub (e.g., store images in a `docs/screenshots/` folder):

- **Dashboard Overview:** *KPI cards, grade distribution chart, and class leaderboard*
- **Manage Students:** *Add/Update student form with dynamic subjects and searchable directory*
- **Student Academic Report:** *Subject breakdown, performance bars, and exportable transcript*

---

## Installation & Setup

### Prerequisites
- **Java Development Kit (JDK) 17 or later** installed and added to your system `PATH`.
  Verify installation:
  ```bash
  java -version
  javac -version
  ```

### Clone the Repository
```bash
git clone https://github.com/<your-username>/CodeAlpha_StudentGradeTracker.git
cd CodeAlpha_StudentGradeTracker
```

---

## How to Run the Application

### Option 1: Using Terminal / Command Prompt

1. **Compile the source files:**
   ```bash
   mkdir out
   javac -d out src/*.java
   ```
   *(On Windows PowerShell, use `New-Item -ItemType Directory -Force -Path out | Out-Null; javac -d out src/*.java`)*

2. **Run the application:**
   ```bash
   java -cp out Main
   ```

3. **Explore quickly:** Click **"Load Sample Data"** on the Dashboard to populate 6 sample student records immediately, or click **"+ Add Student"** to enter your own records.

### Option 2: Using an IDE (VS Code, IntelliJ IDEA, or Eclipse)
- **VS Code:** Open the `CodeAlpha_StudentGradeTracker` folder, ensure the *Extension Pack for Java* is installed, open `src/Main.java`, and click **Run**.
- **IntelliJ IDEA:** Open the project folder, mark `src/` as **Sources Root** (if not detected automatically), and run `Main.java`.
- **Eclipse:** Create/import a Java Project pointing to this folder with `src` as the source folder, then run `Main.java` as a **Java Application**.

---

## Running Automated Tests

Compile both `src/` and `test/` and run the standalone test suite (no external JUnit JARs required):

```bash
javac -d out src/*.java test/StudentGradeTrackerTest.java
java -cp out StudentGradeTrackerTest
```

The test suite verifies:
- Grade calculations & boundary rules (`A+` through `F`)
- Invalid mark (`< 0`, `> 100`, `NaN`) & empty field rejection
- Multi-student class averages, highest/lowest averages, pass/fail counts
- Duplicate Student ID prevention (add and update)
- Search, update, and delete operations
- Local file serialization save/load persistence
- Clean report formatting & file export
- Swing UI panels & main frame initialization

---

## Future Improvements

- Export class-wide analytics and student rosters to CSV / PDF format.
- Add semester/term filtering and GPA (4.0 / 10.0 scale) calculation options.
- Support sorting and column-level filtering in the Student Directory table.
- Add optional Dark Mode theme toggle in the sidebar.
- Integrate SQLite or MySQL database backend for multi-user environments.

---

**Developed as part of the CodeAlpha Java Programming Internship.**

