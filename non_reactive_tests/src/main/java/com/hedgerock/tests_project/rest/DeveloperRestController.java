package com.hedgerock.tests_project.rest;

import com.hedgerock.tests_project.dto.DeveloperDTO;
import com.hedgerock.tests_project.dto.ResponseDetailsDTO;
import com.hedgerock.tests_project.dto.UpdateDeveloperDTO;
import com.hedgerock.tests_project.entity.DeveloperEntity;
import com.hedgerock.tests_project.service.DeveloperService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/developers")
public class DeveloperRestController {

    private final DeveloperService developerService;

    private List<DeveloperDTO> transformToDTO(List<DeveloperEntity> developers) {
        return developers.stream().map(DeveloperDTO::toDTO).toList();
    }

    @GetMapping
    public ResponseEntity<List<DeveloperDTO>> getAllDevelopers() {
        final List<DeveloperDTO> developers = transformToDTO(developerService.getAll());

        return ResponseEntity
                .status(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body(developers);
    }

    @GetMapping("speciality/{speciality}")
    public ResponseEntity<List<DeveloperDTO>> getAllDevelopersBySpeciality(@PathVariable String speciality) {
        final List<DeveloperDTO> developers = transformToDTO(developerService.getAllBySpeciality(speciality));

        return ResponseEntity
                .status(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body(developers);
    }

    @GetMapping("{id:\\d+}")
    public ResponseEntity<DeveloperDTO> getDeveloperById(@PathVariable Long id) {
        final DeveloperDTO developer = DeveloperDTO.toDTO(developerService.findById(id));

        return ResponseEntity
                .status(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body(developer);
    }

    @GetMapping("email/{email}")
    public ResponseEntity<DeveloperDTO> getDeveloperByEmail(@PathVariable String email) {
        final DeveloperDTO developer = DeveloperDTO.toDTO(developerService.findByEmail(email));

        return ResponseEntity
                .status(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body(developer);
    }

    @PostMapping
    public ResponseEntity<DeveloperDTO> createDeveloper(@RequestBody DeveloperDTO developerDTO) {
        final DeveloperDTO developer = DeveloperDTO
                .toDTO(developerService.save(developerDTO.toEntity()));

        return ResponseEntity
                .status(201)
                .contentType(MediaType.APPLICATION_JSON)
                .body(developer);
    }

    @PatchMapping("{id:\\d+}/update")
    public ResponseEntity<DeveloperDTO> updateDeveloper(
            @PathVariable Long id,
            @RequestBody UpdateDeveloperDTO updateDeveloperDTO
    ) {
        DeveloperEntity developer = developerService.findById(id);
        updateDeveloperDTO.updateDeveloper(developer);

        final DeveloperDTO developerDTO = DeveloperDTO.toDTO(developerService.update(developer));

        return ResponseEntity
                .status(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body(developerDTO);
    }

    @PatchMapping("{id:\\d+}/softDelete")
    public ResponseEntity<ResponseDetailsDTO> softDeleteDeveloper(@PathVariable Long id) {
        developerService.softDeleteById(id);

        final ResponseDetailsDTO responseBody =
                new ResponseDetailsDTO(String
                        .format("Developer with id %d has successfully changed status from ACTIVE to DELETED", id));

        return ResponseEntity
                .status(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body(responseBody);
    }

    @DeleteMapping("{id:\\d+}")
    public ResponseEntity<ResponseDetailsDTO> hardDeleteDeveloper(@PathVariable Long id) {
        developerService.hardDeleteById(id);

        final ResponseDetailsDTO responseBody =
                new ResponseDetailsDTO(String.format("Developer with id %d has been successfully deleted", id));

        return ResponseEntity
                .status(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body(responseBody);
    }

}
