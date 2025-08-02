package com.hedgerock.reactive_tests.dto;

import lombok.Builder;

@Builder
public record ExceptionDTO(
        int status,
        String message,
        String code
) {
}
