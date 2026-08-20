package com.umair.app.student_courses.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class RegistrationTest {
	
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "ALice";
	public static final String COURSE_ID_1 = "c1";
	public static final String COURSE_NAME_1 = "Mathematics";
	public static final String COURSE_ID_2 = "c2";
	public static final String COURSE_NAME_2 = "Physics";

    @Test
    public void createRegistrationLinkingStudentAndCourse() {
        Student student = new Student(STUDENT_ID, STUDENT_NAME);
        Course course = new Course(COURSE_ID_1, COURSE_NAME_1);

        Registration registration = new Registration(student, course);

        assertThat(registration.getStudent()).isEqualTo(student);
        assertThat(registration.getCourse()).isEqualTo(course);
    }

    @Test
    public void exposeStudentIdAndName() {
        Student student = new Student(STUDENT_ID, STUDENT_NAME);

        assertThat(student.getId()).isEqualTo(STUDENT_ID);
        assertThat(student.getName()).isEqualTo(STUDENT_NAME);
    }

    @Test
    public void exposeCourseIdAndName() {
        Course course = new Course(COURSE_ID_1, COURSE_NAME_1);

        assertThat(course.getId()).isEqualTo(COURSE_ID_1);
        assertThat(course.getName()).isEqualTo(COURSE_NAME_1);
    }

    @Test
    public void recognizeDuplicateRegistrationForSameStudentAndCourse() {
        Student alice = new Student(STUDENT_ID, STUDENT_NAME);
        Student sameStudentDifferentInstance = new Student(STUDENT_ID, STUDENT_NAME);
        Course mathematics = new Course(COURSE_ID_1, COURSE_NAME_1);
        Course sameCourseDifferentInstance = new Course(COURSE_ID_1, COURSE_NAME_1);
        Registration registration = new Registration(alice, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(sameStudentDifferentInstance, sameCourseDifferentInstance))).isTrue();
    }

    @Test
    public void shouldNotTreatDifferentCourseAsDuplicateRegistration() {
    	Student student = new Student(STUDENT_ID, STUDENT_NAME);
        Student sameStudentDifferentInstance = new Student(STUDENT_ID, STUDENT_NAME);
        Course mathematics = new Course(COURSE_ID_1, COURSE_NAME_1);
        Course physics = new Course(COURSE_ID_2, COURSE_NAME_2);
        Course sameCourseDifferentInstance = new Course(COURSE_ID_2, COURSE_NAME_2);
        Registration registration = new Registration(student, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(sameStudentDifferentInstance, sameCourseDifferentInstance))).isFalse();
    }

}
