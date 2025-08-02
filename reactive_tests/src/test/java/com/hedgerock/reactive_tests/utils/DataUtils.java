package com.hedgerock.reactive_tests.utils;

import com.hedgerock.reactive_tests.dto.DeveloperDTO;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import com.hedgerock.reactive_tests.exception.ApiException;
import com.hedgerock.reactive_tests.exception.DeveloperAlreadyExistsException;
import com.hedgerock.reactive_tests.exception.DeveloperNotFoundException;
import org.springframework.data.repository.CrudRepository;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DataUtils {
    /**
     * TRANSIENT AND ACTIVE
     */

    public static DeveloperEntity getHedgerockTestovichTransient() {
        return DeveloperEntity.builder()
                .firstName("hedgerock")
                .lastName("testovich")
                .email("hedgerock@gmail.com")
                .speciality("Java")
                .status(Status.ACTIVE)
                .build();
    }

    public static DeveloperEntity getSlayzerTestovichTransient() {
        return DeveloperEntity.builder()
                .firstName("slayzer")
                .lastName("testovich")
                .email("slayzer@gmail.com")
                .speciality("Java")
                .status(Status.ACTIVE)
                .build();
    }

    public static DeveloperEntity getTheXackiTestovichTransient() {
        return DeveloperEntity.builder()
                .firstName("thexacki")
                .lastName("testovich")
                .email("thexacki@gmail.com")
                .speciality("Java")
                .status(Status.ACTIVE)
                .build();
    }

    public static DeveloperEntity getSherlockTestovichTransient() {
        return DeveloperEntity.builder()
                .firstName("sherlock")
                .lastName("testovich")
                .email("sherlock@gmail.com")
                .speciality("SQL")
                .status(Status.ACTIVE)
                .build();
    }

    /**
     * TRANSIENT AND DELETED
     */

    public static DeveloperEntity getHedgerockTestovichTransientDeleted() {
        return DeveloperEntity.builder()
                .firstName("hedgerock")
                .lastName("testovich")
                .email("hedgerock@gmail.com")
                .speciality("Java")
                .status(Status.DELETE)
                .build();
    }

    public static DeveloperEntity getSlayzerTestovichTransientDeleted() {
        return DeveloperEntity.builder()
                .firstName("slayzer")
                .lastName("testovich")
                .email("slayzer@gmail.com")
                .speciality("Java")
                .status(Status.DELETE)
                .build();
    }

    public static DeveloperEntity getTheXackiTestovichTransientDeleted() {
        return DeveloperEntity.builder()
                .firstName("thexacki")
                .lastName("testovich")
                .email("thexacki@gmail.com")
                .speciality("Java")
                .status(Status.DELETE)
                .build();
    }

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * PERSISTED AND ACTIVE
     */

    public static DeveloperEntity getHedgerockTestovichPersisted() {
        return DeveloperEntity.builder()
                .id(1L)
                .firstName("hedgerock")
                .lastName("testovich")
                .email("hedgerock@gmail.com")
                .speciality("Java")
                .status(Status.ACTIVE)
                .build();
    }

    public static DeveloperEntity getHedgerockTestovichPersistedUpdated() {
        return DeveloperEntity.builder()
                .id(1L)
                .firstName("hedgerock")
                .lastName("testovich")
                .email("new_email@gamil.com")
                .speciality("Java")
                .status(Status.ACTIVE)
                .build();
    }

    public static DeveloperEntity getSlayzerTestovichPersisted() {
        return DeveloperEntity.builder()
                .id(2L)
                .firstName("slayzer")
                .lastName("testovich")
                .email("slayzer@gmail.com")
                .speciality("Java")
                .status(Status.ACTIVE)
                .build();
    }

    public static DeveloperEntity getTheXackiTestovichPersisted() {
        return DeveloperEntity.builder()
                .id(3L)
                .firstName("thexacki")
                .lastName("testovich")
                .email("thexacki@gmail.com")
                .speciality("Java")
                .status(Status.ACTIVE)
                .build();
    }

    /**
     * PERSISTED AND DELETED
     */

    public static DeveloperEntity getHedgerockTestovichPersistedDeleted() {
        return DeveloperEntity.builder()
                .id(1L)
                .firstName("hedgerock")
                .lastName("testovich")
                .email("hedgerock@gmail.com")
                .speciality("Java")
                .status(Status.DELETE)
                .build();
    }

    public static DeveloperEntity getSlayzerTestovichPersistedDeleted() {
        return DeveloperEntity.builder()
                .id(2L)
                .firstName("slayzer")
                .lastName("testovich")
                .email("slayzer@gmail.com")
                .speciality("Java")
                .status(Status.DELETE)
                .build();
    }

    public static DeveloperEntity getTheXackiTestovichPersistedDeleted() {
        return DeveloperEntity.builder()
                .id(3L)
                .firstName("thexacki")
                .lastName("testovich")
                .email("thexacki@gmail.com")
                .speciality("Java")
                .status(Status.DELETE)
                .build();
    }

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * OTHER UTILS
     */

    @SafeVarargs
    public static<R extends CrudRepository<A, Long>, A> void saveAll(R repository, A... args) {
        repository.saveAll(Arrays.asList(args));
    }

    public static List<DeveloperDTO> transformToDTO(List<DeveloperEntity> developers) {
        return developers.stream().map(DeveloperDTO::fromEntity).toList();
    }

    public static void verifyDeveloperNotFoundException(Throwable e) {
        final String message = "Developer with id 1 is not found";
        final String code = "DEVELOPER_NOT_FOUND";

        Class<DeveloperNotFoundException> exceptionClass = DeveloperNotFoundException.class;
        assertThat(e).isInstanceOf(exceptionClass);

        verifyCurrentException(exceptionClass, e, message, code);
    }

    public static void verifyDeveloperAlreadyExistsException(Throwable e) {
        final String message = "Developer with email hedgerock@gmail.com already exists!";
        final String code = "DEVELOPER_DUPLICATE_EMAIL";

        Class<DeveloperAlreadyExistsException> exceptionClass = DeveloperAlreadyExistsException.class;
        assertThat(e).isInstanceOf(exceptionClass);

        verifyCurrentException(exceptionClass, e, message, code);
    }

    public static<T extends ApiException> void verifyCurrentException(
            Class<T> tClass, Throwable e, String message, String code
    ) {
        final var ex = tClass.cast(e);
        assertThat(ex.getMessage()).isEqualTo(message);
        assertThat(ex.getErrorCode()).isEqualTo(code);
    }
}
