package com.studytracker.service;

import com.studytracker.model.Group;
import com.studytracker.model.Student;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

public class ReportService {
    private final StatisticsService statisticsService;
    private final String reportsDir;

    public ReportService(StatisticsService statisticsService, String reportsDir) {
        this.statisticsService = statisticsService;
        this.reportsDir = reportsDir;
    }

    public String exportFullReport() {
        try {
            Files.createDirectories(Path.of(reportsDir));
            String fileName = "report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
            Path path = Path.of(reportsDir, fileName);

            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(path))) {
                out.println("=== REPORT ===");
                out.println("Formed: " + LocalDateTime.now());
                out.println();

                for (Group group : statisticsService.getGroupRepository().findAll()) {
                    out.println("Group: " + group.getName() + " (#" + group.getId() + ")");
                    OptionalDouble groupAvg = statisticsService.averageForGroup(group.getId());
                    out.println(" Average score by group: " +
                            (groupAvg.isPresent() ? String.format("%.2f", groupAvg.getAsDouble()) : "no data"));

                    List<Student> students = statisticsService.getStudentRepository().findAll().stream()
                            .filter(s -> s.getGroupId() == group.getId())
                            .toList();

                    for (Student student : students) {
                        OptionalDouble avg = statisticsService.averageForStudent(student.getId());
                        out.println("    - " + student.getFullName() + ": " +
                                (avg.isPresent() ? String.format("%.2f", avg.getAsDouble()) : "no marks"));
                    }
                    out.println();
                }

                out.println("=== TOP5 students ===");
                for (Map.Entry<Student, Double> entry : statisticsService.topStudents(5)) {
                    out.printf("  %s — %.2f%n", entry.getKey().getFullName(), entry.getValue());
                }
                out.println();

                out.println("=== STUDENTS IN RISK ZONE(average score < 60) ===");
                List<Map.Entry<Student, Double>> risk = statisticsService.studentsAtRisk(60);
                if (risk.isEmpty()) {
                    out.println("  no students.");
                } else {
                    for (Map.Entry<Student, Double> entry : risk) {
                        out.printf("  %s — %.2f%n", entry.getKey().getFullName(), entry.getValue());
                    }
                }
            }
            return path.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new RuntimeException("failed to delete the report", e);
        }
    }
}