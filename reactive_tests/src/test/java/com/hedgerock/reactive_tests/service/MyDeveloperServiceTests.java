package com.hedgerock.reactive_tests.service;

import com.hedgerock.reactive_tests.dto.UpdateDeveloperDTO;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import com.hedgerock.reactive_tests.repository.DeveloperRepository;
import com.hedgerock.reactive_tests.utils.DataDTOUtils;
import com.hedgerock.reactive_tests.utils.DataUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class MyDeveloperServiceTests {

    @Mock
    private DeveloperRepository developerRepository;

    @InjectMocks
    private MyDeveloperService developerService;

    @Test
    @DisplayName("Test soft delete developer by id functionality")
    public void givenInvalidDeveloperId_whenHardDeleteById_thenDeveloperNotFoundException() {
        //given
        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.empty());
        //when & then
        StepVerifier.create(developerService.softDeleteById(1L))
                .expectErrorSatisfies(DataUtils::verifyDeveloperNotFoundException).verify();


        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());
        Mockito.verify(developerRepository, Mockito.never())
                .deleteById(Mockito.anyLong());
    }

    @Test
    @DisplayName("Test hard delete developer by id functionality")
    public void givenDeveloperId_whenHardDeleteById_thenDeveloperSuccessfullyDeleted() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();

        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.just(developer));
        BDDMockito.given(developerRepository.deleteById(Mockito.anyLong()))
                .willReturn(Mono.empty());
        //when
        developerService.hardDeleteById(1L).block();
        //then
        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());
        Mockito.verify(developerRepository, Mockito.times(1))
                .deleteById(Mockito.anyLong());
    }

    @Test
    @DisplayName("Test soft delete developer by id functionality")
    public void givenInvalidDeveloperId_whenSoftDeleteById_thenDeveloperNotFoundException() {
        //given
        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.empty());
        //when & then
        StepVerifier.create(developerService.softDeleteById(1L))
                .expectErrorSatisfies(DataUtils::verifyDeveloperNotFoundException).verify();


        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());
        Mockito.verify(developerRepository, Mockito.never())
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test soft delete developer by id functionality")
    public void givenDeveloperId_whenSoftDeleteById_thenDeveloperStatusChangedFromActiveToDelete() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity deletedDeveloper = DataUtils.getHedgerockTestovichPersistedDeleted();

        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                        .willReturn(Mono.just(developer));
        BDDMockito.given(developerRepository.save(Mockito.any(DeveloperEntity.class)))
                .willReturn(Mono.just(deletedDeveloper));
        //when
        developerService.softDeleteById(1L).block();
        //then
        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());
        Mockito.verify(developerRepository, Mockito.times(1))
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test find developer by id functionality case when developer not found")
    public void givenInvalidId_whenDeveloperById_thenThrowsDeveloperNotFoundException() {
        //given
        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.empty());
        //when & then
        StepVerifier.create(developerService.findById(1L))
                .expectErrorSatisfies(DataUtils::verifyDeveloperNotFoundException).verify();

        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());
    }

    @Test
    @DisplayName("Test find developer by id functionality")
    public void givenDeveloperId_whenFindDeveloperById_thenReturnDeveloper() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.just(developer));
        //when
        final var result = developerService.findById(1L).block();
        //then
        Assertions.assertThat(result).isNotNull();

        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getFirstName()).isEqualTo("hedgerock");
        Assertions.assertThat(result.getLastName()).isEqualTo("testovich");
        Assertions.assertThat(result.getEmail()).isEqualTo("hedgerock@gmail.com");
        Assertions.assertThat(result.getSpeciality()).isEqualTo("Java");
        Assertions.assertThat(result.getStatus()).isEqualTo(Status.ACTIVE);

        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());
    }

    @Test
    @DisplayName("Test get all developers by speciality functionality case when list is empty")
    public void givenNothing_whenGetAllBySpeciality_thenReturnEmptyFlux() {
        //given
        BDDMockito.given(developerRepository.findAllActiveBySpeciality(Mockito.anyString()))
                .willReturn(Flux.empty());
        //when
        final List<DeveloperEntity> developers = developerService.getAllBySpeciality("Java")
                .collectList().block();
        //then
        Assertions.assertThat(developers).isEmpty();

        Mockito.verify(developerRepository, Mockito.times(1))
                .findAllActiveBySpeciality(Mockito.anyString());
    }

    @Test
    @DisplayName("Test get all developers by speciality functionality")
    public void givenThreeDevelopers_whenGetAllBySpeciality_thenReturnFluxOfThreeDevelopers() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichPersisted();
        final DeveloperEntity thirdDeveloper = DataUtils.getTheXackiTestovichPersisted();

        BDDMockito.given(developerRepository.findAllActiveBySpeciality(Mockito.anyString()))
                .willReturn(Flux.just(firstDeveloper, secondDeveloper, thirdDeveloper));
        //when
        final List<DeveloperEntity> developers = developerService.getAllBySpeciality("Java").collectList().block();
        //then
        Assertions.assertThat(developers).isNotEmpty();
        Assertions.assertThat(developers).hasSize(3);
        Assertions.assertThat(developers).allMatch(developer ->
                developer.getStatus().equals(Status.ACTIVE) && developer.getSpeciality().equals("Java"));

        Assertions.assertThat(developers.get(0)).isEqualTo(firstDeveloper);
        Assertions.assertThat(developers.get(1)).isEqualTo(secondDeveloper);
        Assertions.assertThat(developers.get(2)).isEqualTo(thirdDeveloper);

        Mockito.verify(developerRepository, Mockito.times(1))
                .findAllActiveBySpeciality(Mockito.anyString());

    }

    @Test
    @DisplayName("Test get all developers functionality case when list is empty")
    public void givenNothing_whenGetAll_thenReturnEmptyFlux() {
        //given
        BDDMockito.given(developerRepository.findAllByStatus(Mockito.any(Status.class)))
                .willReturn(Flux.empty());
        //when
        final List<DeveloperEntity> developers = developerService.getAll().collectList().block();
        //then
        Assertions.assertThat(developers).isEmpty();

        Mockito.verify(developerRepository, Mockito.times(1))
                .findAllByStatus(Mockito.any(Status.class));
    }

    @Test
    @DisplayName("Test get all developers functionality")
    public void givenThreeDevelopers_whenGetAll_thenReturnFluxOfThreeDevelopers() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichPersisted();
        final DeveloperEntity thirdDeveloper = DataUtils.getTheXackiTestovichPersisted();

        BDDMockito.given(developerRepository.findAllByStatus(Mockito.any(Status.class)))
                .willReturn(Flux.just(firstDeveloper, secondDeveloper, thirdDeveloper));
        //when
        final List<DeveloperEntity> developers = developerService.getAll().collectList().block();
        //then
        Assertions.assertThat(developers).isNotEmpty();
        Assertions.assertThat(developers).hasSize(3);
        Assertions.assertThat(developers).allMatch(developer ->
                developer.getStatus().equals(Status.ACTIVE));

        Assertions.assertThat(developers.get(0)).isEqualTo(firstDeveloper);
        Assertions.assertThat(developers.get(1)).isEqualTo(secondDeveloper);
        Assertions.assertThat(developers.get(2)).isEqualTo(thirdDeveloper);

        Mockito.verify(developerRepository, Mockito.times(1))
                .findAllByStatus(Mockito.any(Status.class));
    }

    @Test
    @DisplayName("Test update developer functionality case when developer not found")
    public void givenUpdateDeveloperDTOAndInvalidId_whenUpdateDeveloperPart_thenThrowsDeveloperNotFoundException() {
        //given
        final UpdateDeveloperDTO developerDTO = DataDTOUtils.getUpdateDeveloperDTOPart();
        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.empty());

        //when & then
        StepVerifier.create(developerService.updateDeveloper(developerDTO, 1L))
                .expectErrorSatisfies(DataUtils::verifyDeveloperNotFoundException).verify();

        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());

        Mockito.verify(developerRepository, Mockito.never())
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test update developer functionality case when updated few fields")
    public void givenUpdateDeveloperDTOAndDeveloperId_whenUpdateDeveloperPart_thenReturnUpdatedDeveloper() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        final UpdateDeveloperDTO updateDeveloperDTO = DataDTOUtils.getUpdateDeveloperDTOPart();
        final DeveloperEntity updatedDeveloper = DataDTOUtils
                .getDeveloperEntityUpdated(updateDeveloperDTO, developer);

        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.just(developer));
        BDDMockito.given(developerRepository.save(Mockito.any(DeveloperEntity.class)))
                .willReturn(Mono.just(updatedDeveloper));
        //when
        final var result = developerService.updateDeveloper(updateDeveloperDTO, 1L).block();
        //then
        Assertions.assertThat(result).isNotNull();

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(developer.getId());
        assertThat(result.getFirstName()).isEqualTo(updatedDeveloper.getFirstName());
        assertThat(result.getLastName()).isEqualTo(updatedDeveloper.getLastName());
        assertThat(result.getEmail()).isEqualTo(developer.getEmail());
        assertThat(result.getSpeciality()).isEqualTo(developer.getSpeciality());
        assertThat(result.getStatus()).isEqualTo(developer.getStatus());

        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());

        Mockito.verify(developerRepository, Mockito.times(1))
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test update developer functionality case when updated all fields")
    public void givenUpdateDeveloperDTOAndDeveloperId_whenUpdateDeveloperFull_thenReturnUpdatedDeveloper() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        final UpdateDeveloperDTO updateDeveloperDTO = DataDTOUtils.getUpdateDeveloperDTOFull();
        final DeveloperEntity updatedDeveloper = DataDTOUtils
                .getDeveloperEntityUpdated(updateDeveloperDTO, developer);

        BDDMockito.given(developerRepository.findById(Mockito.anyLong()))
                .willReturn(Mono.just(developer));
        BDDMockito.given(developerRepository.save(Mockito.any(DeveloperEntity.class)))
                .willReturn(Mono.just(updatedDeveloper));
        //when
        final var result = developerService.updateDeveloper(updateDeveloperDTO, 1L).block();
        //then
        Assertions.assertThat(result).isNotNull();

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(developer.getId());
        assertThat(result.getFirstName()).isEqualTo(updatedDeveloper.getFirstName());
        assertThat(result.getLastName()).isEqualTo(updatedDeveloper.getLastName());
        assertThat(result.getEmail()).isEqualTo(updatedDeveloper.getEmail());
        assertThat(result.getSpeciality()).isEqualTo(updatedDeveloper.getSpeciality());
        assertThat(result.getStatus()).isEqualTo(developer.getStatus());

        Mockito.verify(developerRepository, Mockito.times(1))
                .findById(Mockito.anyLong());

        Mockito.verify(developerRepository, Mockito.times(1))
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test developer creation functionality case when duplicated email")
    public void givenDeveloperDTOWithDuplicatedEmail_whenCreateDeveloper_thenThrowsDeveloperAlreadyExistsException() {
        //given
        BDDMockito.given(developerRepository.findByEmail(Mockito.anyString()))
                .willReturn(Mono.just(DataUtils.getHedgerockTestovichPersisted()));

        //when & then

        StepVerifier.create(developerService.createDeveloper(DataUtils.getHedgerockTestovichTransient()))
                .expectErrorSatisfies(DataUtils::verifyDeveloperAlreadyExistsException).verify();

        Mockito.verify(developerRepository, Mockito.times(1))
                .findByEmail(Mockito.anyString());
        Mockito.verify(developerRepository, Mockito.never())
                .save(Mockito.any(DeveloperEntity.class));
    }

    @Test
    @DisplayName("Test developer creation functionality")
    public void givenDeveloperDTO_whenCreateDeveloper_thenReturnMonoCreatedDeveloper() {
        //given
        final DeveloperEntity rawDeveloper = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        BDDMockito.given(developerRepository.findByEmail(Mockito.anyString()))
                .willReturn(Mono.empty());
        BDDMockito.given(developerRepository.save(Mockito.any(DeveloperEntity.class)))
                .willReturn(Mono.just(developer));
        //when
        final var result = developerService.createDeveloper(rawDeveloper).block();
        //then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(developer.getId());
        assertThat(result.getFirstName()).isEqualTo(developer.getFirstName());
        assertThat(result.getLastName()).isEqualTo(developer.getLastName());
        assertThat(result.getEmail()).isEqualTo(developer.getEmail());
        assertThat(result.getSpeciality()).isEqualTo(developer.getSpeciality());
        assertThat(result.getStatus()).isEqualTo(developer.getStatus());

        Mockito.verify(developerRepository, Mockito.times(1))
                .findByEmail(Mockito.anyString());

        Mockito.verify(developerRepository, Mockito.times(1))
                .save(Mockito.any(DeveloperEntity.class));
    }
}
