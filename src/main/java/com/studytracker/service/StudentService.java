package com.studytracker.service;

import com.studytracker.model.Student;
import com.studytracker.repository.GradeRepository;
import com.studytracker.repository.GroupRepository;
import com.studytracker.repository.StudentRepository;

import java.util.List;
import java.util.regex.Pattern;

public class StudentService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final GradeRepository gradeRepository;

    public StudentService(StudentRepository studentRepository, GroupRepository groupRepository,
                          GradeRepository gradeRepository) {
        this.studentRepository = studentRepository;
        this.groupRepository = groupRepository;
        this.gradeRepository = gradeRepository;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public List<Student> findByGroup(int groupId) {
        return studentRepository.findAll().stream().filter(s -> s.getGroupId() == groupId).toList();
    }

    public List<Student> searchByName(String query) {
        String q = query.toLowerCase();
        return studentRepository.findAll().stream()
                .filter(s -> s.getFullName().toLowerCase().contains(q))
                .toList();
    }

    public Student create(String firstName, String lastName, int groupId, String email) {
        validate(firstName, lastName, groupId, email);
        return studentRepository.add(new Student(0, firstName, lastName, groupId, email));
    }

    public void update(int id, String firstName, String lastName, int groupId, String email) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Student #" + id + " not found"));
        validate(firstName, lastName, groupId, email);
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setGroupId(groupId);
        student.setEmail(email);
        studentRepository.update(student);
    }

    public void delete(int id) {
        boolean hasGrades = !gradeRepository.findByStudentId(id).isEmpty();
        if (hasGrades) {
            throw new ValidationException("Can't delete the student. They have marks. First delete them.");
        }
        if (!studentRepository.deleteById(id)) {
            throw new ValidationException("Student #" + id + " not found");
        }
    }

    private void validate(String firstName, String lastName, int groupId, String email) {
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new ValidationException("Name and surname is required");
        }
        if (firstName.contains(";") || lastName.contains(";")) {
            throw new ValidationException("Name and surname can't have the ';'");
        }
        if (!groupRepository.existsById(groupId)) {
            throw new ValidationException("Group #" + groupId + " doesn't exists");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Incorrect email: " + email);
        }
    }
}