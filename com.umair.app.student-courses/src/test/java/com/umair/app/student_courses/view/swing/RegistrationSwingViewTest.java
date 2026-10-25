package com.umair.app.student_courses.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.util.Arrays;

import com.umair.app.student_courses.controller.RegistrationController;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

@RunWith(GUITestRunner.class)
public class RegistrationSwingViewTest extends AssertJSwingJUnitTestCase {

    private FrameFixture window;
    private RegistrationSwingView registrationView;

    @Mock
    private RegistrationController registrationController;

    private AutoCloseable closeable;

    @Override
    protected void onSetUp() {
        closeable = MockitoAnnotations.openMocks(this);
        GuiActionRunner.execute(() -> {
        	registrationView = new RegistrationSwingView();
        	registrationView.setRegistrationController(registrationController);
            return registrationView;
        });
        window = new FrameFixture(robot(), registrationView);
        window.show();
        robot().waitForIdle();
    }

    @Override
    protected void onTearDown() throws Exception {
        closeable.close();
    }

    @Test
    @GUITest
    public void testRegistrationControlsInitialStates() {
        window.requireTitle("Student Course Registration");
        window.label(JLabelMatcher.withText("Student ID").andShowing());
        window.textBox("studentIdField").requireEnabled();
        window.label(JLabelMatcher.withText("Course ID").andShowing());
        window.textBox("courseIdField").requireEnabled();
        window.button(JButtonMatcher.withText("Register")).requireDisabled();
        window.button("showRegistrationsButton").requireDisabled();
        window.label("statusLabel").requireText(" ");
    }

    @Test
    public void testRegisterButtonDisabledWhenStudentIdIsMissing() {
        window.textBox("courseIdField").enterText("c1");

        window.button(JButtonMatcher.withText("Register")).requireDisabled();
    }

    @Test
    public void testRegisterButtonDisabledWhenCourseIdIsMissing() {
        window.textBox("studentIdField").enterText("s1");

        window.button(JButtonMatcher.withText("Register")).requireDisabled();
    }

    @Test
    public void testRegisterButtonDisabledWhenStudentIdContainsOnlyWhitespace() {
        window.textBox("studentIdField").enterText(" ");
        window.textBox("courseIdField").enterText("c1");

        window.button(JButtonMatcher.withText("Register")).requireDisabled();
    }
    @Test
    public void testRegisterButtonDisabledWhenCourseIdContainsOnlyWhitespace() {
        window.textBox("studentIdField").enterText("s1");
        window.textBox("courseIdField").enterText(" ");

        window.button(JButtonMatcher.withText("Register")).requireDisabled();
    }
    @Test
    public void testRegisterButtonEnabledWhenBothIdsAreEntered() {
        window.textBox("studentIdField").enterText("s1");
        window.textBox("courseIdField").enterText("c1");

        window.button(JButtonMatcher.withText("Register")).requireEnabled();
    }

    @Test
    public void testRegisterButtonShouldDelegateToRegistrationController() {
        window.textBox("studentIdField").enterText("s1");
        window.textBox("courseIdField").enterText("c1");
        window.button("registerButton").click();

        verify(registrationController).register("s1", "c1");
    }

    @Test
    @GUITest
    public void testRegistrationSucceededShouldShowSuccessMessage() {
        Registration registration = new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics"));

        GuiActionRunner.execute(() -> registrationView.registrationSucceeded(registration));

        window.label("statusLabel").requireText("Registration successful");
    }

    @Test
    @GUITest
    public void testRegistrationFailedShouldShowErrorMessage() {
        GuiActionRunner.execute(() -> registrationView.registrationFailed("Student is already registered to this course"));

        assertThat(window.label("statusLabel").text())
                .isEqualTo("Student is already registered to this course");
    }
    
    @Test
    public void testShowRegistrationsButtonDisabledWhenStudentIdIsMissing() {
        window.button("showRegistrationsButton").requireDisabled();
    }

    @Test
    public void testShowRegistrationsButtonShouldDelegateToRegistrationController() {
        window.textBox("studentIdField").enterText("s1");
        window.button("showRegistrationsButton").click();

        verify(registrationController).findRegistrationsForStudent("s1");
    }

    @Test
    @GUITest
    public void testShowRegistrationsShouldPopulateRegistrationList() {
        Registration mathematics = new Registration(
                new Student("s1", "Alice"), new Course("c1", "Mathematics"));
        Registration physics = new Registration(
                new Student("s1", "Alice"), new Course("c2", "Physics"));

        GuiActionRunner.execute(() -> registrationView.showRegistrations(Arrays.asList(mathematics, physics)));

        assertThat(window.list("registrationsList").contents())
                .containsExactly("Alice - Mathematics", "Alice - Physics");
    }

    @Test
    @GUITest
    public void testShowRegistrationsShouldClearRegistrationListWhenEmpty() {
        GuiActionRunner.execute(() -> registrationView.showRegistrations(Arrays.asList(
                new Registration(new Student("s1", "Alice"), new Course("c1", "Mathematics")))));
        GuiActionRunner.execute(() -> registrationView.showRegistrations(Arrays.asList()));

        assertThat(window.list("registrationsList").contents()).isEmpty();
    }
    
}
