package com.umair.app.student_courses.controller;

import java.util.List;

import com.umair.app.student_courses.TransactionManager;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.CourseRepository;
import com.umair.app.student_courses.repository.StudentRepository;
import com.umair.app.student_courses.view.RegistrationView;

public class RegistrationController {

	private final StudentRepository studentRepository;
	private final CourseRepository courseRepository;
	private final TransactionManager transactionManager;
	private final RegistrationView registrationView;

	public RegistrationController(StudentRepository studentRepository, CourseRepository courseRepository,
			TransactionManager transactionManager, RegistrationView registrationView) {
		this.studentRepository = studentRepository;
		this.courseRepository = courseRepository;
		this.transactionManager = transactionManager;
		this.registrationView = registrationView;
	}

	public void register(String studentId, String courseId) {
		Student student = studentRepository.findById(studentId);
        Course course = courseRepository.findById(courseId);

        if (student == null) {
            registrationView.registrationFailed("Student does not exist");
        }
        if (course == null) {
            registrationView.registrationFailed("Course does not exist");
        }
        try {
            Registration registration = transactionManager.doInTransaction(registrationRepository -> {
                if (registrationRepository.exists(studentId, courseId)) {
                    throw new IllegalStateException("Student is already registered to this course");
                }

                Registration newRegistration = new Registration(student, course);
                registrationRepository.save(newRegistration);
                return newRegistration;
            });
            registrationView.registrationSucceeded(registration);
        } catch (IllegalStateException exception) {
            registrationView.registrationFailed(exception.getMessage());
        }
	}

	public void findRegistrationsForStudent(String studentId) {
		List<Registration> registrations = transactionManager.doInTransaction(registrationRepository ->
        registrationRepository.findByStudentId(studentId));
		registrationView.showRegistrations(registrations);
	}

}
