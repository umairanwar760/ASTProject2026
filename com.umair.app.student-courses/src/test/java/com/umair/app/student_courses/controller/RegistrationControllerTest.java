package com.umair.app.student_courses.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.answer;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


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
}
