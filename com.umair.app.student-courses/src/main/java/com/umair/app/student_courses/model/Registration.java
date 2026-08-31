package com.umair.app.student_courses.model;

public class Registration {

    private final Student student;
    private final Course course;

    public Registration(Student student, Course course) {
    	if (student == null) {
            throw new IllegalArgumentException("Registration requires a student");
        }
        if (course == null) {
            throw new IllegalArgumentException("Registration requires a course");
        }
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
        return this.student.getId() == other.student.getId();
    }

    private boolean sameCourseAs(Registration other) {
        return this.course.getId() == other.course.getId();
    }

}