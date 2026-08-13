package com.studytracker.service;

import com.studytracker.model.Grade;
import com.studytracker.model.GradeType;
import com.studytracker.repository.CourseRepository;
import com.studytracker.repository.GradeRepository;
import com.studytracker.repository.StudentRepository;

import java.time.LocalDate;
import java.util.List;

public class GradeService {
    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public GradeService(GradeRepository gradeRepository, StudentRepository studentRepository,
                        CourseRepository courseRepository) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public List<Grade> findAll() {
        return gradeRepository.findAll();
    }

    public List<Grade> findByStudent(int studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    public Grade create(int studentId, int courseId, int value, LocalDate date, GradeType type) {
        validate(studentId, courseId, value);
        return gradeRepository.add(new Grade(0, studentId, courseId, value, date, type));
    }

    public void update(int id, int value) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Mark #" + id + " not found"));
        validateValue(value);
        grade.setValue(value);
        gradeRepository.update(grade);
    }

    public void delete(int id) {
        if (!gradeRepository.deleteById(id)) {
            throw new ValidationException("Mark #" + id + " not found");
        }
    }

    private void validate(int studentId, int courseId, int value) {
        if (!studentRepository.existsById(studentId)) {
            throw new ValidationException("Student #" + studentId + " not exists");
        }
        if (!courseRepository.existsById(courseId)) {
            throw new ValidationException("Course #" + courseId + " not exists");
        }
        validateValue(value);
    }

    private void validateValue(int value) {
        if (value < 0 || value > 100) {
            throw new ValidationException("The mark must be in diapason 0..100");
        }
    }
}