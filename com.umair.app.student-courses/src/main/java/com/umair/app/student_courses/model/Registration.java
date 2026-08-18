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

        return sameStudentAs(other) && sameCourseAs(other);
    }

    private boolean sameStudentAs(Registration other) {
        return studentId().equals(other.studentId());
    }

    private boolean sameCourseAs(Registration other) {
        return courseId().equals(other.courseId());
    }

    private String studentId() {
        return student == null || student.getId() == null ? "" : student.getId();
    }

    private String courseId() {
        return course == null || course.getId() == null ? "" : course.getId();
    }
}