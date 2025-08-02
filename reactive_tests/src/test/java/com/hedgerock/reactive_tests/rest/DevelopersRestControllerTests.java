package com.hedgerock.reactive_tests.rest;

import com.hedgerock.reactive_tests.dto.DeveloperDTO;
import com.hedgerock.reactive_tests.dto.UpdateDeveloperDTO;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import com.hedgerock.reactive_tests.exception.DeveloperAlreadyExistsException;
import com.hedgerock.reactive_tests.exception.DeveloperNotFoundException;
import com.hedgerock.reactive_tests.service.DeveloperService;
import com.hedgerock.reactive_tests.utils.DataDTOUtils;
import com.hedgerock.reactive_tests.utils.DataUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@WebFluxTest(controllers = DeveloperRestController.class)
@ExtendWith(SpringExtension.class)
public class DevelopersRestControllerTests {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private DeveloperService developerService;

    @Test
    @DisplayName("Test soft delete by id functionality case when developer not found")
    public void givenInvalidId_whenHardDeleteById_thenThrowsDeveloperNotFoundException() {
        //given
        final String message = "Developer not found";
        final String code = "DEVELOPER_NOT_FOUND";
        BDDMockito.given(developerService.hardDeleteById(Mockito.anyLong()))
                .willThrow(new DeveloperNotFoundException(message, code));
        //when
        var result = webTestClient.delete()
                .uri("/api/v1/developers/1")
                .exchange();
        //then
        result
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.errors[0].status").isEqualTo(404)
                .jsonPath("$.errors[0].message").isEqualTo(message)
                .jsonPath("$.errors[0].code").isEqualTo(code);

    }

    @Test
    @DisplayName("Test soft delete by id functionality")
    public void givenDeveloperId_whenHardDeleteById_thenDeveloperIsSuccessfullyDeleted() {
        //given
        BDDMockito.given(developerService.hardDeleteById(Mockito.anyLong()))
                .willReturn(Mono.empty());
        //when
        var result = webTestClient.delete()
                .uri("/api/v1/developers/1")
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectBody().consumeWith(System.out::println);
    }

    @Test
    @DisplayName("Test soft delete by id functionality case when developer not found")
    public void givenInvalidId_whenSoftDeleteById_thenThrowsDeveloperNotFoundException() {
        //given
        final String message = "Developer not found";
        final String code = "DEVELOPER_NOT_FOUND";
        BDDMockito.given(developerService.softDeleteById(Mockito.anyLong()))
                .willThrow(new DeveloperNotFoundException(message, code));
        //when
        var result = webTestClient.patch()
                .uri("/api/v1/developers/1/softDelete")
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();
        //then
        result
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.errors[0].status").isEqualTo(404)
                .jsonPath("$.errors[0].message").isEqualTo(message)
                .jsonPath("$.errors[0].code").isEqualTo(code);

    }

    @Test
    @DisplayName("Test soft delete by id functionality")
    public void givenDeveloperId_whenSoftDeleteById_thenDeveloperStatusChangedFromActiveToDelete() {
        //given
        BDDMockito.given(developerService.softDeleteById(Mockito.anyLong()))
                .willReturn(Mono.empty());
        //when
        var result = webTestClient.patch()
                .uri("/api/v1/developers/1/softDelete")
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectBody().consumeWith(System.out::println);

    }

    @Test
    @DisplayName("Test find developer by id functionality case when developer not found")
    public void givenInvalidId_whenFindById_thenThrowsDeveloperNotFoundException() {
        //given
        final String message = "Developer with id not found";
        final String code = "DEVELOPER_NOT_FOUND";
        BDDMockito.given(developerService.findById(Mockito.anyLong()))
                .willThrow(new DeveloperNotFoundException(message, code));
        //when
        var result = webTestClient.get()
                .uri("/api/v1/developers/1")
                .exchange();
        //then

        result
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.errors[0].status").isEqualTo(404)
                .jsonPath("$.errors[0].message").isEqualTo(message)
                .jsonPath("$.errors[0].code").isEqualTo(code);
    }

