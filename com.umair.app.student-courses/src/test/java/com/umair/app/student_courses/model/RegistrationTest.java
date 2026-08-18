package com.umair.app.student_courses.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class RegistrationTest {

    @Test
    public void createRegistrationLinkingStudentAndCourse() {
        Student student = new Student("s1", "Alice");
        Course course = new Course("c1", "Mathematics");

        Registration registration = new Registration(student, course);

        assertThat(registration.getStudent()).isEqualTo(student);
        assertThat(registration.getCourse()).isEqualTo(course);
    }

    @Test
    public void exposeStudentIdAndName() {
        Student student = new Student("s1", "Alice");

        assertThat(student.getId()).isEqualTo("s1");
        assertThat(student.getName()).isEqualTo("Alice");
    }

    @Test
    public void exposeCourseIdAndName() {
        Course course = new Course("c1", "Mathematics");

        assertThat(course.getId()).isEqualTo("c1");
        assertThat(course.getName()).isEqualTo("Mathematics");
    }

    @Test
    public void recognizeDuplicateRegistrationForSameStudentAndCourse() {
        Student alice = new Student("s1", "Alice");
        Student sameStudentDifferentInstance = new Student("s1", "Alice");
        Course mathematics = new Course("c1", "Mathematics");
        Course sameCourseDifferentInstance = new Course("c1", "Mathematics");
        Registration registration = new Registration(alice, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(sameStudentDifferentInstance, sameCourseDifferentInstance))).isTrue();
    }

    @Test
    public void shouldNotTreatDifferentCourseAsDuplicateRegistration() {
        Student student = new Student("s1", "Alice");
        Student sameStudentDifferentInstance = new Student("s1", "Alice");
        Course mathematics = new Course("c1", "Mathematics");
        Course physics = new Course("c2", "Physics");
        Course sameCourseDifferentInstance = new Course("c2", "Physics");
        Registration registration = new Registration(student, mathematics);

        assertThat(registration.isDuplicateOf(new Registration(sameStudentDifferentInstance, sameCourseDifferentInstance))).isFalse();
    }

}
