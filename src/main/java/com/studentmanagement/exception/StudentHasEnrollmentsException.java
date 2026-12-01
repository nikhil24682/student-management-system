package com.studentmanagement.exception;

public class StudentHasEnrollmentsException extends RuntimeException {

    public StudentHasEnrollmentsException(Integer studentId) {
        super("Student " + studentId + " has enrollment records and cannot be deleted.");
    }
}
