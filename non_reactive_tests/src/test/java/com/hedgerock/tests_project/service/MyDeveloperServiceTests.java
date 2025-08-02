package com.hedgerock.tests_project.service;

import com.hedgerock.tests_project.entity.DeveloperEntity;
import com.hedgerock.tests_project.entity.Status;
import com.hedgerock.tests_project.exception.DeveloperAlreadyExistsException;
import com.hedgerock.tests_project.exception.DeveloperNotFoundException;
import com.hedgerock.tests_project.repository.DevelopersRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.hedgerock.tests_project.util.DataUtils.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
public class MyDeveloperServiceTests {

    @Mock
    private DevelopersRepository developersRepository;

    @InjectMocks
    private MyDeveloperService serviceUnderTest;

    @Test
    @DisplayName("Test hard deleting developer functionality case when developer not found")
    public void givenNotExistingId_whenHardDelete_thenThrowsDeveloperNotFoundException() {
        //given
        final long notExistingId = 9999;
        BDDMockito.given(developersRepository.findById(notExistingId))
                .willReturn(Optional.empty());
        //when & then
        assertThatThrownBy(() -> serviceUnderTest.hardDeleteById(notExistingId))
                .isInstanceOf(DeveloperNotFoundException.class)
                .hasMessageContaining(String.valueOf(notExistingId));
    }

    @Test
    @DisplayName("Test hard deleting developer functionality")
    public void givenDeveloperId_whenHardDelete_thenDeveloperIsTotallyTerminatedFromDatabase() {
        //given
        final DeveloperEntity developer = getTheXackiTestovichPersisted();
        BDDMockito.given(developersRepository.findById(developer.getId()))
                .willReturn(Optional.of(developer));
        //when
        serviceUnderTest.hardDeleteById(developer.getId());
        //then

        BDDMockito.then(developersRepository).should().findById(developer.getId());
        BDDMockito.then(developersRepository).should().deleteById(developer.getId());
    }

