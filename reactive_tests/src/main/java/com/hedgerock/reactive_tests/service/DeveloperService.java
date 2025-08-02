package com.hedgerock.reactive_tests.service;

import com.hedgerock.reactive_tests.dto.DeveloperDTO;
import com.hedgerock.reactive_tests.dto.UpdateDeveloperDTO;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface DeveloperService {

    Mono<DeveloperEntity> createDeveloper(DeveloperEntity developer);
    Mono<DeveloperEntity> updateDeveloper(UpdateDeveloperDTO developerDTO, Long id);

    Flux<DeveloperEntity> getAll();
    Flux<DeveloperEntity> getAllBySpeciality(String speciality);

    Mono<DeveloperEntity> findById(Long id);
    Mono<Void> softDeleteById(Long id);
    Mono<Void> hardDeleteById(Long id);

}