    @Test
    @DisplayName("Test find developer by id functionality")
    public void givenDeveloperId_whenFindById_thenReturnMonoDeveloper() {
        //given
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        BDDMockito.given(developerService.findById(Mockito.anyLong()))
                .willReturn(Mono.just(developer));
        //when
        var result = webTestClient.get()
                .uri("/api/v1/developers/1")
                .exchange();
        //then
        Assertions.assertNotNull(developer.getId());

        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.id").isEqualTo(developer.getId())
                .jsonPath("$.firstName").isEqualTo(developer.getFirstName())
                .jsonPath("$.lastName").isEqualTo(developer.getLastName())
                .jsonPath("$.email").isEqualTo(developer.getEmail())
                .jsonPath("$.speciality").isEqualTo(developer.getSpeciality())
                .jsonPath("$.status").isEqualTo(developer.getStatus());
    }

    @Test
    @DisplayName("Test get all developers by speciality functionality case when list is empty")
    public void givenNothing_whenGetAllBySpeciality_thenEmptyList() {
        //given
        BDDMockito.given(developerService.getAllBySpeciality(Mockito.anyString()))
                .willReturn(Flux.empty());
        //when
        var result = webTestClient.get()
                .uri("/api/v1/developers/speciality/Java")
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBodyList(DeveloperDTO.class).hasSize(0);
    }

