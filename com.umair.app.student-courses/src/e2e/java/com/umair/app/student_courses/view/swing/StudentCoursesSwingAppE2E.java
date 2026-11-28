package com.umair.app.student_courses.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;

import java.util.Arrays;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.bson.Document;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

@RunWith(GUITestRunner.class)
public class StudentCoursesSwingAppE2E extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	private static final String APPLICATION_CLASS = "com.umair.app.student_courses.StudentCoursesSwingApp";
	private static final String DATABASE_NAME = "student_courses_e2e";
	private static final String STUDENTS_COLLECTION = "students";
	private static final String COURSES_COLLECTION = "courses";
	private static final String REGISTRATIONS_COLLECTION = "registrations";
	private static final String STUDENT_ID = "s-e2e";
	private static final String COURSE_ID = "c-e2e";
	private static final String DUPLICATE_MESSAGE = "Student is already registered to this course";

	private MongoClient mongoClient;
	private MongoCollection<Document> registrations;
	private FrameFixture window;

	@Override
	protected void onSetUp() throws Exception {
		String mongoHost = mongo.getHost();
		int mongoPort = mongo.getFirstMappedPort();
		mongoClient = new MongoClient(mongoHost, mongoPort);
		MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
		database.drop();
		database.getCollection(STUDENTS_COLLECTION).insertOne(new Document("id", STUDENT_ID).append("name", "Alice"));
		database.getCollection(COURSES_COLLECTION)
				.insertOne(new Document("id", COURSE_ID).append("name", "Mathematics"));
		registrations = database.getCollection(REGISTRATIONS_COLLECTION);

		application(APPLICATION_CLASS).withArgs("--mongo-host=" + mongoHost, "--mongo-port=" + mongoPort,
				"--db-name=" + DATABASE_NAME, "--students-collection=" + STUDENTS_COLLECTION,
				"--courses-collection=" + COURSES_COLLECTION, "--registrations-collection=" + REGISTRATIONS_COLLECTION)
				.start();

		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Student Course Registration".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
	}

	@Test
	@GUITest
	public void testRegisterOnceAndRejectDuplicateRegistration() {
		window.textBox("studentIdField").enterText(STUDENT_ID);
		window.textBox("courseIdField").enterText(COURSE_ID);
		window.button(JButtonMatcher.withText("Register")).click();

		window.label("statusLabel").requireText("Registration successful");
		assertThat(registrations.countDocuments()).isEqualTo(1);

		window.button(JButtonMatcher.withText("Register")).click();

		window.label("statusLabel").requireText(DUPLICATE_MESSAGE);
		assertThat(registrations.countDocuments()).isEqualTo(1);
	}

	@Test
	@GUITest
	public void testShowRegistrationsListsOnlyRequestedStudentsCourses() {
		registrations.insertMany(Arrays.asList(
				new Document("studentId", STUDENT_ID).append("studentName", "Alice").append("courseId", COURSE_ID)
						.append("courseName", "Mathematics"),
				new Document("studentId", STUDENT_ID).append("studentName", "Alice").append("courseId", "c-physics")
						.append("courseName", "Physics"),
				new Document("studentId", "s-other").append("studentName", "Bob").append("courseId", COURSE_ID)
						.append("courseName", "Mathematics")));

		window.textBox("studentIdField").enterText(STUDENT_ID);
		window.button("showRegistrationsButton").click();

		assertThat(window.list("registrationsList").contents()).containsExactlyInAnyOrder("Alice - Mathematics",
				"Alice - Physics");
	}

	@Override
	protected void onTearDown() {
		if (window != null) {
			window.close();
		}
		if (mongoClient != null) {
			mongoClient.getDatabase(DATABASE_NAME).drop();
			mongoClient.close();
		}
	}
}