package com.hedgerock.tests_project.service;

import com.hedgerock.tests_project.entity.DeveloperEntity;

import java.util.List;

public interface DeveloperService {

    DeveloperEntity save(DeveloperEntity developer);
    DeveloperEntity update(DeveloperEntity developer);

    DeveloperEntity findById(Long id);
    DeveloperEntity findByEmail(String email);

    List<DeveloperEntity> getAll();
    List<DeveloperEntity> getAllBySpeciality(String speciality);

    void softDeleteById(Long id);
    void hardDeleteById(Long id);
}
