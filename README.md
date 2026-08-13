# StudyTracker

A console-based Java application for tracking student academic performance: groups, students, courses, grades, statistics, and reports. Data is stored in plain-text CSV files, so no database is required.

## Features

- **Groups** — create, list, edit, delete
- **Students** — list all, filter by group, search by first/last name, full CRUD
- **Courses** — name, instructor, credits/hours, full CRUD
- **Grades** — value (0–100), date, type (exam, test, homework, lab), full CRUD
- **Statistics**
  - average grade for a student / course / group
  - top-N students by average grade
  - students at risk (average grade below a threshold)
  - export a full report to a file

## Requirements

- JDK 19+
- Maven

## Project structure

```
studytracker/
├── pom.xml
└── src/main/java/com/studytracker/
    ├── Main.java                  # entry point
    ├── console/
    │   ├── ConsoleApp.java        # menu and user interaction logic
    │   └── InputUtil.java         # user input reading and validation
    ├── model/                     # domain entities
    │   ├── Student.java
    │   ├── Group.java
    │   ├── Course.java
    │   ├── Grade.java
    │   └── GradeType.java
    ├── repository/                # CSV-backed data storage
    │   ├── FileRepository.java    # base class (line read/write, ';' delimiter)
    │   ├── StudentRepository.java
    │   ├── GroupRepository.java
    │   ├── CourseRepository.java
    │   └── GradeRepository.java
    └── service/                   # business logic and validation
        ├── StudentService.java
        ├── GroupService.java
        ├── CourseService.java
        ├── GradeService.java
        ├── StatisticsService.java
        ├── ReportService.java
        └── ValidationException.java
```

## Data storage

On first run, the application automatically creates a directory and CSV files:

```
src/main/resources/data/
├── groups.csv
├── students.csv
├── courses.csv
├── grades.csv
└── reports/        # exported reports are saved here
```

Each line in a file is one record, with fields separated by `;`. Files are loaded on startup and rewritten on every change, so data persists between runs without a separate "save" command.

## Running the app

Build and run with Maven (the project has no `exec`/`shade` plugin configured, so compiling and running manually is simplest):

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.studytracker.Main"
```

Or without the `exec` plugin:

```bash
mvn compile
java -cp target/classes com.studytracker.Main
```

## Usage

On launch, the main menu is displayed:

```
1. Groups
2. Students
3. Courses
4. Grades
5. Statistics and reports
0. Exit
```

Pick an option by number and follow the prompts. Each section (groups, students, courses, grades) supports viewing, adding, editing, and deleting; the "Statistics and reports" section computes averages, ranks top-N students, flags at-risk students, and exports a full report to a file.

## Error handling

Invalid input (e.g. a grade outside 0–100, or a nonexistent group ID) triggers a `ValidationException`; the error message is printed to the console and the application keeps running rather than crashing.
