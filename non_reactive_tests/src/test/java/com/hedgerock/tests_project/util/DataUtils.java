package com.hedgerock.tests_project.util;

import com.hedgerock.tests_project.dto.DeveloperDTO;
import com.hedgerock.tests_project.entity.DeveloperEntity;
import com.hedgerock.tests_project.entity.Status;
import org.springframework.data.repository.CrudRepository;

import java.util.Arrays;
import java.util.List;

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
        return developers.stream().map(DeveloperDTO::toDTO).toList();
    }

}
