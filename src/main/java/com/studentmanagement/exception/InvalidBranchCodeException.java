package com.studentmanagement.exception;

public class InvalidBranchCodeException extends RuntimeException {

    public InvalidBranchCodeException() {
        super("Branch code must be 2 to 8 letters or numbers.");
    }
}