    @Test
    @DisplayName("Test get all developers by speciality functionality")
    public void givenTwoDevelopers_whenGetAll_thenReturnFluxOfDevelopersBySpeciality() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichPersisted();
        final Flux<DeveloperEntity> developers = Flux.just(firstDeveloper, secondDeveloper);
        BDDMockito.given(developerService.getAllBySpeciality(Mockito.anyString()))
                .willReturn(developers);
        //when
        var result = webTestClient.get()
                .uri("/api/v1/developers/speciality/Java")
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$[0].speciality").isEqualTo("Java")
                .jsonPath("$[1].speciality").isEqualTo("Java");
    }

    @Test
    @DisplayName("Test get all developers functionality case when list is empty")
    public void givenNothing_whenGetAll_thenEmptyList() {
        //given
        BDDMockito.given(developerService.getAll())
                .willReturn(Flux.empty());
        //when
        var result = webTestClient.get()
                .uri("/api/v1/developers")
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBodyList(DeveloperDTO.class).hasSize(0);
    }

    @Test
    @DisplayName("Test get all developers functionality")
    public void givenTwoDevelopers_whenGetAll_thenReturnFluxOfDevelopers() {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichPersisted();
        final Flux<DeveloperEntity> developers = Flux.just(firstDeveloper, secondDeveloper);
        final List<DeveloperDTO> developerDTOS = developers.map(DeveloperDTO::fromEntity).toStream().toList();
        BDDMockito.given(developerService.getAll())
                .willReturn(developers);
        //when
        var result = webTestClient.get()
                .uri("/api/v1/developers")
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBodyList(DeveloperDTO.class)
                .hasSize(2)
                .contains(developerDTOS.get(0), developerDTOS.get(1));
    }

    @Test
    @DisplayName("Test update developer few fields functionality")
    public void givenUpdateDeveloperDTOAndIncorrectId_whenUpdateSomeFields_thenThrowsDeveloperNotFoundException() {
        //given
        final String message = "Developer not found";
        final String code = "DEVELOPER_NOT_FOUND";
        final UpdateDeveloperDTO developerDTO = UpdateDeveloperDTO.builder().firstName("test").build();
        BDDMockito.given(developerService
                        .updateDeveloper(developerDTO, 1L))
                .willThrow(new DeveloperNotFoundException(message, code));
        //when
        var result = webTestClient.patch()
                .uri("/api/v1/developers/1/update")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(developerDTO), UpdateDeveloperDTO.class)
                .exchange();
        //then
        result
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.errors[0].status").isEqualTo(404)
                .jsonPath("$.errors[0].message").isEqualTo(message)
                .jsonPath("$.errors[0].code").isEqualTo(code);
    }

    @Test
    @DisplayName("Test update developer few fields functionality")
    public void givenUpdateDeveloperDTOAndDeveloperId_whenUpdateSomeFields_thenReturnUpdatedDeveloper() {
        //given
        final String firstName = "new_firstName";
        final String lastName = "new_lastName";
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        final UpdateDeveloperDTO developerDTO = UpdateDeveloperDTO.builder()
                .firstName(firstName)
                .lastName(lastName)
                .build();
        final DeveloperEntity updatedDeveloper = developerDTO.updateDeveloper(developer);

        BDDMockito.given(developerService.updateDeveloper(developerDTO, 1L))
                .willReturn(Mono.just(updatedDeveloper));
        //when
        var result = webTestClient.patch()
                .uri("/api/v1/developers/1/update")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(developerDTO), UpdateDeveloperDTO.class)
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.id").isEqualTo(1L)
                .jsonPath("$.firstName").isEqualTo(firstName)
                .jsonPath("$.lastName").isEqualTo(lastName)
                .jsonPath("$.email").isEqualTo(developer.getEmail())
                .jsonPath("$.speciality").isEqualTo(developer.getSpeciality())
                .jsonPath("$.status").isEqualTo(Status.ACTIVE.toString());
    }

    @Test
    @DisplayName("Test update developer functionality")
    public void givenUpdateDeveloperDTOAndDeveloperId_whenUpdate_thenReturnUpdatedDeveloper() {
        //given
        final String firstName = "new_firstName";
        final String lastName = "new_lastName";
        final String email = "new_email@gmail.com";
        final String speciality = "C++";
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        final UpdateDeveloperDTO developerDTO = UpdateDeveloperDTO.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .speciality(speciality)
                .build();
        final DeveloperEntity updatedDeveloper = developerDTO.updateDeveloper(developer);

        BDDMockito.given(developerService.updateDeveloper(developerDTO, 1L))
                .willReturn(Mono.just(updatedDeveloper));
        //when
        var result = webTestClient.patch()
                .uri("/api/v1/developers/1/update")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(developerDTO), UpdateDeveloperDTO.class)
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.id").isEqualTo(1L)
                .jsonPath("$.firstName").isEqualTo(firstName)
                .jsonPath("$.lastName").isEqualTo(lastName)
                .jsonPath("$.email").isEqualTo(email)
                .jsonPath("$.speciality").isEqualTo(speciality)
                .jsonPath("$.status").isEqualTo(Status.ACTIVE.toString());
    }

    @Test
    @DisplayName("Test create developer functionality case when developer already exists")
    public void givenDeveloperDTOWithDuplicateEmail_whenCreateDeveloper_thenThrowsDeveloperAlreadyExistsException() {
        //given
        BDDMockito.given(developerService.createDeveloper(Mockito.any(DeveloperEntity.class)))
                .willThrow(new DeveloperAlreadyExistsException(
                        String.format("Developer with email %s already exists", "hedgerock@gmail.com"),
                        "DEVELOPER_DUPLICATE_EMAIL"
                ));
        //when
        var result = webTestClient.post()
                .uri("/api/v1/developers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(DataDTOUtils.getHedgerockTestovichDeveloperDTOTransient()),
                        DeveloperDTO.class)
                .exchange();
        //then
        result
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.errors[0].status").isEqualTo(400)
                .jsonPath("$.errors[0].message")
                    .isEqualTo("Developer with email hedgerock@gmail.com already exists")
                .jsonPath("$.errors[0].code").isEqualTo("DEVELOPER_DUPLICATE_EMAIL");
    }

    @Test
    @DisplayName("Test create developer functionality")
    public void givenDeveloperDTO_whenCreateDeveloper_thenSuccessResponse() {
        //given
        final DeveloperDTO developerDTO = DataDTOUtils.getHedgerockTestovichDeveloperDTOTransient();

        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();

        BDDMockito.given(developerService.createDeveloper(Mockito.any(DeveloperEntity.class)))
                .willReturn(Mono.just(developer));
        //when
        var result = webTestClient.post()
                .uri("/api/v1/developers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(developerDTO), DeveloperDTO.class)
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.id").isEqualTo(1L)
                .jsonPath("$.firstName").isEqualTo("hedgerock")
                .jsonPath("$.lastName").isEqualTo("testovich")
                .jsonPath("$.email").isEqualTo("hedgerock@gmail.com")
                .jsonPath("$.speciality").isEqualTo("Java")
                .jsonPath("$.status").isEqualTo(Status.ACTIVE.toString());

    }

}
