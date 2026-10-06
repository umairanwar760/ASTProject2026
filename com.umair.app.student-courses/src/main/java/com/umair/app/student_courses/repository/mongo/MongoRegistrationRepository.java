package com.umair.app.student_courses.repository.mongo;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.RegistrationRepository;

public class MongoRegistrationRepository implements RegistrationRepository {
	private MongoCollection<Document> registrationCollection;

	public MongoRegistrationRepository(MongoClient mongoClient, String dbName, String collectionName) {
		registrationCollection = mongoClient.getDatabase(dbName).getCollection(collectionName);
	}

	@Override
	public boolean exists(String studentId, String courseId) {
		return registrationCollection.find(new Document("studentId", studentId).append("courseId", courseId)).first() != null;
		
	}

	@Override
	public void save(Registration registration) {
		registrationCollection.insertOne(new Document().append("studentId", registration.getStudent().getId())
				.append("studentName", registration.getStudent().getName())
				.append("courseId", registration.getCourse().getId())
				.append("courseName", registration.getCourse().getName()));
	}

	@Override
	public List<Registration> findByStudentId(String studentId) {
		Document filter = new Document("studentId", studentId);
		return StreamSupport.stream(registrationCollection.find(filter).spliterator(), false)
				.map(document -> new Registration(
						new Student("" + document.get("studentId"),"" + document.get("studentName")),
						new Course("" + document.get("courseId"), "" + document.get("courseName"))))
				.collect(Collectors.toList());
	}

}
