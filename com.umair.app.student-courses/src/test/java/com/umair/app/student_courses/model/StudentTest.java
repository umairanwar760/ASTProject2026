package com.umair.app.student_courses.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class StudentTest {
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "Alice";

	@Test
	public void TestCreateStudentWhenIdAndNameAreNotNullOrEmpty() {
		Student student = new Student(STUDENT_ID, STUDENT_NAME);

		assertThat(student.getId()).isEqualTo(STUDENT_ID);
		assertThat(student.getName()).isEqualTo(STUDENT_NAME);
	}

	@Test
	public void TestStudentShouldThrowErrorWhenIdIsEmpty() {

		try {
			new Student("", STUDENT_NAME);
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Student requires an Id", e.getMessage());
		}
	}

	@Test
	public void TestStudentShouldThrowErrorWhenIdIsNull() {

		try {
			new Student(null, STUDENT_NAME);
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Student requires an Id", e.getMessage());
		}
	}

	@Test
	public void TestStudentShouldThrowErrorWhenNameIsEmpty() {

		try {
			new Student(STUDENT_ID, "");
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Student requires a name", e.getMessage());
		}
	}

	@Test
	public void TestStudentShouldThrowErrorWhenNameIsNull() {

		try {
			new Student(STUDENT_ID, null);
			fail("Expected an IllegalArgumentException to be thrown");
		} catch (IllegalArgumentException e) {
			assertEquals("Student requires a name", e.getMessage());
		}
	}
}
