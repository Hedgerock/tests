package com.hedgerock.reactive_tests.it;

import com.hedgerock.reactive_tests.config.PostgreTestContainerConfig;
import com.hedgerock.reactive_tests.dto.DeveloperDTO;
import com.hedgerock.reactive_tests.dto.UpdateDeveloperDTO;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import com.hedgerock.reactive_tests.repository.DeveloperRepository;
import com.hedgerock.reactive_tests.utils.DataDTOUtils;
import com.hedgerock.reactive_tests.utils.DataUtils;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Import(PostgreTestContainerConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
public class DeveloperRestControllerTests {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private DeveloperRepository repository;

    @BeforeEach
    public void setUp() {
        repository.deleteAll().block();
    }

    @Test
    @DisplayName("Test soft delete by id functionality case when developer not found")
    public void givenInvalidId_whenHardDeleteById_thenThrowsDeveloperNotFoundException() {
        //given
        final String message = "Developer with id 1 is not found";
        final String code = "DEVELOPER_NOT_FOUND";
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
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        final Mono<DeveloperEntity> answer = repository.save(developer);
        //when
        final var entity = answer.block();
        Assertions.assertNotNull(entity);

        var result = webTestClient.delete()
                .uri("/api/v1/developers/%d".formatted(entity.getId()))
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
        final String message = "Developer with id 1 is not found";
        final String code = "DEVELOPER_NOT_FOUND";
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
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        final Mono<DeveloperEntity> answer = repository.save(developer);
        //when
        var response = answer.block();
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getId());
        final Long id = response.getId();

        var result = webTestClient.patch()
                .uri("/api/v1/developers/%d/softDelete".formatted(id))
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();

        final var finalResultMono = repository.findById(id);
        //then
        final var finalResult = finalResultMono.block();
        Assertions.assertNotNull(finalResult);
        Assertions.assertEquals(Status.DELETE, finalResult.getStatus());

        result
                .expectStatus().isOk()
                .expectBody().consumeWith(System.out::println);
    }

    @Test
    @DisplayName("Test find developer by id functionality case when developer not found")
    public void givenInvalidId_whenFindById_thenThrowsDeveloperNotFoundException() {
        //given
        final String message = "Developer with id 1 is not found";
        final String code = "DEVELOPER_NOT_FOUND";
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
        final DeveloperEntity rawDeveloper = DataUtils.getHedgerockTestovichTransient();
        Mono<DeveloperEntity> developerEntityMono = repository.save(rawDeveloper );
        //when
        final var developer = developerEntityMono.block();
        Assertions.assertNotNull(developer);
        Assertions.assertNotNull(developer.getId());
        var result = webTestClient.get()
                .uri("/api/v1/developers/%d".formatted(developer.getId()))
                .exchange();
        //then

        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.id").isNotEmpty()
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
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity developer2 = DataUtils.getSlayzerTestovichTransient();

        repository.saveAll(List.of(developer, developer2)).blockLast();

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
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        final DeveloperEntity developer2 = DataUtils.getSlayzerTestovichTransient();
        repository.saveAll(List.of(developer, developer2)).blockLast();
        //when
        var result = webTestClient.get()
                .uri("/api/v1/developers")
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBodyList(DeveloperDTO.class)
                .hasSize(2);
    }

    @Test
    @DisplayName("Test update developer few fields functionality")
    public void givenUpdateDeveloperDTOAndIncorrectId_whenUpdateSomeFields_thenThrowsDeveloperNotFoundException() {
        //given
        final String message = "Developer with id 1 is not found";
        final String code = "DEVELOPER_NOT_FOUND";
        final UpdateDeveloperDTO developerDTO = UpdateDeveloperDTO.builder().firstName("test").build();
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
        final DeveloperEntity developer = repository.save(DataUtils.getHedgerockTestovichTransient()).block();
        final UpdateDeveloperDTO developerDTO = UpdateDeveloperDTO.builder()
                .firstName(firstName)
                .lastName(lastName)
                .build();

        //when
        Assertions.assertNotNull(developer);

        final var result = webTestClient.patch()
                .uri("/api/v1/developers/%d/update".formatted(developer.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(developerDTO), UpdateDeveloperDTO.class)
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.id").isNotEmpty()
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
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        Mono<DeveloperEntity> developerEntityMono = repository.save(developer);

        final String firstName = "new_firstName";
        final String lastName = "new_lastName";
        final String email = "new_email@gmail.com";
        final String speciality = "C++";
        final UpdateDeveloperDTO developerDTO = UpdateDeveloperDTO.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .speciality(speciality)
                .build();
        //when
        var developerResult = developerEntityMono.block();
        Assertions.assertNotNull(developerResult);
        
        var result = webTestClient.patch()
                .uri("/api/v1/developers/%s/update".formatted(developerResult.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(developerDTO), UpdateDeveloperDTO.class)
                .exchange();
        //then
        result
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody().consumeWith(System.out::println)
                .jsonPath("$.id").isNotEmpty()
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
        final DeveloperEntity developer = DataUtils.getHedgerockTestovichTransient();
        repository.save(developer).block();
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
                .isEqualTo("Developer with email hedgerock@gmail.com already exists!")
                .jsonPath("$.errors[0].code").isEqualTo("DEVELOPER_DUPLICATE_EMAIL");
    }

    @Test
    @DisplayName("Test create developer functionality")
    public void givenDeveloperDTO_whenCreateDeveloper_thenSuccessResponse() {
        //given
        final DeveloperDTO developerDTO = DataDTOUtils.getHedgerockTestovichDeveloperDTOTransient();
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
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.firstName").isEqualTo("hedgerock")
                .jsonPath("$.lastName").isEqualTo("testovich")
                .jsonPath("$.email").isEqualTo("hedgerock@gmail.com")
                .jsonPath("$.speciality").isEqualTo("Java")
                .jsonPath("$.status").isEqualTo(Status.ACTIVE.toString());

    }
}
