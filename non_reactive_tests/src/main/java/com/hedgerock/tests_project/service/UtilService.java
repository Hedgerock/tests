package com.hedgerock.tests_project.service;

import com.hedgerock.tests_project.exception.DeveloperNotFoundException;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UtilService {
    private static final String TEMPLATE_WHEN_DEVELOPER_NOT_FOUND_BY_ID = "Developer with id %d not found";
    private static final String TEMPLATE_WHEN_DEVELOPER_NOT_FOUND_BY_EMAIL = "Developer with email %s not found";

    public static DeveloperNotFoundException getDeveloperNotFoundException(Long id) {
        return new DeveloperNotFoundException(TEMPLATE_WHEN_DEVELOPER_NOT_FOUND_BY_ID.formatted(id));
    }

    public static DeveloperNotFoundException getDeveloperNotFoundException(String email) {
        return new DeveloperNotFoundException(TEMPLATE_WHEN_DEVELOPER_NOT_FOUND_BY_EMAIL.formatted(email));
    }
}
