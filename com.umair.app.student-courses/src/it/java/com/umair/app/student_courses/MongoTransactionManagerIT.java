package com.umair.app.student_courses;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import com.mongodb.ServerAddress;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.mongo.MongoStudentRepository;

import org.bson.Document;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

public class MongoTransactionManagerIT {

	private static final String DATABASE_NAME = "student_courses";
	private static final String COURSE_COLLECTION_NAME = "courses";
	private static final String STUDENT_COLLECTION_NAME = "students";
	private static final String REGISTRATION_COLLECTION_NAME = "registrations";

	public static final String COURSE_ID = "c1";
	public static final String COURSE_NAME = "Mathematics";
	private static final String COURSE_ID_2 = "c2";
	private static final String COURSE_NAME_2 = "Physics";
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "Alice";

	private MongoCollection<Document> registrationCollection;
	private MongoCollection<Document> courseCollection;
	private MongoCollection<Document> studentCollection;

	@ClassRule
	public static MongoDBContainer mongo = new MongoDBContainer("mongo:5");
	private static MongoClient mongoClient;
	private MongoTransactionManager transactionManager;
	private Student student;
	private Course course;

	@BeforeClass
	public static void setupDatabase() {
		mongoClient = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getFirstMappedPort()));
	}

	@AfterClass
	public static void teardownDatabase() {
		if (mongoClient != null) {
			mongoClient.close();
		}
	}

	@Before
	public void setup() {
		MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
		database.drop();
		courseCollection = database.getCollection(COURSE_COLLECTION_NAME);
		studentCollection = database.getCollection(STUDENT_COLLECTION_NAME);
		registrationCollection = database.getCollection(REGISTRATION_COLLECTION_NAME);
		transactionManager = new MongoTransactionManager(mongoClient, DATABASE_NAME, COURSE_COLLECTION_NAME,
				STUDENT_COLLECTION_NAME, REGISTRATION_COLLECTION_NAME);
		student = new Student(STUDENT_ID, STUDENT_NAME);
		course = new Course(COURSE_ID, COURSE_NAME);
	}

	@After
	public void cleanup() {
		registrationCollection.deleteMany(new Document());
		courseCollection.deleteMany(new Document());
		studentCollection.deleteMany(new Document());

	}

	@Test
	public void testDoInTransactionCommitsChanges() {
		transactionManager.doInTransaction(repository -> {
			repository.save(new Registration(student, course));
			return null;
		});

		List<Registration> stored = transactionManager
				.doInTransaction(repository -> repository.findByStudentId(STUDENT_ID));

		assertThat(stored).hasSize(1);
		assertThat(stored.get(0).getStudent().getId()).isEqualTo(STUDENT_ID);
		assertThat(stored.get(0).getCourse().getId()).isEqualTo(COURSE_ID);

	}

	@Test
	public void testDoInTransactionReturnsCodeResult() {
		transactionManager.doInTransaction(repository -> {
			repository.save(course);
			return null;
		});

		Course found = transactionManager.doInTransaction(repository -> repository.findCourseById(COURSE_ID));

		assertThat(found).isNotNull();
		assertThat(found.getId()).isEqualTo(COURSE_ID);
	}

	@Test
	public void testDoInTransactionRollsBackWhenCodeThrows() {
		assertThatThrownBy(() -> transactionManager.doInTransaction(repository -> {
			repository.save(new Registration(student, course));
			throw new RuntimeException("failure in the transaction");
		})).isInstanceOf(RuntimeException.class).hasMessageContaining("failure in the transaction");

		List<Registration> stored = transactionManager
				.doInTransaction(repository -> repository.findByStudentId(STUDENT_ID));

		assertThat(stored).hasSize(0);

	}

	@Test
	public void testDoInTransactionRollsBackWhenCommitFails() {
		transactionManager.doInTransaction(repository -> {
			repository.save(new Registration(student, course));
			return null;
		});
		assertThatThrownBy(() -> transactionManager.doInTransaction(repository -> {
			repository.save(new Registration(student, course));
			throw new IllegalStateException("rollback triggered");
		})).isInstanceOf(IllegalStateException.class).hasMessageContaining("rollback triggered");

		List<Registration> stored = transactionManager
				.doInTransaction(repository -> repository.findByStudentId(STUDENT_ID));
		assertThat(stored).hasSize(1);
	}

	@Test
	public void testSaveCourseAndCourseExistsAndFindCourseById() {
		Course saved = transactionManager.doInTransaction(repository -> {
			Course course = new Course(COURSE_ID_2, COURSE_NAME_2);
			repository.save(course);
			return course;
		});

		Boolean exists = transactionManager.doInTransaction(repository -> repository.courseExistsById(saved.getId()));
		Course found = transactionManager.doInTransaction(repository -> repository.findCourseById(saved.getId()));

		assertThat(found).isNotNull();
		assertThat(found.getId()).isEqualTo(COURSE_ID_2);
		assertThat(exists).isTrue();
	}

	@Test
	public void testSaveStudentAndStudentExistsAndFindStudentById() {
		Student saved = transactionManager.doInTransaction(repository -> {
			Student student = new Student("s2", "Bob");
			repository.save(student);
			return student;
		});

		Boolean exists = transactionManager.doInTransaction(repository -> repository.studentExistsById(saved.getId()));
		Student found = transactionManager.doInTransaction(repository -> repository.findStudentById(saved.getId()));

		assertThat(found).isNotNull();
		assertThat(found.getId()).isEqualTo("s2");
		assertThat(exists).isTrue();
	}

	@Test
	public void saveRegistrationAndFindREgistrationByStudentIdAndRegistrationExists() {
		transactionManager.doInTransaction(repository -> {
			repository.save(new Registration(student, course));
			return null;
		});

		Boolean exists = transactionManager.doInTransaction(repository -> repository.exists(STUDENT_ID,COURSE_ID));

		List<Registration> stored = transactionManager
				.doInTransaction(repository -> repository.findByStudentId(STUDENT_ID));

		assertThat(stored.size()).isEqualTo(1);
		assertThat(stored.get(0).getStudent().getId()).isEqualTo(STUDENT_ID);
		assertThat(stored.get(0).getCourse().getId()).isEqualTo(COURSE_ID);
		assertThat(exists).isTrue();

	}

	@Test
	public void testFindRegistrationsByStudentIdReturnsAllSavedRegistrationsForStudent() {
		transactionManager.doInTransaction(repository -> {
			repository.save(new Registration(student, course));
			repository.save(new Registration(student, new Course(COURSE_ID_2, COURSE_NAME_2)));
			repository.save(new Registration(new Student("s2", "Bob"), course));
			return null;
		});

		int count = transactionManager.doInTransaction(repository -> repository.findByStudentId(STUDENT_ID).size());
		int count2 = transactionManager.doInTransaction(repository -> repository.findByStudentId("s2").size());

		assertThat(count).isEqualTo(2);
		assertThat(count2).isEqualTo(1);

	}

}
