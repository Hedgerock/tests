package com.hedgerock.reactive_tests.exception;

public class DeveloperAlreadyExistsException extends ApiException {
    public DeveloperAlreadyExistsException(String message, String errorCode) {
        super(message, errorCode);
    }
}
