package com.studytracker.console;

import com.studytracker.model.*;
import com.studytracker.repository.*;
import com.studytracker.service.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Scanner;

public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private final InputUtil in = new InputUtil(scanner);

    private final GroupRepository groupRepository = new GroupRepository("src/main/resources/data/groups.csv");
    private final StudentRepository studentRepository = new StudentRepository("src/main/resources/data/students.csv");
    private final CourseRepository courseRepository = new CourseRepository("src/main/resources/data/courses.csv");
    private final GradeRepository gradeRepository = new GradeRepository("src/main/resources/data/grades.csv");

    private final GroupService groupService = new GroupService(groupRepository, studentRepository);
    private final StudentService studentService = new StudentService(studentRepository, groupRepository, gradeRepository);
    private final CourseService courseService = new CourseService(courseRepository, gradeRepository);
    private final GradeService gradeService = new GradeService(gradeRepository, studentRepository, courseRepository);
    private final StatisticsService statisticsService =
            new StatisticsService(studentRepository, courseRepository, gradeRepository, groupRepository);
    private final ReportService reportService = new ReportService(statisticsService, "src/main/resources/data/reports");

    public void run() {
        System.out.println("=== Student performance monitoring system ===");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = in.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> groupsMenu();
                    case 2 -> studentsMenu();
                    case 3 -> coursesMenu();
                    case 4 -> gradesMenu();
                    case 5 -> statsMenu();
                    case 0 -> running = false;
                    default -> System.out.println("No option like that");
                }
            } catch (ValidationException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        System.out.println("All data is saved in files. Good bye!");
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("1. Groups");
        System.out.println("2. Students");
        System.out.println("3. Subjects");
        System.out.println("4. Marks");
        System.out.println("5. Statistics and Reports");
        System.out.println("0. Exit");
    }

    // ---------------------------------------------------------------- GROUPS
    private void groupsMenu() {
        System.out.println("\n-- Groups --");
        System.out.println("1. Lists of groups");
        System.out.println("2. Add a group");
        System.out.println("3. edit a group");
        System.out.println("4. delete a group");
        int choice = in.readInt("Choose an option: ");
        switch (choice) {
            case 1 -> groupService.findAll().forEach(System.out::println);
            case 2 -> {
                String name = in.readLine("The name of the group: ");
                Group g = groupService.create(name);
                System.out.println("Created: " + g);
            }
            case 3 -> {
                int id = in.readInt("ID of the group: ");
                String name = in.readLine("New name of the group: ");
                groupService.update(id, name);
                System.out.println("The group has been updated.");
            }
            case 4 -> {
                int id = in.readInt("ID of the group: ");
                if (in.confirm("Are you sure #" + id + "?")) {
                    groupService.delete(id);
                    System.out.println("Group has been deleted.");
                }
            }
            default -> System.out.println("No option like that.");
        }
    }

    // -------------------------------------------------------------- STUDENTS
    private void studentsMenu() {
        System.out.println("\n-- Groups --");
        System.out.println("1. Lists of students");
        System.out.println("2. Students by group");
        System.out.println("3. Search by name/surname");
        System.out.println("4. Add a student");
        System.out.println("5. Edit a student");
        System.out.println("6. Delete a student");
        int choice = in.readInt("Choose an option: ");
        switch (choice) {
            case 1 -> studentService.findAll().forEach(System.out::println);
            case 2 -> {
                int groupId = in.readInt("ID of the group: ");
                studentService.findByGroup(groupId).forEach(System.out::println);
            }
            case 3 -> {
                String q = in.readLine("Enter a part of the name/surname: ");
                studentService.searchByName(q).forEach(System.out::println);
            }
            case 4 -> {
                String first = in.readLine("Name: ");
                String last = in.readLine("Surname: ");
                int groupId = in.readInt("ID of the group: ");
                String email = in.readLine("Email: ");
                Student s = studentService.create(first, last, groupId, email);
                System.out.println("Created: " + s);
            }
            case 5 -> {
                int id = in.readInt("ID of the student: ");
                String first = in.readLine("New name: ");
                String last = in.readLine("New surname: ");
                int groupId = in.readInt("New ID of the group: ");
                String email = in.readLine("New email: ");
                studentService.update(id, first, last, groupId, email);
                System.out.println("The student has been updated.");
            }
            case 6 -> {
                int id = in.readInt("ID of the student: ");
                if (in.confirm("Are you sure to delete the student #" + id + "?")) {
                    studentService.delete(id);
                    System.out.println("The student has been deleted.");
                }
            }
            default -> System.out.println("No option like that.");
        }
    }

    // --------------------------------------------------------------- COURSES
    private void coursesMenu() {
        System.out.println("\n-- Courses --");
        System.out.println("1. Lists of courses");
        System.out.println("2. Add a course");
        System.out.println("3. Edit a course");
        System.out.println("4. Delete a course");
        int choice = in.readInt("Choose an option: ");
        switch (choice) {
            case 1 -> courseService.findAll().forEach(System.out::println);
            case 2 -> {
                String name = in.readLine("The name of the course: ");
                String teacher = in.readLine("Teacher of the course: ");
                int credits = in.readInt("Credits/hours (1-30): ");
                Course c = courseService.create(name, teacher, credits);
                System.out.println("Created: " + c);
            }
            case 3 -> {
                int id = in.readInt("ID of the course: ");
                String name = in.readLine("New name: ");
                String teacher = in.readLine("New teacher of the course: ");
                int credits = in.readInt("New credits/hours (1-30): ");
                courseService.update(id, name, teacher, credits);
                System.out.println("The course has been updated.");
            }
            case 4 -> {
                int id = in.readInt("ID of the course: ");
                if (in.confirm("Are you sure to delete the course #" + id + "?")) {
                    courseService.delete(id);
                    System.out.println("The course has been deleted.");
                }
            }
            default -> System.out.println("No  option like that.");
        }
    }

    // ---------------------------------------------------------------- GRADES
    private void gradesMenu() {
        System.out.println("\n-- Marks --");
        System.out.println("1. All of the marks");
        System.out.println("2. The marks of specific student");
        System.out.println("3. Add a mark");
        System.out.println("4. Edit a mark (value)");
        System.out.println("5. Delete a mark (value)");
        int choice = in.readInt("Choose an option: ");
        switch (choice) {
            case 1 -> gradeService.findAll().forEach(System.out::println);
            case 2 -> {
                int studentId = in.readInt("ID of the student: ");
                gradeService.findByStudent(studentId).forEach(System.out::println);
            }
            case 3 -> {
                int studentId = in.readInt("ID of the student: ");
                int courseId = in.readInt("ID of  the course: ");
                int value = in.readInt("Mark (0-100): ");
                LocalDate date = in.readDate("Date", LocalDate.now());
                System.out.println("Type: 1-Exam 2-Credit 3-HW 4-Labotary");
                int typeIdx = in.readInt("Choose a type: ");
                GradeType type = GradeType.fromDisplayIndex(typeIdx);
                Grade grade = gradeService.create(studentId, courseId, value, date, type);
                System.out.println("Added: " + grade);
            }
            case 4 -> {
                int id = in.readInt("ID of the mark: ");
                int value = in.readInt("New value (0-100): ");
                gradeService.update(id, value);
                System.out.println("The mark was successfully updated.");
            }
            case 5 -> {
                int id = in.readInt("ID of the mark: ");
                if (in.confirm("Are you sure to delete the mark #" + id + "?")) {
                    gradeService.delete(id);
                    System.out.println("The mark was successfully removed.");
                }
            }
            default -> System.out.println("No option like that.");
        }
    }

    // ----------------------------------------------------------- STATISTICS
    private void statsMenu() {
        System.out.println("\n-- Statistics and reports --");
        System.out.println("1. Average score of the student ");
        System.out.println("2. Average score by course");
        System.out.println("3. Average score by group");
        System.out.println("4. Top students");
        System.out.println("5. Students at risk (average score < threshold)");
        System.out.println("6. Export full report to file");
        int choice = in.readInt("Choose an option: ");
        switch (choice) {
            case 1 -> {
                int id = in.readInt("ID of the student: ");
                printAverage(statisticsService.averageForStudent(id));
            }
            case 2 -> {
                int id = in.readInt("ID of the course: ");
                printAverage(statisticsService.averageForCourse(id));
            }
            case 3 -> {
                int id = in.readInt("ID of the group: ");
                printAverage(statisticsService.averageForGroup(id));
            }
            case 4 -> {
                int n = in.readInt("How many students to show: ");
                List<Map.Entry<Student, Double>> top = statisticsService.topStudents(n);
                if (top.isEmpty()) {
                    System.out.println("No data.");
                }
                int rank = 1;
                for (Map.Entry<Student, Double> e : top) {
                    System.out.printf("%d. %s — %.2f%n", rank++, e.getKey().getFullName(), e.getValue());
                }
            }
            case 5 -> {
                int threshold = in.readInt("Threshold of the average score: ");
                List<Map.Entry<Student, Double>> risk = statisticsService.studentsAtRisk(threshold);
                if (risk.isEmpty()) {
                    System.out.println("No students like that.");
                }
                for (Map.Entry<Student, Double> e : risk) {
                    System.out.printf("%s — %.2f%n", e.getKey().getFullName(), e.getValue());
                }
            }
            case 6 -> {
                String path = reportService.exportFullReport();
                System.out.println("The report has been saved: " + path);
            }
            default -> System.out.println("No option like that.");
        }
    }

    private void printAverage(OptionalDouble avg) {
        System.out.println(avg.isPresent() ? String.format("Average score: %.2f", avg.getAsDouble()) : "No data.");
    }
}