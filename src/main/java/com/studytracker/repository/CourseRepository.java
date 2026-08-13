package com.studytracker.repository;

import com.studytracker.model.Course;

public class CourseRepository extends FileRepository<Course> {

    public CourseRepository(String filePath) {
        super(filePath);
    }

    @Override
    protected String toLine(Course item) {
        return item.getId() + ";" + item.getName() + ";" + item.getTeacher() + ";" + item.getCredits();
    }

    @Override
    protected Course fromLine(String line) {
        String[] p = line.split(";", -1);
        return new Course(Integer.parseInt(p[0]), p[1], p[2], Integer.parseInt(p[3]));
    }

    @Override
    protected int getId(Course item) {
        return item.getId();
    }

    @Override
    protected void setId(Course item, int id) {
        item.setId(id);
    }
}