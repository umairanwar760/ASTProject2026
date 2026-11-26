package com.umair.app.student_courses.repository.mongo;

import java.util.List;

import com.mongodb.MongoClient;
import com.mongodb.client.ClientSession;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.CourseRegistrationRepository;

public class MongoCourseRegistrationRepository implements CourseRegistrationRepository {

	private final MongoCourseRepository courseRepository;
	private final MongoStudentRepository studentRepository;
	private final MongoRegistrationRepository registrationRepository;

	public MongoCourseRegistrationRepository(MongoClient mongoClient, String dbName, String courseCollectionName,
			String studentCollectionName, String registrationCollectionName,ClientSession session) {
		this.courseRepository = new MongoCourseRepository(mongoClient, dbName, courseCollectionName, session);
		this.studentRepository = new MongoStudentRepository(mongoClient, dbName, studentCollectionName, session);
		this.registrationRepository = new MongoRegistrationRepository(mongoClient, dbName, registrationCollectionName, session);

	}


	@Override
	public boolean exists(String studentId, String courseId) {
		return registrationRepository.exists(studentId, courseId);
	}

	@Override
	public void save(Registration registration) {
		registrationRepository.save(registration);
	}

	@Override
	public List<Registration> findByStudentId(String studentId) {
		return registrationRepository.findByStudentId(studentId);
	}

	@Override
	public Course findCourseById(String courseId) {
		return courseRepository.findById(courseId);
	}

	@Override
	public void save(Course course) {
		courseRepository.save(course);

	}

	@Override
	public boolean courseExistsById(String courseId) {
		return courseRepository.existsById(courseId);
	}

	@Override
	public Student findStudentById(String studentId) {
		return studentRepository.findById(studentId);

	}

	@Override
	public void save(Student student) {
		studentRepository.save(student);

	}

	@Override
	public boolean studentExistsById(String studentId) {
		return studentRepository.existsById(studentId);

	}

}
