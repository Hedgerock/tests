package com.hedgerock.tests_project.repository;

import com.hedgerock.tests_project.entity.DeveloperEntity;
import com.hedgerock.tests_project.entity.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.NoSuchElementException;

import static com.hedgerock.tests_project.util.DataUtils.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
public class DeveloperRepositoryTests {

    @Autowired
    private DevelopersRepository developersRepository;

    @BeforeEach
    public void setUp() {
        developersRepository.deleteAll();
    }

    @Test
    @DisplayName("Test deleting Developer functionality")
    public void givenCreatedDeveloper_whenDeleteDeveloper_returnVoid() {
        //given

        final DeveloperEntity developerForDelete = getTheXackiTestovichTransient();
        developersRepository.save(developerForDelete);

        //when
        final DeveloperEntity getDeveloperForDelete = getTheXackiTestovichPersisted();
        developersRepository.delete(getDeveloperForDelete);

        //then

        assertThatThrownBy(() -> developersRepository.findById(1L).orElseThrow())
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Test changing developer status to delete functionality")
    public void givenCreatedDeveloper_whenDeleteDeveloper_thenDeveloperStatusEqualsDelete() {
        //given

        final DeveloperEntity developerForDelete = getTheXackiTestovichTransient();
        developersRepository.save(developerForDelete);

        //when
        developerForDelete.setStatus(Status.DELETE);

        final DeveloperEntity obtainedDeveloper = developersRepository.save(developerForDelete);

        //then

        assertThat(obtainedDeveloper).isNotNull();
        assertThat(obtainedDeveloper.getStatus()).isEqualTo(Status.DELETE);
    }

    @Test
    @DisplayName("Test find active developers by speciality functionality")
    public void givenCreatedDevelopers_whenFindAllBySpecialityAndActiveStatus_thenReturnListOfDevelopers() {
        //given

        final DeveloperEntity firstDeveloper = getHedgerockTestovichTransient();
        final DeveloperEntity secondDeveloper = getSlayzerTestovichTransient();
        final DeveloperEntity thirdDeveloper = getTheXackiTestovichTransient();

        saveAll(developersRepository, firstDeveloper, secondDeveloper, thirdDeveloper);

        //when

        final List<DeveloperEntity> obtainedDevelopers = developersRepository.findAllActiveBySpeciality("Java");

        //then

        assertThat(obtainedDevelopers).isNotEmpty();
        assertThat(obtainedDevelopers.size()).isEqualTo(3);
    }

    @Test
    @DisplayName("Test developer not found functionality")
    public void givenNotSavedEmail_whenGetByEmail_thenThrowsNoSuchElementException() {
        //given

        final String email = "not_existed_email@gmail.com";

        //when & then

        assertThatThrownBy(() -> developersRepository.findByEmail(email).orElseThrow())
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Test find developer by email functionality")
    public void givenDeveloperSaved_whenGetByEmail_thenDeveloperIsReturned() {
        //given
        final String email = "hedgerock@gmail.com";

        final DeveloperEntity developer = getHedgerockTestovichTransient();
        developersRepository.save(developer);

        //when

        final DeveloperEntity obtainedDeveloper = developersRepository.findByEmail(email).orElseThrow();

        //then

        assertThat(obtainedDeveloper).isNotNull();
        assertThat(obtainedDeveloper.getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Test find all developers functionality")
    public void givenThreeCreatedDevelopers_whenFindAll_thenAllDevelopersAreReturn() {
        //given
        final DeveloperEntity firstDeveloper = getHedgerockTestovichTransient();
        final DeveloperEntity secondDeveloper = getSlayzerTestovichTransient();
        final DeveloperEntity thirdDeveloper = getTheXackiTestovichTransient();

        saveAll(developersRepository, firstDeveloper, secondDeveloper, thirdDeveloper);

        //when

        final List<DeveloperEntity> developers = developersRepository.findAll();

        //then

        assertThat(developers).isNotEmpty();

        assertThat(developers.get(0)).isEqualTo(getHedgerockTestovichPersisted());
        assertThat(developers.get(1)).isEqualTo(getSlayzerTestovichPersisted());
        assertThat(developers.get(2)).isEqualTo(getTheXackiTestovichPersisted());
    }

    @Test
    @DisplayName("Test failure of finding current Developer")
    public void givenDeveloperNotCreated_wheGetById_thenThrowNoSuchElementException() {
        //given

        //when & then

        assertThatThrownBy(() -> developersRepository.findById(9999L).orElseThrow())
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Test find developer functionality")
    public void givenDeveloperCreated_whenGetById_thenDeveloperIsReturned() {
        //given

        final DeveloperEntity developerToCreate = getHedgerockTestovichTransient();
        developersRepository.save(developerToCreate);

        //when

        final DeveloperEntity obtainedDeveloper = developersRepository.findById(developerToCreate.getId())
                .orElseThrow();

        //then

        assertThat(obtainedDeveloper).isNotNull();
        assertThat(obtainedDeveloper.getEmail()).isEqualTo("hedgerock@gmail.com");
    }

    @Test
    @DisplayName("Test update developer functionality")
    public void givenDeveloperToUpdate_whenSave_thenEmailIsChanged() {
        //given

        final String updatedEmail = "updated@gmail.com";
        final DeveloperEntity developerToCreate = getHedgerockTestovichTransient();
        developersRepository.save(developerToCreate);

        //when

        final DeveloperEntity developerToUpdate = developersRepository.findById(developerToCreate.getId())
                .orElseThrow();

        developerToUpdate.setEmail(updatedEmail);
        final DeveloperEntity updatedDeveloper = developersRepository.save(developerToUpdate);

        //then

        assertThat(updatedDeveloper).isNotNull();
        assertThat(updatedDeveloper.getEmail()).isEqualTo(updatedEmail);
    }

    @Test
    @DisplayName("Test save developer functionality")
    public void givenDeveloperEntity_whenSave_thenDeveloperIsCreated() {
        //given

        final DeveloperEntity developerToSave = getHedgerockTestovichTransient();
        //when

        final DeveloperEntity savedDeveloper = developersRepository.save(developerToSave);

        //then

        assertThat(savedDeveloper).isNotNull();
        assertThat(savedDeveloper.getId()).isNotNull();
    }
}
