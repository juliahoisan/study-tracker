package com.studytracker.service;

import com.studytracker.model.Course;
import com.studytracker.repository.CourseRepository;
import com.studytracker.repository.GradeRepository;

import java.util.List;

public class CourseService {
    private final CourseRepository courseRepository;
    private final GradeRepository gradeRepository;

    public CourseService(CourseRepository courseRepository, GradeRepository gradeRepository) {
        this.courseRepository = courseRepository;
        this.gradeRepository = gradeRepository;
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course create(String name, String teacher, int credits) {
        validate(name, teacher, credits);
        return courseRepository.add(new Course(0, name, teacher, credits));
    }

    public void update(int id, String name, String teacher, int credits) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Course #" + id + " not found"));
        validate(name, teacher, credits);
        course.setName(name);
        course.setTeacher(teacher);
        course.setCredits(credits);
        courseRepository.update(course);
    }

    public void delete(int id) {
        boolean hasGrades = !gradeRepository.findByCourseId(id).isEmpty();
        if (hasGrades) {
            throw new ValidationException(". We can't delete this course: there are marks by it. First delete them.");
        }
        if (!courseRepository.deleteById(id)) {
            throw new ValidationException("Course #" + id + " not found");
        }
    }

    private void validate(String name, String teacher, int credits) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("The name of the course can't be empty");
        }
        if (teacher == null || teacher.isBlank()) {
            throw new ValidationException("The name of the teacher can't be empty");
        }
        if (credits < 1 || credits > 30) {
            throw new ValidationException("Credits/house must be in diapason 1..30");
        }
    }
}