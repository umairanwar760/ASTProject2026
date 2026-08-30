package com.umair.app.student_courses.repository.mongo;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.repository.CourseRepository;

public class MongoCourseRepository implements CourseRepository {
        
	private MongoCollection<Document> courseCollection;

    public MongoCourseRepository(MongoClient mongoClient, String dbName, String collectionName) {
        courseCollection = mongoClient.getDatabase(dbName).getCollection(collectionName);
    }

    @Override
    public Course findById(String courseId) {
        Document document = courseCollection.find(new Document("id", courseId)).first();
        if (document == null) {
            return null;
        }
        return new Course(document.getString("id"), document.getString("name"));
    }

    @Override
    public Course save(Course course) {
        courseCollection.insertOne(new Document()
    			.append("id", course.getId())
    			.append("name", course.getName()));
        return course;
    }

    @Override
    public boolean existsById(String courseId) {
        return courseCollection.find(new Document("id", courseId)).first() != null;
    }
}