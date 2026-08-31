package com.umair.app.student_courses.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.Test;

public class RegistrationTest {
	
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "ALice";
	public static final String STUDENT_ID_2 = "s2";
	public static final String STUDENT_NAME_2 = "Bob";
	public static final String COURSE_ID_1 = "c1";
	public static final String COURSE_NAME_1 = "Mathematics";
	public static final String COURSE_ID_2 = "c2";
	public static final String COURSE_NAME_2 = "Physics";

    @Test
    public void testRejectRegistrationWithoutStudent() {
        Course course = new Course("c1", "Mathematics");

        assertThatThrownBy(() -> new Registration(null, course))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Registration requires a student");
        
    }

    @Test
    public void testRejectRegistrationWithoutCourse() {
        Student student = new Student("s1", "Alice");

        assertThatThrownBy(() -> new Registration(student, null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Registration requires a course");
    }
    @Test
    public void testCreateRegistrationLinkingStudentAndCourse() {
        Student student = new Student(STUDENT_ID, STUDENT_NAME);
        Course course = new Course(COURSE_ID_1, COURSE_NAME_1);

        Registration registration = new Registration(student, course);

        assertThat(registration.getStudent()).isEqualTo(student);
        assertThat(registration.getCourse()).isEqualTo(course);
    }

    @Test
    public void testExposeStudentIdAndName() {
        Student student = new Student(STUDENT_ID, STUDENT_NAME);

        assertThat(student.getId()).isEqualTo(STUDENT_ID);
        assertThat(student.getName()).isEqualTo(STUDENT_NAME);
    }

    @Test
    public void testExposeCourseIdAndName() {
        Course course = new Course(COURSE_ID_1, COURSE_NAME_1);

        assertThat(course.getId()).isEqualTo(COURSE_ID_1);
        assertThat(course.getName()).isEqualTo(COURSE_NAME_1);
    }
    
    @Test
    public void testRecognizeDuplicateRegistrationForSameStudentAndCourse() {
        Student alice = new Student(STUDENT_ID, STUDENT_NAME);
        Course mathematics = new Course(COURSE_ID_1, COURSE_NAME_1);
        Registration registration = new Registration(alice, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(alice, mathematics))).isTrue();
    }
    @Test
    public void testRecognizeDuplicateRegistrationForSameStudentAndCourseWhenInstancesAreDifferent() {
        Student alice = new Student(STUDENT_ID, STUDENT_NAME);
        Student sameStudentDifferentInstance = new Student(STUDENT_ID, STUDENT_NAME);
        Course mathematics = new Course(COURSE_ID_1, COURSE_NAME_1);
        Course sameCourseDifferentInstance = new Course(COURSE_ID_1, COURSE_NAME_1);
        Registration registration = new Registration(alice, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(sameStudentDifferentInstance, sameCourseDifferentInstance))).isTrue();
    }
    @Test
    public void testRecognizeDuplicateWhenSameIdsAndDifferentNames() {
        Registration registration = new Registration(
                new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID_1, COURSE_NAME_1));
        Registration sameIdsDifferentNames = new Registration(
                new Student(STUDENT_ID, "Alicia"), new Course(COURSE_ID_1, "Maths"));

        assertThat(registration.isDuplicateOf(sameIdsDifferentNames)).isTrue();
    }
    
    @Test
    public void testDuplicateRegistrationWhenOtherRegistrationisNull() {
        Student alice = new Student(STUDENT_ID, STUDENT_NAME);
        Course mathematics = new Course(COURSE_ID_1, COURSE_NAME_1);
        Registration registration = new Registration(alice, mathematics);

        assertThat(registration.isDuplicateOf(null)).isFalse();
    }
    
    @Test
    public void testShouldNotTreatDifferentCourseButSameStudentAsDuplicateRegistration() {
    	Student student = new Student(STUDENT_ID, STUDENT_NAME);
        Student sameStudentDifferentInstance = new Student(STUDENT_ID, STUDENT_NAME);
        Course mathematics = new Course(COURSE_ID_1, COURSE_NAME_1);
        Course physics = new Course(COURSE_ID_2, COURSE_NAME_2);
        Registration registration = new Registration(student, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(sameStudentDifferentInstance, physics))).isFalse();
    }
    @Test
    public void testShouldNotTreatDifferentStudensButSameCourseAsDuplicateRegistration() {
    	Student student = new Student(STUDENT_ID, STUDENT_NAME);
        Student student2 = new Student(STUDENT_ID_2, STUDENT_NAME_2);
        Course mathematics = new Course(COURSE_ID_1, COURSE_NAME_1);
        Registration registration = new Registration(student, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(student2, mathematics))).isFalse();
    }

}
