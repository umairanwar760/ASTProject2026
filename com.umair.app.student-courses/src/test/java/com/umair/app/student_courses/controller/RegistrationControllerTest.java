package com.umair.app.student_courses.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.answer;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.TransactionCode;
import com.umair.app.student_courses.TransactionManager;
import com.umair.app.student_courses.repository.CourseRepository;
import com.umair.app.student_courses.repository.RegistrationRepository;
import com.umair.app.student_courses.repository.StudentRepository;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class RegistrationControllerTest {
	
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "ALice";
	public static final String COURSE_ID = "c1";
	public static final String COURSE_NAME = "Mathematics";
	public static final String COURSE_ID_2 = "c2";
	public static final String COURSE_NAME_2 = "Physics";

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private TransactionManager transactionManager;

    @InjectMocks
    private RegistrationController registrationController;

	private AutoCloseable closeable;
    private Student student;
    private Course course;

    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        
        when(transactionManager.doInTransaction(any()))
        .thenAnswer(answer((TransactionCode<?> code) -> code.apply(registrationRepository)));
        student = new Student(STUDENT_ID, STUDENT_NAME);
        course = new Course(COURSE_ID, COURSE_NAME);
    }

    @After
	public void tearDown() throws Exception {
		closeable.close();
	}

    @Test
    public void testRegisterStudentToCourseWhenNotAlreadyRegistered() {
        when(studentRepository.findById(STUDENT_ID)).thenReturn(student);
        when(courseRepository.findById(COURSE_ID)).thenReturn(course);
        when(registrationRepository.exists(STUDENT_ID, COURSE_ID)).thenReturn(false);

        Registration registration = registrationController.register(STUDENT_ID, COURSE_ID);

        assertThat(registration.getStudent()).isEqualTo(student);
        assertThat(registration.getCourse()).isEqualTo(course);
        verify(registrationRepository).save(registration);
        verify(transactionManager).doInTransaction(any());    
    }

    @Test
    public void testRejectDuplicateRegistration() {
        when(studentRepository.findById(STUDENT_ID)).thenReturn(student);
        when(courseRepository.findById(COURSE_ID)).thenReturn(course);
        when(registrationRepository.exists(STUDENT_ID, COURSE_ID)).thenReturn(true);

        assertThatThrownBy(() -> registrationController.register(STUDENT_ID, COURSE_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already registered");

        verify(registrationRepository, never()).save(any(Registration.class));
    }
    
    @Test
    public void testListRegistrationsForStudentWhenNoCourseRegistered() {
        Registration first = new Registration(student, course);
        Course course2 = new Course(COURSE_ID_2,COURSE_NAME_2);
        Registration second = new Registration(student, course2);
        when(registrationRepository.findByStudentId(STUDENT_ID)).thenReturn(Collections.emptyList());

        List<Registration> registrations = registrationController.findRegistrationsForStudent(STUDENT_ID);

        assertThat(registrations).isEmpty();
        verify(transactionManager).doInTransaction(any());
    }
    
    @Test
    public void testListRegistrationsForStudentWhenCourseRegistered() {
        Registration first = new Registration(student, course);
        Course course2 = new Course(COURSE_ID_2,COURSE_NAME_2);
        Registration second = new Registration(student, course2);
        when(registrationRepository.findByStudentId(STUDENT_ID)).thenReturn(Arrays.asList(first, second));

        List<Registration> registrations = registrationController.findRegistrationsForStudent(STUDENT_ID);

        assertThat(registrations).containsExactly(first, second);
        verify(transactionManager).doInTransaction(any());
    }
}
