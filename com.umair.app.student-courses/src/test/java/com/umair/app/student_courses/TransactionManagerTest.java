package com.umair.app.student_courses;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.RegistrationRepository;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class TransactionManagerTest {
	
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "ALice";
	public static final String COURSE_ID = "c1";
	public static final String COURSE_NAME = "Mathematics";
	public static final String COURSE_ID_2 = "c2";
	public static final String COURSE_NAME_2 = "Physics";

    @Mock
    private RegistrationRepository registrationRepository;

    private AutoCloseable closeable;
    private TransactionManager transactionManager;
    private Student student;
    private Course course;

    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        transactionManager = new DefaultTransactionManager(registrationRepository);
        student = new Student(STUDENT_ID, STUDENT_NAME);
        course = new Course(COURSE_ID, COURSE_NAME);
    }

    @After
    public void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    public void testCommitTransactionWhenCodeCompletesSuccessfully() {
        Registration registration = new Registration(student, course);
        when(registrationRepository.exists(STUDENT_ID, COURSE_ID)).thenReturn(false);

        Registration result = transactionManager.doInTransaction(repository -> {
            if (repository.exists(STUDENT_ID, COURSE_ID)) {
                throw new IllegalStateException("already registered");
            }
            repository.save(registration);
            return registration;
        });

        assertThat(result).isSameAs(registration);
        verify(registrationRepository).save(registration);
    }

    @Test
    public void testExposeTransactionalRepositoryValuesToTheCode() {
        Registration first = new Registration(student, course);
        Course course2 = new Course(COURSE_ID_2,COURSE_NAME_2);
        Registration second = new Registration(student, course2);
        when(registrationRepository.findByStudentId(STUDENT_ID)).thenReturn(Arrays.asList(first, second));

        List<Registration> registrations = transactionManager.doInTransaction(repository ->
                repository.findByStudentId(STUDENT_ID));

        assertThat(registrations).containsExactly(first, second);
    }

    @Test
    public void testRollbackWhenTransactionCodeThrowsException() {
        when(registrationRepository.exists(STUDENT_ID, COURSE_ID)).thenReturn(false);

        assertThatThrownBy(() -> transactionManager.doInTransaction(repository -> {
            if (repository.exists(STUDENT_ID, COURSE_ID)) {
                throw new IllegalStateException("already registered");
            }
            repository.save(new Registration(student, course));
            throw new IllegalStateException("rollback triggered");
        })).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("rollback triggered");

        verify(registrationRepository).save(any(Registration.class));
    }
}
