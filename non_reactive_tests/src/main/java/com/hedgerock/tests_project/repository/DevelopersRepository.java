package com.hedgerock.tests_project.repository;

import com.hedgerock.tests_project.entity.DeveloperEntity;
import com.hedgerock.tests_project.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DevelopersRepository extends JpaRepository<DeveloperEntity, Long> {

    Optional<DeveloperEntity> findByEmail(String email);

    @Query("SELECT d FROM DeveloperEntity d WHERE d.status = 'ACTIVE' AND d.speciality = ?1 ")
    List<DeveloperEntity> findAllActiveBySpeciality(String speciality);

    @Query("SELECT d FROM DeveloperEntity d WHERE d.status = ?1")
    List<DeveloperEntity> findAllByStatus(Status status);
}
