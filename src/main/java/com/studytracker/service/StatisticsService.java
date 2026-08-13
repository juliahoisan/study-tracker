package com.studytracker.service;

import com.studytracker.model.*;
import com.studytracker.repository.*;

import java.util.*;
import java.util.stream.Collectors;

public class StatisticsService {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final GradeRepository gradeRepository;
    private final GroupRepository groupRepository;

    public StatisticsService(StudentRepository studentRepository, CourseRepository courseRepository,
                             GradeRepository gradeRepository, GroupRepository groupRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.gradeRepository = gradeRepository;
        this.groupRepository = groupRepository;
    }

    public OptionalDouble averageForStudent(int studentId) {
        return gradeRepository.findByStudentId(studentId).stream().mapToInt(Grade::getValue).average();
    }

    public OptionalDouble averageForCourse(int courseId) {
        return gradeRepository.findByCourseId(courseId).stream().mapToInt(Grade::getValue).average();
    }

    public OptionalDouble averageForGroup(int groupId) {
        Set<Integer> studentIds = studentRepository.findAll().stream()
                .filter(s -> s.getGroupId() == groupId)
                .map(Student::getId)
                .collect(Collectors.toSet());
        return gradeRepository.findAll().stream()
                .filter(g -> studentIds.contains(g.getStudentId()))
                .mapToInt(Grade::getValue)
                .average();
    }

    public List<Map.Entry<Student, Double>> topStudents(int n) {
        return studentRepository.findAll().stream()
                .map(s -> Map.entry(s, averageForStudent(s.getId())))
                .filter(e -> e.getValue().isPresent())
                .map(e -> Map.entry(e.getKey(), e.getValue().getAsDouble()))
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(n)
                .toList();
    }

    public List<Map.Entry<Student, Double>> studentsAtRisk(double threshold) {
        return studentRepository.findAll().stream()
                .map(s -> Map.entry(s, averageForStudent(s.getId())))
                .filter(e -> e.getValue().isPresent() && e.getValue().getAsDouble() < threshold)
                .map(e -> Map.entry(e.getKey(), e.getValue().getAsDouble()))
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .toList();
    }

    public StudentRepository getStudentRepository() {
        return studentRepository;
    }

    public CourseRepository getCourseRepository() {
        return courseRepository;
    }

    public GroupRepository getGroupRepository() {
        return groupRepository;
    }

    public GradeRepository getGradeRepository() {
        return gradeRepository;
    }
}