package com.umair.app.student_courses;

import com.mongodb.client.ClientSession;
import com.mongodb.MongoClient;
import com.umair.app.student_courses.repository.CourseRegistrationRepository;
import com.umair.app.student_courses.repository.mongo.MongoCourseRegistrationRepository;

/** TransactionManager backed by a MongoDB client session/transaction. */
public class MongoTransactionManager implements TransactionManager {

	private final MongoClient mongoClient;
	private final String dbName;
	private final String courseCollection;
	private final String studentCollection;
	private final String registrationCollection;

	public MongoTransactionManager(MongoClient mongoClient, String dbName, String courseCollectionName,
			String studentCollectionName, String registrationCollectionName) {
		this.mongoClient = mongoClient;
		this.dbName = dbName;
		this.courseCollection = courseCollectionName;
		this.studentCollection = studentCollectionName;
		this.registrationCollection = registrationCollectionName;

	}

	@Override
	public <T> T doInTransaction(TransactionCode<T> code) {
		try (ClientSession session = mongoClient.startSession()) {
			session.startTransaction();
			try {
				CourseRegistrationRepository sessionRepository = new MongoCourseRegistrationRepository(mongoClient,
						dbName, courseCollection, studentCollection, registrationCollection, session);
				T result = code.apply(sessionRepository);
				session.commitTransaction();
				return result;
			} catch (RuntimeException e) {
				session.abortTransaction();
				throw e;
			}
		}
	}
}
