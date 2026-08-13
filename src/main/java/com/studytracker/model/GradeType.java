package com.studytracker.model;

public enum GradeType {
    EXAM("Exam"),
    TEST("Credit"),
    HOMEWORK("Homework"),
    LAB("Labotary work");

    private final String displayName;

    GradeType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static GradeType fromDisplayIndex(int index) {
        GradeType[] values = GradeType.values();
        if (index < 1 || index > values.length) {
            throw new IllegalArgumentException("Incorrect type of mark: " + index);
        }
        return values[index - 1];
    }
}