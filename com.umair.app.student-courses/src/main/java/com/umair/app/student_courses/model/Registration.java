package com.umair.app.student_courses.model;

import java.util.function.IntPredicate;

public class Registration {

    private final Student student;
    private final Course course;

    public Registration(Student student, Course course) {
        this.student = student;
        this.course = course;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }
    
    public boolean isDuplicateOf(Registration other) {
        if (other == null) {
            return false;
        }

        return this.student.equals(other.student)
                && this.course.equals(other.course);
    }
	
}