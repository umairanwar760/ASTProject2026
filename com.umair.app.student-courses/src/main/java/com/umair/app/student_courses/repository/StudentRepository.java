package com.umair.app.student_courses.repository;

import com.umair.app.student_courses.model.Student;

public interface StudentRepository {
    Student findById(String studentId);

    void save(Student student);

    boolean existsById(String studentId);
}
