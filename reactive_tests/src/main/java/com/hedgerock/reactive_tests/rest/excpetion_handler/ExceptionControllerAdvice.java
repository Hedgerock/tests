package com.hedgerock.reactive_tests.rest.excpetion_handler;

import com.hedgerock.reactive_tests.dto.ExceptionDTO;
import com.hedgerock.reactive_tests.exception.ApiException;
import com.hedgerock.reactive_tests.exception.DeveloperAlreadyExistsException;
import com.hedgerock.reactive_tests.exception.DeveloperNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@ControllerAdvice
public class ExceptionControllerAdvice {

    private<T extends ApiException> Mono<ResponseEntity<Map<String, List<ExceptionDTO>>>> getResponse(
            T exception, int httpStatus
    ) {
        final ExceptionDTO exceptionDTO = ExceptionDTO.builder()
                .status(httpStatus)
                .message(exception.getMessage())
                .code(exception.getErrorCode())
                .build();

        return Mono.just(
                ResponseEntity
                        .status(httpStatus)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body(Map.of("errors", List.of(exceptionDTO)))
        );
    }

    @ExceptionHandler(DeveloperAlreadyExistsException.class)
    public Mono<ResponseEntity<Map<String, List<ExceptionDTO>>>> handleDeveloperAlreadyExistsException(
            DeveloperAlreadyExistsException exception) {
        final int httpStatus = HttpStatus.BAD_REQUEST.value();
        return getResponse(exception, httpStatus);
    }

    @ExceptionHandler(DeveloperNotFoundException.class)
    public Mono<ResponseEntity<Map<String, List<ExceptionDTO>>>> handleDeveloperNotFoundException(
            DeveloperNotFoundException exception) {
        final int httpStatus = HttpStatus.NOT_FOUND.value();
        return getResponse(exception, httpStatus);
    }

}
