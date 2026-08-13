package com.studytracker.model;

import java.time.LocalDate;

public class Grade {
    private int id;
    private int studentId;
    private int courseId;
    private int value; // 0..100
    private LocalDate date;
    private GradeType type;

    public Grade() {
    }

    public Grade(int id, int studentId, int courseId, int value, LocalDate date, GradeType type) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.value = value;
        this.date = date;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public GradeType getType() {
        return type;
    }

    public void setType(GradeType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "#" + id + " | student=" + studentId + " | course=" + courseId
                + " | marks=" + value + " | " + date + " | " + type.getDisplayName();
    }
}