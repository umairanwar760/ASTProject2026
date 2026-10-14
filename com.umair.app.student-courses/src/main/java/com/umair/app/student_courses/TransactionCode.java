package com.umair.app.student_courses;

import com.umair.app.student_courses.repository.CourseRegistrationRepository;
import java.util.function.Function;

@FunctionalInterface
public interface TransactionCode<T> extends Function<CourseRegistrationRepository, T> {
}
