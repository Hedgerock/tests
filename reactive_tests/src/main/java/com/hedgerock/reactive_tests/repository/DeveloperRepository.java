package com.hedgerock.reactive_tests.repository;

import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface DeveloperRepository extends R2dbcRepository<DeveloperEntity, Long> {

    Mono<DeveloperEntity> findByEmail(String email);

    @Query("SELECT * FROM developers d WHERE d.status = 'ACTIVE' AND d.speciality = :speciality")
    Flux<DeveloperEntity> findAllActiveBySpeciality(@Param("speciality") String speciality);

    @Query("SELECT * FROM developers d WHERE d.status = :status")
    Flux<DeveloperEntity> findAllByStatus(Status status);
}
