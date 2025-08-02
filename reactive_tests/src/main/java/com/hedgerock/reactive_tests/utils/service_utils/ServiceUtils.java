package com.hedgerock.reactive_tests.utils.service_utils;

import com.hedgerock.reactive_tests.exception.DeveloperAlreadyExistsException;
import com.hedgerock.reactive_tests.exception.DeveloperNotFoundException;
import com.hedgerock.reactive_tests.repository.DeveloperRepository;
import lombok.experimental.UtilityClass;
import reactor.core.publisher.Mono;

import java.util.Objects;

@UtilityClass
public class ServiceUtils {
    public static DeveloperNotFoundException getDeveloperNotFoundException(final Long id) {
        final String message = "Developer with id %d is not found".formatted(id);
        final String code = "DEVELOPER_NOT_FOUND";

        return new DeveloperNotFoundException(message, code);
    }

    public static DeveloperAlreadyExistsException getDeveloperAlreadyExistsException(String email) {
        final String message = "Developer with email %s already exists!"
                .formatted(email);
        final String code = "DEVELOPER_DUPLICATE_EMAIL";

        return new DeveloperAlreadyExistsException(message, code);
    }

    public static Mono<Void> checkIfExistsByEmail(
            String email, DeveloperRepository developerRepository) {
        return developerRepository.findByEmail(email)
                .flatMap(developer -> Objects.nonNull(developer)
                        ? Mono.error(getDeveloperAlreadyExistsException(email))
                        : Mono.empty()
                );
    }
}
