package com.hedgerock.reactive_tests.service;

import com.hedgerock.reactive_tests.dto.UpdateDeveloperDTO;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;
import com.hedgerock.reactive_tests.entity.Status;
import com.hedgerock.reactive_tests.repository.DeveloperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static com.hedgerock.reactive_tests.utils.service_utils.ServiceUtils.checkIfExistsByEmail;
import static com.hedgerock.reactive_tests.utils.service_utils.ServiceUtils.getDeveloperNotFoundException;

@Service
@RequiredArgsConstructor
public class MyDeveloperService implements DeveloperService {
    private final DeveloperRepository developerRepository;

    @Override
    public Mono<DeveloperEntity> createDeveloper(DeveloperEntity developer) {
        return checkIfExistsByEmail(developer.getEmail(), developerRepository)
                .then(Mono.defer(() -> {
                    developer.setStatus(Status.ACTIVE);
                    return developerRepository.save(developer);
                }));
    }

    @Override
    @SuppressWarnings("all")
    public Mono<DeveloperEntity> updateDeveloper(UpdateDeveloperDTO developerDTO, Long id) {
        return developerRepository.findById(id)
                .switchIfEmpty(Mono.error(() -> getDeveloperNotFoundException(id)))
                .flatMap(developer ->
                        developerRepository.save(developerDTO.updateDeveloper(developer)));
    }

    @Override
    public Flux<DeveloperEntity> getAll() {
        return developerRepository.findAllByStatus(Status.ACTIVE);
    }

    @Override
    public Flux<DeveloperEntity> getAllBySpeciality(String speciality) {
        return developerRepository.findAllActiveBySpeciality(speciality);
    }

    @Override
    public Mono<DeveloperEntity> findById(Long id) {
        return developerRepository.findById(id)
                .switchIfEmpty(Mono.error(getDeveloperNotFoundException(id)));
    }

    @Override
    public Mono<Void> softDeleteById(Long id) {
        return developerRepository.findById(id)
                .switchIfEmpty(Mono.error(getDeveloperNotFoundException(id)))
                .flatMap(developer -> {
                    developer.setStatus(Status.DELETE);
                    return developerRepository.save(developer).then();
                });
    }

    @Override
    public Mono<Void> hardDeleteById(Long id) {
        return developerRepository.findById(id)
                .switchIfEmpty(Mono.error(getDeveloperNotFoundException(id)))
                .flatMap(_ -> developerRepository.deleteById(id).then());
    }
}
