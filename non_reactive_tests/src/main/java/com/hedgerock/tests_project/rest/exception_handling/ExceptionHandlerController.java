package com.hedgerock.tests_project.rest.exception_handling;

import com.hedgerock.tests_project.dto.ExceptionDTO;
import com.hedgerock.tests_project.exception.DeveloperAlreadyExistsException;
import com.hedgerock.tests_project.exception.DeveloperNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ExceptionHandlerController {

    @ExceptionHandler(DeveloperAlreadyExistsException.class)
    public ResponseEntity<ExceptionDTO> handleDeveloperAlreadyExistsException(
            DeveloperAlreadyExistsException exception
    ) {
        final ExceptionDTO exceptionDTO = new ExceptionDTO(exception.getMessage());

        return ResponseEntity
                .badRequest()
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(exceptionDTO);
    }

    @ExceptionHandler(DeveloperNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleDeveloperNotFoundExceptionClass(
            DeveloperNotFoundException exception
    ) {
        final ExceptionDTO exceptionDTO = new ExceptionDTO(exception.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(exceptionDTO);
    }

}
