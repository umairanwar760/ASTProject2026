package com.umair.app.student_courses;

import com.umair.app.student_courses.repository.RegistrationRepository;
import java.util.function.Function;

@FunctionalInterface
public interface TransactionCode<T> extends Function<RegistrationRepository, T> {
}
