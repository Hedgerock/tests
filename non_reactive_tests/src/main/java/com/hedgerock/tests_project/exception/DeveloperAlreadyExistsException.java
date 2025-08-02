package com.hedgerock.tests_project.exception;

public class DeveloperAlreadyExistsException extends RuntimeException {
    public DeveloperAlreadyExistsException(String message) {
        super(message);
    }
}
