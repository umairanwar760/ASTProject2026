package com.umair.app.student_courses.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.repository.mongo.MongoCourseRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class CourseRepositoryTest {

    private static final String DATABASE_NAME = "student_courses";
    private static final String COLLECTION_NAME = "courses";
	public static final String COURSE_ID = "c1";
	public static final String COURSE_NAME = "Mathematics";

    @ClassRule
    public static MongoDBContainer mongo =
            new MongoDBContainer("mongo:5");

    private MongoClient mongoClient;
    private MongoCourseRepository courseRepository;
    private MongoCollection<Document> courseCollection;

    @Before
    public void setUp() {
        mongoClient = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getFirstMappedPort()));
        courseRepository = new MongoCourseRepository(mongoClient, DATABASE_NAME, COLLECTION_NAME);
        MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
        database.drop();
        courseCollection = database.getCollection(COLLECTION_NAME);
    }

    @After
    public void tearDown() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
    @Test
	public void testSaveCourse() {
    	Course course = new Course(COURSE_ID, COURSE_NAME);
        courseRepository.save(course);

        assertThat(retrieveAllCourses()).extracting(Course::getId, Course::getName)
        .containsExactly(tuple(COURSE_ID, COURSE_NAME));
    }

    private List<Course> retrieveAllCourses() {
        return StreamSupport.stream(courseCollection.find().spliterator(), false)
                .map(document -> new Course(""+document.get("id"), ""+document.get("name")))
                .collect(Collectors.toList());
    }
    @Test
    public void testFindCourseByIdNotFound() {
        
        assertThat(courseRepository.findById(COURSE_ID)).isNull();
    }
    @Test
    public void testFindCourseByIdFound() {
        Course course = new Course(COURSE_ID, COURSE_NAME);
        InsertInDB(course);
        Course found = courseRepository.findById(COURSE_ID);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(COURSE_ID);
        assertThat(found.getName()).isEqualTo(COURSE_NAME);
    }

    @Test
    public void testReportWhenCourseDoesNotExists() {
        
        assertThat(courseRepository.existsById(COURSE_ID)).isFalse();
    }
    @Test
    public void testReportWhenCourseExists() {
    	Course course = new Course(COURSE_ID, COURSE_NAME);
        InsertInDB(course);
        
        assertThat(courseRepository.existsById(COURSE_ID)).isTrue();
    }
    
    private void InsertInDB(Course course) {
    	courseCollection.insertOne(
    			new Document()
    			.append("id",course.getId())
    			.append("name", course.getName()));
    	
    }
}
