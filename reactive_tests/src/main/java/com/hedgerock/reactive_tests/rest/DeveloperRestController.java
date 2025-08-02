package com.hedgerock.reactive_tests.rest;

import com.hedgerock.reactive_tests.dto.DeveloperDTO;
import com.hedgerock.reactive_tests.dto.UpdateDeveloperDTO;
import com.hedgerock.reactive_tests.service.DeveloperService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/developers")
public class DeveloperRestController {

    private final DeveloperService developerService;

    @PostMapping
    public Mono<DeveloperDTO> createDeveloper(@RequestBody DeveloperDTO developerDTO) {
        return developerService.createDeveloper(developerDTO.toEntity())
                .flatMap(developer -> Mono.just(DeveloperDTO.fromEntity(developer)));
    }

    @PatchMapping("{id:\\d+}/update")
    public Mono<DeveloperDTO> updateDeveloper(
            @RequestBody UpdateDeveloperDTO developerDTO, @PathVariable Long id
    ) {
        return developerService.updateDeveloper(developerDTO, id)
                .flatMap(developer -> Mono.just(DeveloperDTO.fromEntity(developer)));
    }

    @GetMapping
    public Flux<DeveloperDTO> getAll() {
        return developerService.getAll()
                .flatMap(developer -> Mono.just(DeveloperDTO.fromEntity(developer)));
    }

    @GetMapping("speciality/{speciality}")
    public Flux<DeveloperDTO> getAllBySpeciality(@PathVariable String speciality) {
        return developerService.getAllBySpeciality(speciality)
                .flatMap(developer -> Mono.just(DeveloperDTO.fromEntity(developer)));
    }

    @GetMapping("{id:\\d+}")
    public Mono<DeveloperDTO> findById(@PathVariable Long id) {
        return developerService.findById(id)
                .flatMap(developer -> Mono.just(DeveloperDTO.fromEntity(developer)));
    }

    @PatchMapping("{id:\\d+}/softDelete")
    public Mono<Void> softDeleteById(@PathVariable Long id) {
        return developerService.softDeleteById(id);
    }

    @DeleteMapping("{id:\\d+}")
    public Mono<Void> hardDeleteById(@PathVariable Long id) {
        return developerService.hardDeleteById(id);
    }
}
