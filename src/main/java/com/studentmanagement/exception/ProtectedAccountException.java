package com.studentmanagement.exception;

public class ProtectedAccountException extends RuntimeException {

    public ProtectedAccountException() {
        super("Administrator accounts cannot be changed here.");
    }
}
