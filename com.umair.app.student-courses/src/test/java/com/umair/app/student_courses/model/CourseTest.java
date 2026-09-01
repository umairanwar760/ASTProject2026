package com.umair.app.student_courses.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CourseTest {

	public static final String COURSE_ID = "c1";
	public static final String COURSE_NAME = "Mathematics";

	@Test
	public void TestCreateCourseWhenIdAndNameAreNotNullOrEmpty() {
		Course course = new Course(COURSE_ID, COURSE_NAME);

		assertThat(course.getId()).isEqualTo(COURSE_ID);
		assertThat(course.getName()).isEqualTo(COURSE_NAME);
	}

	@Test
	public void TestCourseShouldThrowErrorWhenIdIsEmpty() {

		try {
			new Course("", COURSE_NAME);
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Course requires an Id", e.getMessage());
		}
	}

	@Test
	public void TestCourseShouldThrowErrorWhenIdIsNull() {

		try {
			new Course(null, COURSE_NAME);
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Course requires an Id", e.getMessage());
		}
	}

	@Test
	public void TestCourseShouldThrowErrorWhenNameIsEmpty() {

		try {
			new Course(COURSE_ID, "");
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Course requires a name", e.getMessage());
		}
	}

	@Test
	public void TestCourseShouldThrowErrorWhenNameIsNull() {

		try {
			new Course(COURSE_ID, null);
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Course requires a name", e.getMessage());
		}
	}
}
