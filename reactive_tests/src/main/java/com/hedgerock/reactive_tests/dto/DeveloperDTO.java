package com.hedgerock.reactive_tests.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DeveloperDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String speciality,
        Status status
) {
    public static DeveloperDTO fromEntity(DeveloperEntity developer) {
        return DeveloperDTO.builder()
                .id(developer.getId())
                .firstName(developer.getFirstName())
                .lastName(developer.getLastName())
                .email(developer.getEmail())
                .speciality(developer.getSpeciality())
                .status(developer.getStatus())
                .build();
    }

    public DeveloperEntity toEntity() {
        return DeveloperEntity.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .speciality(speciality)
                .status(status)
                .build();
    }
}
