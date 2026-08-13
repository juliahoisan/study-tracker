package com.studytracker.repository;

import com.studytracker.model.Student;

public class StudentRepository extends FileRepository<Student> {

    public StudentRepository(String filePath) {
        super(filePath);
    }

    @Override
    protected String toLine(Student item) {
        return item.getId() + ";" + item.getFirstName() + ";" + item.getLastName()
                + ";" + item.getGroupId() + ";" + item.getEmail();
    }

    @Override
    protected Student fromLine(String line) {
        String[] p = line.split(";", -1);
        return new Student(Integer.parseInt(p[0]), p[1], p[2], Integer.parseInt(p[3]), p[4]);
    }

    @Override
    protected int getId(Student item) {
        return item.getId();
    }

    @Override
    protected void setId(Student item, int id) {
        item.setId(id);
    }
}