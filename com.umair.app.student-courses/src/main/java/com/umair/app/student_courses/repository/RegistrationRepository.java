package com.umair.app.student_courses.repository;

import java.util.List;

import com.umair.app.student_courses.model.Registration;

public interface RegistrationRepository {
    boolean exists(String studentId, String courseId);

    void save(Registration registration);
    
    List<Registration> findByStudentId(String studentId);

}
