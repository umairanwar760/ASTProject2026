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

	public Registration register(String studentId, String courseId) {
		Student student = studentRepository.findById(studentId);
		Course course = courseRepository.findById(courseId);

		return transactionManager.doInTransaction(registrationRepository -> {
			if (registrationRepository.exists(studentId, courseId)) {
				throw new IllegalStateException("Student is already registered to this course");
			}

			Registration registration = new Registration(student, course);
			registrationRepository.save(registration);
			return registration;
		});
	}

	public List<Registration> findRegistrationsForStudent(String studentId) {
		return transactionManager
				.doInTransaction(registrationRepository -> registrationRepository.findByStudentId(studentId));
	}

}
