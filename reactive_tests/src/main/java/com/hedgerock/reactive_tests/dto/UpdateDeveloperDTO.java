package com.hedgerock.reactive_tests.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UpdateDeveloperDTO(
        String firstName,
        String lastName,
        String email,
        String speciality
) {

    public DeveloperEntity updateDeveloper(final DeveloperEntity developer) {
        if (firstName != null) developer.setFirstName(firstName);
        if (lastName != null) developer.setLastName(lastName);
        if (email != null) developer.setEmail(email);
        if (speciality != null) developer.setSpeciality(speciality);

        return developer;
    }

}
