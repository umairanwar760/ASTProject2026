package com.umair.app.student_courses.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.mongo.MongoRegistrationRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class RegistrationRepositoryTest {

	private static final String DATABASE_NAME = "student_courses";
	private static final String COLLECTION_NAME = "registrations";
	public static final String COURSE_ID = "c1";
	public static final String COURSE_NAME = "Mathematics";
	public static final String COURSE_ID_2 = "c2";
	public static final String COURSE_NAME_2 = "Physics";
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "Alice";
	public static final String STUDENT_ID_2 = "s2";
	public static final String STUDENT_NAME_2 = "Bob";

	@ClassRule
	public static MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	private MongoClient mongoClient;
	private MongoRegistrationRepository registrationRepository;
	private MongoCollection<Document> registrationCollection;

	@Before
	public void setUp() {
		mongoClient = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getFirstMappedPort()));
		registrationRepository = new MongoRegistrationRepository(mongoClient, DATABASE_NAME, COLLECTION_NAME);
		MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
		database.drop();
		registrationCollection = database.getCollection(COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		mongoClient.close();
	}

	@Test
	public void testExistsReturnsFalseWhenNoneExist() {
		boolean exists = registrationRepository.exists("s1", "c1");

		assertThat(exists).isFalse();
	}

	@Test
	public void testExistsReturnsFalseWhenAnotherRegitrationExist() {
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")));

		assertThat(registrationRepository.exists("s2", "c2")).isFalse();
	}

	@Test
	public void testExistsReturnsTrueWhenRegistrationExists() {
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")));

		assertThat(registrationRepository.exists("s1", "c1")).isTrue();
	}

	@Test
	public void testExistsReturnsFalseWhenSameStudentButDifferentCourse() {
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")));

		assertThat(registrationRepository.exists("s1", "c2")).isFalse();
	}

	@Test
	public void testExistsReturnsFalseWhenSameCourseButDifferentStudent() {
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")));

		assertThat(registrationRepository.exists("s2", "c1")).isFalse();
	}

	@Test
	public void testSaveRegistrationInDatabase() {
		Student student = new Student("s1", "Alice");
		Course course = new Course("c1", "Mathematics");
		registrationRepository.save(new Registration(student, course));

		List<Registration> registrations = retrieveAllRegistrations();
		assertThat(retrieveAllRegistrations()).hasSize(1);
		assertThat(registrations.get(0).getStudent().getId()).isEqualTo("s1");
		assertThat(registrations.get(0).getCourse().getId()).isEqualTo("c1");
	}

	@Test
	public void testReturnEmptyListWhenStudentHasNoRegistrations() {
		List<Registration> registrationsForStudent = registrationRepository.findByStudentId("s1");

		assertThat(registrationsForStudent).isEmpty();
	}

	@Test
	public void testReturnRegistrationForStudentWhenOneRegistrationExists() {
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")));

		List<Registration> registrationsForStudent = registrationRepository.findByStudentId("s1");

		assertThat(registrationsForStudent).hasSize(1);
		assertThat(registrationsForStudent.get(0).getStudent().getId()).isEqualTo("s1");
		assertThat(registrationsForStudent.get(0).getCourse().getId()).isEqualTo("c1");
	}

	@Test
	public void testReturnRegistrationForStudentWhenMultipleRegistrationExists() {
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")));
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c2", "Physics")));

		List<Registration> registrationsForStudent = registrationRepository.findByStudentId("s1");

		assertThat(registrationsForStudent).hasSize(2);
		assertThat(registrationsForStudent).extracting(r -> r.getStudent().getId(), r -> r.getCourse().getId())
				.containsExactlyInAnyOrder(tuple("s1", "c1"), tuple("s1", "c2"));
	}

	@Test
	public void testShouldNotReturnRegistrationsBelongingToOtherStudents() {
		InsertInDB(new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")));
		InsertInDB(new Registration(new Student("s2", "Bob"), new Course("c1", "Mathematics")));

		List<Registration> registrationsForStudent = registrationRepository.findByStudentId("s1");

		assertThat(registrationsForStudent).hasSize(1);
		assertThat(registrationsForStudent.get(0).getStudent().getId()).isEqualTo("s1");
	}

	private List<Registration> retrieveAllRegistrations() {
		return StreamSupport.stream(registrationCollection.find().spliterator(), false)
				.map(document -> new Registration(
						new Student("" + document.get("studentId"), "" + document.get("studentName")),
						new Course("" + document.get("courseId"), "" + document.get("courseName"))))
				.collect(Collectors.toList());
	}

	private void InsertInDB(Registration registration) {
		registrationCollection.insertOne(new Document().append("studentId", registration.getStudent().getId())
				.append("studentName", registration.getStudent().getName())
				.append("courseId", registration.getCourse().getId())
				.append("courseName", registration.getCourse().getName()));

	}
}
