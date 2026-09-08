package com.umair.app.student_courses.repository.mongo;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.StudentRepository;

public class MongoStudentRepository implements StudentRepository {

	private final MongoCollection<Document> studentCollection;

	public MongoStudentRepository(MongoClient mongoClient, String dbName, String collectionName) {
		this.studentCollection = mongoClient.getDatabase(dbName).getCollection(collectionName);
	}

	@Override
	public Student findById(String studentId) {
		Document document = studentCollection.find(new Document("id", studentId)).first();
		if (document == null) {
			return null;
		}
		return new Student(document.getString("id"), document.getString("name"));
	}

	@Override
	public void save(Student student) {
		studentCollection.insertOne(new Document().append("id", student.getId()).append("name", student.getName()));

	}

	@Override
	public boolean existsById(String studentId) {
		return studentCollection.find(new Document("id", studentId)).first() != null;
	}
}