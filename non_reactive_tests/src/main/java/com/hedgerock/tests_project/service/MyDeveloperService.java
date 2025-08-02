package com.hedgerock.tests_project.service;

import com.hedgerock.tests_project.entity.DeveloperEntity;
import com.hedgerock.tests_project.entity.Status;
import com.hedgerock.tests_project.exception.DeveloperAlreadyExistsException;
import com.hedgerock.tests_project.repository.DevelopersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.hedgerock.tests_project.service.UtilService.getDeveloperNotFoundException;

@Service
@RequiredArgsConstructor
public class MyDeveloperService implements DeveloperService {

    private final DevelopersRepository developersRepository;

    @Override
    @Transactional
    public DeveloperEntity save(DeveloperEntity developer) {
        final String email = developer.getEmail();
        final Optional<DeveloperEntity> candidate = developersRepository.findByEmail(email);

        if (candidate.isPresent())
            throw new DeveloperAlreadyExistsException("Developer with email " + email + " already exists");

        return developersRepository.save(developer);
    }

    @Override
    @Transactional
    public DeveloperEntity update(DeveloperEntity developer) {
        findById(developer.getId());
        return developersRepository.save(developer);
    }

    @Override
    public DeveloperEntity findById(Long id) {
        return developersRepository.findById(id)
                .orElseThrow(() -> getDeveloperNotFoundException(id));
    }

    @Override
    public DeveloperEntity findByEmail(String email) {
        return developersRepository.findByEmail(email)
                .orElseThrow(() -> getDeveloperNotFoundException(email));
    }

    @Override
    public List<DeveloperEntity> getAll() {
        return developersRepository.findAllByStatus(Status.ACTIVE);
    }

    @Override
    public List<DeveloperEntity> getAllBySpeciality(String speciality) {
        return developersRepository.findAllActiveBySpeciality(speciality);
    }

    @Override
    @Transactional
    public void softDeleteById(Long id) {
        final DeveloperEntity developer = findById(id);
        developer.setStatus(Status.DELETE);

        developersRepository.save(developer);
    }

    @Override
    @Transactional
    public void hardDeleteById(Long id) {
        final DeveloperEntity developer = findById(id);
        developersRepository.deleteById(developer.getId());
    }

}