    @Test
    @DisplayName("Test soft deleting functionality case when developer not found")
    public void givenNotExistingId_whenSoftDelete_thenThrowsDeveloperNotFoundException() {
        //given
        final long id = 9999;
        BDDMockito.given(developersRepository.findById(id))
                .willReturn(Optional.empty());
        //when & then

        assertThatThrownBy(() -> serviceUnderTest.softDeleteById(id))
                .isInstanceOf(DeveloperNotFoundException.class)
                .hasMessageContaining(String.valueOf(id));

        Mockito.verify(developersRepository, Mockito.never())
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test soft deleting functionality")
    public void givenDeveloperId_whenSoftDelete_thenDeveloperStatusChangingFromActiveToDeleted() {
        //given
        final DeveloperEntity originalDeveloper = getTheXackiTestovichPersisted();
        final DeveloperEntity developerForDelete = getTheXackiTestovichPersistedDeleted();

        BDDMockito.given(developersRepository.findById(originalDeveloper.getId()))
                .willReturn(Optional.of(originalDeveloper));

        BDDMockito.given(developersRepository.save(originalDeveloper))
                .willReturn(developerForDelete);
        //when
        serviceUnderTest.softDeleteById(originalDeveloper.getId());
        //then

        assertThat(originalDeveloper.getStatus()).isEqualTo(Status.DELETE);

        BDDMockito.then(developersRepository).should().findById(originalDeveloper.getId());
        BDDMockito.then(developersRepository).should().save(originalDeveloper);
    }

    @Test
    @DisplayName("Test find all active developers with current speciality")
    public void givenNotExistingSpeciality_whenGetAllBySpeciality_thenReturnEmptyList() {
        //given
        final String speciality = "Vibe coder";

        BDDMockito.given(developersRepository.findAllActiveBySpeciality(speciality))
                .willReturn(Collections.emptyList());
        //when
        final List<DeveloperEntity> developers = serviceUnderTest.getAllBySpeciality(speciality);
        //then
        assertThat(developers).isEmpty();

        BDDMockito.then(developersRepository).should().findAllActiveBySpeciality(speciality);
    }

    @Test
    @DisplayName("Test find all active developers with current speciality")
    public void givenSpeciality_whenGetAllBySpeciality_thenReturnListOfDevelopersWithCurrentSpeciality() {
        //given
        final String speciality = "Java";
        final DeveloperEntity firstDeveloper = getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = getSlayzerTestovichPersisted();

        BDDMockito.given(developersRepository.findAllActiveBySpeciality(speciality))
                .willReturn(List.of(firstDeveloper, secondDeveloper));
        //when
        final List<DeveloperEntity> developers = serviceUnderTest.getAllBySpeciality(speciality);
        //then
        assertThat(developers).isNotEmpty();
        assertThat(developers).hasSize(2);
        assertThat(developers)
                .allMatch(developer ->
                        developer.getStatus().equals(Status.ACTIVE) &&
                        developer.getSpeciality().equals(speciality)
                );

        BDDMockito.then(developersRepository).should().findAllActiveBySpeciality(speciality);
    }

    @Test
    @DisplayName("Test get all developers functionality when list is empty")
    public void givenActiveStatus_whenGetAll_thenReturnEmptyList() {
        //given
        final Status activeStatus = Status.ACTIVE;

        BDDMockito.given(developersRepository.findAllByStatus(activeStatus))
                .willReturn(Collections.emptyList());
        //when

        final List<DeveloperEntity> developerEntities = serviceUnderTest.getAll();

        //then

        assertThat(developerEntities).isEmpty();
        BDDMockito.then(developersRepository).should().findAllByStatus(activeStatus);
    }

    @Test
    @DisplayName("Test get all active developers functionality")
    public void givenActiveStatus_whenGetAll_thenReturnListOfActiveDevelopers() {
        //given
        final Status activeStatus = Status.ACTIVE;
        final DeveloperEntity firstDeveloper = getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = getSlayzerTestovichPersisted();
        final DeveloperEntity thirdDeveloper = getTheXackiTestovichPersisted();

        BDDMockito.given(developersRepository.findAllByStatus(activeStatus))
                .willReturn(List.of(firstDeveloper, secondDeveloper, thirdDeveloper));
        //when

        final List<DeveloperEntity> developerEntities = serviceUnderTest.getAll();

        //then

        assertThat(developerEntities).isNotEmpty();
        assertThat(developerEntities).hasSize(3);
        assertThat(developerEntities)
                .allMatch(developer -> developer.getStatus().equals(activeStatus));
        assertThat(developerEntities.get(0)).isEqualTo(firstDeveloper);
        assertThat(developerEntities.get(1)).isEqualTo(secondDeveloper);
        assertThat(developerEntities.get(2)).isEqualTo(thirdDeveloper);

        BDDMockito.then(developersRepository).should().findAllByStatus(activeStatus);
    }

    @Test
    @DisplayName("Test failing find developer by email functionality")
    public void givenNotExistingEmail_whenFindByEmail_thenThrowsDeveloperNotFoundException() {
        //given
        final String notExistingEmail = "i_am_not_existing@gmail.com";
        BDDMockito.given(developersRepository.findByEmail(notExistingEmail))
                .willReturn(Optional.empty());
        //when & then
        assertThatThrownBy(() -> serviceUnderTest.findByEmail(notExistingEmail))
                .isInstanceOf(DeveloperNotFoundException.class)
                .hasMessageContaining(notExistingEmail);

        BDDMockito.then(developersRepository).should().findByEmail(notExistingEmail);
    }

    @Test
    @DisplayName("Test find developer by email functionality")
    public void givenExistingEmail_whenFindByEmail_thenGetDeveloper() {
        //given
        final DeveloperEntity developer = getHedgerockTestovichPersisted();

        BDDMockito.given(developersRepository.findByEmail(developer.getEmail()))
                .willReturn(Optional.of(developer));
        //when
        final DeveloperEntity searchedDeveloper = serviceUnderTest.findByEmail(developer.getEmail());
        //then

        assertThat(searchedDeveloper).isNotNull();
        assertThat(searchedDeveloper.getEmail()).isEqualTo(developer.getEmail());

        BDDMockito.then(developersRepository).should().findByEmail(developer.getEmail());
    }

    @Test
    @DisplayName("Test update developer functionality")
    public void givenExistingDeveloper_whenUpdate_thenGetUpdatedDeveloper() {
        // given
        final String updatedEmail = "new_email@gmail.com";
        final DeveloperEntity originalDeveloper = getHedgerockTestovichPersisted();
        final DeveloperEntity updatedDeveloper = getHedgerockTestovichPersisted();

        updatedDeveloper.setEmail(updatedEmail);

        BDDMockito.given(developersRepository.findById(originalDeveloper.getId()))
                .willReturn(Optional.of(originalDeveloper));

        BDDMockito.given(developersRepository.save(updatedDeveloper))
                .willReturn(updatedDeveloper);

        // when
        final DeveloperEntity result = serviceUnderTest.update(updatedDeveloper);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(updatedEmail);

        BDDMockito.then(developersRepository).should().findById(originalDeveloper.getId());
        BDDMockito.then(developersRepository).should().save(updatedDeveloper);
    }

    @Test
    @DisplayName("Test to find developer case not found functionality")
    public void givenNotExistingId_whenFindById_throwsDeveloperNotFoundException() {
        //given
        final Long notExistingId = 1L;
        //when & then
        assertThatThrownBy(() -> serviceUnderTest.findById(notExistingId))
                .isInstanceOf(DeveloperNotFoundException.class)
                .hasMessageContaining(String.valueOf(notExistingId));
    }

    @Test
    @DisplayName("Test to find developer functionality")
    public void givenId_whenFindById_thenReturnCurrentDeveloper() {
        //given
        final DeveloperEntity existingDeveloper = getHedgerockTestovichPersisted();
        BDDMockito.given(developersRepository.findById(existingDeveloper.getId()))
                .willReturn(Optional.of(existingDeveloper));
        //when
        final DeveloperEntity searchedDeveloper = serviceUnderTest.findById(existingDeveloper.getId());
        //then
        assertThat(searchedDeveloper).isNotNull();
        assertThat(searchedDeveloper.getId()).isEqualTo(existingDeveloper.getId());
        assertThat(searchedDeveloper.getFirstName()).isEqualTo(existingDeveloper.getFirstName());
        assertThat(searchedDeveloper.getLastName()).isEqualTo(existingDeveloper.getLastName());
        assertThat(searchedDeveloper.getEmail()).isEqualTo(existingDeveloper.getEmail());
        assertThat(searchedDeveloper.getStatus()).isEqualTo(existingDeveloper.getStatus());

        BDDMockito.then(developersRepository).should().findById(existingDeveloper.getId());
    }

    @Test
    @DisplayName("Test save developer when developer is exists functionality")
    public void givenAlreadyExistsDeveloper_whenSaveDeveloper_thenThrowsDeveloperAlreadyExistsException() {
        //given
        final DeveloperEntity existedDeveloper = getHedgerockTestovichPersisted();
        Mockito.when(developersRepository.findByEmail(existedDeveloper.getEmail()))
                .thenReturn(Optional.of(existedDeveloper));
        //when & then
        assertThatThrownBy(() -> serviceUnderTest.save(existedDeveloper))
                .isInstanceOf(DeveloperAlreadyExistsException.class)
                .hasMessageContaining(existedDeveloper.getEmail());

        Mockito.verify(developersRepository, Mockito.never())
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test save developer functionality")
    public void givenDeveloperToSave_whenSaveDeveloper_thenRepositoryIsCalled() {
        //given

        final DeveloperEntity developer = getHedgerockTestovichTransient();

        BDDMockito.given(developersRepository.findByEmail(BDDMockito.anyString()))
                        .willReturn(Optional.empty());

        BDDMockito.given(developersRepository.save(BDDMockito.any(DeveloperEntity.class)))
                .willReturn(getHedgerockTestovichPersisted());

        //when

        final DeveloperEntity saveDeveloper = serviceUnderTest.save(developer);

        //then

        assertThat(saveDeveloper).isNotNull();
        assertThat(saveDeveloper.getEmail()).isEqualTo(developer.getEmail());

    }

}
