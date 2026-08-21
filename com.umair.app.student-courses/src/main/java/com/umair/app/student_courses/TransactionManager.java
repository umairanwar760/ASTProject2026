package com.umair.app.student_courses;

public interface TransactionManager {
    <T> T doInTransaction(TransactionCode<T> code);
}
