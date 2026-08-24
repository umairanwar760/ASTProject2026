package com.umair.app.student_courses;

import com.umair.app.student_courses.repository.RegistrationRepository;

public class DefaultTransactionManager implements TransactionManager {

    private final RegistrationRepository registrationRepository;

    public DefaultTransactionManager(RegistrationRepository registrationRepository) {
        this.registrationRepository = registrationRepository;
    }

    @Override
    public <T> T doInTransaction(TransactionCode<T> code) {
        return code.apply(registrationRepository);
    }
}
