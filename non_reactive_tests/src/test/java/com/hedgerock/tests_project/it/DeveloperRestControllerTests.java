package com.hedgerock.tests_project.it;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hedgerock.tests_project.dto.DeveloperDTO;
import com.hedgerock.tests_project.dto.ExceptionDTO;
import com.hedgerock.tests_project.dto.ResponseDetailsDTO;
import com.hedgerock.tests_project.dto.UpdateDeveloperDTO;
import com.hedgerock.tests_project.entity.DeveloperEntity;
import com.hedgerock.tests_project.entity.Status;
import com.hedgerock.tests_project.repository.DevelopersRepository;
import com.hedgerock.tests_project.util.DataDTOUtils;
import com.hedgerock.tests_project.util.DataUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
@Testcontainers
public class DeveloperRestControllerTests extends AbstractRestControllerBaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DevelopersRepository repository;

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test developer hard deleting functionality")
    public void givenNotExistingId_whenHardDelete_thenThrowsDeveloperNotFoundException() throws Exception {
        //given
        final String message = "Developer with id 4 not found";
        final ExceptionDTO exceptionDTO = new ExceptionDTO(message);
        //when
        final ResultActions result = mockMvc.perform(
                delete("/api/v1/developers/4")
                        .contentType(MediaType.APPLICATION_JSON)
        );
        //then
        result
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(exceptionDTO)));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test developer hard deleting functionality")
    public void givenDeveloperId_whenHardDelete_thenDeveloperFullyDeleted() throws Exception {
        //given
        final String message = "Developer with id 3 has been successfully deleted";
        final ResponseDetailsDTO detailsDTO = new ResponseDetailsDTO(message);
        //when
        final ResultActions result = mockMvc.perform(
                delete("/api/v1/developers/3")
                        .contentType(MediaType.APPLICATION_JSON)
        );
        //then
        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(detailsDTO)));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test developer soft deleting functionality case when developer not found")
    public void givenNotExistingId_whenSoftDeleteDeveloper_thenThrowsDeveloperNotFoundException()
            throws Exception {
        //given
        final String message = "Developer with id 5 not found";
        //when
        final ResultActions result = mockMvc.perform(
                patch("/api/v1/developers/5/softDelete")
        );
        //then
        result
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(
                        new ExceptionDTO(message)
                )));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test developer soft deleting functionality")
    public void givenDeveloperId_whenSoftDeleteDeveloper_thenDeveloperStatusChangedFromActiveToDelete()
            throws Exception {
        //given
        //when
        final ResultActions result = mockMvc.perform(
                patch("/api/v1/developers/1/softDelete")
        );
        //then
        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(
                        new ResponseDetailsDTO("Developer with id 1 has successfully changed status from ACTIVE to DELETED")
                )));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test update developer functionality case when developer not found")
    public void givenNotExistingId_whenUpdateDeveloper_thenThrowsDeveloperNotFoundException() throws Exception {
        //given
        //when
        final ResultActions result = mockMvc.perform(
                patch("/api/v1/developers/5/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                DeveloperDTO.builder().firstName("firstName").build()
                        ))
        );
        //then
        result
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test update a few developer fields functionality case when update few fields")
    public void givenDeveloperId_whenUpdateFewDeveloperFields_thenReturnUpdatedDeveloper() throws Exception {
        //given
        final String email = "new_email@gmail.com";
        final String speciality = "C++";

        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity developerAfterUpdate = DataUtils.getHedgerockTestovichPersisted();

        final UpdateDeveloperDTO updateDeveloperDTO = UpdateDeveloperDTO.builder()
                .email(email)
                .speciality(speciality)
                .build();

        updateDeveloperDTO.updateDeveloper(developerAfterUpdate);

        final DeveloperDTO developerDTO = DeveloperDTO.toDTO(developerAfterUpdate);

        //when

        final ResultActions result = mockMvc.perform(
                patch("/api/v1/developers/1/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDeveloperDTO))
        );

        //then

        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(developerDTO)))
                .andExpect(jsonPath("$.id", is(notNullValue())))
                .andExpect(jsonPath("$.firstName", is(developer.getFirstName())))
                .andExpect(jsonPath("$.lastName", is(developer.getLastName())))
                .andExpect(jsonPath("$.email", is(email)))
                .andExpect(jsonPath("$.speciality", is(speciality)))
                .andExpect(jsonPath("$.status", is(developer.getStatus().toString())));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test update all developer fields functionality")
    public void givenDeveloperId_whenUpdateDeveloper_thenReturnUpdatedDeveloper() throws Exception {
        //given
        final String firstName = "NewFirstName";
        final String lastName = "NewLastName";
        final String email = "new_email@gmail.com";
        final String speciality = "C++";

        final DeveloperEntity developer = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity developerAfterUpdate = DataUtils.getHedgerockTestovichPersisted();

        final UpdateDeveloperDTO updateDeveloperDTO = UpdateDeveloperDTO.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .speciality(speciality)
                .build();

        updateDeveloperDTO.updateDeveloper(developerAfterUpdate);

        final DeveloperDTO developerDTO = DeveloperDTO.toDTO(developerAfterUpdate);

        //when

        final ResultActions result = mockMvc.perform(
                patch("/api/v1/developers/1/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDeveloperDTO))
        );

        //then

        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(developerDTO)))
                .andExpect(jsonPath("$.id", is(notNullValue())))
                .andExpect(jsonPath("$.firstName", is(firstName)))
                .andExpect(jsonPath("$.lastName", is(lastName)))
                .andExpect(jsonPath("$.email", is(email)))
                .andExpect(jsonPath("$.speciality", is(speciality)))
                .andExpect(jsonPath("$.status", is(developer.getStatus().toString())));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test find developer by email functionality case when developer not found")
    public void givenWrongEmail_whenFindDeveloperByEmail_thenThrowsDeveloperNotFoundException() throws Exception {
        //given
        final String message = "Developer with email not_existing_email@gmail.com not found";
        //when

        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers/email/not_existing_email@gmail.com")
                        .contentType(MediaType.APPLICATION_JSON)
        );

        //then

        result
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(
                        new ExceptionDTO(message)
                )));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test find developer by email functionality")
    public void givenEmail_whenFindDeveloperByEmail_thenReturnDeveloper() throws Exception {
        //given
        final DeveloperDTO developerDTO = DataDTOUtils.getHedgerockTestovichDeveloperDTOPersisted();
        //when

        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers/email/hedgerock@gmail.com")
                        .contentType(MediaType.APPLICATION_JSON)
        );

        //then

        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(developerDTO)))
                .andExpect(jsonPath("$.id", is(notNullValue())))
                .andExpect(jsonPath("$.firstName", is("hedgerock")))
                .andExpect(jsonPath("$.lastName", is("testovich")))
                .andExpect(jsonPath("$.email", is("hedgerock@gmail.com")))
                .andExpect(jsonPath("$.speciality", is("Java")))
                .andExpect(jsonPath("$.status", is(Status.ACTIVE.toString())));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test find developer by id functionality case when developer not found")
    public void givenNotExistingId_whenFindDeveloperById_willThrowDeveloperNotFoundException() throws Exception {
        //given
        final String message = "Developer with id %d not found".formatted(5);
        //when
        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers/5")
                        .contentType(MediaType.APPLICATION_JSON)
        );
        //then

        result
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(new ExceptionDTO(message))));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test find developer by id functionality")
    public void givenId_whenFindDeveloperById_willReturnDeveloper() throws Exception {
        //given
        final DeveloperDTO developerDTO = DataDTOUtils.getHedgerockTestovichDeveloperDTOPersisted();
        //when
        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
        );
        //then

        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(developerDTO)))
                .andExpect(jsonPath("$.id", is(notNullValue())))
                .andExpect(jsonPath("$.firstName", is("hedgerock")))
                .andExpect(jsonPath("$.lastName", is("testovich")))
                .andExpect(jsonPath("$.email", is("hedgerock@gmail.com")))
                .andExpect(jsonPath("$.speciality", is("Java")))
                .andExpect(jsonPath("$.status", is(Status.ACTIVE.toString())));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test get all developers by speciality functionality")
    public void givenEmptySpeciality_whenGetAllBySpeciality_willReturnThreeDevelopersWithCurrentSpeciality()
            throws Exception {
        //given
        final List<DeveloperEntity> emptyList = Collections.emptyList();
        //when

        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers/speciality/VibeCoder")
                        .contentType(MediaType.APPLICATION_JSON)
        );

        //then
        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(0)));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test get all developers by speciality functionality")
    public void givenThreeDevelopers_whenGetAllBySpeciality_willReturnThreeDevelopersWithCurrentSpeciality()
            throws Exception {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichPersisted();
        final DeveloperEntity thirdDeveloper = DataUtils.getTheXackiTestovichPersisted();

        final List<DeveloperEntity> developers = List.of(firstDeveloper, secondDeveloper ,thirdDeveloper);
        final List<DeveloperDTO> developerDTOS = DataUtils.transformToDTO(developers);
        //when

        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers/speciality/Java")
                        .contentType(MediaType.APPLICATION_JSON)
        );

        //then
        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(3)))
                .andExpect(content().json(objectMapper.writeValueAsString(developerDTOS)));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test get all developers functionality")
    public void givenEmptyList_whenGetAll_WillReturnEmptyList() throws Exception {
        //given
        repository.deleteAll();
        //when

        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
        );

        //then

        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(0)));

    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test get all developers functionality")
    public void givenThreeDevelopers_whenGetAll_WillReturnThreeDevelopersDTO() throws Exception {
        //given
        final DeveloperEntity firstDeveloper = DataUtils.getHedgerockTestovichPersisted();
        final DeveloperEntity secondDeveloper = DataUtils.getSlayzerTestovichPersisted();
        final DeveloperEntity thirdDeveloper = DataUtils.getTheXackiTestovichPersisted();

        final List<DeveloperEntity> developers = List.of(firstDeveloper, secondDeveloper, thirdDeveloper);

        final List<DeveloperDTO> developerDTOS = DataUtils.transformToDTO(developers);

        //when

        final ResultActions result = mockMvc.perform(
                get("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
        );

        //then

        result
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(3)))
                .andExpect(content().json(objectMapper.writeValueAsString(developerDTOS)));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test create developer functionality case when email is duplicated")
    public void givenDuplicatedDeveloperDTO_whenCreateDeveloper_thenThrowsDeveloperAlreadyExistsException() throws Exception {
        //given
        final DeveloperDTO developerDTO = DataDTOUtils.getHedgerockTestovichDeveloperDTOTransient();
        final String message = String.format("Developer with email %s already exists", developerDTO.email());

        //when

        final ResultActions result = mockMvc.perform(post("/api/v1/developers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(developerDTO))
        );
        //then
        result
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is(message)));
    }

    @Test
    @Sql("/sql/developers.sql")
    @DisplayName("Test create developer functionality")
    public void givenDeveloperDTO_whenCreateDeveloper_thenSuccessResponse() throws Exception {
        //given
        repository.deleteAll();
        final DeveloperDTO developerDTO = DeveloperDTO.builder()
                .firstName("developer")
                .lastName("developerov")
                .email("developer@gmail.com")
                .speciality("C++")
                .status(Status.ACTIVE)
                .build();

        //when

        final ResultActions result = mockMvc.perform(post("/api/v1/developers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(developerDTO))
        );
        //then

        final ResultMatcher verifyId = jsonPath("$.id", notNullValue());
        final ResultMatcher verifyFirstName = jsonPath("$.firstName", is("developer"));
        final ResultMatcher verifyLastName = jsonPath("$.lastName", is("developerov"));
        final ResultMatcher verifyEmail = jsonPath("$.email", is("developer@gmail.com"));
        final ResultMatcher verifySpeciality = jsonPath("$.speciality", is("C++"));
        final ResultMatcher verifyStatus = jsonPath("$.status", is(Status.ACTIVE.toString()));

        result
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(verifyId)
                .andExpect(verifyFirstName)
                .andExpect(verifyLastName)
                .andExpect(verifyEmail)
                .andExpect(verifySpeciality)
                .andExpect(verifyStatus);
    }

}
