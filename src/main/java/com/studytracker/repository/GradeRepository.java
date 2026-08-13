package com.studytracker.repository;

import com.studytracker.model.Grade;
import com.studytracker.model.GradeType;

import java.time.LocalDate;

public class GradeRepository extends FileRepository<Grade> {

    public GradeRepository(String filePath) {
        super(filePath);
    }

    @Override
    protected String toLine(Grade item) {
        return item.getId() + ";" + item.getStudentId() + ";" + item.getCourseId()
                + ";" + item.getValue() + ";" + item.getDate() + ";" + item.getType().name();
    }

    @Override
    protected Grade fromLine(String line) {
        String[] p = line.split(";", -1);
        return new Grade(
                Integer.parseInt(p[0]),
                Integer.parseInt(p[1]),
                Integer.parseInt(p[2]),
                Integer.parseInt(p[3]),
                LocalDate.parse(p[4]),
                GradeType.valueOf(p[5])
        );
    }

    @Override
    protected int getId(Grade item) {
        return item.getId();
    }

    @Override
    protected void setId(Grade item, int id) {
        item.setId(id);
    }

    public java.util.List<Grade> findByStudentId(int studentId) {
        return items.stream().filter(g -> g.getStudentId() == studentId).toList();
    }

    public java.util.List<Grade> findByCourseId(int courseId) {
        return items.stream().filter(g -> g.getCourseId() == courseId).toList();
    }
}