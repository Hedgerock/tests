package com.hedgerock.reactive_tests.repository;

import com.hedgerock.reactive_tests.config.PostgreTestContainerConfig;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import com.hedgerock.reactive_tests.utils.DataUtils;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.context.annotation.Import;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataR2dbcTest
@Import(PostgreTestContainerConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
public class DeveloperRepositoryTests {

    @Autowired
    private DeveloperRepository developerRepository;

    @AfterEach
    public void tearDown() {
        developerRepository.deleteAll().block();
    }

    @Test
    @DisplayName("Test developer hard deleting functionality")
    public void givenDeveloper_whenHardDeleteById_thenDeveloperIsSuccessfullyDeleted() {
        //given
        final DeveloperEntity developer = DataUtils.getTheXackiTestovichTransient();
        final DeveloperEntity developerForDelete = developerRepository.save(developer).block();
        //when
        Assertions.assertNotNull(developerForDelete);
        assertThat(developerForDelete.getId()).isNotNull();

        developerRepository.deleteById(developerForDelete.getId()).block();
        StepVerifier.create(developerRepository.findById(developerForDelete.getId()))
                //then
                .expectNextCount(0)
                .verifyComplete();
    }

    @Test
    @DisplayName("Test developer soft deleting functionality")
    public void givenDeveloper_whenSoftDeleteById_thenDeveloperChangedStatusFromActiveToDelete() {
        //given
        final DeveloperEntity developer = DataUtils.getTheXackiTestovichTransient();
        final DeveloperEntity developerForDelete = developerRepository.save(developer).block();
        //when
        assertThat(developerForDelete).isNotNull();
        developerForDelete.setStatus(Status.DELETE);
        StepVerifier.create(developerRepository.save(developerForDelete))
        //then
                .assertNext(result -> {
                    assertThat(result).isNotNull();
                    assertThat(result.getStatus()).isEqualTo(Status.DELETE);
                }).verifyComplete();
    }

    @Test
    @DisplayName("Test update developer functionality case when update all fields")
    public void givenDeveloper_whenUpdateAllFields_thenReturnUpdatedDeveloper() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity developerForUpdate = developerRepository.save(developer).block();
        //when
        assertThat(developerForUpdate).isNotNull();
        developerForUpdate.setFirstName("new_name");
        developerForUpdate.setLastName("hedgerockovich");
        developerForUpdate.setEmail("new_email@gmail.com");
        developerForUpdate.setSpeciality("C++");

        StepVerifier.create(developerRepository.save(developerForUpdate))
                //then
                .assertNext(result -> {
                    assertThat(result).isNotNull();
                    assertThat(result.getId()).isEqualTo(developerForUpdate.getId());
                    assertThat(result.getFirstName()).isEqualTo("new_name");
                    assertThat(result.getLastName()).isEqualTo("hedgerockovich");
                    assertThat(result.getEmail()).isEqualTo("new_email@gmail.com");
                    assertThat(result.getSpeciality()).isEqualTo("C++");
                    assertThat(result.getStatus()).isEqualTo(developer.getStatus());
                }).verifyComplete();
    }

    @Test
    @DisplayName("Test update developer functionality")
    public void givenDeveloper_whenUpdate_thenReturnUpdatedDeveloper() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity developerForUpdate = developerRepository.save(developer).block();
        //when
        assertThat(developerForUpdate).isNotNull();
        developerForUpdate.setLastName("hedgerockovich");

        StepVerifier.create(developerRepository.save(developerForUpdate))
        //then
                .assertNext(result -> {
                    assertThat(result).isNotNull();
                    assertThat(result.getId()).isEqualTo(developerForUpdate.getId());
                    assertThat(result.getFirstName()).isEqualTo(developer.getFirstName());
                    assertThat(result.getLastName()).isEqualTo("hedgerockovich");
                    assertThat(result.getEmail()).isEqualTo(developer.getEmail());
                    assertThat(result.getSpeciality()).isEqualTo(developer.getSpeciality());
                    assertThat(result.getStatus()).isEqualTo(developer.getStatus());
                }).verifyComplete();
    }

    @Test
    @DisplayName("Test find all active developers by speciality functionality case when developers not found")
    public void givenThreeDevelopers_whenGetAllBySpeciality_thenReturnEmptyList() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichTransientDeleted();
        final DeveloperEntity thirdDeveloper = DataUtils.getTheXackiTestovichTransient();

        developerRepository.saveAll(List.of(firstDeveloper, secondDeveloper, thirdDeveloper))
                .blockLast();
        //when
        StepVerifier.create(developerRepository.findAllActiveBySpeciality("C++").collectList())
        //then
                .assertNext(result -> assertThat(result).isEmpty())
                .verifyComplete();
    }

    @Test
    @DisplayName("Test find all active developers by speciality functionality")
    public void givenThreeDevelopers_whenGetAllBySpeciality_thenReturnTwoDevelopers() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichTransient();
        final DeveloperEntity thirdDeveloper = DataUtils.getSherlockTestovichTransient();

        developerRepository.saveAll(List.of(firstDeveloper, secondDeveloper, thirdDeveloper))
                .blockLast();
        //when

        StepVerifier.create(developerRepository.findAllActiveBySpeciality("Java").collectList())
                //then
                .assertNext(result -> {
                    assertThat(result).isNotEmpty();
                    assertThat(result).hasSize(2);
                    assertThat(result).allMatch(developer ->
                            developer.getStatus().equals(Status.ACTIVE) && developer.getSpeciality().equals("Java"));
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Test get all developers functionality")
    public void givenThreeSoftDeletedDevelopers_whenGetAll_thenReturnEmptyList() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichTransientDeleted();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichTransientDeleted();
        final DeveloperEntity thirdDeveloper = DataUtils.getTheXackiTestovichTransientDeleted();

        developerRepository.saveAll(List.of(firstDeveloper, secondDeveloper, thirdDeveloper))
                .blockLast();
        //when
        StepVerifier.create(developerRepository.findAllByStatus(Status.ACTIVE).collectList())
                //then
                .assertNext(result -> assertThat(result).isEmpty())
                .verifyComplete();
    }

    @Test
    @DisplayName("Test get all developers functionality")
    public void givenThreeDevelopers_whenGetAll_thenReturnFluxOfThreeDevelopers() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichTransient();
        final DeveloperEntity thirdDeveloper = DataUtils.getTheXackiTestovichTransient();

        developerRepository.saveAll(List.of(firstDeveloper, secondDeveloper, thirdDeveloper))
                .blockLast();
        //when
        StepVerifier.create(developerRepository.findAllByStatus(Status.ACTIVE).collectList())
        //then
                .assertNext(result -> {
                    assertThat(result).isNotEmpty();
                    assertThat(result).hasSize(3);
                    assertThat(result).allMatch(developer ->
                            developer.getStatus().equals(Status.ACTIVE));
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Test save functionality")
    public void givenDeveloper_whenSaveDeveloper_thenReturnPersistedDeveloper() {
        //given
        final DeveloperEntity developer = DataUtils.getSlayzerTestovichTransient();
        //when
        StepVerifier.create(developerRepository.save(developer))
        //then
                .assertNext(result -> {
                    assertThat(result).isNotNull();
                    assertThat(result.getId()).isNotNull();
                    assertThat(result.getFirstName()).isEqualTo("slayzer");
                    assertThat(result.getLastName()).isEqualTo("testovich");
                    assertThat(result.getEmail()).isEqualTo("slayzer@gmail.com");
                    assertThat(result.getSpeciality()).isEqualTo("Java");
                    assertThat(result.getStatus()).isEqualTo(Status.ACTIVE);
                }).verifyComplete();
    }

}
