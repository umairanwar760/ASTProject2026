package com.umair.app.student_courses.model;

public class Student {

    private final String id;
    private final String name;

    public Student(String id, String name) {
    	if (id == null || id == "") {
            throw new IllegalArgumentException("Student requires an Id");
        }
        if (name == null || name == "") {
            throw new IllegalArgumentException("Student requires a name");
        }
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
