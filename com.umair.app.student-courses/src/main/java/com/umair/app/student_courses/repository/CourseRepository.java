package com.umair.app.student_courses.repository;

import com.umair.app.student_courses.model.Course;

public interface CourseRepository {
    Course findById(String courseId);

    Course save(Course course);

    boolean existsById(String courseId);
}
