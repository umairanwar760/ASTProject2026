package com.umair.app.student_courses.repository;

import java.util.List;

import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;

public interface CourseRegistrationRepository {
	boolean exists(String studentId, String courseId);

	void save(Registration registration);

	List<Registration> findByStudentId(String studentId);

	Course findCourseById(String courseId);

	void save(Course course);

	boolean courseExistsById(String courseId);

	Student findStudentById(String studentId);

	void save(Student student);

	boolean studentExistsById(String studentId);

}
