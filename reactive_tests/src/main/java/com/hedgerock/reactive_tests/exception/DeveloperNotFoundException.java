package com.hedgerock.reactive_tests.exception;

public class DeveloperNotFoundException extends ApiException {
    public DeveloperNotFoundException(String message, String errorCode) {
        super(message, errorCode);
    }
}
