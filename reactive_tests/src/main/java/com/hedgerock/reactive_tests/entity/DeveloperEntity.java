package com.hedgerock.reactive_tests.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Objects;

@Table("developers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeveloperEntity implements Persistable<Long> {
    @Id
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String speciality;
    private Status status;

    @Override
    public boolean isNew() {
        return Objects.isNull(id);
    }
}
