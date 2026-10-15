package com.umair.app.student_courses.view;

import com.umair.app.student_courses.model.Registration;
import java.util.List;

public interface RegistrationView {

    void registrationSucceeded(Registration registration);

    void registrationFailed(String message);

    void showRegistrations(List<Registration> registrations);
}