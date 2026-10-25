package com.umair.app.student_courses.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.answer;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
import com.umair.app.student_courses.repository.CourseRegistrationRepository;
import com.umair.app.student_courses.repository.CourseRepository;
import com.umair.app.student_courses.repository.StudentRepository;
import com.umair.app.student_courses.view.RegistrationView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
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
	private CourseRegistrationRepository courseRegistrationRepository;

	@Mock
	private TransactionManager transactionManager;

	@Mock
	private RegistrationView registrationView;
	
	private RegistrationController registrationController;

	private AutoCloseable closeable;
	private Student student;
	private Course course;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		registrationController = new RegistrationController(studentRepository, courseRepository, transactionManager, registrationView);

		when(transactionManager.doInTransaction(any()))
				.thenAnswer(answer((TransactionCode<?> code) -> code.apply(courseRegistrationRepository)));
		student = new Student(STUDENT_ID, STUDENT_NAME);
		course = new Course(COURSE_ID, COURSE_NAME);
	}

	@After
	public void tearDown() throws Exception {
		closeable.close();
	}

	@Test
	public void testRegisterStudentToCourseWhenNotAlreadyRegistered() {
		when(courseRegistrationRepository.findStudentById(STUDENT_ID)).thenReturn(student);
		when(courseRegistrationRepository.findCourseById(COURSE_ID)).thenReturn(course);
		when(courseRegistrationRepository.exists(STUDENT_ID, COURSE_ID)).thenReturn(false);

		registrationController.register(STUDENT_ID, COURSE_ID);
		
        ArgumentCaptor<Registration> registrationCaptor = ArgumentCaptor.forClass(Registration.class);
        verify(courseRegistrationRepository).save(registrationCaptor.capture());
        Registration registration = registrationCaptor.getValue();
        assertThat(registration.getStudent()).isEqualTo(student);
        assertThat(registration.getCourse()).isEqualTo(course);        
        verify(registrationView).registrationSucceeded(registration);
		verify(transactionManager,times(1)).doInTransaction(any());
	}

	@Test
	public void testRegisterStudentToCourseWhenStudentDoesNotExist() {
		when(courseRegistrationRepository.findStudentById(STUDENT_ID)).thenReturn(null);
		when(courseRegistrationRepository.findCourseById(COURSE_ID)).thenReturn(course);

		registrationController.register(STUDENT_ID, COURSE_ID);
		   
        verify(registrationView).registrationFailed("Student does not exist");
	}
	@Test
	public void testRegisterStudentToCourseWhenCourseDoesNotExist() {
		when(courseRegistrationRepository.findStudentById(STUDENT_ID)).thenReturn(student);
		when(courseRegistrationRepository.findCourseById(COURSE_ID)).thenReturn(null);

		registrationController.register(STUDENT_ID, COURSE_ID);
		   
        verify(registrationView).registrationFailed("Course does not exist");
	}
	@Test
	public void testRejectDuplicateRegistration() {
		when(courseRegistrationRepository.findStudentById(STUDENT_ID)).thenReturn(student);
		when(courseRegistrationRepository.findCourseById(COURSE_ID)).thenReturn(course);
		when(courseRegistrationRepository.exists(STUDENT_ID, COURSE_ID)).thenReturn(true);

		registrationController.register(STUDENT_ID, COURSE_ID);

		verify(courseRegistrationRepository, never()).save(any(Registration.class));
        verify(registrationView).registrationFailed("Student is already registered to this course");

	}

	@Test
	public void testListRegistrationsForStudentWhenNoCourseRegistered() {

		when(courseRegistrationRepository.findByStudentId(STUDENT_ID)).thenReturn(Collections.emptyList());

		registrationController.findRegistrationsForStudent(STUDENT_ID);

		verify(registrationView).showRegistrations(Collections.emptyList());
		verify(transactionManager,times(1)).doInTransaction(any());
	}

	@Test
	public void testListRegistrationsForStudentWhenCourseRegistered() {
		Registration first = new Registration(student, course);
		Course course2 = new Course(COURSE_ID_2, COURSE_NAME_2);
		Registration second = new Registration(student, course2);
		when(courseRegistrationRepository.findByStudentId(STUDENT_ID)).thenReturn(Arrays.asList(first, second));

		registrationController.findRegistrationsForStudent(STUDENT_ID);

        List<Registration> registrations = Arrays.asList(first, second);
        verify(registrationView).showRegistrations(registrations);
        verify(transactionManager,times(1)).doInTransaction(any());
	}
}
