package com.umair.app.student_courses.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.mongo.MongoStudentRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class StudentRepositoryTest {

	private static final String DATABASE_NAME = "student_courses";
	private static final String COLLECTION_NAME = "students";
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "Alice";

	@ClassRule
	public static MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	private MongoClient mongoClient;
	private MongoStudentRepository studentRepository;
	private MongoCollection<Document> studentCollection;

	@Before
	public void setUp() {
		mongoClient = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getFirstMappedPort()));
		studentRepository = new MongoStudentRepository(mongoClient, DATABASE_NAME, COLLECTION_NAME);
		MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
		database.drop();
		studentCollection = database.getCollection(COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		mongoClient.close();
	}

	@Test
	public void testSaveStudent() {
		Student student = new Student(STUDENT_ID, STUDENT_NAME);
		studentRepository.save(student);

		assertThat(retrieveAllStudents()).extracting(Student::getId, Student::getName)
				.containsExactly(tuple(STUDENT_ID, STUDENT_NAME));
	}

	private List<Student> retrieveAllStudents() {
		return StreamSupport.stream(studentCollection.find().spliterator(), false)
				.map(document -> new Student("" + document.get("id"), "" + document.get("name")))
				.collect(Collectors.toList());
	}

	@Test
	public void testFindStudentByIdNotFound() {

		assertThat(studentRepository.findById(STUDENT_ID)).isNull();
	}

	@Test
	public void testFindStudentByIdFound() {
		Student student = new Student(STUDENT_ID, STUDENT_NAME);
		InsertInDB(student);
		Student found = studentRepository.findById(STUDENT_ID);

		assertThat(found).isNotNull();
		assertThat(found.getId()).isEqualTo(STUDENT_ID);
		assertThat(found.getName()).isEqualTo(STUDENT_NAME);
	}

	@Test
	public void testReportWhenStudentDoesNotExists() {

		assertThat(studentRepository.existsById(STUDENT_ID)).isFalse();
	}

	@Test
	public void testReportWhenStudentExists() {
		Student student = new Student(STUDENT_ID, STUDENT_NAME);
		InsertInDB(student);

		assertThat(studentRepository.existsById(STUDENT_ID)).isTrue();
	}

	private void InsertInDB(Student student) {
		studentCollection.insertOne(new Document().append("id", student.getId()).append("name", student.getName()));

	}

}
